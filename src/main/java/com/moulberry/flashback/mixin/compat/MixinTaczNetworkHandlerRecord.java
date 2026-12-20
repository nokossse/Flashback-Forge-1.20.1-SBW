package com.moulberry.flashback.mixin.compat;

import com.moulberry.flashback.compat.TaczRecordCompat;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Records TACZ shot/fire/reload events sent to the players tracking the recording player. */
@Pseudo
@Mixin(targets = "com.tacz.guns.network.NetworkHandler", remap = false)
public abstract class MixinTaczNetworkHandlerRecord {

    @Inject(method = "sendToTrackingEntity", at = @At("HEAD"), require = 0)
    private static void flashback$recordTrackingMessage(Object message, Entity entity, CallbackInfo ci) {
        TaczRecordCompat.recordTrackingMessage(message, entity);
    }
}
