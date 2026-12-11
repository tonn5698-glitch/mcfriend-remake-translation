package net.donila.friend.talk;

import com.mojang.brigadier.context.CommandContext;
import net.donila.friend.McFriend;
import net.donila.friend.mind.Settings;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;

public record LangPick(String lang) implements CustomPayload {
    public static final CustomPayload.Id<LangPick> TYPE = new CustomPayload.Id(McFriend.id("lang_pick"));
    public static final PacketCodec<PacketByteBuf, LangPick> CODEC = CustomPayload.codecOf(LangPick::write, LangPick::read);

    public CustomPayload.Id<? extends CustomPayload> getId() {
        return TYPE;
    }

    private void write(PacketByteBuf buf) {
        buf.writeString(this.lang);
    }

    private static LangPick read(PacketByteBuf buf) {
        return new LangPick(buf.readString());
    }

    /** Server side: store the language in config/mcfriend.json and reload dialogue. Call on the server thread. */
    public static void установить(String язык) {
        Settings s = Settings.get();
        s.language = язык == null ? "ru" : switch (язык.trim().toLowerCase(java.util.Locale.ROOT)) {
            case "vi" -> "vi";
            case "en", "en_us", "en-us" -> "en";
            default -> "ru";
        };
        s.save();
        Язык.установить(s.language());
        Lines.load();
    }

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registry, environment) ->
            dispatcher.register(CommandManager.literal("mcfriend")
                .then(CommandManager.literal("lang")
                    .then(CommandManager.literal("vi").executes(c -> задать(c, "vi")))
                    .then(CommandManager.literal("ru").executes(c -> задать(c, "ru")))
                    .then(CommandManager.literal("en").executes(c -> задать(c, "en"))))));
    }

    private static int задать(CommandContext<ServerCommandSource> c, String язык) {
        установить(язык);
        net.minecraft.server.MinecraftServer сервер = c.getSource().getServer();
        LangPick ответ = new LangPick(Settings.get().language());
        сервер.getPlayerManager().getPlayerList().forEach(игрок ->
            net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(игрок, ответ));
        c.getSource().sendFeedback(() -> Text.literal("Ngôn ngữ lời thoại Borya: " + Settings.get().language()), true);
        return 1;
    }
}
