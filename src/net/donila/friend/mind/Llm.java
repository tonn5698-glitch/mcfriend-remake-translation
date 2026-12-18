package net.donila.friend.mind;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import net.donila.friend.McFriend;

/** OpenAI-совместимый клиент. Адрес, ключ и модель берутся из config/mcfriend.json. */
public final class Llm {
    /** Подсказки для пустого конфига: подойдёт любой OpenAI-совместимый сервер. */
    public static final String URL_ПО_УМОЛЧАНИЮ = "https://anymodel.org/v1/chat/completions";
    public static final String МОДЕЛЬ_ПО_УМОЛЧАНИЮ = "am/nemotron-3-ultra-550b-a55b";
    private static volatile boolean сказалПроКлюч;

    private static final Gson GSON = new Gson();
    private static final HttpClient CLIENT = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(10))
        .build();
    // Очередь ограничена: без предела ошибочный/флудящий endpoint копил
    // запросы бесконечно, и все ответы вставали за ними в очередь.
    private static final ExecutorService POOL = new ThreadPoolExecutor(1, 1, 0L, TimeUnit.MILLISECONDS, new LinkedBlockingQueue<Runnable>(32), r -> {
        Thread t = new Thread(r, "mcfriend-llm");
        t.setDaemon(true);
        return t;
    });

    private Llm() {
    }

    /**
     * Асинхронный запрос. Ответ и ошибка приходят в потоку вызвавшего (через
     * переданные колбэки), сам HTTP-выполняется в отдельном daemon-потоке —
     * серверный тик не блокируется.
     */
    public static void спросить(String система, String сообщение,
                                Consumer<String> наОтвет, Consumer<Throwable> наОшибку) {
        Settings s = Settings.get();
        if (!s.настроен()) {
            if (!сказалПроКлюч) {
                сказалПроКлюч = true;
                McFriend.LOGGER.warn("Боря: AI не настроен — впиши apiKey (и при желании url/model) в config/mcfriend.json");
            }
            наОшибку.accept(new IllegalStateException("AI не настроен: нет apiKey в config/mcfriend.json"));
            return;
        }
        int таймаут = Math.max(5, Math.min(120, s.timeoutSeconds));
        JsonArray сообщения = new JsonArray();
        JsonObject сис = new JsonObject();
        сис.addProperty("role", "system");
        сис.addProperty("content", система);
        сообщения.add(сис);
        JsonObject польз = new JsonObject();
        польз.addProperty("role", "user");
        польз.addProperty("content", сообщение);
        сообщения.add(польз);

        JsonObject тело = new JsonObject();
        тело.addProperty("model", s.model);
        тело.add("messages", сообщения);
        тело.addProperty("temperature", Math.max(0.0, Math.min(2.0, s.temperature)));
        тело.addProperty("max_tokens", Math.max(16, Math.min(512, s.maxTokens)));

        HttpRequest.Builder сборка = HttpRequest.newBuilder(URI.create(s.url))
            .timeout(Duration.ofSeconds(таймаут))
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(GSON.toJson(тело)));
        // Локальному серверу (Ollama, LM Studio, llama.cpp) ключ не нужен.
        if (!s.apiKey.isBlank()) {
            сборка.header("Authorization", "Bearer " + s.apiKey);
        }
        HttpRequest запрос = сборка.build();

        try {
            POOL.execute(() -> {
            try {
                HttpResponse<String> ответ = CLIENT.send(запрос, HttpResponse.BodyHandlers.ofString());
                if (ответ.statusCode() / 100 != 2) {
                    throw new IllegalStateException("HTTP " + ответ.statusCode() + ": " + обрезать(ответ.body(), 200));
                }
                JsonObject корень = GSON.fromJson(ответ.body(), JsonObject.class);
                if (корень == null) {
                    throw new IllegalStateException("пустой JSON в ответе модели");
                }
                JsonArray выборы = корень.getAsJsonArray("choices");
                if (выборы == null || выборы.size() == 0 || !выборы.get(0).isJsonObject()) {
                    throw new IllegalStateException("пустой choices в ответе модели");
                }
                JsonObject ответОбъект = выборы.get(0).getAsJsonObject().getAsJsonObject("message");
                JsonElement содержание = ответОбъект == null ? null : ответОбъект.get("content");
                // Некоторые модели отвечают null/пустым content (например, когда
                // вернули только tool_calls) — это не повод падать с NPE.
                String ответМодели = содержание == null || содержание.isJsonNull()
                    ? "" : содержание.getAsString().trim();
                if (ответМодели.isEmpty()) {
                    throw new IllegalStateException("пустой content в ответе модели");
                }
                наОтвет.accept(ответМодели);
            } catch (Throwable e) {
                McFriend.LOGGER.warn("Боря: AI-запрос не удался: {}", e.toString());
                наОшибку.accept(e);
            }
            });
        } catch (RejectedExecutionException e) {
            наОшибку.accept(new IllegalStateException("AI: очередь запросов переполнена"));
        }
    }

    private static String обрезать(String s, int n) {
        return s == null ? "" : (s.length() > n ? s.substring(0, n) : s);
    }
}
