package cat.rezelyn.watheextended.api.config;

import cat.rezelyn.orelib.api.network.RuntimeSetting;
import net.minecraft.world.World;
import org.ladysnake.cca.api.v3.component.ComponentKey;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.List;

/**
 * Config roots are resolved lazily so optional mods do not load on the wrong side.
 */
public final class AddonSources {

    /**
     * Wathe
     */
    public static final AddonSource WATHE = new AddonSource(world -> {
        Class<?> type = Class.forName("dev.doctor4t.wathe.WatheConfig");
        Constructor<?> constructor = type.getDeclaredConstructor();
        Method save = type.getMethod("writeChanges", String.class);
        return new AddonSource.Storage(type, () -> save.invoke(constructor.newInstance(), "wathe"));
    });

    /**
     * HarpyModLoader
     */
    public static final AddonSource HML = AddonSource.handler("org.agmas.harpymodloader.config.HarpyModLoaderConfig");
    public static final AddonOption<List<String>> DISABLED_ROLES = HML.field("disabled");
    public static final AddonOption<List<String>> DISABLED_MODIFIERS = HML.field("disabledModifiers");

    /**
     * Kin's Wathe
     */
    public static final AddonSource KINS_WATHE = AddonSource.handler("org.BsXinQin.kinswathe.KinsWatheConfig");
    private static final AddonSource KINS_WATHE_WORLD = new AddonSource(world -> {
        Class<?> type = Class.forName("org.BsXinQin.kinswathe.component.ConfigWorldComponent");
        var key = (ComponentKey<?>) type.getField("KEY").get(null);
        return new AddonSource.Storage(key.get(world), () -> {
        });
    });
    public static final String BODYMAKER_FIELD = "BodymakerAbilityFakeRole";
    public static final AddonOption<Boolean> BODYMAKER = KINS_WATHE.field(BODYMAKER_FIELD);

    /**
     * Noelle's Roles
     */
    public static final AddonSource NOELLES_ROLES = AddonSource.handler("org.agmas.noellesroles.config.NoellesRolesConfig");

    /**
     * Stupid Express
     */
    public static final AddonSource STUPID_EXPRESS = AddonSource.singleton("pro.fazeclan.river.stupid_express.StupidExpress", "save");

    /**
     * Starry Express
     */
    public static final AddonSource STARRY_EXPRESS = AddonSource.singleton("org.aussiebox.starexpress.StarryExpress", null);
    public static final AddonOption<Integer> TAPE = STARRY_EXPRESS.method("muzzlerConfig.tapeCooldown");


    private AddonSources() {
    }

    public static AddonOption<Boolean> inverted(AddonOption<Boolean> binding) {
        return (world, type) -> {
            var access = binding.resolve(world, type);
            return new AddonOption.Access<>(() -> !access.reader().get(),
                    access.writer() == null ? null : value -> access.writer().set(!value));
        };
    }

    public static <T> AddonOption<T> kinsWatheWorld(String field) {
        AddonOption<T> component = KINS_WATHE_WORLD.field(field);
        AddonOption<T> file = KINS_WATHE.field(field);
        return new AddonOption<>() {
            public Access<T> resolve(World world, Class<T> type) throws ReflectiveOperationException {
                var active = component.resolve(world, type);
                var persisted = file.resolve(world, type);
                if (active.writer() == null || persisted.writer() == null) return new Access<>(active.reader(), null);

                return new Access<>(active.reader(), value -> {
                    persisted.writer().set(value);
                    active.writer().set(value);
                });
            }

            @Override
            public T read(World world, Class<T> type, T fallback) {
                try {
                    return component.resolve(world, type).reader().get();
                } catch (ReflectiveOperationException | RuntimeException | LinkageError unavailable) {
                    return file.read(world, type, fallback);
                }
            }
        };
    }

    public static List<String> members(RuntimeSetting<List<String>> setting, AddonOption<List<String>> binding) {
        return List.copyOf(binding.read(null, setting.key().type(), setting.fallback()));
    }
}
