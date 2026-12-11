package net.fabricmc.fabric.api.client.command.v2;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

/**
 * Источник клиентской команды. В Fabric API у него есть {@code sendFeedback}
 * и {@code getClient}; без них команды мода (/ии, /отметка, /показать_навыки)
 * падали на NeoForge с NoSuchMethodError (issue #32).
 */
public interface FabricClientCommandSource {
    void sendFeedback(Component feedback);

    Minecraft getClient();
}
