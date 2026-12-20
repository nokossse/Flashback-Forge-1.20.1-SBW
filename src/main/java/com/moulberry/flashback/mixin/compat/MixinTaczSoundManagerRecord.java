package com.moulberry.flashback.mixin.compat;

import com.moulberry.flashback.compat.TaczRecordCompat;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Records TACZ 3rd-person gun sounds, which the server sends to nearby players other than the shooter. */
@Pseudo
@Mixin(targets = "com.tacz.guns.sound.SoundManager", remap = false)
public abstract class MixinTaczSoundManagerRecord {

    @Inject(method = "sendSoundToNearby", at = @At("HEAD"), require = 0)
    private static void flashback$recordSound(LivingEntity entity, int distance, ResourceLocation gunId, ResourceLocation gunDisplayId,
                                              String soundName, float volume, float pitch, CallbackInfo ci) {
        TaczRecordCompat.recordSound(entity, distance, gunId, gunDisplayId, soundName, volume, pitch);
    }
}
