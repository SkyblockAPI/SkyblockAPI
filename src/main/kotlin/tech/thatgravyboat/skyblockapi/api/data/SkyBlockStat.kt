package tech.thatgravyboat.skyblockapi.api.data

import net.minecraft.network.chat.Component
import tech.thatgravyboat.skyblockapi.utils.extentions.toFormattedName
import tech.thatgravyboat.skyblockapi.utils.text.Text
import tech.thatgravyboat.skyblockapi.utils.text.TextColor
import tech.thatgravyboat.skyblockapi.utils.text.TextStyle.color

@Suppress("unused")
public enum class SkyBlockStat(
    private val sbIcon: SkyBlockIcon,
    public val color: Int,
    name: String? = null,
) {
    // Combat stats
    HEALTH(SkyBlockIcons.Stats.HEALTH, TextColor.RED),
    DEFENSE(SkyBlockIcons.Stats.DEFENSE, TextColor.GREEN),
    STRENGTH(SkyBlockIcons.Stats.STRENGTH, TextColor.RED),
    INTELLIGENCE(SkyBlockIcons.Stats.INTELLIGENCE, TextColor.AQUA),
    CRIT_DAMAGE(SkyBlockIcons.Stats.CRIT_DAMAGE, TextColor.BLUE),
    CRIT_CHANCE(SkyBlockIcons.Stats.CRIT_CHANCE, TextColor.BLUE),
    ATTACK_SPEED(SkyBlockIcons.Stats.ATTACK_SPEED, TextColor.YELLOW),
    ABILITY_DAMAGE(SkyBlockIcons.Stats.ABILITY_DAMAGE, TextColor.RED),
    TRUE_DEFENSE(SkyBlockIcons.Stats.TRUE_DEFENSE, TextColor.WHITE),
    FEROCITY(SkyBlockIcons.Stats.FEROCITY, TextColor.RED),
    HEALTH_REGEN(SkyBlockIcons.Stats.HEALTH_REGEN, TextColor.RED),
    VITALITY(SkyBlockIcons.Stats.VITALITY, TextColor.DARK_RED),
    MENDING(SkyBlockIcons.Stats.MENDING, TextColor.GREEN),
    SWING_RANGE(SkyBlockIcons.Stats.SWING_RANGE, TextColor.YELLOW),

    // Mining Stats
    BREAKING_POWER(SkyBlockIcons.Stats.BREAKING_POWER, TextColor.DARK_GREEN),
    MINING_SPEED(SkyBlockIcons.Stats.MINING_SPEED, TextColor.GOLD),
    MINING_SPREAD(SkyBlockIcons.Stats.MINING_SPREAD, TextColor.YELLOW),
    GEMSTONE_SPREAD(SkyBlockIcons.Stats.GEMSTONE_SPREAD, TextColor.YELLOW),
    PRISTINE(SkyBlockIcons.Stats.PRISTINE, TextColor.DARK_PURPLE),
    GENERIC_MINING_FORTUNE(SkyBlockIcons.Stats.MINING_FORTUNE, TextColor.GOLD),
    MINING_FORTUNE(GENERIC_MINING_FORTUNE), // helper
    ORE_FORTUNE(GENERIC_MINING_FORTUNE),
    BLOCK_FORTUNE(GENERIC_MINING_FORTUNE),
    DWARVEN_METAL_FORTUNE(GENERIC_MINING_FORTUNE),
    GEMSTONE_FORTUNE(GENERIC_MINING_FORTUNE),

    // Farming Stats
    BONUS_PEST_CHANCE(SkyBlockIcons.Stats.BONUS_PEST_CHANCE, TextColor.DARK_GREEN),
    OVERBLOOM(SkyBlockIcons.Stats.OVERBLOOM, TextColor.YELLOW),
    GENERIC_FARMING_FORTUNE(SkyBlockIcons.Stats.FARMING_FORTUNE, TextColor.GOLD),
    FARMING_FORTUNE(GENERIC_FARMING_FORTUNE), // helper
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
    SWEEP(SkyBlockIcons.Stats.SWEEP, TextColor.DARK_GREEN),
    GENERIC_FORAGING_FORTUNE(SkyBlockIcons.Stats.FORAGING_FORTUNE, TextColor.GOLD), // helper
    FORAGING_FORTUNE(GENERIC_FORAGING_FORTUNE),
    FIG_FORTUNE(GENERIC_FORAGING_FORTUNE),
    MANGROVE_FORTUNE(GENERIC_FORAGING_FORTUNE),
    HELIX_FORTUNE(GENERIC_FORAGING_FORTUNE),
    TIMBER(SkyBlockIcons.Stats.TIMBER, TextColor.DARK_RED),

    // Fishing Stats
    FISHING_SPEED(SkyBlockIcons.Stats.FISHING_SPEED, TextColor.AQUA),
    SEA_CREATURE_CHANCE(SkyBlockIcons.Stats.SEA_CREATURE_CHANCE, TextColor.DARK_AQUA),
    DOUBLE_HOOK_CHANCE(SkyBlockIcons.Stats.DOUBLE_HOOK_CHANCE, TextColor.BLUE),
    TROPHY_CHANCE(SkyBlockIcons.Stats.TROPHY_CHANCE, TextColor.GOLD),
    TREASURE_CHANCE(SkyBlockIcons.Stats.TREASURE_CHANCE, TextColor.GOLD),

    // Misc Stats
    SPEED(SkyBlockIcons.Stats.SPEED, TextColor.WHITE),
    MAGIC_FIND(SkyBlockIcons.Stats.MAGIC_FIND, TextColor.AQUA),

    //? if < 27.1 {
    @Deprecated("Pet Luck has been removed")
    PET_LUCK(SkyBlockIcons.Stats.PET_GROWTH, TextColor.LIGHT_PURPLE),//?}
    PET_GROWTH(SkyBlockIcons.Stats.PET_GROWTH, TextColor.LIGHT_PURPLE),
    HEAT_RESISTANCE(SkyBlockIcons.Stats.HEAT_RESISTANCE, TextColor.RED),
    COLD_RESISTANCE(SkyBlockIcons.Stats.COLD_RESISTANCE, TextColor.AQUA),
    RESPIRATION(SkyBlockIcons.Stats.RESPIRATION, TextColor.DARK_AQUA),
    PRESSURE_RESISTANCE(SkyBlockIcons.Stats.PRESSURE_RESISTANCE, TextColor.BLUE),
    FEAR(SkyBlockIcons.Stats.FEAR, TextColor.DARK_PURPLE),
    TRACKING(SkyBlockIcons.Stats.TRACKING, TextColor.LIGHT_PURPLE),

    // Hunting Stats
    PULL(SkyBlockIcons.Stats.PULL, TextColor.AQUA),
    HUNTING_FORTUNE(SkyBlockIcons.Stats.HUNTING_FORTUNE, TextColor.LIGHT_PURPLE),
    CHARM_CHANCE(SkyBlockIcons.Stats.CHARM_CHANCE, TextColor.AQUA),

    // Wisdom Stats
    GENERIC_WISDOM(SkyBlockIcons.Stats.WISDOM, TextColor.DARK_AQUA), // helper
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
    /*@Deprecated("Unused in game, use TROPHY_CHANCE instead.") TROPHY_FISH_CHANCE(SkyBlockIcons.Stats.TROPHY_CHANCE, TextColor.GOLD),
    @Deprecated("Unused in game, use HUNTING_FORTUNE instead.") SYPHON_LUCK(SkyBlockIcons.Stats.HUNTING_FORTUNE, TextColor.LIGHT_PURPLE),
    @Deprecated("Unused in game, use HUNTING_FORTUNE instead.") HUNTER_FORTUNE(SkyBlockIcons.Stats.HUNTING_FORTUNE, TextColor.LIGHT_PURPLE),*///?}
    ;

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
