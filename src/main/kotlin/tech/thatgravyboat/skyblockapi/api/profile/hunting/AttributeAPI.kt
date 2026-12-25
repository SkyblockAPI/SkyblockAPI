package tech.thatgravyboat.skyblockapi.api.profile.hunting

import com.google.gson.JsonObject
import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.brigadier.suggestion.SuggestionProvider
import me.owdding.ktcodecs.GenerateCodec
import me.owdding.ktmodules.Module
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource
import net.minecraft.commands.suggestions.SuggestionContext
import net.minecraft.world.item.ItemStack
import tech.thatgravyboat.repolib.api.RepoAPI
import tech.thatgravyboat.skyblockapi.api.SkyBlockAPI
import tech.thatgravyboat.skyblockapi.api.data.SkyBlockIcons
import tech.thatgravyboat.skyblockapi.api.data.SkyBlockRarity
import tech.thatgravyboat.skyblockapi.api.data.stored.AttributeStorage
import tech.thatgravyboat.skyblockapi.api.datatype.DataTypes
import tech.thatgravyboat.skyblockapi.api.events.base.Subscription
import tech.thatgravyboat.skyblockapi.api.events.base.predicates.MustBeContainer
import tech.thatgravyboat.skyblockapi.api.events.base.predicates.OnlyOnSkyBlock
import tech.thatgravyboat.skyblockapi.api.events.chat.ChatReceivedEvent
import tech.thatgravyboat.skyblockapi.api.events.misc.RegisterSkyblockApiCommandsEvent
import tech.thatgravyboat.skyblockapi.api.events.remote.ProfileViewerEvent
import tech.thatgravyboat.skyblockapi.api.events.remote.ProfileViewerRequired
import tech.thatgravyboat.skyblockapi.api.events.remote.SkyBlockPvOpenedEvent
import tech.thatgravyboat.skyblockapi.api.events.remote.SkyBlockPvRequired
import tech.thatgravyboat.skyblockapi.api.events.screen.InventoryChangeEvent
import tech.thatgravyboat.skyblockapi.api.remote.LoadedData
import tech.thatgravyboat.skyblockapi.api.remote.PvLoadingHelper
import tech.thatgravyboat.skyblockapi.api.remote.api.SkyBlockId
import tech.thatgravyboat.skyblockapi.api.repo.apis.SkyBlockAttributesRepo
import tech.thatgravyboat.skyblockapi.generated.SkyblockAPICodecs
import tech.thatgravyboat.skyblockapi.impl.debug.ItemDebugCategory
import tech.thatgravyboat.skyblockapi.impl.debug.addDebugString
import tech.thatgravyboat.skyblockapi.impl.tagkey.ItemTag
import tech.thatgravyboat.skyblockapi.utils.codecs.CodecUtils
import tech.thatgravyboat.skyblockapi.utils.codecs.IncludedCodecs
import tech.thatgravyboat.skyblockapi.utils.command.mapped
import tech.thatgravyboat.skyblockapi.utils.devutils.debugToggle
import tech.thatgravyboat.skyblockapi.utils.devutils.entries.DebugToggle
import tech.thatgravyboat.skyblockapi.utils.extentions.asInt
import tech.thatgravyboat.skyblockapi.utils.extentions.asMap
import tech.thatgravyboat.skyblockapi.utils.extentions.cleanName
import tech.thatgravyboat.skyblockapi.utils.extentions.currentInstant
import tech.thatgravyboat.skyblockapi.utils.extentions.get
import tech.thatgravyboat.skyblockapi.utils.extentions.getRawLore
import tech.thatgravyboat.skyblockapi.utils.extentions.parseFormattedInt
import tech.thatgravyboat.skyblockapi.utils.extentions.parseRomanOrArabic
import tech.thatgravyboat.skyblockapi.utils.extentions.rangeTo
import tech.thatgravyboat.skyblockapi.utils.extentions.since
import tech.thatgravyboat.skyblockapi.utils.extentions.toIntValue
import tech.thatgravyboat.skyblockapi.utils.regex.RegexGroup
import tech.thatgravyboat.skyblockapi.utils.regex.RegexUtils.anyMatch
import tech.thatgravyboat.skyblockapi.utils.regex.RegexUtils.match
import tech.thatgravyboat.skyblockapi.utils.regex.matchWhen
import tech.thatgravyboat.skyblockapi.utils.text.Text
import tech.thatgravyboat.skyblockapi.utils.text.TextBuilder.append
import tech.thatgravyboat.skyblockapi.utils.text.TextColor
import tech.thatgravyboat.skyblockapi.utils.text.TextStyle.color
import kotlin.math.max
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

