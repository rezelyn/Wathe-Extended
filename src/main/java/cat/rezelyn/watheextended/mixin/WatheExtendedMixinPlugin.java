package cat.rezelyn.watheextended.mixin;

import cat.rezelyn.watheextended.compat.sodium.VeilFluidCompat;
import cat.rezelyn.watheextended.mixin.compat.LegacyWatheImportsMixin;
import cat.rezelyn.watheextended.mixin.game.roles.amnesiac.AmnesiacCorpseRoleMixin;
import cat.rezelyn.watheextended.mixin.game.roles.bodymaker.BodymakerCorpseRoleMixin;
import cat.rezelyn.watheextended.mixin.game.roles.jester.JesterGunshotMixin;
import cat.rezelyn.watheextended.mixin.game.roles.physician.PhysicianInfectionAlertMixin;
import cat.rezelyn.watheextended.network.ServerNetworking.isLoaded;
import net.fabricmc.loader.api.FabricLoader;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.*;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

/**
 * Mixin config plugin with two responsibilities:
 *
 * <ol>
 *   <li><b>Conditional mixins:</b> mixins that target an optional add-on are only applied when that
 *       add-on is installed, see {@link #shouldApplyMixin(String, String)}.
 *   <li><b>Legacy compatibility:</b> rewrites outdated Wathe payload references after Wathe 1.4
 *       moved them from the util package to the network package, see {@link #postApply}.
 * </ol>
 *
 * <p>Legacy targets are registered through {@link LegacyWatheImportsMixin}
 *
 * <p>Each gate uses the package and entry from its mixin manifest. Mixins listed under
 * multiple add-ons require all of them:
 *
 * <ul>
 *   <li>{@code PhysicianInfectionHighlightMixin} (client) and {@link PhysicianInfectionAlertMixin}:
 *       {@code kinswathe} for the Physician, {@code noellesroles} for the infection
 *   <li>{@link JesterGunshotMixin}: {@code kinswathe} for the Licensed Villain,
 *       {@code noellesroles} for the Jester
 *   <li>{@link BodymakerCorpseRoleMixin}: {@code kinswathe} for the Bodymaker,
 *       {@code stupid_express} for the Amnesiac, see {@link AmnesiacCorpseRoleMixin}
 * </ul>
 *
 * <p>Mixins with targets in several add-ons only require the add-on of each target, see
 * {@link #SHARED_ADDON_MIXINS}.
 */
public class WatheExtendedMixinPlugin implements IMixinConfigPlugin {

    private static final String COMMON = "cat.rezelyn.watheextended.mixin.";
    private static final String CLIENT = "cat.rezelyn.watheextended.client.mixin.";

    /**
     * Internal paths before Wathe {@code 1.4}
     */
    private static final List<String> OLD_PATHS = List.of(
            // "dev/doctor4t/wathe/util/GunShootPayload",
            "dev/doctor4t/wathe/util/AnnounceWelcomePayload"
    );

    /**
     * Internal paths since Wathe {@code 1.4}
     */
    private static final List<String> NEW_PATHS = List.of(
            // "dev/doctor4t/wathe/network/GunShootPayload",
            "dev/doctor4t/wathe/network/AnnounceWelcomePayload"
    );

    /**
     * Compatibility mixins
     */
    private static final String LEGACY_IMPORTS_MIXIN = COMMON + "compat.LegacyWatheImportsMixin";


    /**
     * Mixins that require {@code voicechat}
     */
    private static final Set<String> VOICE_CHAT_MIXIN = Set.of(
            CLIENT + "compat.svc.GroupChatManagerMixin",
            //
            COMMON + "compat.SpectatorVoiceGameModeMixin"
    );

