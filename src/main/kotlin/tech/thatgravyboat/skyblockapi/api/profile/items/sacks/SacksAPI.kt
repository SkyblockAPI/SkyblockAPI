package tech.thatgravyboat.skyblockapi.api.profile.items.sacks

import com.google.common.cache.Cache
import com.google.common.cache.CacheBuilder
import com.google.gson.JsonObject
import me.owdding.ktmodules.Module
import net.minecraft.world.item.ItemStack
import tech.thatgravyboat.skyblockapi.api.data.stored.SacksStorage
import tech.thatgravyboat.skyblockapi.api.datatype.DataTypes
import tech.thatgravyboat.skyblockapi.api.datatype.getData
import tech.thatgravyboat.skyblockapi.api.events.base.Subscription
import tech.thatgravyboat.skyblockapi.api.events.base.predicates.OnlyOnSkyBlock
import tech.thatgravyboat.skyblockapi.api.events.chat.ChatReceivedEvent
import tech.thatgravyboat.skyblockapi.api.events.hypixel.ChangedSackItem
import tech.thatgravyboat.skyblockapi.api.events.hypixel.SacksChangeEvent
import tech.thatgravyboat.skyblockapi.api.events.hypixel.ServerChangeEvent
import tech.thatgravyboat.skyblockapi.api.events.location.ServerDisconnectEvent
import tech.thatgravyboat.skyblockapi.api.events.misc.RegisterCommandsEvent.Companion.argument
import tech.thatgravyboat.skyblockapi.api.events.misc.RegisterSkyblockApiCommandsEvent
import tech.thatgravyboat.skyblockapi.api.events.remote.ProfileViewerEvent
import tech.thatgravyboat.skyblockapi.api.events.remote.ProfileViewerRequired
import tech.thatgravyboat.skyblockapi.api.events.remote.SkyBlockPvOpenedEvent
import tech.thatgravyboat.skyblockapi.api.events.remote.SkyBlockPvRequired
import tech.thatgravyboat.skyblockapi.api.events.screen.InventoryChangeEvent
import tech.thatgravyboat.skyblockapi.api.remote.LoadedData
import tech.thatgravyboat.skyblockapi.api.remote.PvLoadingHelper
import tech.thatgravyboat.skyblockapi.api.remote.api.SimpleItemAPI
import tech.thatgravyboat.skyblockapi.api.remote.api.SkyBlockId
import tech.thatgravyboat.skyblockapi.api.remote.api.SkyBlockId.Companion.getSkyBlockId
import tech.thatgravyboat.skyblockapi.helpers.McClient
import tech.thatgravyboat.skyblockapi.impl.suggestion.IterableSuggestionProvider
import tech.thatgravyboat.skyblockapi.utils.command.SkyBlockIdArgument
import tech.thatgravyboat.skyblockapi.utils.extentions.asInt
import tech.thatgravyboat.skyblockapi.utils.extentions.filterContainerItems
import tech.thatgravyboat.skyblockapi.utils.extentions.getRawLore
import tech.thatgravyboat.skyblockapi.utils.extentions.since
import tech.thatgravyboat.skyblockapi.utils.extentions.toIntValue
import tech.thatgravyboat.skyblockapi.utils.json.getPath
import tech.thatgravyboat.skyblockapi.utils.regex.RegexGroup
import tech.thatgravyboat.skyblockapi.utils.regex.RegexUtils.anyMatch
import tech.thatgravyboat.skyblockapi.utils.regex.RegexUtils.findOrNull
import tech.thatgravyboat.skyblockapi.utils.regex.component.ComponentRegex
import tech.thatgravyboat.skyblockapi.utils.regex.component.match
import tech.thatgravyboat.skyblockapi.utils.regex.component.toComponentRegex
import tech.thatgravyboat.skyblockapi.utils.text.Text
import tech.thatgravyboat.skyblockapi.utils.text.TextProperties.stripped
import tech.thatgravyboat.skyblockapi.utils.text.TextStyle.hover
import tech.thatgravyboat.skyblockapi.utils.text.TextUtils.splitLines
import kotlin.time.Duration.Companion.seconds
import kotlin.time.toJavaDuration

