package tech.thatgravyboat.skyblockapi.api.area.rift

import me.owdding.ktmodules.Module
import tech.thatgravyboat.skyblockapi.api.events.base.Subscription
import tech.thatgravyboat.skyblockapi.api.events.base.predicates.OnlyIn
import tech.thatgravyboat.skyblockapi.api.events.base.predicates.OnlyWidget
import tech.thatgravyboat.skyblockapi.api.events.info.RiftTimeActionBarWidgetChangeEvent
import tech.thatgravyboat.skyblockapi.api.events.info.ScoreboardUpdateEvent
import tech.thatgravyboat.skyblockapi.api.events.info.TabWidget
import tech.thatgravyboat.skyblockapi.api.events.info.TabWidgetChangeEvent
import tech.thatgravyboat.skyblockapi.api.events.misc.DebugBuilder
import tech.thatgravyboat.skyblockapi.api.location.SkyBlockIsland
import tech.thatgravyboat.skyblockapi.api.profile.PetsAPI.isMaxLevel
import tech.thatgravyboat.skyblockapi.api.profile.PetsAPI.level
import tech.thatgravyboat.skyblockapi.api.profile.PetsAPI.pet
import tech.thatgravyboat.skyblockapi.api.profile.PetsAPI.rarity
import tech.thatgravyboat.skyblockapi.api.profile.PetsAPI.xp
import tech.thatgravyboat.skyblockapi.api.profile.PetsAPI.xpToNextLevel
import tech.thatgravyboat.skyblockapi.api.profile.currency.CurrencyAPI
import tech.thatgravyboat.skyblockapi.utils.ApiDebug
import tech.thatgravyboat.skyblockapi.utils.extentions.parseFormattedLong
import tech.thatgravyboat.skyblockapi.utils.extentions.toIntValue
import tech.thatgravyboat.skyblockapi.utils.regex.RegexGroup
import tech.thatgravyboat.skyblockapi.utils.regex.RegexUtils.anyFound
import tech.thatgravyboat.skyblockapi.utils.regex.component.anyMatch
import tech.thatgravyboat.skyblockapi.utils.regex.component.toComponentRegex
import tech.thatgravyboat.skyblockapi.utils.text.TextColor
import kotlin.time.Duration

@Module
public object RiftAPI {

    private val regexGroup = RegexGroup.TABLIST_WIDGET.group("good_to_know")

    private val visitedRiftRegex = regexGroup.create(
        "visited_rift",
        "^\\s*Visited Rift: (?<visited>\\d+) times"
    )
    private val lifetimeMotesRegex = regexGroup.create(
        "lifetime_motes",
        "^\\s*Lifetime Motes: (?<motes>[\\d,kmb]+)"
    )
    private val timecharmsRegex = regexGroup.create(
        "timecharms",
        "^\\s*Timecharms: (?<current>\\d+)/(?<max>\\d+)"
    )
    private val enigmaSoulsRegex = regexGroup.create(
        "enigma_souls",
        "^\\s*Enigma Souls: (?<current>\\d+)/(?<max>\\d+)",
    )
    private val montezumaRegex = regexGroup.create(
        "montezuma",
        "^\\s*Montezuma: (?<current>\\d+)/(?<max>\\d+)",
    )
    private val effigiesRegex = regexGroup.create(
        "effigies",
        "^Effigies: (?<e1>⧯)(?<e2>⧯)(?<e3>⧯)(?<e4>⧯)(?<e5>⧯)(?<e6>⧯)"
    ).toComponentRegex()

    public var time: Duration? = null
        private set

    public var maxTime: Duration? = null
        private set

    public val motes: Long
        get() = CurrencyAPI.motes

    public var timesVisited: Int = 0
        private set

    //? if < 27.1 {
    @Deprecated("Typo", ReplaceWith("timesVisited"))
    public val timesVisted: Int get() = timesVisited//?}

    public var lifetimeMotes: Long = 0
        private set

    public var timecharms: Pair<Int, Int> = Pair(0, 0)
        private set

    public var enigmaSouls: Pair<Int, Int> = Pair(0, 0)
        private set

    public var montezuma: Pair<Int, Int> = Pair(0, 0)
        private set

    //? if < 27.1 {
    @Deprecated("Typo", ReplaceWith("montezuma"))
    public val monetezuma: Pair<Int, Int> get() = montezuma//?}

    public val effigies: List<Effigy> = listOf(
        Effigy(150, 73, 95),
        Effigy(193, 87, 119),
        Effigy(235, 104, 147),
        Effigy(293, 90, 134),
        Effigy(262, 93, 94),
        Effigy(240, 123, 118),
    )

    //? if < 27.1 {
    @Deprecated("Typo", ReplaceWith("effigies"))
    public val effieges: List<Effigy> get() = effigies//?}

    @Subscription
    @OnlyIn(SkyBlockIsland.THE_RIFT)
    internal fun onActionBarWidgetChange(event: RiftTimeActionBarWidgetChangeEvent) {
        time = event.time
        if ((event.time ?: return) > (maxTime ?: Duration.ZERO)) {
            maxTime = event.time
        }
    }

    @Subscription
    @OnlyIn(SkyBlockIsland.THE_RIFT)
    internal fun onScoreboardChange(event: ScoreboardUpdateEvent) {
        effigiesRegex.anyMatch(event.newComponents, "e1", "e2", "e3", "e4", "e5", "e6") { [one, two, three, four, five, six] ->
            effigies[0].enabled = one.style.color?.value == TextColor.RED
            effigies[1].enabled = two.style.color?.value == TextColor.RED
            effigies[2].enabled = three.style.color?.value == TextColor.RED
            effigies[3].enabled = four.style.color?.value == TextColor.RED
            effigies[4].enabled = five.style.color?.value == TextColor.RED
            effigies[5].enabled = six.style.color?.value == TextColor.RED
        }
    }

    @Subscription
    @OnlyWidget(TabWidget.GOOD_TO_KNOW)
    @OnlyIn(SkyBlockIsland.THE_RIFT)
    internal fun onTabWidgetChange(event: TabWidgetChangeEvent) {
        visitedRiftRegex.anyFound(event.new, "visited") { [visited] ->
            timesVisited = visited.toIntValue()
        }

        lifetimeMotesRegex.anyFound(event.new, "motes") { [motes] ->
            lifetimeMotes = motes.parseFormattedLong()
        }

        timecharmsRegex.anyFound(event.new, "current", "max") { [current, max] ->
            timecharms = Pair(current.toIntValue(), max.toIntValue())
        }

        enigmaSoulsRegex.anyFound(event.new, "current", "max") { [current, max] ->
            enigmaSouls = Pair(current.toIntValue(), max.toIntValue())
        }

        montezumaRegex.anyFound(event.new, "current", "max") { [current, max] ->
            montezuma = Pair(current.toIntValue(), max.toIntValue())
        }
    }

    @ApiDebug("Rift")
    internal fun debug(builder: DebugBuilder) = with(builder) {
        fields(::time, ::maxTime, ::motes, ::timesVisited, ::lifetimeMotes, ::timecharms, ::enigmaSouls, ::montezuma, ::effigies)
    }
}
