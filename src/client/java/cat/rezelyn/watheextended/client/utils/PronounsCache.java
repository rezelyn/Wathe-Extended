package cat.rezelyn.watheextended.client.utils;

import cat.rezelyn.watheextended.WatheExtendedServerConfig;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class PronounsCache {

    private static final Map<UUID, String> CACHE = new ConcurrentHashMap<>();

    private PronounsCache() {
    }

    public static String get(UUID uuid) {
        return CACHE.getOrDefault(uuid, WatheExtendedServerConfig.PRONOUNS.defaultValue());
    }

    public static void set(UUID uuid, String pronouns) {
        if (pronouns == null || pronouns.isEmpty()) {
            CACHE.remove(uuid);
        } else {
            CACHE.put(uuid, pronouns);
        }
    }

    public static void clear() {
        CACHE.clear();
    }
}
