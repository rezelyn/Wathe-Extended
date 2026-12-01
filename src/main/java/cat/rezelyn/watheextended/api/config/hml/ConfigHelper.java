package cat.rezelyn.watheextended.api.config.hml;

import cat.rezelyn.watheextended.network.ConfigSchema;
import cat.rezelyn.watheextended.network.ConfigSettings;
import java.util.Collections;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import org.agmas.harpymodloader.config.HarpyModLoaderConfig;

// TODO: write a abstract ConfigHelper class

public final class ConfigHelper {

  private ConfigHelper() {}

  private static HarpyModLoaderConfig getInstance() {
    return HarpyModLoaderConfig.HANDLER.instance();
  }

  private static void save() {
    HarpyModLoaderConfig.HANDLER.save();
  }

  public static void registerEntries() {
    ConfigSchema.membership(ConfigSettings.HML_DISABLED, ConfigHelper::readDisabledRoles);

    ConfigSchema.membership(ConfigSettings.HML_DISABLED_MODIFIERS, ConfigHelper::readDisabledModifiers);

    ConfigSchema.global(
        ConfigSettings.HML_MODIFIER_MAXIMUM,
        () -> {
          try {
            return getInstance().modifierMaximum;
          } catch (Throwable t) {
            return 1;
          }
        },
        value -> {
          try {
            getInstance().modifierMaximum = value;
            save();
          } catch (Throwable ignored) {
          }
        });

    ConfigSchema.global(
        ConfigSettings.HML_MODIFIER_MULTIPLIER,
        () -> {
          try {
            return getInstance().modifierMultiplier;
          } catch (Throwable t) {
            return 1;
          }
        },
        value -> {
          try {
            getInstance().modifierMultiplier = value;
            save();
          } catch (Throwable ignored) {
          }
        });
  }

  public static void setDisabledRoles(List<String> value) {
    getInstance().disabled = new java.util.ArrayList<>(value);
    save();
  }

  public static List<String> getDisabledRoles() {
    if (FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT)
      return ConfigSettings.HML_DISABLED.get();
    return readDisabledRoles();
  }

  public static List<String> readDisabledRoles() {
    try {
      List<String> value = getInstance().disabled;
      return value != null ? Collections.unmodifiableList(value) : List.of();
    } catch (Throwable t) {
      return List.of();
    }
  }

  public static void setDisabledModifiers(List<String> value) {
    getInstance().disabledModifiers = new java.util.ArrayList<>(value);
    save();
  }

  public static List<String> getDisabledModifiers() {
    if (FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT)
      return ConfigSettings.HML_DISABLED_MODIFIERS.get();
    return readDisabledModifiers();
  }

  public static List<String> readDisabledModifiers() {
    try {
      List<String> value = getInstance().disabledModifiers;
      return value != null ? Collections.unmodifiableList(value) : List.of();
    } catch (Throwable t) {
      return List.of();
    }
  }

  public static int getModifierMaximum() {
    if (FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT)
      return ConfigSettings.HML_MODIFIER_MAXIMUM.get();
    try {
      return getInstance().modifierMaximum;
    } catch (Throwable t) {
      return 1;
    }
  }

  public static void setModifierMaximum(int value) {
    try {
      getInstance().modifierMaximum = value;
      save();
    } catch (Throwable ignored) {
    }
  }

  public static int getModifierMultiplier() {
    if (FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT)
      return ConfigSettings.HML_MODIFIER_MULTIPLIER.get();
    try {
      return getInstance().modifierMultiplier;
    } catch (Throwable t) {
      return 1;
    }
  }

  public static void setModifierMultiplier(int value) {
    try {
      getInstance().modifierMultiplier = value;
      save();
    } catch (Throwable ignored) {
    }
  }
}
