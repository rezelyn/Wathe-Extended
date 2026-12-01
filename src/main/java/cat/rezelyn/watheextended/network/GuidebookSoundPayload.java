package cat.rezelyn.watheextended.network;

import cat.rezelyn.watheextended.WatheExtended;
import cat.rezelyn.watheextended.index.WatheExtendedSounds;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.sound.SoundEvent;

public enum GuidebookSoundPayload implements CustomPayload {
    OPEN(WatheExtendedSounds.GUIDEBOOK_OPEN),
    CLOSE(WatheExtendedSounds.GUIDEBOOK_CLOSE),
    PAGE(WatheExtendedSounds.GUIDEBOOK_PAGE);

    public static final Id<GuidebookSoundPayload> ID = new Id<>(WatheExtended.id("guidebook_sound"));
    public static final PacketCodec<RegistryByteBuf, GuidebookSoundPayload> CODEC =
            PacketCodec.ofStatic((buf, cue) ->
                    buf.writeEnumConstant(cue),
                    buf -> buf.readEnumConstant(GuidebookSoundPayload.class));

    final SoundEvent sound;

    GuidebookSoundPayload(SoundEvent sound) {
        this.sound = sound;
    }

    @Override
    public Id<GuidebookSoundPayload> getId() {
        return ID;
    }
}