    /**
     * Mixins that require {@code noellesroles}
     */
    private static final Set<String> NOELLES_ROLES_MIXINS = Set.of(
            CLIENT + "fix.GraverobberCoronerHudMixin",
            CLIENT + "fix.MorphlingRendererMixin",
            CLIENT + "game.modifiers.guesser.GuesserRolePickerMixin",
            CLIENT + "game.modifiers.guesser.GuesserSlotTextureMixin",
            CLIENT + "game.roles.awesomebinglus.BinglusInstinctMixin",
            CLIENT + "game.roles.awesomebinglus.BinglusShopRendererMixin",
            CLIENT + "game.roles.infected.InfectedInstinctMixin",
            CLIENT + "game.roles.morphling.MorphlingActiveRowMixin",
            CLIENT + "game.roles.morphling.MorphlingHudMixin",
            CLIENT + "game.roles.phantom.PhantomHudMixin",
            CLIENT + "game.roles.physician.PhysicianInfectionHighlightMixin",
            CLIENT + "game.roles.swapper.SwapperHudMixin",
            CLIENT + "game.roles.swapper.SwapperPlayerWidgetMixin",
            CLIENT + "game.roles.swapper.SwapperTextSuppressMixin",
            CLIENT + "game.roles.voodoo.VoodooHudMixin",
            CLIENT + "game.roles.voodoo.VoodooPlayerWidgetMixin",
            CLIENT + "game.roles.voodoo.VoodooTextSuppressMixin",
            CLIENT + "game.shop.BinglusShopMixin",
            CLIENT + "item.model.MasterKeyVisibilityMixin",
            //
            COMMON + "compat.SoundSuppressorMixin",
            COMMON + "game.ability.AbilityCancelMixin",
            COMMON + "game.ability.AbilityDurationMixin",
            COMMON + "game.item.RoleMineSoundMixin",
            COMMON + "game.modifiers.guesser.CivilianGuesserMixin",
            COMMON + "game.mood.DepressedAbilityMixin",
            COMMON + "game.roles.awesomebinglus.AwesomeBinglusShopMixin",
            COMMON + "game.roles.bartender.DefenseShieldSoundMixin",
            COMMON + "game.roles.jester.JesterGunshotMixin",
            COMMON + "game.roles.morphling.MorphlingCooldownMixin",
            COMMON + "game.roles.physician.PhysicianInfectionAlertMixin",
            COMMON + "game.roles.recaller.RecallerTeleportMixin",
            COMMON + "game.roles.swapper.SwapperTeleportMixin",
            COMMON + "game.roles.voodoo.VoodooTargetDeathMixin",
            COMMON + "game.roles.vulture.VultureAbilityMixin"
    );

    /**
     * Mixins that require {@code starexpress}
     */
    private static final Set<String> STARRY_EXPRESS_MIXINS = Set.of(
            CLIENT + "compat.starexpress.ItemTooltipsMixin",
            CLIENT + "compat.starexpress.GuidebookButtonMixin",
            //
            COMMON + "game.item.TapeSoundMixin",
            COMMON + "game.item.TapeTearSoundMixin",
            COMMON + "game.modifiers.allergic.AllergicShieldSoundMixin",
            COMMON + "game.roles.starstruck.StarstruckAbilityMixin",
            COMMON + "game.roles.starstruck.StarstruckAbilityMixin$Component"
    );

    /**
     * Mixins that require {@code stupid_express}
     */
    private static final Set<String> STUPID_EXPRESS_MIXINS = Set.of(
            CLIENT + "compat.stupidexpress.ItemTooltipsMixin",
            CLIENT + "game.roles.arsonist.ArsonistHudMixin",
            CLIENT + "game.roles.necromancer.NecromancerHudMixin",
            CLIENT + "game.roles.thief.ThiefCrosshairMixin",
            CLIENT + "keybinds.AbilityKeyMixin",
            //
            COMMON + "fix.InitiateRemoteDeathMixin",
            COMMON + "fix.RevivalItemGivingMixin",
            COMMON + "game.item.ArsonistItemsUseMixin",
            COMMON + "game.item.ThiefItemRulesMixin",
            COMMON + "game.modifiers.lovers.ForbiddenLoversAssignmentMixin",
            COMMON + "game.modifiers.lovers.ForbiddenLoversResultMixin",
            COMMON + "game.modifiers.lovers.ForbiddenLoversWinMixin",
            COMMON + "game.modifiers.lovers.LoversPartnerMixin",
            COMMON + "game.roles.amnesiac.AmnesiacCorpseRoleMixin",
            COMMON + "game.roles.amnesiac.AmnesiacKeepAliveMixin",
            COMMON + "game.roles.arsonist.ArsonistAbilityMixin",
            COMMON + "game.roles.arsonist.DousedPlayerNotificationMixin",
            COMMON + "game.roles.bodymaker.BodymakerCorpseRoleMixin",
            COMMON + "game.roles.necromancer.RevivalChunkTrackingAccessor",
            COMMON + "game.roles.necromancer.RevivalCooldownMixin",
            COMMON + "game.roles.necromancer.RevivalEntityTrackerAccessor",
            COMMON + "game.roles.necromancer.RevivalTrackedPositionAccessor",
            COMMON + "game.roles.necromancer.RevivalVisibilityMixin",
            COMMON + "game.roles.thief.ThiefAbilityMixin",
            COMMON + "game.roles.thief.ThiefCooldownMixin"
    );

