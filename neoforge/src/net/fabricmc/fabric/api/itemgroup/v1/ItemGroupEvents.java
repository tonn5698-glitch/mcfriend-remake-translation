package net.fabricmc.fabric.api.itemgroup.v1;

import net.donila.friend.neoforge.Bridge;
import net.fabricmc.fabric.api.event.Event;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import java.util.List;

public final class ItemGroupEvents {
    public static Event<ModifyEntries> modifyEntriesEvent(ResourceKey<CreativeModeTab> group) {
        List<ModifyEntries> list = Bridge.TAB_ENTRIES.computeIfAbsent(group, k -> new java.util.ArrayList<>());
        @SuppressWarnings({"unchecked", "rawtypes"})
        Event<ModifyEntries> event = Event.of((List) list);
        return event;
    }

    public interface ModifyEntries { void modifyEntries(FabricItemGroupEntries entries); }
}
