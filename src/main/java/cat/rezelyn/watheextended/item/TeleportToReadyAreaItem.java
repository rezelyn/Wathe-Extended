package cat.rezelyn.watheextended.item;

import cat.rezelyn.watheextended.api.GameStatus;
import cat.rezelyn.watheextended.component.WatheExtendedWorldComponent;
import dev.doctor4t.wathe.cca.MapVariablesWorldComponent;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.TextColor;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.TeleportTarget;
import net.minecraft.world.World;

public class TeleportToReadyAreaItem extends Item {

    public TeleportToReadyAreaItem(Settings settings) {
        super(settings);
    }

    @Override
    public Text getName(ItemStack stack) {
        return super.getName(stack).copy().setStyle(Style.EMPTY.withColor(TextColor.fromRgb(0x20BB20)));
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);

        if (world.isClient()) {
            return TypedActionResult.pass(stack);
        }

        if (GameStatus.State(world)) {
            return TypedActionResult.fail(stack);
        }

        if (!(user instanceof ServerPlayerEntity serverPlayer)) {
            return TypedActionResult.pass(stack);
        }

        MapVariablesWorldComponent.PosWithOrientation destination = WatheExtendedWorldComponent.KEY.get(world).getReadyAreaSpawnPos();

        TeleportTarget target = new TeleportTarget(
                serverPlayer.getServerWorld(),
                destination.pos,
                net.minecraft.util.math.Vec3d.ZERO,
                destination.yaw,
                destination.pitch,
                TeleportTarget.NO_OP);
        serverPlayer.teleportTo(target);

        return TypedActionResult.success(stack);
    }
}