    /**
     * Mixins that require {@code kinswathe}
     */
    private static final Set<String> KINS_WATHE_MIXINS = Set.of(
            CLIENT + "compat.kinswathe.ItemTooltipsMixin",
            CLIENT + "game.roles.bodymaker.BodymakerRolePickerMixin",
            CLIENT + "game.roles.detective.DetectiveUseMixin",
            CLIENT + "game.roles.dreamer.DreamerInstinctMixin",
            CLIENT + "game.roles.judge.JudgeHudMixin",
            CLIENT + "game.roles.judge.JudgePickerTooltipMixin",
            CLIENT + "game.roles.judge.JudgePlayerWidgetMixin",
            CLIENT + "game.roles.physician.PhysicianDeathReasonTextMixin",
            CLIENT + "game.roles.physician.PhysicianInfectionHighlightMixin",
            CLIENT + "item.tooltips.MedicalKitCooldownTooltipMixin",
            CLIENT + "item.MedicalKitInputMixin",
            CLIENT + "item.model.MedicalKitVisibilityMixin",
            CLIENT + "keybinds.AddonsAbilityKeyMixin",
            //
            COMMON + "game.item.CaptureDeviceSoundMixin",
            COMMON + "game.item.HuntingKnifeStabMixin",
            COMMON + "game.item.HuntingKnifeStabSoundMixin",
            COMMON + "game.item.PanHitSoundMixin",
            COMMON + "game.modifiers.dreamer.DreamerStealthyModifierMixin",
            COMMON + "game.roles.bellringer.BellringerAbilityMixin",
            COMMON + "game.roles.bodymaker.BodymakerCorpseRoleMixin",
            COMMON + "game.roles.bodymaker.BodymakerKillSoundMixin",
            COMMON + "game.roles.cleaner.CleanerAbilityMixin",
            COMMON + "game.roles.cook.PanShotBlockMixin",
            COMMON + "game.roles.detective.DetectiveAbilityMixin",
            COMMON + "game.roles.dreamer.DreamerArrivalSoundMixin",
            COMMON + "game.roles.dreamer.DreamImprintNotificationMixin",
            COMMON + "game.roles.dreamer.DreamerImprintRecoveryMixin",
            COMMON + "game.roles.dreamer.DreamerKillerConversionMixin",
            COMMON + "game.roles.hacker.HackerCooldownRefreshNotificationMixin",
            COMMON + "game.roles.hacker.HackerPhoneAssignmentMixin",
            COMMON + "game.roles.hacker.HackerRefreshSoundMixin",
            COMMON + "game.roles.hunter.HunterAbilityMixin",
            COMMON + "game.roles.jester.JesterGunshotMixin",
            COMMON + "game.roles.judge.JudgeAbilityMixin",
            COMMON + "game.roles.physician.MedicalKitSelfHealMixin",
            COMMON + "game.roles.physician.PhysicianInfectionAlertMixin",
            COMMON + "game.roles.physician.PhysicianPoisonAlertSoundMixin",
            COMMON + "game.roles.physician.PillShieldSoundMixin",
            COMMON + "game.roles.robot.RobotAbilityMixin",
            COMMON + "game.shop.AddonsPlayerShopComponentMixin"
    );

    /**
     * Mixins that require {@code watheextraitems}
     */
    private static final Set<String> WATHE_EXTRA_ITEMS_MIXINS = Set.of(
            COMMON + "compat.ExtraItemsRoundStartMixin"
    );

