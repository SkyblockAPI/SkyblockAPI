package tech.thatgravyboat.skyblockapi.mixins.events;

import com.google.gson.JsonObject;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import tech.thatgravyboat.skyblockapi.impl.imc.ImcHandler;

@Pseudo
@Mixin(targets = "de.hysky.skyblocker.utils.ProfileUtils")
public class SkyblockerProfileUtilsMixin {
    @Inject(method = "fetchProfilesInternal", at = @At("RETURN"), require = 0)
    private static void onFetchProfilesInternal(
        String uuid,
        CallbackInfoReturnable<@Nullable JsonObject> cir
   ) {
        ImcHandler.onSkyblockerPvOpened(uuid, cir.getReturnValue());
    }
}
