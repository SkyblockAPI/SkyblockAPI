package tech.thatgravyboat.skyblockapi.api.profile

import me.owdding.ktmodules.Module
import net.minecraft.client.player.LocalPlayer
import net.minecraft.world.entity.ai.attributes.Attributes
import tech.thatgravyboat.skyblockapi.api.events.base.Subscription
import tech.thatgravyboat.skyblockapi.api.events.entity.EntityAttributesUpdateEvent
import tech.thatgravyboat.skyblockapi.api.events.info.ActionBarWidgetChangeEvent
import tech.thatgravyboat.skyblockapi.api.events.info.ArmadilloActionBarWidgetChangeEvent
import tech.thatgravyboat.skyblockapi.api.events.info.DefenseActionBarWidgetChangeEvent
import tech.thatgravyboat.skyblockapi.api.events.info.HealthActionBarWidgetChangeEvent
import tech.thatgravyboat.skyblockapi.api.events.info.ManaActionBarWidgetChangeEvent
import tech.thatgravyboat.skyblockapi.api.events.info.OverflowManaActionBarWidgetChangeEvent
import tech.thatgravyboat.skyblockapi.api.events.info.VitalityActionBarWidgetChangeEvent
import tech.thatgravyboat.skyblockapi.api.events.misc.DebugBuilder
import tech.thatgravyboat.skyblockapi.api.location.LocationAPI
import tech.thatgravyboat.skyblockapi.api.location.SkyBlockIsland
import tech.thatgravyboat.skyblockapi.helpers.McPlayer
import tech.thatgravyboat.skyblockapi.utils.ApiDebug
import kotlin.math.floor

@Module
public object StatsAPI {

    public var health: Int = 0
        private set

    public var maxHealth: Int = 100
        private set

    public var defense: Int = 0
        private set

    public var mana: Int = 0
        private set

    public var maxMana: Int = 100
        private set

    public var overflowMana: Int = 0
        private set

    public var vitality: Int = 0
        private set

    public var maxVitality: Int = 100
        private set

    public var speed: Int = 0
        private set

    //? if < 26.3 {
    /*@Deprecated("Use vitality instead", ReplaceWith("vitality"))
    public val vitaliy: Int get() = vitality
    @Deprecated("Use maxVitality instead", ReplaceWith("maxVitality"))
    public val maxVitaliy: Int get() = maxVitality*///?}

    @ApiDebug("Stats")
    internal fun debug(builder: DebugBuilder) = with(builder) {
        fields(::health, ::maxHealth, ::defense, ::mana, ::maxMana, ::overflowMana, ::vitality, ::maxVitality)
    }

    @Subscription
    internal fun onActionBarWidget(event: ActionBarWidgetChangeEvent) {
        when (event) {
            is HealthActionBarWidgetChangeEvent -> {
                health = event.current
                maxHealth = event.max
            }

            is DefenseActionBarWidgetChangeEvent -> {
                defense = event.current
            }

            is ManaActionBarWidgetChangeEvent -> {
                mana = event.current
                maxMana = event.max
            }

            is OverflowManaActionBarWidgetChangeEvent -> {
                overflowMana = event.current
            }

            is ArmadilloActionBarWidgetChangeEvent -> {
                val healthPercent = McPlayer.health.toFloat() / McPlayer.maxHealth.toFloat()
                health = (maxHealth * healthPercent).toInt()
            }

            is VitalityActionBarWidgetChangeEvent -> {
                vitality = event.current
                maxVitality = event.max
            }
        }

        if (LocationAPI.island == SkyBlockIsland.THE_RIFT) {
            health = McPlayer.health
            maxHealth = McPlayer.maxHealth
        }
    }

    @Subscription
    private fun onAttributeChange(event: EntityAttributesUpdateEvent) {
        if (event.entity !is LocalPlayer) return
        for ([attribute, changed] in event.changed) {
            if (attribute.`is`(Attributes.MOVEMENT_SPEED)) {
                speed = floor(changed.new.toFloat() * 1000f).toInt()
                return
            }
        }
    }
}