//? if < 26.4 {
/*import tech.thatgravyboat.skyblockapi.utils.toOld
import tech.thatgravyboat.skyblockapi.utils.DebugToggle as OldDebugToggle
*///?}

@Module
public data object AttributeAPI : ItemDebugCategory {
    //? if < 26.4 {
    /*@Suppress("ANNOTATION_TARGETS_NON_EXISTENT_ACCESSOR")
    @get:JvmName("debugToggle")*///?}
    private val debugToggle: DebugToggle = debugToggle("attribute_api", "Adds debug information in both the hunting box and the attribute menu that shows stored data.")
    private val isDebugEnabled by debugToggle

    //? if < 26.4 {
    /*@get:JvmName("getDebugToggle")
    @Suppress("ObjectPropertyName", "DEPRECATION")
    @Deprecated("Should never have been public", level = DeprecationLevel.HIDDEN)
    public val _toggle: OldDebugToggle by lazy { debugToggle.toOld() }
    *///? }

    private val attributeRarities = SkyBlockRarity.COMMON.rangeTo(SkyBlockRarity.LEGENDARY)

    private const val FIRST_PARENT = 12
    private const val SECOND_PARENT = 14
    private const val FUSION_RESULT = 31
    private const val FUSION_RESULT_AMOUNT = 33
    private val anyFusionSlot = listOf(FIRST_PARENT, SECOND_PARENT, FUSION_RESULT, FUSION_RESULT_AMOUNT)

    //region Regex
    private val inventoryGroup = RegexGroup.INVENTORY.group("attribute")

    private val attributeMenuGroup = inventoryGroup.group("attribute_menu")
    public val attributeMenuRegex: Regex = attributeMenuGroup.create("title", "^(?:\\((?<currentPage>\\d+)/\\d+\\) )?Attribute Menu$")
    private val syphonMoreRegex = attributeMenuGroup.create("more", "^Syphon (\\d+) more to level up!")

    private val huntingBoxGroup = inventoryGroup.group("hunting_box")

    //~ if >= 26.4 'public val' -> 'internal val'
    internal val huntingBoxMenuRegex: Regex = huntingBoxGroup.create("title", "^(?:\\((?<currentPage>\\d+)/\\d+\\) )?Hunting Box$")
    private val ownedRegex = huntingBoxGroup.create("owned", "^Owned: (?<amount>[\\d,.]+) Shards?$")
    private val attributeMaxedRegex = huntingBoxGroup.create("maxed", "^Attribute Maxed!$")
    private val levelRegex = huntingBoxGroup.create("level", "[IXV0-9]+")

    private val fusionInventoryGroup = inventoryGroup.group("fusion")
    private val confirmFusionRegex = fusionInventoryGroup.create("title", "^Confirm Fusion$")
    private val fusionItemRegex = fusionInventoryGroup.create("item_title", "^Parent|Fusion Result$")

    private val chatGroup = RegexGroup.CHAT.group("attribute")

    private val trapGroup = chatGroup.group("trap")
    private val foundShardRegex = trapGroup.create(
        "caught",
        "^(?:You caught|LOOT SHARE!? You received) (?<amount>an?|x?\\d+|\\d+x?) (?<name>.*?) Shards?(?: for assisting .*| from .*)?!$",
    )

    private val fusionChatGroup = chatGroup.group("fusion")
    private val fusionObtainedRegex = fusionChatGroup.create("obtained", "FUSION! You obtained (?:an? )?(.*?)(?: (x\\d+))?!.*")
    private val fusionPureReptileRegex = fusionChatGroup.create("pure_reptile", "^PURE REPTILE You received double shards from the fusion!$")

    private val syphonGroup = chatGroup.group("syphon")
    private val syphonedRegex = syphonGroup.create("syphoned", "\\+(?<amount>\\d{1,2}) (?<name>.*?) Attribute \\(Level (?<level>\\d+)\\).*")

    private val saltGroup = chatGroup.group("salt")
    private val saltSingularRegex = saltGroup.create("singular", "(?:CHARM|SALT|NAGA) You charmed an? (?<name>.*?) and captured its Shard\\.")
    private val saltMultipleRegex =
        saltGroup.create("multiple", "(?:CHARM|SALT|NAGA) You charmed an? (?<name>.*?) and captured (?<amount>\\d+) Shards from it\\.")

