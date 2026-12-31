package com.misanthropy.collections_of_optimizations.core;

import com.mega.endinglib.api.event.render.ItemRendererEvent.RenderModelListEvent;
import com.mega.endinglib.api.item.IDragonLightRendererItem;
import com.mega.endinglib.common.eventhandler.ClientEventHandler;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.ListenerList;
import net.minecraftforge.eventbus.api.EventListenerHelper;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventListener;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;

public final class EndingLibraryModelPass {
    private static final ListenerList LIST = findList();
    private static volatile Decision last;
    private static volatile boolean unsupported;

    private record Decision(WeakReference<IEventListener[]> source, boolean idle) {
    }

    private EndingLibraryModelPass() {
    }

    private static ListenerList findList() {
        try {
            return EventListenerHelper.getListenerList(RenderModelListEvent.class);
        } catch (LinkageError | RuntimeException ignored) {
            return null;
        }
    }

    public static boolean idle(ItemStack stack, ItemDisplayContext context) {
        if (LIST == null || unsupported) return false;
        Decision decision;
        try {
            IEventListener[] listeners = GuardedEvents.listeners(LIST);
            if (listeners == null) return false;
            decision = last;
            if (decision == null || decision.source.get() != listeners) {
                last = decision = new Decision(new WeakReference<>(listeners), onlyDragonLight(listeners));
            }
        } catch (LinkageError | RuntimeException ignored) {
            unsupported = true;
            return false;
        }
        return decision.idle && (context != ItemDisplayContext.GUI || !(stack.getItem() instanceof IDragonLightRendererItem));
    }

    private static boolean onlyDragonLight(IEventListener[] listeners) {
        boolean found = false;
        for (IEventListener listener : listeners) {
            if (listener instanceof EventPriority) continue;
            Method method = GuardedEvents.methodOf(listener);
            if (found || method == null || method.getDeclaringClass() != ClientEventHandler.class
                    || !method.getName().equals("drawDragonLightItemRenderer")
                    || method.getParameterCount() != 1 || method.getParameterTypes()[0] != RenderModelListEvent.class
                    || ListenerGuards.patched(ClientEventHandler.class, method.getName(), ClientEventHandler.class.getClassLoader())) {
                return false;
            }
            found = true;
        }
        return found;
    }
}
