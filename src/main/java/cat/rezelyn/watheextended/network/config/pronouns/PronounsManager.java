package cat.rezelyn.watheextended.network.config.pronouns;

import cat.rezelyn.watheextended.WatheExtended;
import cat.rezelyn.watheextended.WatheExtendedServerConfig;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.util.Map;
import java.util.UUID;

public final class PronounsManager {

    public static final int MAX_LENGTH = 32;
    private static final Path DATA_FILE =
            FabricLoader.getInstance()
            .getConfigDir()
            .resolve("watheextended")
            .resolve("cache")
            .resolve("pronouns.json");
    private static final PronounsStorage STORAGE = new PronounsStorage(DATA_FILE);

    private PronounsManager() {
    }

    public static String get(UUID uuid) {
        return STORAGE.values().getOrDefault(uuid, WatheExtendedServerConfig.PRONOUNS.defaultValue());
    }

    public static Map<UUID, String> getAll() {
        return STORAGE.values();
    }

    public static void set(UUID uuid, String pronouns) {
        try {
            STORAGE.set(uuid, pronouns);
        } catch (IOException failure) {
            WatheExtended.LOGGER.error("Could not save pronouns to {}", DATA_FILE, failure);
            throw new UncheckedIOException("Could not save pronouns.", failure);
        }
    }

    public static void clear(UUID uuid) {
        set(uuid, "");
    }

    public static void load() {
        try {
            STORAGE.load();
        } catch (IOException failure) {
            WatheExtended.LOGGER.error("Could not load pronouns from {}", DATA_FILE, failure);
        }
    }

    public record UpdatePayload(String pronouns) implements CustomPayload {
        public static final Id<UpdatePayload> ID = new Id<>(WatheExtended.id("pronouns_update"));
        public static final PacketCodec<RegistryByteBuf, UpdatePayload> CODEC = PacketCodec.of(
                (value, buffer) -> buffer.writeString(value.pronouns()),
                buffer -> new UpdatePayload(buffer.readString(MAX_LENGTH + 1)));

        @Override
        public Id<? extends CustomPayload> getId() {
            return ID;
        }
    }

    public record SyncPayload(UUID uuid, String pronouns) implements CustomPayload {
        public static final Id<SyncPayload> ID = new Id<>(WatheExtended.id("pronouns_sync"));
        public static final PacketCodec<RegistryByteBuf, SyncPayload> CODEC = PacketCodec.of(
                (value, buffer) -> {
                    buffer.writeUuid(value.uuid());
                    buffer.writeString(value.pronouns());
                }, buffer -> new SyncPayload(buffer.readUuid(), buffer.readString(MAX_LENGTH + 1)));

        @Override
        public Id<? extends CustomPayload> getId() {
            return ID;
        }
    }
}
