package com.misanthropy.collections_of_optimizations.core;

import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.TypeInsnNode;
import org.objectweb.asm.tree.VarInsnNode;

final class QuarkMapInit {
    private static final String OWNER = "com/misanthropy/collections_of_optimizations/core/QuarkCapturedAttributes";

    private QuarkMapInit() {
    }

    static int defer(ClassNode type) {
        if (!guarded(type, "quark$getCapturedAttributes", "coo$mapForReaders")
                || !guarded(type, "quark$capturePotionAttributes", "coo$mapForPotions")) {
            return 0;
        }
        int changed = 0;
        for (MethodNode method : type.methods) {
            if (!"<init>".equals(method.name)) {
                continue;
            }
            for (AbstractInsnNode insn : method.instructions) {
                if (!(insn instanceof FieldInsnNode field) || field.getOpcode() != Opcodes.PUTFIELD
                        || !type.name.equals(field.owner) || !"capturedAttributes".equals(field.name)
                        || !"Ljava/util/Map;".equals(field.desc) || !(field.getPrevious() instanceof MethodInsnNode call)) {
                    continue;
                }
                if (call.getOpcode() == Opcodes.INVOKESPECIAL && "java/util/HashMap".equals(call.owner)
                        && "<init>".equals(call.name) && "()V".equals(call.desc)) {
                    AbstractInsnNode dup = call.getPrevious();
                    if (dup == null || dup.getOpcode() != Opcodes.DUP || !(dup.getPrevious() instanceof TypeInsnNode allocation)
                            || allocation.getOpcode() != Opcodes.NEW || !call.owner.equals(allocation.desc)
                            || !loadThis(allocation.getPrevious())) {
                        continue;
                    }
                    method.instructions.remove(allocation);
                    method.instructions.remove(dup);
                } else if (call.getOpcode() != Opcodes.INVOKESTATIC || !"com/google/common/collect/Maps".equals(call.owner)
                        || !"newHashMap".equals(call.name) || !"()Ljava/util/HashMap;".equals(call.desc)
                        || !loadThis(call.getPrevious())) {
                    continue;
                }
                method.instructions.set(call, new MethodInsnNode(Opcodes.INVOKESTATIC, OWNER, "initialMap", "()Ljava/util/Map;", false));
                changed++;
            }
        }
        return changed;
    }

    private static boolean loadThis(AbstractInsnNode insn) {
        return insn instanceof VarInsnNode load && load.getOpcode() == Opcodes.ALOAD && load.var == 0;
    }

    private static boolean guarded(ClassNode type, String name, String handler) {
        for (MethodNode method : type.methods) {
            if (name.equals(method.name)) {
                for (AbstractInsnNode insn : method.instructions) {
                    if (insn instanceof MethodInsnNode call && type.name.equals(call.owner) && call.name.endsWith(handler)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
}
