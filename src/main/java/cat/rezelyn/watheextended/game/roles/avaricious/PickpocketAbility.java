package cat.rezelyn.watheextended.game.roles.avaricious;

import cat.rezelyn.watheextended.WatheExtended;
import cat.rezelyn.watheextended.WatheExtendedServerConfig;
import cat.rezelyn.watheextended.api.AbilityCue;
import cat.rezelyn.watheextended.component.WatheExtendedWorldComponent;
import cat.rezelyn.watheextended.game.mood.DepressedAbilityDisable;
import cat.rezelyn.watheextended.index.WatheExtendedSounds;
import dev.doctor4t.wathe.api.Role;
import dev.doctor4t.wathe.api.event.GameEvents;
import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.cca.PlayerShopComponent;
import dev.doctor4t.wathe.game.GameFunctions;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import org.agmas.harpymodloader.events.ModdedRoleAssigned;
import pro.fazeclan.river.stupid_express.cca.AbilityCooldownComponent;
import pro.fazeclan.river.stupid_express.constants.SERoles;

import java.util.Map;
import java.util.WeakHashMap;

public final class PickpocketAbility {

    private static final Map<ServerPlayerEntity, Boolean> lastInRange = new WeakHashMap<>();

    private PickpocketAbility() {
    }

    public record Use() implements CustomPayload {
        public static final Id<Use> ID = new Id<>(WatheExtended.id("pickpocket"));

        @Override
        public Id<Use> getId() {
            return ID;
        }
    }

    public record Range(boolean inRange) implements CustomPayload {
        public static final Id<Range> ID = new Id<>(WatheExtended.id("pickpocket_range"));

        @Override
        public Id<Range> getId() {
            return ID;
        }
    }

    public static void register() {
        PayloadTypeRegistry.playC2S().register(Use.ID, PacketCodec.unit(new Use()));
        PayloadTypeRegistry.playS2C().register(Range.ID, PacketCodec.tuple(PacketCodecs.BOOL, Range::inRange, Range::new));

        ServerPlayNetworking.registerGlobalReceiver(Use.ID, (payload, context) -> use(context.player()));

        ModdedRoleAssigned.EVENT.register((player, role) -> {
            if (player instanceof ServerPlayerEntity && role == SERoles.AVARICIOUS) startCooldown(player);
        });

        GameEvents.ON_FINISH_INITIALIZE.register((world, game) -> {
            if (world instanceof ServerWorld server) {
                int count = (int) server.getPlayers().stream().filter(p -> isLivingInnocent(game, p)).count();
                WatheExtendedWorldComponent.KEY.get(server).setStartingInnocents(count);
            }
        });

        ServerTickEvents.END_WORLD_TICK.register(PickpocketAbility::syncRange);
    }

    private static boolean isLivingInnocent(GameWorldComponent game, PlayerEntity player) {
        Role role = game.getRole(player);

        return role != null
                && role.isInnocent()
                && !role.canUseKiller()
                && player.isAlive()
                && GameFunctions.isPlayerAliveAndSurvival(player);
    }

    public static boolean isActive(PlayerEntity player) {
        if (player == null || !player.isAlive() || !GameFunctions.isPlayerAliveAndSurvival(player)) return false;
        GameWorldComponent game = GameWorldComponent.KEY.get(player.getWorld());

        return game.getGameStatus() == GameWorldComponent.GameStatus.ACTIVE && game.isRole(player, SERoles.AVARICIOUS);
    }

    private static boolean inRange(PlayerEntity player, PlayerEntity target) {
        double range = Math.max(0, WatheExtendedServerConfig.AVARICIOUS_MAX_DISTANCE.serverValue());

        return target != player && player.squaredDistanceTo(target) <= range * range;
    }

    private static void syncRange(ServerWorld world) {
        GameWorldComponent game = GameWorldComponent.KEY.get(world);

        for (ServerPlayerEntity player : world.getPlayers()) {
            if (!isActive(player)) {
                lastInRange.remove(player);
                continue;
            }

            boolean nearby = !AbilityCooldownComponent.KEY.get(player).hasCooldown()
                    && world.getPlayers().stream().anyMatch(target -> inRange(player, target)
                    && isLivingInnocent(game, target));

            Boolean previous = lastInRange.put(player, nearby);
            if (previous == null || previous != nearby) ServerPlayNetworking.send(player, new Range(nearby));
        }
    }

    private static void startCooldown(PlayerEntity player) {
        var cooldown = AbilityCooldownComponent.KEY.get(player);
        cooldown.setCooldown(Math.clamp(WatheExtendedServerConfig.AVARICIOUS_ABILITY_COOLDOWN.serverValue(), 0, Integer.MAX_VALUE / 20) * 20);
        cooldown.sync();
    }

    private static void use(ServerPlayerEntity player) {
        if (!isActive(player) || AbilityCooldownComponent.KEY.get(player).hasCooldown()) return;

        ServerWorld world = player.getServerWorld();
        GameWorldComponent game = GameWorldComponent.KEY.get(world);

        int alive = 0;
        int nearby = 0;

        for (var target : world.getPlayers()) {
            if (!isLivingInnocent(game, target)) continue;

            alive++;

            if (inRange(player, target)) nearby++;
        }

        if (nearby == 0 || DepressedAbilityDisable.shouldDisable(player)) return;

        int starting = WatheExtendedWorldComponent.KEY.get(world).getStartingInnocents();
        int tier = 0;

        if (alive * 3L <= starting) tier = 2;
        else if (alive * 3L <= starting * 2L) tier = 1;

        double multiplier = 1d + tier * (double) Math.max(0f, WatheExtendedServerConfig.AVARICIOUS_INCOME_STEP.serverValue());
        double coins = nearby * (double) Math.max(1, WatheExtendedServerConfig.AVARICIOUS_BASE_INCOME.serverValue()) * multiplier;

        var shop = PlayerShopComponent.KEY.get(player);
        int payout = (int) Math.clamp(Math.round(coins), 0L, (long) Integer.MAX_VALUE - Math.max(0, shop.balance));
        shop.addToBalance(payout);

        AbilityCue.AVARICIOUS.play(player, WatheExtendedSounds.PICKPOCKET, SoundCategory.PLAYERS, 0.5f);

        startCooldown(player);
    }
}
