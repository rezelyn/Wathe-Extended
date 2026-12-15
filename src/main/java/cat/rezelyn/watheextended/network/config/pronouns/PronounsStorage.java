package cat.rezelyn.watheextended.network.config.pronouns;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

final class PronounsStorage {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private final Path file;
    private volatile Map<UUID, String> values = Map.of();
    private boolean loaded;

    PronounsStorage(Path file) {
        this.file = file;
    }

    Map<UUID, String> values() {
        return values;
    }

    synchronized void load() throws IOException {
        loaded = false;
        try (var reader = Files.newBufferedReader(file)) {
            JsonElement document = JsonParser.parseReader(reader);
            if (!document.isJsonObject()) throw new IOException("Expected a JSON object in " + file);

            var parsed = new HashMap<UUID, String>();
            for (var entry : document.getAsJsonObject().entrySet()) {
                var value = entry.getValue();
                if (!value.isJsonPrimitive() || !value.getAsJsonPrimitive().isString()) continue;

                UUID uuid;
                try {
                    uuid = UUID.fromString(entry.getKey());
                } catch (IllegalArgumentException invalidId) {
                    continue;
                }
                if (!uuid.toString().equalsIgnoreCase(entry.getKey())) continue;
                String pronouns = normalize(value.getAsString());
                if (!pronouns.isEmpty()) parsed.put(uuid, pronouns);
            }
            values = Map.copyOf(parsed);
        } catch (NoSuchFileException missing) {
            values = Map.of();
        } catch (JsonParseException invalid) {
            throw new IOException("Could not read pronouns from " + file, invalid);
        }
        loaded = true;
    }

    synchronized void set(UUID uuid, String value) throws IOException {
        if (!loaded) load();

        String pronouns = normalize(value);
        if (pronouns.equals(values.getOrDefault(uuid, ""))) return;

        var updated = new HashMap<>(values);
        if (pronouns.isEmpty()) updated.remove(uuid);
        else updated.put(uuid, pronouns);

        var snapshot = Map.copyOf(updated);

        Files.createDirectories(file.getParent());
        Path temporary = Files.createTempFile(file.getParent(), ".pronouns-", ".tmp");
        try {
            Files.writeString(temporary, GSON.toJson(snapshot));
            try {
                Files.move(temporary, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException | FileAlreadyExistsException unsupported) {
                Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
            }
            values = snapshot;
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    private static String normalize(String value) {
        String stripped = value == null ? "" : value.strip();
        int end = PronounsManager.MAX_LENGTH;
        if (stripped.length() <= end) return stripped;
        if (Character.isHighSurrogate(stripped.charAt(end - 1)) && Character.isLowSurrogate(stripped.charAt(end))) end--;
        return stripped.substring(0, end);
    }
}
