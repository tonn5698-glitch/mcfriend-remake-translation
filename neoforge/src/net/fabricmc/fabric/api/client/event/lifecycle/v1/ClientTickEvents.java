package net.fabricmc.fabric.api.client.event.lifecycle.v1;

import net.donila.friend.neoforge.ClientBridge;
import net.fabricmc.fabric.api.event.Event;
import net.minecraft.client.Minecraft;
import java.util.List;

public final class ClientTickEvents {
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static final Event<EndTick> END_CLIENT_TICK = Event.of((List) ClientBridge.CLIENT_TICK_POST);
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static final Event<StartTick> START_CLIENT_TICK = Event.of((List) ClientBridge.CLIENT_TICK_PRE);

    public interface EndTick { void onEndTick(Minecraft client); }
    public interface StartTick { void onStartTick(Minecraft client); }
}