    private val sentToHuntingBoxRegex = chatGroup.create("sent_to_hunting_box", "You sent (?<amount>an?|\\d+) (?<shard>.*? Shard)s? to your Hunting Box.")

    private val fishingRegex = chatGroup.create("fishing", "^${SkyBlockIcons.Stats.TREASURE_CHANCE} .*? CATCH! You caught (?:an?|an a) (?<name>.*) Shard!$")
    private val fishingMultipleRegex = chatGroup.create("fishing_multiple", "^${SkyBlockIcons.Stats.TREASURE_CHANCE} .*? CATCH! You caught (?<name>.*) Shard! x(?<amount>\\d+)$")

    private val capturedRegex = chatGroup.create(
        "capture",
        "^CAPTURE! You (?:caught an?|found) .+ and (?:gained|as a reward (?:he|she|they|it) gave you) (?<amount>an?|\\d+x) (?<name>.*?) Shard!$",
    )

    private val floorDropRegex = chatGroup.create("floor_drop.drop", "^FLOOR DROP! You found (?<name>.*?) Shards? on the ground!$")

    private val givenRegex = chatGroup.create("given", "^You have been given a (?<name>.*?)!$")

    private val bossRegex = chatGroup.create("boss", "^SHARD! Your contribution earned you the (?<name>.*?) Shard!$")
    //endregion

    private val deferredFusion = DeferredFusion()

    private val _attributeMap: MutableMap<SkyBlockId, AttributeData> get() = AttributeStorage.data ?: mutableMapOf()

    val attributeMap: Map<SkyBlockId, AttributeData> get() = _attributeMap

    val attributeLevelData: MutableMap<SkyBlockRarity, List<Int>> =
        SkyBlockAPI.getRepo("attribute_levels", CodecUtils.map(SkyblockAPICodecs.getCodec<SkyBlockRarity>(), IncludedCodecs.CUMULATIVE_INT_LIST))

    @Subscription
    @MustBeContainer
    @OnlyOnSkyBlock
    internal fun attributeMenu(event: InventoryChangeEvent) {
        if (!event.title.matches(attributeMenuRegex)) return
        if (event.isOnSides) return

        val id = event.item[DataTypes.SKYBLOCK_ID] ?: return
        val data = SkyBlockAttributesRepo.get(id.cleanId) ?: return
        val isLocked = event.item in ItemTag.HUNTING_NOT_FOUND

        val attributeData = getData(id)


        event.item.debugInfo(attributeData)

        if (isLocked) {
            attributeData.syphoned = 0
        } else {
            val level = event.item.cleanName.removePrefix(data.name()).trim().parseRomanOrArabic()
            val syphonMore = event.item.getRawLore().firstOrNull { it.matches(syphonMoreRegex) }?.replace(syphonMoreRegex, "$1").parseFormattedInt(-1)

            attributeData.calculateSyphoned(level, syphonMore)
        }
        attributeData.updated()
        AttributeStorage.save()
    }

    @Subscription
    @MustBeContainer
    @OnlyOnSkyBlock
    internal fun huntingBox(event: InventoryChangeEvent) {
        if (!event.title.matches(huntingBoxMenuRegex)) return
        if (!event.isInMainPart) return

        val id = event.item[DataTypes.SKYBLOCK_ID] ?: return
        val data = SkyBlockAttributesRepo.get(id.cleanId) ?: return

        val attributeData = getData(id)
        val rarity = attributeData.rarity ?: return

        event.item.debugInfo(attributeData)

        val rawLore = event.item.getRawLore()

        ownedRegex.anyMatch(rawLore, "amount") { [amount] ->
            val amount = amount.toIntValue()
            attributeData.owned = amount
        }

        attributeMaxedRegex.anyMatch(rawLore) {
            attributeLevelData[rarity]?.getOrNull(10)?.let { attributeData.syphoned = it }
        }
        val syphonMore = event.item.getRawLore().firstOrNull { it.matches(syphonMoreRegex) }?.replace(syphonMoreRegex, "$1").parseFormattedInt(-1)

        rawLore.find { it.startsWith(data.name()) }?.let {
            val level = it.removePrefix(data.name()).trim().substringBefore(" ")
            if (!level.matches(levelRegex)) return@let
            val actualLevel = level.parseRomanOrArabic().takeUnless { level -> level == 0 } ?: return
            attributeData.calculateSyphoned(actualLevel, syphonMore)
        }
        AttributeStorage.save()
    }

