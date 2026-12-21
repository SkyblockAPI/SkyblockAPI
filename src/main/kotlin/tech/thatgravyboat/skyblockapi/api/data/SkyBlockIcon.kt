package tech.thatgravyboat.skyblockapi.api.data

@JvmInline
public value class SkyBlockIcon private constructor(private val icon: Char) {
    override fun toString(): String = icon.toString()

    public fun toChar(): Char = icon

    internal companion object {
        internal fun create(icon: Char): SkyBlockIcon = SkyBlockIcon(icon)
    }
}

public object SkyBlockIcons {
    public object Stats {
//        public val UNUSRE_1: SkyBlockIcon = register('\ue000')
        public val ATTACK_SPEED: SkyBlockIcon = register('\ue001')
        public val ABILITY_DAMAGE: SkyBlockIcon = register('\ue002')
        public val INTELLIGENCE: SkyBlockIcon = register('\ue003')
        public val MANA: SkyBlockIcon = INTELLIGENCE
        public val RIFT_MANA_REGEN: SkyBlockIcon = register('\ue004')
        public val BREAKING_POWER: SkyBlockIcon = register('\ue005')
        public val COLD: SkyBlockIcon = register('\ue006')
        public val COLD_RESISTANCE: SkyBlockIcon = COLD
        public val CRIT_DAMAGE: SkyBlockIcon = register('\ue007')
        public val DEFENSE: SkyBlockIcon = register('\ue008')
        public val DOUBLE_HOOK_CHANCE: SkyBlockIcon = register('\ue009')
        public val FEAR: SkyBlockIcon = register('\ue00a')
        public val FEROCITY: SkyBlockIcon = register('\ue00b')
        public val FISHING_SPEED: SkyBlockIcon = register('\ue00c')
        public val STRENGTH: SkyBlockIcon = register('\ue00d')
        public val MACHINE_FUEL: SkyBlockIcon = register('\ue00e')
        public val GEMSTONE_SPREAD: SkyBlockIcon = register('\ue00f')
        public val HEALTH: SkyBlockIcon = register('\ue010')
        public val HEALTH_REGEN: SkyBlockIcon = register('\ue011')
        public val HEAT: SkyBlockIcon = register('\ue012')
        public val HEAT_RESISTANCE: SkyBlockIcon = HEAT
        public val PET_GROWTH: SkyBlockIcon = register('\ue013')
        public val MENDING: SkyBlockIcon = register('\ue014')
        public val MINING_SPEED: SkyBlockIcon = register('\ue015')
        public val MINING_SPREAD: SkyBlockIcon = register('\ue016')
        public val OVERFLOW_MANA: SkyBlockIcon = register('\ue017')
        // unused by hypixel
        //public val PEST: SkyBlockIcon = register('\ue018')
        public val BONUS_PEST_CHANCE: SkyBlockIcon = register('\ue019')
        public val MAGIC_FIND: SkyBlockIcon = register('\ue01a')
        public val PRESSURE_RESISTANCE: SkyBlockIcon = register('\ue01b')
        public val PRISTINE: SkyBlockIcon = register('\ue01c')
        public val RESPIRATION: SkyBlockIcon = register('\ue01d')
        public val RIFT_DAMAGE: SkyBlockIcon = register('\ue01e')
        public val RIFT_HEALTH: SkyBlockIcon = register('\ue01f')
        public val RIFT_TIME: SkyBlockIcon = register('\ue020')
        public val SEA_CREATURE_CHANCE: SkyBlockIcon = register('\ue021')
        public val SPEED: SkyBlockIcon = register('\ue022')
        public val SWEEP: SkyBlockIcon = register('\ue023')
        public val SWING_RANGE: SkyBlockIcon = register('\ue024')
        public val TREASURE_CHANCE: SkyBlockIcon = register('\ue025')
        //public val UNSURE_2: SkyBlockIcon = register('\ue026')
        public val TRUE_DEFENSE: SkyBlockIcon = register('\ue027')
        public val VITALITY: SkyBlockIcon = register('\ue028')
        //public val UNSURE_3: SkyBlockIcon = register('\ue029')
        public val TROPHY_CHANCE: SkyBlockIcon = register('\ue02a')
        public val OVERBLOOM: SkyBlockIcon = register('\ue02b')
        public val CRIT_CHANCE: SkyBlockIcon = register('\ue02c')
        public val PULL: SkyBlockIcon = register('\ue02d')
        public val TIMBER: SkyBlockIcon = register('\ue02e')
        public val BLOODFRENZY: SkyBlockIcon = register('\ue02f')
        public val TRACKING: SkyBlockIcon = register('\ue077')
        public val FARMING_FORTUNE: SkyBlockIcon = Skills.FARMING
        public val WHEAT_FORTUNE: SkyBlockIcon = FARMING_FORTUNE
        public val CARROT_FORTUNE: SkyBlockIcon = FARMING_FORTUNE
        public val POTATO_FORTUNE: SkyBlockIcon = FARMING_FORTUNE
        public val PUMPKIN_FORTUNE: SkyBlockIcon = FARMING_FORTUNE
        public val SUGAR_CANE_FORTUNE: SkyBlockIcon = FARMING_FORTUNE
        public val MELON_FORTUNE: SkyBlockIcon = FARMING_FORTUNE
        public val CACTUS_FORTUNE: SkyBlockIcon = FARMING_FORTUNE
        public val COCOA_BEANS_FORTUNE: SkyBlockIcon = FARMING_FORTUNE
        public val MUSHROOM_FORTUNE: SkyBlockIcon = FARMING_FORTUNE
        public val NETHER_STALK_FORTUNE: SkyBlockIcon = FARMING_FORTUNE
        public val SUNFLOWER_FORTUNE: SkyBlockIcon = FARMING_FORTUNE
        public val MOONFLOWER_FORTUNE: SkyBlockIcon = FARMING_FORTUNE
        public val WILD_ROSE_FORTUNE: SkyBlockIcon = FARMING_FORTUNE
        public val MINING_FORTUNE: SkyBlockIcon = Skills.MINING
        public val ORE_FORTUNE: SkyBlockIcon = MINING_FORTUNE
        public val BLOCK_FORTUNE: SkyBlockIcon = MINING_FORTUNE
        public val DWARVEN_METAL_FORTUNE: SkyBlockIcon = MINING_FORTUNE
        public val GEMSTONE_FORTUNE: SkyBlockIcon = MINING_FORTUNE
        public val FORAGING_FORTUNE: SkyBlockIcon = Skills.FORAGING
        public val FIG_FORTUNE: SkyBlockIcon = FORAGING_FORTUNE
        public val MANGROVE_FORTUNE: SkyBlockIcon = FORAGING_FORTUNE
        public val HELIX_FORTUNE: SkyBlockIcon = FORAGING_FORTUNE
        public val HUNTING_FORTUNE: SkyBlockIcon = Skills.HUNTING
        public val CHARM_CHANCE: SkyBlockIcon = register('❣')
        public val WISDOM: SkyBlockIcon = register('☯')
        public val COMBAT_WISDOM: SkyBlockIcon = WISDOM
        public val FARMING_WISDOM: SkyBlockIcon = WISDOM
        public val MINING_WISDOM: SkyBlockIcon = WISDOM
        public val FORAGING_WISDOM: SkyBlockIcon = WISDOM
        public val FISHING_WISDOM: SkyBlockIcon = WISDOM
        public val ENCHANTING_WISDOM: SkyBlockIcon = WISDOM
        public val ALCHEMY_WISDOM: SkyBlockIcon = WISDOM
        public val CARPENTRY_WISDOM: SkyBlockIcon = WISDOM
        public val RUNECRAFTING_WISDOM: SkyBlockIcon = WISDOM
        public val TAMING_WISDOM: SkyBlockIcon = WISDOM
        public val SOCIAL_WISDOM: SkyBlockIcon = WISDOM
        public val HUNTING_WISDOM: SkyBlockIcon = WISDOM
    }
    public object Skills {
        public val COMBAT: SkyBlockIcon = register('\ue050')
        public val FARMING: SkyBlockIcon = register('\ue051')
        public val FISHING: SkyBlockIcon = register('\ue052')
        public val MINING: SkyBlockIcon = register('\ue053')
        public val FORAGING: SkyBlockIcon = register('\ue054')
        public val ENCHANTING: SkyBlockIcon = register('\ue055')
        public val ALCHEMY: SkyBlockIcon = register('\ue056')
        public val CARPENTRY: SkyBlockIcon = register('\ue057')
        public val RUNECRAFTING: SkyBlockIcon = register('\ue058')
        public val TAMING: SkyBlockIcon = register('\ue059')
        public val SOCIAL: SkyBlockIcon = register('\ue05a')
        public val HUNTING: SkyBlockIcon = register('\ue05b')
    }
    public object Icons {
        public val LEFT_ARROW: SkyBlockIcon = register('\ue060')
        public val RIGHT_ARROW: SkyBlockIcon = register('\ue061')
        public val UP_ARROW: SkyBlockIcon = register('\ue062')
        public val DOWN_ARROW: SkyBlockIcon = register('\ue063')
        public val CHECKMARK: SkyBlockIcon = register('\u2714')
        public val X: SkyBlockIcon = register('\u2716')
        public val LOCK: SkyBlockIcon = register('\ue066')
        public val LOCATION: SkyBlockIcon = register('\ue067')
        public val FRAGGED_ENRICHMENT: SkyBlockIcon = register('\ue068')
        public val HYPIXEL_ADMINS: SkyBlockIcon = register('\u12de')
        public val PEACE_SIGN: SkyBlockIcon = register('\u270C')
    }
    public object Mobs {
        public val AIRBORNE: SkyBlockIcon = register('\ue070')
        public val ANIMAL: SkyBlockIcon = register('\ue071')
        public val AQUATIC: SkyBlockIcon = register('\ue072')
        public val ARCANE: SkyBlockIcon = register('\ue073')
        public val ARTHROPOD: SkyBlockIcon = register('\ue074')
        public val CONSTRUCT: SkyBlockIcon = register('\ue075')
        public val CUBIC: SkyBlockIcon = register('\ue076')
        public val ELUSIVE: SkyBlockIcon = register('\ue077')
        public val ENDER: SkyBlockIcon = register('\ue078')
        public val FROZEN: SkyBlockIcon = register('\ue079')
        public val GLACIAL: SkyBlockIcon = register('\ue07a')
        public val HUMANOID: SkyBlockIcon = register('\ue07b')
        public val INFERNAL: SkyBlockIcon = register('\ue07c')
        public val MAGMATIC: SkyBlockIcon = register('\ue07d')
        public val MYTHOLOGICAL: SkyBlockIcon = register('\ue07e')
        public val PEST: SkyBlockIcon = register('\ue07f')
        public val SHIELDED: SkyBlockIcon = register('\ue080')
        public val SKELETAL: SkyBlockIcon = register('\ue081')
        public val SPOOKY: SkyBlockIcon = register('\ue082')
        public val SUBTERRANEAN: SkyBlockIcon = register('\ue083')
        public val UNDEAD: SkyBlockIcon = register('\ue084')
        public val WITHER: SkyBlockIcon = register('\ue085')
        public val WOODLAND: SkyBlockIcon = register('\ue086')
        public val CRITTER: SkyBlockIcon = register('\ue087')
        public val TIMID: SkyBlockIcon = register('\ue088')
    }
    public object Weather {
        public val ACID_RAIN: SkyBlockIcon = register('\ue090')
        public val ASHFALL: SkyBlockIcon = register('\ue091')
        public val BLIZZARD: SkyBlockIcon = register('\ue092')
        public val BLOSSOMING: SkyBlockIcon = register('\ue093')
        public val BREEZE: SkyBlockIcon = register('\ue094')
        public val VOIDSTORM: SkyBlockIcon = register('\ue095')
        public val WISPFALL: SkyBlockIcon = register('\ue096')
        public val HELLSTORM: SkyBlockIcon = register('\ue097')
        public val MIST: SkyBlockIcon = register('\ue098')
        public val MOONFALL: SkyBlockIcon = register('\ue099')
        public val RAIN: SkyBlockIcon = register('\ue09a')
        public val BLOOMING: SkyBlockIcon = register('\ue09b')
        public val ROCKFALL: SkyBlockIcon = register('\ue09c')
        public val SMOG: SkyBlockIcon = register('\ue09d')
        public val SNOWSTORM: SkyBlockIcon = register('\ue09e')
        public val UNSURE: SkyBlockIcon = register('\ue09f')
        public val THUNDERSTORM: SkyBlockIcon = register('\ue100')
        public val TROPICAL_RAIN: SkyBlockIcon = register('\ue101')
    }
    public object Emblems {
        public val GUILTY_VOTE: SkyBlockIcon = register('\ue102')
        public val INNOCENT_VOTE: SkyBlockIcon = register('\ue103')
        public val VOTE: SkyBlockIcon = register('\ue104')
    }

    private fun register(icon: Char): SkyBlockIcon = SkyBlockIcon.create(icon)
}