@Module
public object SacksAPI {
    // [Sacks] +14 items. (Last 5s.)
    // [Sacks] -38 items. (Last 5s.)
    // [Sacks] +38 items, -1 item. (Last 8s.)
    public val sackMessageRegex: ComponentRegex = RegexGroup.CHAT.create(
        "sackapi.message",
        "\\[Sacks] (?:(?<gained>\\+[\\d.,]+) items?,?)?\\s*(?:(?<lost>-[\\d.,]+) items?)?\\.\\s*\\(.*",
    ).toComponentRegex()
    public val addedItemsRegex: Regex = RegexGroup.CHAT.create("sackapi.changed", " {2}(?<amount>[+-][\\d.,]+) (?<item>.+) \\(")
    public val sackTitleRegex: Regex = RegexGroup.INVENTORY.create("sackapi.title", ".* Sack")
    public val sackOfSacksTitleRegex: Regex = RegexGroup.INVENTORY.create("sackapi.sack_of_sacks.title", "Sack of Sacks")
    public val sackAmountRegex: Regex = RegexGroup.INVENTORY.create("sackapi.amount", "Stored: (?<amount>[\\d,.]+)/.*")

    //? if < 26.4 {
    /*@Deprecated(
        "Use the skyblock id method instead!",
        ReplaceWith(
            "SacksStorage.items.mapKeys { (key, _) -> key.skyblockId }",
            "tech.thatgravyboat.skyblockapi.api.data.stored.SacksStorage"
        ),
    )
    public val sackItems: Map<String, Int> get() = SacksStorage.counts.mapKeys { it.key.skyblockId }*///? }

    public val items: Map<SkyBlockId, Int> get() = SacksStorage.counts
    public val ownedSacks: List<ItemStack> get() = SacksStorage.ownedSacks
    public val ownedSackIds: List<SkyBlockId> get() = SacksStorage.ownedSacks.mapNotNull { it.getSkyBlockId() }

    // Diff of updates gotten from recent sacks inventory
    private val recentUpdates: Cache<SkyBlockId, Int> = CacheBuilder.newBuilder()
        .expireAfterWrite(30.seconds.toJavaDuration())
        .build()

    @Subscription
    @OnlyOnSkyBlock
    internal fun onChat(event: ChatReceivedEvent.Pre) {
        sackMessageRegex.match(event.component) {
            val gainedHoverComponents = it["gained"]?.hover?.splitLines().orEmpty()
            val lostHoverComponents = it["lost"]?.hover?.splitLines().orEmpty()
            val hoverComponents = gainedHoverComponents + lostHoverComponents

            val changedItems = hoverComponents.mapNotNull { component ->
                addedItemsRegex.findOrNull(component.stripped, "amount", "item") { [amount, item] ->
                    val id = SimpleItemAPI.findIdByName(item) ?: return@findOrNull null
                    return@findOrNull id to amount.replace("+", "").toIntValue()
                }
            }

            for ([item, amount] in changedItems) {
                var realDiff = amount
                val recentUpdate = recentUpdates.getIfPresent(item)
                if (recentUpdate != null) {
                    realDiff -= recentUpdate
                }
                if (realDiff == 0) continue
                SacksStorage.updateItemValue(item, realDiff)
            }

            recentUpdates.invalidateAll()
            SacksChangeEvent(
                changedItems.map { [item, amount] ->
                    ChangedSackItem(
                        //? if < 26.4
                        //item.skyblockId,
                        amount,
                        item,
                    )
                },
            ).post()
        }
    }

    @Subscription(ServerChangeEvent::class, ServerDisconnectEvent::class)
    private fun onServerChange() = recentUpdates.invalidateAll()

