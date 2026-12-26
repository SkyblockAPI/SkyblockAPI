package tech.thatgravyboat.skyblockapi.api.area.isle.trophyfish

import me.owdding.ktmodules.Module
import tech.thatgravyboat.skyblockapi.api.data.stored.TrophyFishStorage
import tech.thatgravyboat.skyblockapi.api.datatype.defaults.trophy.TrophyTier
import tech.thatgravyboat.skyblockapi.api.events.base.Subscription
import tech.thatgravyboat.skyblockapi.api.events.base.predicates.OnlyIn
import tech.thatgravyboat.skyblockapi.api.events.base.predicates.OnlyOnSkyBlock
import tech.thatgravyboat.skyblockapi.api.events.chat.ChatReceivedEvent
import tech.thatgravyboat.skyblockapi.api.events.location.TrophyCaughtEvent
import tech.thatgravyboat.skyblockapi.api.events.remote.ProfileViewerEvent
import tech.thatgravyboat.skyblockapi.api.events.remote.ProfileViewerRequired
import tech.thatgravyboat.skyblockapi.api.events.remote.SkyBlockPvOpenedEvent
import tech.thatgravyboat.skyblockapi.api.events.remote.SkyBlockPvRequired
import tech.thatgravyboat.skyblockapi.api.events.screen.InventoryChangeEvent
import tech.thatgravyboat.skyblockapi.api.remote.PvLoadingHelper
import tech.thatgravyboat.skyblockapi.utils.extentions.asInt
import tech.thatgravyboat.skyblockapi.utils.extentions.asMap
import tech.thatgravyboat.skyblockapi.utils.extentions.cleanName
import tech.thatgravyboat.skyblockapi.utils.extentions.filterKeysNotNull
import tech.thatgravyboat.skyblockapi.utils.extentions.getRawLore
import tech.thatgravyboat.skyblockapi.utils.regex.RegexGroup
import tech.thatgravyboat.skyblockapi.utils.regex.RegexUtils.match
import tech.thatgravyboat.skyblockapi.utils.regex.matchWhen
import kotlin.math.max

//? if < 26.4
//import tech.thatgravyboat.skyblockapi.api.events.location.isle.TrophyFishCaughtEvent

@Module
public object TrophyFishingAPI {

    private val chatGroup = RegexGroup.CHAT.group("trophy_api")
    private val inventoryGroup = RegexGroup.INVENTORY.group("trophy_api")

    private val singleTrophyFishCaughtRegex = chatGroup.create(
        "fish_singleCaught",
        ". TROPHY FISH! You caught(?: an?)? (?<type>.+?) (?<tier>${TrophyTier.entries.joinToString("|", transform = { it.name })})!",
    )

    private val multiTrophyFishCaughtRegex = chatGroup.create(
        "fish_multiCaught",
        ". TROPHY FISH! You caught(?: an?)? (?<type>.+?) (?<tier>${TrophyTier.entries.joinToString("|", transform = { it.name })}) x(?<amount>\\d+)!",
    )

    private val trophyFishDescription = inventoryGroup.create(
        "fish_description",
        "(?<tier>Diamond|Silver|Gold|Bronze) \\S+(?: \\((?<amount>\\d+)\\))?",
    )

    @Subscription
    @OnlyIn(CRIMSON_ISLE)
    internal fun onChat(event: ChatReceivedEvent.Pre) {
        val content = event.text.trim()
        matchWhen(content) {
            case(singleTrophyFishCaughtRegex, "type", "tier") { [type, tier] ->
                val fishTier = TrophyTier.valueOf(tier)
                val type = TrophyFishType.getByDisplayName(type) ?: return@case

                TrophyFishStorage.addCaught(type, fishTier)
                //? if < 26.4
                //@Suppress("DEPRECATION") TrophyFishCaughtEvent(type, TrophyFishTier.valueOf(fishTier.name)).post()
                TrophyCaughtEvent.Fish(type, fishTier).post()
            }
            case(multiTrophyFishCaughtRegex, "type", "tier", "amount") { [type, tier, amount] ->
                val fishTier = TrophyTier.valueOf(tier)
                val type = TrophyFishType.getByDisplayName(type) ?: return@case
                val amount = amount.toIntOrNull() ?: return@case

                TrophyFishStorage.addCaught(type, fishTier)
                //? if < 26.4
                //@Suppress("DEPRECATION") TrophyFishCaughtEvent(type, TrophyFishTier.valueOf(fishTier.name), amount).post()
                TrophyCaughtEvent.Fish(type, fishTier, amount).post()
            }
        }
    }

    @Subscription
    @OnlyIn(CRIMSON_ISLE)
    internal fun onInventory(event: InventoryChangeEvent) {
        if (event.title != "Trophy Fish") return
        if (event.isInPlayerInventory) return
        if (!event.isInMainPart) return
        if (event.isSkyBlockFiller) return

        val byName = TrophyFishType.getByDisplayName(event.item.cleanName) ?: return
        val caught = mutableMapOf<TrophyTier, Int>()
        event.item.getRawLore().forEach {
            trophyFishDescription.match(it, "tier", "amount") { match ->
                val [tierName] = match
                val amount = match["amount"] ?: "0"
                val tier = TrophyTier.getByName(tierName)
                caught[tier] = amount.toInt()
            }
        }
        TrophyFishStorage.setAmounts(byName, caught)
    }

    @OptIn(ProfileViewerRequired::class)
    @Subscription
    @OnlyOnSkyBlock
    internal fun onPv(event: ProfileViewerEvent.Opened) {
        val obtained = event.member["trophy_fish"].asMap { key, value ->
            if (!value.isJsonPrimitive) null to 0
            else key to value.asInt(0)
        }.filterKeysNotNull()
        var hasLoadedAny = false

        val grouped = obtained.entries.groupBy { group -> TrophyFishType.entries.find { group.key.startsWith(it.internalName, true) } }.filterKeysNotNull()
        val unlocked = grouped.mapValues { entry ->
            val caught = getCaught(entry.key)
            entry.value.associate { value ->
                val tier = TrophyTier.entries.find { value.key.endsWith(it.name, true) }
                val previous = tier?.let(caught::get) ?: 0
                val value = value.value

                if (tier != null && value > previous) {
                    hasLoadedAny = true
                }

                tier to max(value, previous)
            }.filterKeysNotNull()
        }

        if (hasLoadedAny) {
            PvLoadingHelper.markLoaded(TROPHY_FISH)
        }
        unlocked.forEach(TrophyFishStorage::setAmounts)
    }

    //? if < 26.4 {
    /*@Deprecated("Binary compatibility", level = DeprecationLevel.HIDDEN)
    @Suppress("DEPRECATION")
    public fun getCaught(type: TrophyFishType): Map<TrophyFishTier, Int> {
        return TrophyFishStorage.getCaught(type).map { TrophyFishTier.valueOf(it.key.name) to it.value }.toMap()
    }

    @JvmName("getCaughtTiers")*///?}
    public fun getCaught(type: TrophyFishType): Map<TrophyTier, Int> {
        return TrophyFishStorage.getCaught(type)
    }
}
