package net.donila.friend.talk;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import net.donila.friend.McFriend;

/** Central GUI translation lookup. Russian is the source language. */
public final class Язык {
    private static final Gson GSON = new Gson();
    private static volatile String код = "ru";
    private static volatile String загруженныйКод;
    private static volatile Map<String, String> словарь = Collections.emptyMap();

    private Язык() {}

    public static synchronized void установить(String язык) {
        if (язык == null || язык.isBlank()) {
            return;
        }
        String raw = язык.trim().toLowerCase(Locale.ROOT);
        String новый = raw.startsWith("en") ? "en" : (raw.startsWith("vi") ? "vi" : "ru");
        if (!новый.equals(код)) {
            код = новый;
            загруженныйКод = null;
            словарь = Collections.emptyMap();
            McFriend.LOGGER.info("Боря: язык интерфейса — {}", новый);
        }
    }

    public static String код() { return код; }
    public static boolean английский() { return "en".equals(код); }
    public static boolean вьетнамский() { return "vi".equals(код); }

    /** Translate a Russian source string; unknown strings are returned unchanged. */
    public static String т(String русский) {
        if (русский == null || русский.isEmpty() || "ru".equals(код)) return русский;
        String перевод = словарь().get(русский);
        return перевод == null || перевод.isEmpty() ? русский : перевод;
    }

    private static Map<String, String> словарь() {
        String язык = код;
        Map<String, String> готовый = словарь;
        if (язык.equals(загруженныйКод)) return готовый;
        synchronized (Язык.class) {
            язык = код;
            if (язык.equals(загруженныйКод)) return словарь;
            HashMap<String, String> новый = new HashMap<>();
            String файл = "/assets/mcfriend/lang/ui_" + язык + ".json";
            try (InputStream in = Язык.class.getResourceAsStream(файл)) {
                if (in != null) {
                    Map<String, String> прочитанный = GSON.fromJson(
                        new InputStreamReader(in, StandardCharsets.UTF_8),
                        new TypeToken<Map<String, String>>() {}.getType());
                    if (прочитанный != null) новый.putAll(прочитанный);
                }
            } catch (Exception беда) {
                McFriend.LOGGER.warn("Боря: {} не прочитался — {}", файл, беда.toString());
            }
            словарь = Collections.unmodifiableMap(новый);
            загруженныйКод = язык;
            return словарь;
        }
    }
}