    @Subscription
    @OnlyOnSkyBlock
    internal fun onSackInventoryUpdate(event: InventoryChangeEvent) {
        if (event.isInPlayerInventory) return
        if (!sackTitleRegex.matches(event.title)) return
        val item = event.item
        val id = event.item.getData(DataTypes.SKYBLOCK_ID)?.asRoot() ?: return

        when (event.title) {
            "Gemstones Sack" -> {
                handleGemstones(item, id)
                return
            }

            "Runes Sack" -> return // No one cares about you
        }

        sackAmountRegex.anyMatch(item.getRawLore(), "amount") { [amount] ->
            updateItem(id, amount.toIntValue())
        }
    }

    @Subscription
    @OnlyOnSkyBlock
    internal fun onSackOfSacksInventoryUpdate(event: InventoryChangeEvent) {
        if (event.isInPlayerInventory) return
        if (!sackOfSacksTitleRegex.matches(event.title)) return
        SacksStorage.setOwnedSacks(event.inventory.filterContainerItems().filterNot { it.getSkyBlockId() == null })
    }

    @OptIn(ProfileViewerRequired::class)
    @Subscription
    @OnlyOnSkyBlock
    private fun ProfileViewerEvent.Opened.updateSacks() {
        val sacks = member.getPath("inventory.sacks_counts") as? JsonObject ?: return

        (sacks.keySet().map(SkyBlockId::item) + SacksStorage.counts.keys).forEach { itemId ->
            val amount = sacks.get(itemId.skyblockId)?.asInt(0)?.coerceAtLeast(0) ?: 0

            if (amount == (SacksStorage.counts[itemId] ?: 0)) {
                return@forEach
            }
            val isInvalid = SacksStorage.timestamps[itemId]?.since()?.let { it < PvLoadingHelper.timeToLive } == true
            if (isInvalid) {
                return@forEach
            }

            SacksStorage.updateItem(itemId, amount)
            PvLoadingHelper.markLoaded(LoadedData.SACKS)
        }
    }

    private fun updateItem(id: SkyBlockId, amount: Int) {
        val old = SacksStorage.updateItem(id, amount)
        val diff = amount - old
        if (diff == 0) return
        val current = recentUpdates.getIfPresent(id) ?: 0
        recentUpdates.put(id, current + diff)
    }

    private fun handleGemstones(item: ItemStack, id: SkyBlockId) {
        listOf("Rough", "Flawed", "Fine").forEach { name ->
            Regex(" $name: (?<amount>[\\d,.]+) .*").anyMatch(item.getRawLore(), "amount") { [amount] ->
                val actualId = id.skyblockId.replace("ROUGH", name.uppercase())
                updateItem(SkyBlockId.item(actualId), amount.toIntValue())
            }
        }
    }

    @Subscription
    internal fun onRegisterCommands(event: RegisterSkyblockApiCommandsEvent) {
        event.register("sacks") {
            then("ownedSacks") {
                thenCallback("clear") {
                    SacksStorage.clearOwnedSacks()
                    Text.sendDebug("Cleared all owned sack.")
                }
                thenCallback("copy") {
                    McClient.clipboard = ownedSackIds.joinToString(", ")
                    Text.sendDebug("Copied owned sacks to clipboard.")
                }
            }

            thenCallback("id id", SkyBlockIdArgument(), IterableSuggestionProvider(items.keys)) {
                val id = argument<SkyBlockId>("id")
                val amount = items[id] ?: run {
                    Text.sendDebug("This item isn't in sacks!")
                    return@thenCallback
                }
                Text.sendDebug("You have $amount of item $id")
            }
            thenCallback("remove id", SkyBlockIdArgument(), IterableSuggestionProvider(items.keys)) {
                val id = argument<SkyBlockId>("id")
                SacksStorage.updateItem(id, 0)
                Text.sendDebug("Reset $id to 0.")
            }
            thenCallback("clear") {
                SacksStorage.clear()
                Text.sendDebug("Cleared all sack items.")
            }
        }
    }
}
