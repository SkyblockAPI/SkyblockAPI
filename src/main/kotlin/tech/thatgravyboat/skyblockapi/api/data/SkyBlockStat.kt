
package tech.thatgravyboat.skyblockapi.api.data

import net.minecraft.network.chat.Component
import tech.thatgravyboat.skyblockapi.utils.extentions.toFormattedName
import tech.thatgravyboat.skyblockapi.utils.text.Text
import tech.thatgravyboat.skyblockapi.utils.text.TextColor
import tech.thatgravyboat.skyblockapi.utils.text.TextStyle.color

@Suppress("unused")
public enum class SkyBlockStat(
    private val sbIcon: SkyblockIcon,
    public val color: Int,
    name: String? = null,
) {
    // Combat stats
    HEALTH(SkyblockIcon.HEALTH, TextColor.RED),
    DEFENSE(SkyblockIcon.DEFENSE, TextColor.GREEN),
    STRENGTH(SkyblockIcon.STRENGTH, TextColor.RED),
    INTELLIGENCE(SkyblockIcon.INTELLIGENCE, TextColor.AQUA),
    CRIT_DAMAGE(SkyblockIcon.CRIT_DAMAGE, TextColor.BLUE),
    CRIT_CHANCE(SkyblockIcon.CRIT_CHANCE, TextColor.BLUE),
    ATTACK_SPEED(SkyblockIcon.ATTACK_SPEED, TextColor.YELLOW),
    ABILITY_DAMAGE(SkyblockIcon.ABILITY_DAMAGE, TextColor.RED),
    TRUE_DEFENSE(SkyblockIcon.TRUE_DEFENSE, TextColor.WHITE),
    FEROCITY(SkyblockIcon.FEROCITY, TextColor.RED),
    HEALTH_REGEN(SkyblockIcon.HEALTH_REGEN, TextColor.RED),
    VITALITY(SkyblockIcon.VITALITY, TextColor.DARK_RED),
    MENDING(SkyblockIcon.MENDING, TextColor.GREEN),
    SWING_RANGE(SkyblockIcon.SWING_RANGE, TextColor.YELLOW),

    // Mining Stats
    BREAKING_POWER(SkyblockIcon.BREAKING_POWER, TextColor.DARK_GREEN),
    MINING_SPEED(SkyblockIcon.MINING_SPEED, TextColor.GOLD),
    MINING_SPREAD(SkyblockIcon.MINING_SPREAD, TextColor.YELLOW),
    GEMSTONE_SPREAD(SkyblockIcon.GEMSTONE_SPREAD, TextColor.YELLOW),
    PRISTINE(SkyblockIcon.PRISTINE, TextColor.DARK_PURPLE),
    GENERIC_MINING_FORTUNE(SkyblockIcon.MINING_FORTUNE, TextColor.GOLD),
    MINING_FORTUNE(GENERIC_MINING_FORTUNE),
    ORE_FORTUNE(GENERIC_MINING_FORTUNE),
    BLOCK_FORTUNE(GENERIC_MINING_FORTUNE),
    DWARVEN_METAL_FORTUNE(GENERIC_MINING_FORTUNE),
    GEMSTONE_FORTUNE(GENERIC_MINING_FORTUNE),

    // Farming Stats
    BONUS_PEST_CHANCE(SkyblockIcon.BONUS_PEST_CHANCE, TextColor.DARK_GREEN),
    OVERBLOOM(SkyblockIcon.OVERBLOOM, TextColor.YELLOW),
    GENERIC_FARMING_FORTUNE(SkyblockIcon.FARMING_FORTUNE, TextColor.GOLD),
    FARMING_FORTUNE(GENERIC_FARMING_FORTUNE),
    WHEAT_FORTUNE(GENERIC_FARMING_FORTUNE),
    CARROT_FORTUNE(GENERIC_FARMING_FORTUNE),
    POTATO_FORTUNE(GENERIC_FARMING_FORTUNE),
    PUMPKIN_FORTUNE(GENERIC_FARMING_FORTUNE),
    SUGAR_CANE_FORTUNE(GENERIC_FARMING_FORTUNE),
    MELON_SLICE_FORTUNE(GENERIC_FARMING_FORTUNE),
    CACTUS_FORTUNE(GENERIC_FARMING_FORTUNE),
    COCOA_BEANS_FORTUNE(GENERIC_FARMING_FORTUNE),
    MUSHROOM_FORTUNE(GENERIC_FARMING_FORTUNE),
    NETHER_WART_FORTUNE(GENERIC_FARMING_FORTUNE),
    SUNFLOWER_FORTUNE(GENERIC_FARMING_FORTUNE),
    MOONFLOWER_FORTUNE(GENERIC_FARMING_FORTUNE),
    WILD_ROSE_FORTUNE(GENERIC_FARMING_FORTUNE),

    // Foraging Stats
    SWEEP(SkyblockIcon.SWEEP, TextColor.DARK_GREEN),
    GENERIC_FORAGING_FORTUNE(SkyblockIcon.FORAGING_FORTUNE, TextColor.GOLD),
    FORAGING_FORTUNE(GENERIC_FORAGING_FORTUNE),
    FIG_FORTUNE(GENERIC_FORAGING_FORTUNE),
    MANGROVE_FORTUNE(GENERIC_FORAGING_FORTUNE),
    HELIX_FORTUNE(GENERIC_FORAGING_FORTUNE),
    TIMBER(SkyblockIcon.TIMBER, TextColor.DARK_RED),

    // Fishing Stats
    FISHING_SPEED(SkyblockIcon.FISHING_SPEED, TextColor.AQUA),
    SEA_CREATURE_CHANCE(SkyblockIcon.SEA_CREATURE_CHANCE, TextColor.DARK_AQUA),
    DOUBLE_HOOK_CHANCE(SkyblockIcon.DOUBLE_HOOK_CHANCE, TextColor.BLUE),
    TROPHY_CHANCE(SkyblockIcon.TROPHY_CHANCE, TextColor.GOLD),
    TREASURE_CHANCE(SkyblockIcon.TREASURE_CHANCE, TextColor.GOLD),

    // Misc Stats
    SPEED(SkyblockIcon.SPEED, TextColor.WHITE),
    MAGIC_FIND(SkyblockIcon.MAGIC_FIND, TextColor.AQUA),

    //? if < 27.1 {
    @Deprecated("Pet Luck has been removed")
    PET_LUCK(SkyblockIcon.PET_GROWTH, TextColor.LIGHT_PURPLE),//?}
    PET_GROWTH(SkyblockIcon.PET_GROWTH, TextColor.LIGHT_PURPLE),
    HEAT_RESISTANCE(SkyblockIcon.HEAT_RESISTANCE, TextColor.RED),
    COLD_RESISTANCE(SkyblockIcon.COLD_RESISTANCE, TextColor.AQUA),
    RESPIRATION(SkyblockIcon.RESPIRATION, TextColor.DARK_AQUA),
    PRESSURE_RESISTANCE(SkyblockIcon.PRESSURE_RESISTANCE, TextColor.BLUE),
    FEAR(SkyblockIcon.FEAR, TextColor.DARK_PURPLE),
    TRACKING(SkyblockIcon.TRACKING, TextColor.LIGHT_PURPLE),

    // Hunting Stats
    PULL(SkyblockIcon.PULL, TextColor.AQUA),
    HUNTING_FORTUNE(SkyblockIcon.HUNTING_FORTUNE, TextColor.LIGHT_PURPLE),
    CHARM_CHANCE(SkyblockIcon.CHARM_CHANCE, TextColor.AQUA),

    // Wisdom Stats
    GENERIC_WISDOM(SkyblockIcon.WISDOM, TextColor.DARK_AQUA),
    COMBAT_WISDOM(GENERIC_WISDOM),
    MINING_WISDOM(GENERIC_WISDOM),
    FARMING_WISDOM(GENERIC_WISDOM),
    FORAGING_WISDOM(GENERIC_WISDOM),
    FISHING_WISDOM(GENERIC_WISDOM),
    ENCHANTING_WISDOM(GENERIC_WISDOM),
    ALCHEMY_WISDOM(GENERIC_WISDOM),
    CARPENTRY_WISDOM(GENERIC_WISDOM),
    RUNECRAFTING_WISDOM(GENERIC_WISDOM),
    SOCIAL_WISDOM(GENERIC_WISDOM),
    TAMING_WISDOM(GENERIC_WISDOM),
    HUNTING_WISDOM(GENERIC_WISDOM),

    // Misc Stats
    //? if < 26.3 {
    /*@Deprecated("Unused in game, use TROPHY_CHANCE instead.") TROPHY_FISH_CHANCE(SkyblockIcon.TROPHY_CHANCE, TextColor.GOLD),
    @Deprecated("Unused in game, use HUNTING_FORTUNE instead.") SYPHON_LUCK(SkyblockIcon.HUNTING_FORTUNE, TextColor.LIGHT_PURPLE),
    @Deprecated("Unused in game, use HUNTING_FORTUNE instead.") HUNTER_FORTUNE(SkyblockIcon.HUNTING_FORTUNE, TextColor.LIGHT_PURPLE),*///?}
    ;

    //? if < 27.1
    public val icon: Char get() = sbIcon.toChar()

    constructor(stat: SkyBlockStat) : this(stat.sbIcon, stat.color)

    private val displayName: String = name ?: toFormattedName()

    override fun toString(): String = displayName

    public val displayText: Component = Text.of("$sbIcon $displayName") {
        this@of.color = this@SkyBlockStat.color
    }

    public companion object {
        public fun fromName(name: String): SkyBlockStat? {
            return entries.find { it.displayName.equals(name, ignoreCase = true) }
        }
    }
}