    @Subscription
    @MustBeContainer
    @OnlyOnSkyBlock
    internal fun fusionMenu(event: InventoryChangeEvent) {
        if (!event.title.matches(confirmFusionRegex)) return
        if (event.isOnSides) return
        if (event.slot.index !in anyFusionSlot) return

        when (event.slot.index) {
            FUSION_RESULT_AMOUNT -> {
                deferredFusion.output = deferredFusion.output?.let { [id, amount] -> id to max(amount, event.item.count) }
                return
            }
        }

        val shard = event.item.getRawLore().dropWhile {
            it.matches(fusionItemRegex)
        }.firstOrNull()?.removeSuffix(" NEW SHARD") ?: return
        val id = SkyBlockId.fromName(shard) ?: return

        when (event.slot.index) {
            FIRST_PARENT -> deferredFusion.first = id to event.item.count
            SECOND_PARENT -> deferredFusion.second = id to event.item.count
            FUSION_RESULT -> deferredFusion.output = id to event.item.count
        }
    }

    @Subscription
    @OnlyOnSkyBlock
    internal fun fusionComplete(event: ChatReceivedEvent.Pre) {
        if (!event.text.matches(fusionObtainedRegex)) return
        if (!deferredFusion.isComplete()) return
        deferredFusion.submit()
        deferredFusion.reset()
    }

    @Subscription
    @OnlyOnSkyBlock
    internal fun syphoned(event: ChatReceivedEvent.Pre) {
        syphonedRegex.match(event.text, "amount", "name") { [amount, name] ->
            val id = SkyBlockId.fromName(name) ?: return@match
            val amount = amount.toIntValue()
            addSyphonedAttributeAmount(id, amount)
            removeOwnedAttributeAmount(id, amount)
        }
        if (fusionPureReptileRegex.matches(event.text)) {
            deferredFusion.doubleOutput = true
        }
    }

    @Subscription
    @OnlyOnSkyBlock
    internal fun chatShardGain(event: ChatReceivedEvent.Pre) {
        matchWhen(event.text) {
            case(foundShardRegex, "amount", "name") { [amount, name] ->
                val actualAmount = if (amount.startsWith("a")) 1 else amount.filter { it.isDigit() }.toIntValue()
                addOwnedAttributeAmountFromName(name, actualAmount)
            }
            case(saltSingularRegex, "name") { [name] ->
                addOwnedAttributeAmountFromName(name)
            }
            case(saltMultipleRegex, "name", "amount") { [name, amount] ->
                addOwnedAttributeAmountFromName(name, amount)
            }
            case(sentToHuntingBoxRegex, "amount", "shard") { [amount, shard] ->
                val actualAmount = if (amount.startsWith("a")) 1 else amount.filter { it.isDigit() }.toIntValue()
                addOwnedAttributeAmountFromName(shard, actualAmount)
            }
            case(sentToHuntingBoxRegex, "amount", "shard") { [amount, shard] ->
                val actualAmount = if (amount.startsWith("a")) 1 else amount.filter { it.isDigit() }.toIntValue()
                addOwnedAttributeAmountFromName(shard, actualAmount)
            }
            case(fishingRegex, "name") { [name] ->
                addOwnedAttributeAmountFromName(name)
            }
            case(fishingMultipleRegex, "name", "amount") { [name, amount] ->
                addOwnedAttributeAmountFromName(name, amount)
            }
            case(capturedRegex, "amount", "name") { [name, amount] ->
                val actualAmount = if (amount.startsWith("a")) 1 else amount.filter { it.isDigit() }.toIntValue()
                addOwnedAttributeAmountFromName(name, actualAmount)
            }
            case(floorDropRegex, "name") { [name] ->
                addOwnedAttributeAmountFromName(name)
            }
            case(givenRegex, "name") { [name] ->
                addOwnedAttributeAmountFromName(name)
            }
            case(bossRegex, "name") { [name] ->
                addOwnedAttributeAmountFromName(name)
            }
        }
    }

    private fun getData(id: SkyBlockId) = _attributeMap.getOrPut(id) { id.toAttributeData() }

