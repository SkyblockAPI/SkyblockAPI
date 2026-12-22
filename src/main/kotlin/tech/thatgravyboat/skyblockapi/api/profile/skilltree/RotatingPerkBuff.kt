package tech.thatgravyboat.skyblockapi.api.profile.skilltree

import com.mojang.serialization.Codec
import me.owdding.ktcodecs.IncludedCodec
import tech.thatgravyboat.skyblockapi.api.data.SkyBlockIcons
import tech.thatgravyboat.skyblockapi.api.data.SkyBlockStat
import tech.thatgravyboat.skyblockapi.generated.SkyblockAPICodecs

public interface RotatingPerkBuff {
    public val id: String
    public val chatMessage: String
    public val itemLore: String
    public val perk: String
    public val skillTreeType: SkillTreeType<*>

    public companion object {

        public val perks: List<String> =
            listOf(SkyMallPerkBuff.MINING_SPEED.perk, LotteryPerkBuff.SWEEP.perk, BeekeeperPerkBuff.DOUBLE_HONEYCOMB.perk)

        public val buffs: List<RotatingPerkBuff> = buildList {
            addAll(SkyMallPerkBuff.entries)
            addAll(LotteryPerkBuff.entries)
            addAll(BeekeeperPerkBuff.entries)
        }

        public val fromId: Map<String, RotatingPerkBuff> = buffs.associateBy { it.id }
        public val fromChat: Map<String, RotatingPerkBuff> = buffs.associateBy { it.chatMessage }
        public val fromItemLore: Map<String, RotatingPerkBuff> = buffs.associateBy { it.itemLore }

        @IncludedCodec
        public val CODEC: Codec<RotatingPerkBuff> =
            SkyblockAPICodecs.getCodec<String>().xmap(
                { id -> fromId[id] },
                RotatingPerkBuff::id,
            )
    }
}

public enum class SkyMallPerkBuff(override val chatMessage: String, override val itemLore: String) : RotatingPerkBuff {
    MINING_SPEED("Gain +100${SkyBlockStat.MINING_SPEED.icon} Mining Speed.", " ■ Gain +100${SkyBlockIcons.Stats.MINING_SPEED} Mining Speed."),
    MINING_FORTUNE("Gain +50${SkyBlockStat.MINING_FORTUNE.icon} Mining Fortune.", " ■ Gain +50${SkyBlockIcons.Stats.MINING_FORTUNE} Mining Fortune."),
    MORE_POWDER("Gain +15% more Powder while mining.", " ■ Gain +15% more Powder while mining."),
    ABILITY_COOLDOWN("-20% Pickaxe Ability cooldowns.", " ■ -20% Pickaxe Ability cooldowns."),
    GOBLIN_CHANCE("10x chance to find Golden and Diamond Goblins.", " ■ 10x chance to find Golden and"),
    TITANIUM_DROPS("Gain 5x Titanium drops", " ■ Gain 5x Titanium drops.")
    ;

    override val id: String get() = name
    override val perk: String = "Sky Mall"
    override val skillTreeType: SkillTreeType<*> = SkillTreeType.Hotm
}

public enum class LotteryPerkBuff(override val chatMessage: String, override val itemLore: String) : RotatingPerkBuff {
    FIG_FORTUNE("Gain +50${SkyBlockStat.FIG_FORTUNE.icon} Fig Fortune.", " ■ Gain +50${SkyBlockIcons.Stats.FIG_FORTUNE} Fig Fortune."),
    MANGROVE_FORTUNE("Gain +50${SkyBlockStat.MANGROVE_FORTUNE.icon} Mangrove Fortune.", " ■ Gain +50${SkyBlockIcons.Stats.MANGROVE_FORTUNE} Mangrove Fortune."),
    HELIX_FORTUNE("Gain +50${SkyBlockStat.HELIX_FORTUNE.icon} Helix Fortune.", " ■ Gain +50${SkyBlockIcons.Stats.HELIX_FORTUNE} Helix Fortune."),
    SWEEP("Gain +10${SkyBlockStat.SWEEP.icon} Sweep.", " ■ Gain +10${SkyBlockIcons.Stats.SWEEP} Sweep."),
    ;

    override val id: String get() = name
    override val perk: String = "Lottery"
    override val skillTreeType: SkillTreeType<*> = SkillTreeType.Hotf
}

public enum class BeekeeperPerkBuff(override val chatMessage: String, override val itemLore: String) : RotatingPerkBuff {
    HIVE_REFILL("Honeyhives refill 20% faster.", " ■ Honeyhives refill 20% faster."),
    FASTER_CRITTERS("Trees lathered with Honeycomb attract ${SkyBlockIcons.Mobs.CRITTER} Critters 20% faster.", " ■ Trees lathered with Honeycomb"),
    DOUBLE_HONEYCOMB("Gain 2x Honeycomb from Honeyhives and Trees lathered with Honeycomb.", " ■ Gain 2x Honeycomb from Honeyhives"),
    EXTRA_CRITTERS(
        "Trees lathered with Honeycomb have a 25% chance to attract a second ${SkyBlockIcons.Mobs.CRITTER} Critter.",
        " ■ Trees lathered with Honeycomb have",
    ),
    ;

    override val id: String get() = name
    override val perk: String = "Beekeeper"
    override val skillTreeType: SkillTreeType<*> = SkillTreeType.Hotf
}
