package tech.thatgravyboat.skyblockapi.api.events.level

import net.minecraft.client.particle.Particle
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleType
import net.minecraft.core.particles.ParticleTypes
import tech.thatgravyboat.skyblockapi.api.events.base.CancellableSkyBlockEvent

public data class ParticleEmitEvent(
    val particle: Particle,
    @IntroducedAt("4.2.13") val type: ParticleType<*>? = null,
    @IntroducedAt("4.2.13") val options: ParticleOptions? = null,
) : CancellableSkyBlockEvent()
