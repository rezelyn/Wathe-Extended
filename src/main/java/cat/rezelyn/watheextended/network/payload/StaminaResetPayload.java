package cat.rezelyn.watheextended.network.payload;

import cat.rezelyn.watheextended.WatheExtended;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;

public record StaminaResetPayload(int sprintTicks) implements CustomPayload {
    public static final Id<StaminaResetPayload> ID = new Id<>(WatheExtended.id("stamina_reset"));
    public static final PacketCodec<RegistryByteBuf, StaminaResetPayload> CODEC =
            PacketCodec.tuple(PacketCodecs.VAR_INT, StaminaResetPayload::sprintTicks, StaminaResetPayload::new);

    @Override
    public Id<StaminaResetPayload> getId() {
        return ID;
    }
}
