package com.misanthropy.collections_of_optimizations.core;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.*;
import org.objectweb.asm.tree.analysis.*;

import java.util.*;

public final class HugeMethodSplitter {

    private static final Logger LOGGER = LogManager.getLogger("collections_of_optimizations");
    private static final int JIT_LIMIT = 8000;
    private static final int TARGET = 6000;
    private static final int CALL_ROOM = 300;

    private HugeMethodSplitter() {
    }

    public static void split(ClassNode owner) {
        List<MethodNode> added = new ArrayList<>();
        for (MethodNode method : new ArrayList<>(owner.methods)) {
            if ((method.access & (Opcodes.ACC_ABSTRACT | Opcodes.ACC_NATIVE)) != 0 || method.name.startsWith("<")) {
                continue;
            }
            int size = size(method.instructions.toArray(), 0, method.instructions.size());
            if (size <= JIT_LIMIT) {
                continue;
            }
            try {
                List<MethodNode> parts = trySplit(owner, method);
                if (parts == null) {
                    LOGGER.info("Left {}.{} ({} bytes) whole, no safe place to cut it", owner.name, method.name, size);
                } else {
                    added.addAll(parts);
                    LOGGER.info("Cut {}.{} ({} bytes, over the JIT limit) into {} compilable parts", owner.name, method.name, size, parts.size() + 1);
                }
            } catch (Throwable t) {
                LOGGER.warn("Left {}.{} whole, splitting it failed", owner.name, method.name, t);
            }
        }
        owner.methods.addAll(added);
    }

    private static List<MethodNode> trySplit(ClassNode owner, MethodNode method) throws Exception {
        AbstractInsnNode[] insns = method.instructions.toArray();
        int n = insns.length;
        Map<LabelNode, Integer> at = new HashMap<>();
        for (int i = 0; i < n; i++) {
            if (insns[i] instanceof LabelNode label) {
                at.put(label, i);
            }
        }
        boolean isStatic = (method.access & Opcodes.ACC_STATIC) != 0;
        int firstSlot = isStatic ? 0 : 1;
        Type result = Type.getReturnType(method.desc);

        Frame<BasicValue>[] frames = new Analyzer<>(new ExactTypes()).analyze(owner.name, method);

        List<int[]> edges = new ArrayList<>();
        List<int[]> successors = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            int[] next = successorsOf(insns, i, at);
            if (next == null) {
                return null;
            }
            successors.add(next);
            for (int target : next) {
                if (target != i + 1) {
                    edges.add(new int[]{i, target});
                }
            }
        }
        for (TryCatchBlockNode block : method.tryCatchBlocks) {
            int start = at.get(block.start);
            int end = at.get(block.end);
            int handler = at.get(block.handler);
            edges.add(new int[]{start, handler});
            edges.add(new int[]{Math.max(start, end - 1), handler});
            edges.add(new int[]{start, end});
            for (int i = start; i < end; i++) {
                int[] old = successors.get(i);
                int[] grown = java.util.Arrays.copyOf(old, old.length + 1);
                grown[old.length] = handler;
                successors.set(i, grown);
            }
        }

        for (int i = 0; i < n; i++) {
            if (insns[i].getOpcode() == Opcodes.MONITORENTER) {
                int[] guard = null;
                for (TryCatchBlockNode block : method.tryCatchBlocks) {
                    int start = at.get(block.start);
                    if (start > i && (guard == null || start < guard[0])) {
                        guard = new int[]{start, at.get(block.handler)};
                    }
                }
                if (guard == null) {
                    return null;
                }
                edges.add(new int[]{i, guard[1]});
            }
        }

        int[] crossing = new int[n + 2];
        for (int[] edge : edges) {
            int lo = Math.min(edge[0], edge[1]) + 1;
            int hi = Math.max(edge[0], edge[1]);
            if (lo <= hi) {
                crossing[lo]++;
                crossing[hi + 1]--;
            }
        }

        BitSet[] liveIn = liveness(insns, successors);

        boolean[] valid = new boolean[n];
        int running = 0;
        for (int p = 0; p < n; p++) {
            running += crossing[p];
            valid[p] = p > 0 && running == 0 && frames[p] != null && frames[p].getStackSize() == 0
                    && carried(frames[p], liveIn[p], firstSlot) != null;
        }

        int[] prefix = new int[n + 1];
        for (int i = 0; i < n; i++) {
            prefix[i + 1] = prefix[i] + size(insns, i, i + 1);
        }
        List<int[]> segments = new ArrayList<>();
        int segStart = 0;
        int lastValid = -1;
        for (int i = 0; i < n; i++) {
            if (valid[i] && i > segStart) {
                lastValid = i;
            }
            if (prefix[i + 1] - prefix[segStart] > TARGET && lastValid > segStart) {
                segments.add(new int[]{segStart, lastValid});
                segStart = lastValid;
                lastValid = -1;
                for (int j = segStart + 1; j <= i; j++) {
                    if (valid[j]) {
                        lastValid = j;
                    }
                }
            }
        }
        segments.add(new int[]{segStart, n});
        if (segments.size() < 2) {
            return null;
        }

