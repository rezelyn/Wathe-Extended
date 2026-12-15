package cat.rezelyn.watheextended.api.config;

import cat.rezelyn.orelib.api.network.RuntimeSetting;
import cat.rezelyn.watheextended.network.config.ConfigSchema;
import net.minecraft.world.World;

/**
 * Resolves a binding against the current config or world. Probing never invokes a setter.
 */
@FunctionalInterface
public interface AddonOption<T> {

    interface Reader<T> {
        T get() throws ReflectiveOperationException;
    }

    interface Writer<T> {
        void set(T value) throws ReflectiveOperationException;
    }

    Access<T> resolve(World world, Class<T> type) throws ReflectiveOperationException;

    record Access<T>(Reader<T> reader, Writer<T> writer) {
    }

    default boolean available(World world, Class<T> type) {
        try {
            return resolve(world, type).writer() != null;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError unavailable) {
            return false;
        }
    }

    default T read(World world, Class<T> type, T fallback) {
        try {
            T value = resolve(world, type).reader().get();
            return value == null ? fallback : value;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError unavailable) {
            return fallback;
        }
    }

    default void write(World world, Class<T> type, T value) {
        try {
            Writer<T> writer = resolve(world, type).writer();
            if (writer == null) throw new IllegalStateException("The installed addon does not expose a compatible writer.");
            writer.set(value);
        } catch (ReflectiveOperationException | LinkageError failure) {
            throw new IllegalStateException("Could not write addon setting", failure);
        }
    }

    static <T> void register(RuntimeSetting<T> setting, AddonOption<T> binding) {
        register(setting, binding, setting.fallback());
    }

    static <T> void register(RuntimeSetting<T> setting, AddonOption<T> binding, T storageFallback) {
        Class<T> type = setting.key().type();
        ConfigSchema.registerAddon(setting, world -> binding.available(world, type),
                world -> binding.read(world, type, storageFallback), (world, value) -> binding.write(world, type, value));
    }
}
