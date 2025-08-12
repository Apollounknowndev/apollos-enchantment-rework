package dev.worldgen.aer.registry;

import com.mojang.serialization.Codec;
import dev.worldgen.aer.AER;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.network.codec.ByteBufCodecs;

public interface AERAttachments {
    AttachmentType<Integer> TICKS_SINCE_IN_WATER = AttachmentRegistry.create(AER.id("ticks_since_in_water"), builder ->
        builder.initializer(() -> 7).syncWith(ByteBufCodecs.VAR_INT, AttachmentSyncPredicate.targetOnly()).persistent(Codec.INT)
    );

    static void init() {

    }
}