        for (int[] segment : segments) {
            if (prefix[segment[1]] - prefix[segment[0]] > JIT_LIMIT - CALL_ROOM) {
                return null;
            }
        }

        int partAccess = Opcodes.ACC_PRIVATE | Opcodes.ACC_SYNTHETIC | (isStatic ? Opcodes.ACC_STATIC : 0);
        boolean itf = (owner.access & Opcodes.ACC_INTERFACE) != 0;
        List<MethodNode> parts = new ArrayList<>();
        for (int k = 0; k < segments.size(); k++) {
            int a = segments.get(k)[0];
            int b = segments.get(k)[1];
            Map<Integer, Type> taken = k == 0 ? null : carried(frames[a], liveIn[a], firstSlot);
            MethodNode part = k == 0
                    ? new MethodNode(method.access, method.name, method.desc, method.signature, method.exceptions.toArray(new String[0]))
                    : new MethodNode(partAccess, partName(method, k), descriptor(result, taken), null, method.exceptions.toArray(new String[0]));
            int argSlots = 0;
            if (taken != null) {
                List<VarInsnNode> stores = new ArrayList<>();
                int slot = firstSlot;
                for (Map.Entry<Integer, Type> value : taken.entrySet()) {
                    part.instructions.add(new VarInsnNode(value.getValue().getOpcode(Opcodes.ILOAD), slot));
                    stores.add(0, new VarInsnNode(value.getValue().getOpcode(Opcodes.ISTORE), value.getKey()));
                    slot += value.getValue().getSize();
                }
                stores.forEach(part.instructions::add);
                argSlots = slot;
            }
            Map<LabelNode, LabelNode> map = new HashMap<>();
            for (LabelNode label : at.keySet()) {
                map.put(label, new LabelNode());
            }
            for (int i = a; i < b; i++) {
                AbstractInsnNode insn = insns[i];
                if (insn instanceof FrameNode) {
                    continue;
                }
                if (insn instanceof LineNumberNode line) {
                    int labelAt = at.get(line.start);
                    if (labelAt < a || labelAt >= b) {
                        continue;
                    }
                }
                part.instructions.add(insn.clone(map));
            }
            for (TryCatchBlockNode block : method.tryCatchBlocks) {
                int start = at.get(block.start);
                if (start >= a && start < b) {
                    part.tryCatchBlocks.add(new TryCatchBlockNode(map.get(block.start), map.get(block.end), map.get(block.handler), block.type));
                }
            }
            if (k + 1 < segments.size()) {
                Map<Integer, Type> given = carried(frames[b], liveIn[b], firstSlot);
                if (!isStatic) {
                    part.instructions.add(new VarInsnNode(Opcodes.ALOAD, 0));
                }
                given.forEach((slot, type) -> part.instructions.add(new VarInsnNode(type.getOpcode(Opcodes.ILOAD), slot)));
                part.instructions.add(new MethodInsnNode(isStatic ? Opcodes.INVOKESTATIC : Opcodes.INVOKESPECIAL, owner.name,
                        partName(method, k + 1), descriptor(result, given), itf));
                part.instructions.add(new InsnNode(result.getOpcode(Opcodes.IRETURN)));
            }
            part.maxStack = Math.max(method.maxStack, method.maxLocals) + 2;
            part.maxLocals = Math.max(method.maxLocals, argSlots);
            new Analyzer<>(new BasicVerifier()).analyze(owner.name, part);
            parts.add(part);
        }