    /**
     * Mixins that target several add-ons at once, each target only needs its own add-on
     *
     * <ul>
     *   <li>{@code AbilityRowsSlotsMixin}
     *     <ul>
     *       <li>{@code noellesroles}:
     *           {@link org.agmas.noellesroles.client.ui.MorphlingPlayerWidget MorphlingPlayerWidget},
     *           {@link org.agmas.noellesroles.client.ui.SwapperPlayerWidget SwapperPlayerWidget},
     *           {@link org.agmas.noellesroles.client.ui.VoodooPlayerWidget VoodooPlayerWidget}
     *       <li>{@code kinswathe}:
     *           {@link org.BsXinQin.kinswathe.client.roles.judge.JudgePlayerWidget JudgePlayerWidget},
     *           {@link org.BsXinQin.kinswathe.client.roles.bodymaker.BodymakerPlayerWidget BodymakerPlayerWidget},
     *           {@link org.BsXinQin.kinswathe.client.roles.bodymaker.BodymakerDeathReasonWidget BodymakerDeathReasonWidget}
     *     </ul>
     *   <li>{@code TrapRendererMixin}
     *     <ul>
     *       <li>{@code noellesroles}:
     *           {@link org.agmas.noellesroles.client.renderer.RoleMineEntityRenderer RoleMineEntityRenderer}
     *       <li>{@code kinswathe}:
     *           {@link org.BsXinQin.kinswathe.client.roles.technician.CaptureDeviceEntityRenderer CaptureDeviceEntityRenderer}
     *     </ul>
     * </ul>
     */
    private static final Set<String> SHARED_ADDON_MIXINS = Set.of(
            CLIENT + "hud.ability.AbilityRowsSlotsMixin",
            CLIENT + "item.model.TrapRendererMixin"
    );

    /**
     * Decides whether a mixin should be applied, based on which add-ons are installed
     *
     * <p>A mixin belonging to one of the add-on sets above is skipped if that add-on is missing,
     * which avoids errors from targeting classes that do not exist.
     *
     * @param targetClassName the class being mixed into
     * @param mixinClassName  the fully qualified name of the mixin
     * @return {@code true} if the mixin should be applied
     */
    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        FabricLoader loader = FabricLoader.getInstance();

        // Development Environment Mixins
        if (mixinClassName.startsWith(CLIENT + "dev.")) return loader.isDevelopmentEnvironment();

        // Veil Mixins
        if (mixinClassName.equals(CLIENT + "compat.sodium.VeilFluidNormalMixin")) return VeilFluidCompat.REQUIRED;

        // SVC Mixins
        if (VOICE_CHAT_MIXIN.contains(mixinClassName) && !isLoaded.VoiceChat)
            return false;

        // Sound Physics Remastered Mixins
        if (mixinClassName.equals(CLIENT + "compat.soundphysics.EchoRangeMixin") && !isLoaded.SoundPhysicsRemastered)
            return false;

        // Port Mixins
        if (mixinClassName.equals(LEGACY_IMPORTS_MIXIN) && !isLoaded.KinsWathe)
            return false;

        // Shared Add-ons Mixins
        if (SHARED_ADDON_MIXINS.contains(mixinClassName)) {
            if (targetClassName.startsWith("org.agmas.noellesroles.")) return isLoaded.NoellesRoles;
            if (targetClassName.startsWith("org.BsXinQin.kinswathe.")) return isLoaded.KinsWathe;
        }

        // Add-ons Mixins
        if (NOELLES_ROLES_MIXINS.contains(mixinClassName) && !isLoaded.NoellesRoles)
            return false;
        if (STARRY_EXPRESS_MIXINS.contains(mixinClassName) && !isLoaded.StarExpress)
            return false;
        if (STUPID_EXPRESS_MIXINS.contains(mixinClassName) && !isLoaded.StupidExpress)
            return false;
        if (KINS_WATHE_MIXINS.contains(mixinClassName) && !isLoaded.KinsWathe)
            return false;
        if (WATHE_EXTRA_ITEMS_MIXINS.contains(mixinClassName) && !isLoaded.WatheExtraItems)
            return false;

