package cat.rezelyn.watheextended.api.config;

import net.minecraft.world.World;

import java.lang.invoke.MethodType;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

/**
 * One live config source and its save operation, shared by every registered path.
 */
public record AddonSource(Root root) {

    public interface Root {
        Storage open(World world) throws ReflectiveOperationException;
    }

    public interface Save {
        void run() throws ReflectiveOperationException;
    }

    public record Storage(Object target, Save save) {
    }

    public static AddonSource handler(String className) {
        return new AddonSource(world -> {
            Object handler = Class.forName(className).getField("HANDLER").get(null);
            Save save = saveMethod(handler, "save");
            Object config = handler.getClass().getMethod("instance").invoke(handler);
            return new Storage(config, save);
        });
    }

    public static AddonSource singleton(String className, String saveMethod) {
        return new AddonSource(world -> {
            Object config = Class.forName(className).getField("CONFIG").get(null);
            if (saveMethod == null) return new Storage(config, () -> {
            });

            return new Storage(config, saveMethod(config, saveMethod));
        });
    }

    private static Save saveMethod(Object owner, String name) {
        try {
            Method save = owner.getClass().getMethod(name);
            return () -> save.invoke(owner);
        } catch (NoSuchMethodException unavailable) {
            return null;
        }
    }

    public <T> AddonOption<T> field(String path) {
        String[] parts = path.split("\\.");
        return (world, type) -> {
            Storage storage = root.open(world);
            Object owner = parent(storage.target(), parts);
            Field field = ownerType(owner).getField(parts[parts.length - 1]);

            if (!type.isAssignableFrom(wrapped(field.getType()))
                    || (owner instanceof Class<?> && !Modifier.isStatic(field.getModifiers()))) {
                throw new NoSuchFieldException("Incompatible field " + path);
            }

            AddonOption.Reader<T> reader = () -> type.cast(field.get(owner));
            Class<?> declared = wrapped(field.getType());

            boolean copyList = type == List.class && declared.isAssignableFrom(ArrayList.class);
            if (Modifier.isFinal(field.getModifiers()) || storage.save() == null
                    || (!declared.isAssignableFrom(type) && !copyList)) {
                return new AddonOption.Access<>(reader, null);
            }

            return new AddonOption.Access<>(reader, value -> {
                Object previous = field.get(owner);
                field.set(owner, copyList ? new ArrayList<>((List<?>) value) : value);
                try {
                    storage.save().run();
                } catch (ReflectiveOperationException | RuntimeException failure) {
                    field.set(owner, previous);
                    throw failure;
                }
            });
        };
    }

    public <T> AddonOption<T> method(String path) {
        String[] parts = path.split("\\.");
        return (world, type) -> {
            Storage storage = root.open(world);
            Object owner = parent(storage.target(), parts);
            String name = parts[parts.length - 1];
            Class<?> ownerType = ownerType(owner);
            Method getter = ownerType.getMethod(name);
            Class<?> result = wrapped(getter.getReturnType());

            if (result != type && !(type == Float.class && result == Double.class)) {
                throw new NoSuchMethodException("Incompatible getter " + path);
            }

            AddonOption.Reader<T> reader = () -> {
                Object value = getter.invoke(owner);
                if (type == Float.class && value instanceof Double number) value = number.floatValue();
                return type.cast(value);
            };

            Method setter = setter(ownerType, name, type);
            if (setter == null || storage.save() == null) return new AddonOption.Access<>(reader, null);
            return new AddonOption.Access<>(reader, value -> {
                setter.invoke(owner, value);
                storage.save().run();
            });
        };
    }

    private static Method setter(Class<?> owner, String name, Class<?> type) {
        Class<?> primitive = MethodType.methodType(type).unwrap().returnType();
        Class<?>[] supported = type == Float.class
                ? new Class<?>[]{float.class, double.class, Float.class}
                : new Class<?>[]{primitive, type};

        for (Class<?> parameter : supported) {
            try {
                return owner.getMethod(name, parameter);
            } catch (NoSuchMethodException ignored) {
            }
        }

        return null;
    }

    private static Object parent(Object owner, String[] path) throws ReflectiveOperationException {
        for (int i = 0; i < path.length - 1; i++) owner = ownerType(owner).getField(path[i]).get(owner);
        return owner;
    }

    private static Class<?> ownerType(Object owner) {
        return owner instanceof Class<?> type ? type : owner.getClass();
    }

    private static Class<?> wrapped(Class<?> type) {
        return MethodType.methodType(type).wrap().returnType();
    }
}
