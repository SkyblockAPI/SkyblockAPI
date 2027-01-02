package tech.thatgravyboat.skyblockapi.mixins.events;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.particle.FireworkParticles;
import net.minecraft.client.particle.ItemPickupParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.TerrainParticle;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.ParticleTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tech.thatgravyboat.skyblockapi.api.SkyBlockAPI;
import tech.thatgravyboat.skyblockapi.api.events.level.ParticleEmitEvent;

@Mixin(ParticleEngine.class)
public class ParticleEngineMixin {

    private static final ThreadLocal<ParticleOptions> options = ThreadLocal.withInitial(() -> null);

    @WrapOperation(method = "createParticle", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/particle/ParticleEngine;add(Lnet/minecraft/client/particle/Particle;)V"))
    public void createParticle(ParticleEngine instance, Particle p, Operation<Void> original, @Local(argsOnly = true) ParticleOptions particleOptions) {
        options.set(particleOptions);
        original.call(instance, p);
        options.remove();
    }

    @Inject(method = "add", at = @At("HEAD"), cancellable = true)
    public void add(Particle effect, CallbackInfo ci) {
        var option = options.get();
        ParticleType<?> type;
        if (option == null) {
            type = switch (effect) {
                case ItemPickupParticle _ -> ParticleTypes.ITEM;
                case FireworkParticles.Starter _ -> ParticleTypes.FIREWORK;
                case TerrainParticle _ -> ParticleTypes.BLOCK;
                default -> null;
            };
        } else {
            type = option.getType();
        }

        if (new ParticleEmitEvent(effect, type, option).post(SkyBlockAPI.getEventBus())) {
            ci.cancel();
        }
    }

}
