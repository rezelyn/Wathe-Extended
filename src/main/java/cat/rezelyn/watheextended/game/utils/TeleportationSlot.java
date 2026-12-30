package cat.rezelyn.watheextended.game.utils;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.Vec3d;

import java.math.BigDecimal;

public final class TeleportationSlot {

    public final double x;
    public final double y;
    public final double z;
    public final float yaw;
    public final float pitch;

    public TeleportationSlot(double x, double y, double z, float yaw, float pitch) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.yaw = yaw;
        this.pitch = pitch;
    }

    public static TeleportationSlot fromNbt(NbtCompound tag) {
        return new TeleportationSlot(
                tag.getDouble("x"),
                tag.getDouble("y"),
                tag.getDouble("z"),
                tag.getFloat("yaw"),
                tag.getFloat("pitch"));
    }

    private static String coordinate(double v) {
        return BigDecimal.valueOf(v).stripTrailingZeros().toPlainString();
    }

    private static String coordinate(float v) {
        return new BigDecimal(Float.toString(v)).stripTrailingZeros().toPlainString();
    }

    public Vec3d toVec3d() {
        return new Vec3d(x, y, z);
    }

    public NbtCompound toNbt() {
        NbtCompound tag = new NbtCompound();
        tag.putDouble("x", x);
        tag.putDouble("y", y);
        tag.putDouble("z", z);
        tag.putFloat("yaw", yaw);
        tag.putFloat("pitch", pitch);

        return tag;
    }

    @Override
    public String toString() {
        return String.format("%.4f %.4f %.4f (yaw=%.4f, pitch=%.4f)", x, y, z, (double) yaw, (double) pitch);
    }

    public String toCommandArgs() {
        return coordinate(x)
                + " "
                + coordinate(y)
                + " "
                + coordinate(z)
                + " "
                + coordinate(yaw)
                + " "
                + coordinate(pitch);
    }
}