    private fun AttributeData.calculateSyphoned(level: Int, syphonMore: Int) {
        val syphoned = attributeLevelData[rarity]?.get(level) ?: return
        val nextLevelSyphoned = attributeLevelData[rarity]?.getOrNull(level + 1)

        if (syphonMore == -1 || nextLevelSyphoned == null) {
            this.syphoned = syphoned
        } else {
            this.syphoned = nextLevelSyphoned - syphonMore
        }
        this.updated()
        AttributeStorage.save()
    }

    private fun ItemStack.debugInfo(attributeData: AttributeData) {
        addDebugString { "Syphoned: ${attributeData.syphoned}" }
        addDebugString { "Level: ${attributeData.level}" }
        addDebugString { "Owned: ${attributeData.owned}" }
        addDebugString { "Rarity: ${attributeData.rarity}" }
        addDebugString { "Unlocked: ${attributeData.unlocked}" }
    }

    private fun SkyBlockId.toAttributeData() = AttributeData(
        rarity = attributeRarities.find { it.name.startsWith(this.cleanId.take(1), true) },
    )

    internal fun addOwnedAttributeAmountFromName(name: String, amount: String) = addOwnedAttributeAmountFromName(name, amount.toIntValue())
    internal fun addOwnedAttributeAmountFromName(name: String, amount: Int = 1) {
        addOwnedAttributeAmount(SkyBlockId.fromName(name) ?: return, amount)
    }

    internal fun addOwnedAttributeAmount(id: SkyBlockId, amount: Int) {
        debugToggle.message {
            Text.of("Owned ") {
                append(id.toItem().hoverName)
                if (amount >= 0) {
                    append(" +$amount") { this.color = TextColor.GREEN }
                } else {
                    append(" $amount") { this.color = TextColor.RED }
                }
            }
        }

        getData(id).apply {
            owned += amount
            updated()
        }
        AttributeStorage.save()
    }

    internal fun removeOwnedAttributeAmount(id: SkyBlockId, amount: Int) = addOwnedAttributeAmount(id, -amount)

    internal fun addSyphonedAttributeAmount(id: SkyBlockId, amount: Int) {
        debugToggle.message {
            Text.of("Syphoned ") {
                append(id.toItem().hoverName)
                if (amount >= 0) {
                    append(" +$amount") { this.color = TextColor.GREEN }
                } else {
                    append(" $amount") { this.color = TextColor.RED }
                }
            }
        }

        getData(id).apply {
            syphoned += amount
            updated()
        }
        AttributeStorage.save()
    }

    private fun resetOwnedAttributeAmounts() {
        for (key in _attributeMap.keys) {
            _attributeMap[key]?.owned = 0
        }
        AttributeStorage.save()
    }

    private fun resetSyphonedAttributeAmount() {
        for (key in _attributeMap.keys) {
            _attributeMap[key]?.syphoned = 0
        }
        AttributeStorage.save()
    }

    @Subscription
    internal fun onCommandRegister(event: RegisterSkyblockApiCommandsEvent) {
        event.command("attributes") {
            "reset *" {
                "owned" executes {
                    resetOwnedAttributeAmounts()
                    Text.sendDebug("Reset Owned Shards!")
                }

                "syphoned" executes {
                    resetSyphonedAttributeAmount()
                    Text.sendDebug("Reset Syphoned Shards!")
                }
                execute {
                    _attributeMap.clear()
                    Text.sendDebug("Reset All Shards!")

                }
            }
            "reset id"(
                StringArgumentType.string().mapped { id ->
                    if (!RepoAPI.isInitialized()) return@mapped null
                    RepoAPI.attributes().attributes().values.find { attribute ->
                        listOf(attribute.id, attribute.shardId, attribute.attributeId).any { it.equals(id, true) }
                    }
                },
                SuggestionProvider<FabricClientCommandSource> { _, builder ->
                    if (!RepoAPI.isInitialized()) return@SuggestionProvider builder.buildFuture()
                    SuggestionContext.suggest(
                        buildSet {
                            for (value in _attributeMap.keys.mapNotNull { SkyBlockAttributesRepo.get(it.cleanId) }) {
                                add(value.id.lowercase())
                                add(value.shardId.lowercase())
                                add(value.attributeId.lowercase())
                            }
                        },
                        builder,
                    )
                    return@SuggestionProvider builder.buildFuture()
                },
            ) {
                "owned" executes {
                    if (it == null) {
                        Text.sendDebug("Unknown shard!")
                        return@executes
                    }
                    getData(SkyBlockId.attribute(it.attributeId)).owned = 0
                    Text.sendDebug("Reset owned ${it.shardName} Shard!")
                }
                "syphoned" executes {
                    if (it == null) {
                        Text.sendDebug("Unknown shard!")
                        return@executes
                    }
                    getData(SkyBlockId.attribute(it.attributeId)).syphoned = 0
                    Text.sendDebug("Reset syphoned ${it.name} Attribute!")
                }
                execute {
                    if (it == null) {
                        Text.sendDebug("Unknown shard!")
                        return@execute
                    }
                    _attributeMap.remove(SkyBlockId.attribute(it.attributeId))
                    Text.sendDebug("Reset ${it.name} Attribute!")
                }
            }
        }
    }

