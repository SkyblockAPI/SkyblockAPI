package tech.thatgravyboat.skyblockapi.api.area.mining.mineshaft

import tech.thatgravyboat.skyblockapi.api.data.SkyBlockStat
import tech.thatgravyboat.skyblockapi.utils.extentions.toFormattedName

public enum class MineshaftMayhemBuff(public val chat: String) {
    SUSPICIOUS_SCRAP_CHANCE("Suspicious Scrap chance was buffed"),
    MINING_FORTUNE("received a ${SkyBlockStat.MINING_FORTUNE.icon} Mining Fortune buff"),
    MINING_SPEED("received a ${SkyBlockStat.MINING_SPEED.icon} Mining Speed buff"),
    COLD_RESISTANCE("received a ${SkyBlockStat.COLD_RESISTANCE.icon} Cold Resistance buff"),
    PICKAXE_ABILITY_COOLDOWN("Pickaxe Ability cooldown was reduced"),
    ;

    private val string = toFormattedName()
    override fun toString(): String = string

    public companion object {
        public fun fromChat(type: String): MineshaftMayhemBuff? = entries.find { it.chat.equals(type, false) }
    }
}