        return true;
    }

    @Override
    public void onLoad(String mixinPackage) {
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public void preApply(
            String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    /**
     * Rewrites references to payload classes moved in Wathe {@code 1.4} in the target's bytecode, so
     * outdated add-ons can link against their new package.
     *
     * <p>The following instruction operands are redirected from the old to the new class:
     *
     * <ul>
     *   <li>Type instructions ({@code new}, {@code checkcast}, {@code instanceof}, {@code anewarray})
     *   <li>The owner of method calls
     *   <li>The owner of field accesses
     *   <li>The element type of multidimensional array creation
     * </ul>
     *
     * <p>Payload references in method and field descriptors are rewritten as well. Mixin target
     * annotations are resolved before this callback and cannot be repaired here.
     *
     * @param targetClassName the class that was just mixed into
     * @param targetClass     the transformed class node, modified in place
     * @param mixinClassName  the mixin that was applied
     * @param mixinInfo       metadata of the applied mixin
     */
    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
        if (mixinClassName.equals(COMMON + "game.roles.jester.JesterGunshotMixin")) patchJesterGunshotCheck(targetClass);
        rewriteAnnotations(targetClass.visibleAnnotations);
        rewriteAnnotations(targetClass.invisibleAnnotations);

        for (var field : targetClass.fields) {
            rewriteAnnotations(field.visibleAnnotations);
            rewriteAnnotations(field.invisibleAnnotations);
        }

        for (var method : targetClass.methods) {
            rewriteAnnotations(method.visibleAnnotations);
            rewriteAnnotations(method.invisibleAnnotations);

            for (var insn : method.instructions) {
                if (insn instanceof TypeInsnNode typeInsn) {
                    typeInsn.desc = replacePayloadNames(typeInsn.desc);
                }

                if (insn instanceof MethodInsnNode methodInsn) {
                    methodInsn.owner = replacePayloadNames(methodInsn.owner);
                    methodInsn.desc = replacePayloadNames(methodInsn.desc);
                }

                if (insn instanceof FieldInsnNode fieldInsn) {
                    fieldInsn.owner = replacePayloadNames(fieldInsn.owner);
                    fieldInsn.desc = replacePayloadNames(fieldInsn.desc);
                }

                if (insn instanceof MultiANewArrayInsnNode arrayInsn) {
                    arrayInsn.desc = replacePayloadNames(arrayInsn.desc);
                }
            }
        }
    }

    private static void patchJesterGunshotCheck(ClassNode targetClass) {
        MethodNode check = targetClass.methods
                .stream()
                .filter(method -> method.name.equals("watheextended$isLicensedVillainGunshot"))
                .findFirst()
                .orElseThrow();

        for (MethodNode handler : targetClass.methods) {
            if (!handler.name.endsWith("$noellesroles$jesterJest") && !handler.name.endsWith("$kinswathe$setJesterJest")) continue;

            LabelNode proceed = new LabelNode();
            InsnList guard = new InsnList();

            guard.add(new VarInsnNode(Opcodes.ALOAD, 2));
            guard.add(new VarInsnNode(Opcodes.ALOAD, 3));
            guard.add(new MethodInsnNode(Opcodes.INVOKESTATIC, targetClass.name, check.name, check.desc, false));
            guard.add(new JumpInsnNode(Opcodes.IFEQ, proceed));
            guard.add(new InsnNode(Opcodes.RETURN));
            guard.add(proceed);

            handler.instructions.insert(guard);
        }
    }

    private static String replacePayloadNames(String value) {
        if (value == null) return null;

        String result = value;
        for (int path = 0; path < OLD_PATHS.size(); path++) {
            result = result.replace(OLD_PATHS.get(path), NEW_PATHS.get(path));
            result = result.replace(OLD_PATHS.get(path).replace('/', '.'), NEW_PATHS.get(path).replace('/', '.'));
        }

        return result;
    }

    private static void rewriteAnnotations(List<AnnotationNode> annotations) {
        if (annotations == null) return;

        for (AnnotationNode annotation : annotations) {
            if (annotation.values == null) continue;

            for (int value = 1; value < annotation.values.size(); value += 2) {
                annotation.values.set(value, rewriteAnnotationValue(annotation.values.get(value)));
            }
        }
    }

    private static Object rewriteAnnotationValue(Object value) {
        if (value instanceof String string) return replacePayloadNames(string);
        if (value instanceof Type type) return Type.getType(replacePayloadNames(type.getDescriptor()));
        if (value instanceof AnnotationNode annotation) {
            rewriteAnnotations(List.of(annotation));
            return annotation;
        }

        if (value instanceof List<?> values) {
            for (int v = 0; v < values.size(); v++) {
                @SuppressWarnings("unchecked")
                List<Object> mutableValues = (List<Object>) values;
                mutableValues.set(v, rewriteAnnotationValue(values.get(v)));
            }
            return value;
        }

        return value;
    }
}
