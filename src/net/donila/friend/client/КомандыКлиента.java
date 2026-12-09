package net.donila.friend.client;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.donila.friend.mind.Llm;
import net.donila.friend.mind.Settings;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.text.Text;

/**
 * Клиентские команды мода: настройка своего AI-провайдера и отметка.
 *
 * <p>Раньше адрес, ключ и модель были зашиты в мод. Теперь подойдёт любой
 * OpenAI-совместимый сервер (anymodel, OpenRouter, Ollama, LM Studio,
 * llama.cpp, vLLM): адрес, ключ и имя модели задаются командой и ложатся в
 * {@code config/mcfriend.json}. На выделенном сервере тот же файл нужно
 * поправить на сервере — клиентская команда меняет только локальный конфиг.
 */
@Environment(value = EnvType.CLIENT)
public final class КомандыКлиента {

    private КомандыКлиента() {
    }

    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((команды, среда) -> {
            команды.register(ClientCommandManager.literal("ии")
                .executes(с -> КомандыКлиента.показать(с.getSource()))
                .then(ClientCommandManager.literal("адрес")
                    .then(ClientCommandManager.argument("url", StringArgumentType.greedyString())
                        .executes(с -> КомандыКлиента.адрес(с.getSource(), StringArgumentType.getString(с, "url")))))
                .then(ClientCommandManager.literal("ключ")
                    .then(ClientCommandManager.argument("ключ", StringArgumentType.greedyString())
                        .executes(с -> КомандыКлиента.ключ(с.getSource(), StringArgumentType.getString(с, "ключ")))))
                .then(ClientCommandManager.literal("модель")
                    .then(ClientCommandManager.argument("модель", StringArgumentType.greedyString())
                        .executes(с -> КомандыКлиента.модель(с.getSource(), StringArgumentType.getString(с, "модель")))))
                .then(ClientCommandManager.literal("проверь")
                    .executes(с -> КомандыКлиента.проверить(с.getSource()))));
            команды.register(ClientCommandManager.literal("отметка")
                .executes(с -> {
                    // В README команда обещана, а была только клавиша B (issue #26).
                    MarkScreen.открыть(с.getSource().getClient());
                    return 1;
                }));
        });
    }

    private static void сказать(FabricClientCommandSource куда, String текст) {
        куда.sendFeedback(Text.literal(текст));
    }

    private static int показать(FabricClientCommandSource куда) {
        Settings s = Settings.get();
        сказать(куда, "ИИ: " + (s.настроен() ? "настроен" : "не настроен"));
        сказать(куда, "адрес: " + (s.url == null || s.url.isBlank() ? "—" : s.url));
        сказать(куда, "модель: " + (s.model == null || s.model.isBlank() ? "—" : s.model));
        сказать(куда, "ключ: " + (s.apiKey == null || s.apiKey.isBlank() ? "не задан (годится для localhost)" : "задан"));
        сказать(куда, "Сменить: /ии адрес <url> · /ии ключ <ключ> · /ии модель <имя> · /ии проверь");
        return 1;
    }

    private static int адрес(FabricClientCommandSource куда, String url) {
        String чисто = url.trim();
        if (!чисто.startsWith("http://") && !чисто.startsWith("https://")) {
            сказать(куда, "Адрес должен начинаться с http:// или https:// (например https://openrouter.ai/api/v1/chat/completions)");
            return 0;
        }
        Settings s = Settings.get();
        s.url = чисто;
        s.save();
        сказать(куда, "Адрес ИИ: " + чисто);
        return 1;
    }

    private static int ключ(FabricClientCommandSource куда, String ключ) {
        Settings s = Settings.get();
        s.apiKey = ключ.trim();
        s.save();
        сказать(куда, s.apiKey.isEmpty() ? "Ключ ИИ убран (годится только локальный сервер)" : "Ключ ИИ сохранён");
        return 1;
    }

    private static int модель(FabricClientCommandSource куда, String модель) {
        Settings s = Settings.get();
        s.model = модель.trim();
        s.save();
        сказать(куда, "Модель ИИ: " + s.model);
        return 1;
    }

    private static int проверить(FabricClientCommandSource куда) {
        Settings s = Settings.get();
        if (!s.настроен()) {
            сказать(куда, "ИИ не настроен: задай /ии адрес, /ии модель и (для чужих серверов) /ии ключ");
            return 0;
        }
        сказать(куда, "Спрашиваю модель…");
        Llm.спросить("Отвечай одним коротким словом.", "Скажи «готов»",
            ответ -> куда.getClient().execute(() -> сказать(куда, "ИИ ответил: " + ответ)),
            ошибка -> куда.getClient().execute(() -> сказать(куда, "ИИ не ответил: " + ошибка.getMessage())));
        return 1;
    }
}