        MethodNode head = parts.remove(0);
        method.instructions = head.instructions;
        method.tryCatchBlocks = head.tryCatchBlocks;
        method.localVariables = null;
        method.visibleLocalVariableAnnotations = null;
        method.invisibleLocalVariableAnnotations = null;
        method.maxStack = head.maxStack;
        method.maxLocals = head.maxLocals;
        return parts;
    }

    private static String partName(MethodNode method, int part) {
        return method.name + "$coo$part" + part;
    }

    private static String descriptor(Type result, Map<Integer, Type> values) {
        return Type.getMethodDescriptor(result, values.values().toArray(new Type[0]));
    }

    private static Map<Integer, Type> carried(Frame<BasicValue> frame, BitSet live, int firstSlot) {
        Map<Integer, Type> values = new TreeMap<>();
        for (int slot = live.nextSetBit(firstSlot); slot >= 0; slot = live.nextSetBit(slot + 1)) {
            Type type = slot < frame.getLocals() ? frame.getLocal(slot).getType() : null;
            if (type == null || type.equals(ExactTypes.UNSURE) || type.equals(ExactTypes.NULL)) {
                return null;
            }
            values.put(slot, type);
        }
        return values.size() > 60 ? null : values;
    }

    private static final class ExactTypes extends BasicInterpreter {
        private static final Type NULL = BasicInterpreter.NULL_TYPE;
        private static final Type UNSURE = Type.getObjectType("coo/unsure");

        private ExactTypes() {
            super(Opcodes.ASM9);
        }

        @Override
        public BasicValue newValue(Type type) {
            return type != null && type.getSort() >= Type.ARRAY ? new BasicValue(type) : super.newValue(type);
        }

        @Override
        public BasicValue binaryOperation(AbstractInsnNode insn, BasicValue first, BasicValue second) throws AnalyzerException {
            if (insn.getOpcode() != Opcodes.AALOAD) {
                return super.binaryOperation(insn, first, second);
            }
            Type array = first.getType();
            return new BasicValue(array != null && array.getSort() == Type.ARRAY ? Type.getType(array.getDescriptor().substring(1)) : UNSURE);
        }

        @Override
        public BasicValue merge(BasicValue first, BasicValue second) {
            if (first.equals(second)) {
                return first;
            }
            if (!first.isReference() || !second.isReference()) {
                return BasicValue.UNINITIALIZED_VALUE;
            }
            if (first.getType().equals(NULL)) {
                return second;
            }
            return second.getType().equals(NULL) || first.getType().equals(UNSURE) ? first : new BasicValue(UNSURE);
        }
    }

    private static int[] successorsOf(AbstractInsnNode[] insns, int i, Map<LabelNode, Integer> at) {
        AbstractInsnNode insn = insns[i];
        int op = insn.getOpcode();
        if (op == Opcodes.JSR || op == Opcodes.RET) {
            return null;
        }
        if (insn instanceof JumpInsnNode jump) {
            int target = at.get(jump.label);
            return op == Opcodes.GOTO ? new int[]{target} : new int[]{i + 1, target};
        }
        if (insn instanceof TableSwitchInsnNode table) {
            int[] out = new int[table.labels.size() + 1];
            out[0] = at.get(table.dflt);
            for (int k = 0; k < table.labels.size(); k++) {
                out[k + 1] = at.get(table.labels.get(k));
            }
            return out;
        }
        if (insn instanceof LookupSwitchInsnNode lookup) {
            int[] out = new int[lookup.labels.size() + 1];
            out[0] = at.get(lookup.dflt);
            for (int k = 0; k < lookup.labels.size(); k++) {
                out[k + 1] = at.get(lookup.labels.get(k));
            }
            return out;
        }
        if ((op >= Opcodes.IRETURN && op <= Opcodes.RETURN) || op == Opcodes.ATHROW) {
            return new int[0];
        }
        return i + 1 < insns.length ? new int[]{i + 1} : new int[0];
    }

    private static BitSet[] liveness(AbstractInsnNode[] insns, List<int[]> successors) {
        int n = insns.length;
        BitSet[] in = new BitSet[n];
        for (int i = 0; i < n; i++) {
            in[i] = new BitSet();
        }
        boolean changed = true;
        while (changed) {
            changed = false;
            for (int i = n - 1; i >= 0; i--) {
                BitSet out = new BitSet();
                for (int s : successors.get(i)) {
                    if (s < n) {
                        out.or(in[s]);
                    }
                }
                AbstractInsnNode insn = insns[i];
                if (insn instanceof VarInsnNode var) {
                    int op = var.getOpcode();
                    if (op >= Opcodes.ISTORE && op <= Opcodes.ASTORE) {
                        out.clear(var.var);
                    } else {
                        out.set(var.var);
                    }
                } else if (insn instanceof IincInsnNode iinc) {
                    out.set(iinc.var);
                }
                if (!out.equals(in[i])) {
                    in[i] = out;
                    changed = true;
                }
            }
        }
        return in;
    }

    private static int size(AbstractInsnNode[] insns, int from, int to) {
        int total = 0;
        for (int i = from; i < to; i++) {
            AbstractInsnNode insn = insns[i];
            int op = insn.getOpcode();
            if (op < 0) {
                continue;
            }
            if (insn instanceof VarInsnNode var) {
                total += var.var < 4 ? 1 : var.var < 256 ? 2 : 4;
            } else if (insn instanceof IntInsnNode) {
                total += op == Opcodes.SIPUSH ? 3 : 2;
            } else if (insn instanceof IincInsnNode) {
                total += 3;
            } else if (insn instanceof TableSwitchInsnNode table) {
                total += 16 + 4 * table.labels.size();
            } else if (insn instanceof LookupSwitchInsnNode lookup) {
                total += 12 + 8 * lookup.labels.size();
            } else if (insn instanceof MethodInsnNode m) {
                total += m.getOpcode() == Opcodes.INVOKEINTERFACE ? 5 : 3;
            } else if (insn.getType() == AbstractInsnNode.INVOKE_DYNAMIC_INSN) {
                total += 5;
            } else if (insn.getType() == AbstractInsnNode.MULTIANEWARRAY_INSN) {
                total += 4;
            } else if (insn instanceof InsnNode) {
                total += 1;
            } else {
                total += 3;
            }
        }
        return total;
    }
}