    @OptIn(ProfileViewerRequired::class)
    @Subscription
    @OnlyOnSkyBlock
    context(event: ProfileViewerEvent.Opened)
    internal fun udpateAttributes() {
        var hasLoadedAny = false

        val owned = this._attributeMap.keys

        val used = mutableSetOf<SkyBlockId>()

        val stacks = event.member["attributes"]?.asJsonObject?.get("stacks")?.asMap { key, element ->
            key to element.asInt(0)
        } ?: emptyMap()

        stacks.forEach { [key, amount] ->
            val id = SkyBlockId.attribute(SkyBlockAttributesRepo.get(key)?.attributeId() ?: return@forEach)
            used.add(id)
            val data = getData(id)
            if (data.syphoned != amount && data.lastUpdated.since() >= 5.minutes) {
                debugToggle.message {
                    Text.of("Set syphoned from pv ") {
                        append(id.toItem().hoverName)
                        append(" +$amount") { this.color = TextColor.GREEN }
                    }
                }
                data.syphoned = amount
                data.updated()
                hasLoadedAny = true
            }
        }

        val ownedArray = event.member["shards"]?.asJsonObject?.get("owned")?.asJsonArray
        ownedArray?.filterIsInstance<JsonObject>()?.forEach {
            val type = it["type"]?.asString?.lowercase() ?: return@forEach
            val amount = it["amount_owned"].asInt(0)


            val id = SkyBlockId.attribute(SkyBlockAttributesRepo.get(type)?.attributeId() ?: return@forEach)
            used.add(id)
            val data = getData(id)
            if (data.owned != amount && data.lastUpdated.since() >= 5.minutes) {
                debugToggle.message {
                    Text.of("Set owned from pv ") {
                        append(id.toItem().hoverName)
                        append(" +$amount") { this.color = TextColor.GREEN }
                    }
                }

                data.owned = amount
                data.updated()
                hasLoadedAny = true
            }
        }

        if (hasLoadedAny || used.isNotEmpty()) {
            owned.removeAll {
                !used.contains(it)
            }

            PvLoadingHelper.markLoaded(LoadedData.ATTRIBUTES)
            AttributeStorage.save()
        }
    }

}

private data class DeferredFusion(
    var first: Pair<SkyBlockId, Int>? = null,
    var second: Pair<SkyBlockId, Int>? = null,
    var output: Pair<SkyBlockId, Int>? = null,
) {
    var doubleOutput = false

    fun isComplete() = first != null && second != null && output != null

    fun reset() {
        first = null
        second = null
        output = null
        doubleOutput = false
    }

    fun submit() {
        first?.let { [id, amount] -> AttributeAPI.removeOwnedAttributeAmount(id, amount) }
        second?.let { [id, amount] -> AttributeAPI.removeOwnedAttributeAmount(id, amount) }
        output?.let { [id, amount] -> AttributeAPI.addOwnedAttributeAmount(id, amount) }
        if (doubleOutput) {
            output?.let { [id, amount] -> AttributeAPI.addOwnedAttributeAmount(id, amount) }
        }
    }
}

@GenerateCodec
public data class AttributeData(
    var owned: Int = 0,
    var syphoned: Int = 0,
    var rarity: SkyBlockRarity?,
    var lastUpdated: Instant = Instant.DISTANT_PAST,
) {
    //~ if >= 26.4 'public' -> 'internal'
    internal fun updated() {
        lastUpdated = currentInstant()
    }

    val level: Int get() = AttributeAPI.attributeLevelData[rarity]?.indexOfLast { it <= syphoned } ?: -1
    val unlocked: Boolean get() = syphoned >= 1
}
