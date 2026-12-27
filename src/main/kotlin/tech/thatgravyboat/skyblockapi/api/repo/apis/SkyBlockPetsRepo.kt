package tech.thatgravyboat.skyblockapi.api.repo.apis

import com.google.gson.JsonParser
import com.mojang.brigadier.arguments.IntegerArgumentType
import com.mojang.brigadier.arguments.StringArgumentType
import me.owdding.ktmodules.Module
import net.minecraft.core.component.DataComponents
import tech.thatgravyboat.repolib.api.PetsAPI
import tech.thatgravyboat.repolib.api.RepoAPI
import tech.thatgravyboat.skyblockapi.api.data.SkyBlockRarity
import tech.thatgravyboat.skyblockapi.api.datatype.defaults.LoreDataTypes
import tech.thatgravyboat.skyblockapi.api.remote.api.SimpleItemAPI
import tech.thatgravyboat.skyblockapi.api.repo.LazyItemStack
import tech.thatgravyboat.skyblockapi.api.repo.apis.SkyBlockPetsRepo.Query
import tech.thatgravyboat.skyblockapi.utils.command.EnumArgument
import tech.thatgravyboat.skyblockapi.utils.extentions.nextCycling
import tech.thatgravyboat.skyblockapi.utils.text.Text
import tech.thatgravyboat.skyblockapi.utils.text.TextColor
import tech.thatgravyboat.skyblockapi.utils.text.TextStyle.italic
import java.text.DecimalFormat

private val schema: RepoItemQuerySchema<Query>.() -> Unit = {
    field("id", StringArgumentType.string(), Query::id) { suggestions ->
        if (!RepoAPI.isInitialized()) return@field
        RepoAPI.pets().pets().keys.forEach(suggestions)
    }
    optionalField("level", IntegerArgumentType.integer(1), Query::level)
    optionalField("rarity", EnumArgument.create(SkyBlockRarity::class.java), Query::rarity)
    optionalField("skin", StringArgumentType.string(), Query::skin) { suggestions ->
        SimpleItemAPI.getAllIds().filter { it.isItem && it.cleanId.startsWith("pet_skin_") }.map { it.cleanId.lowercase() }.forEach {
            suggestions(it)
            suggestions(it.removePrefix("pet_skin_"))
        }
    }
    optionalField("heldItem", StringArgumentType.string(), Query::heldItem)
    flag("showStatBounds", Query::showStatBounds)
}

@Module
public object SkyBlockPetsRepo : RepoItemCacheAsQuery<Query>("Pets", ::Query, schema) {

    private val repo get() = RepoAPI.pets()
    private val loreFormatter = DecimalFormat("0.####")
    private val variablePattern = Regex("\\{([a-zA-Z0-9_]+)}")

    override fun create(key: Query): LazyItemStack? {
        val data = repo.getPet(key.id) ?: return null
        val rarity = if (key.heldItem == "PET_ITEM_TIER_BOOST") key.rarity.nextCycling() else key.rarity
        val pet = data.tiers()[rarity.name] ?: (if (rarity != key.rarity) data.tiers()[key.rarity.name] else null) ?: return null

        val itemString = pet.item.toString().replace(variablePattern) { match ->
            val variable = match.groupValues[1]
            if (variable == "LVL") {
                if (key.showStatBounds) "${1 + pet.variablesOffset}➡${key.level}"
                else key.level.toString()
            } else if (pet.variables.containsKey(variable)) {
                if (key.showStatBounds) {
                    val levelOneStat = pet.getStat(variable, 1 + pet.variablesOffset, key.heldItem)
                    val maxLevelStat = pet.getStat(variable, key.level, key.heldItem)
                    "${loreFormatter.format(levelOneStat)}➡${loreFormatter.format(maxLevelStat)}"
                } else {
                    val stat = pet.getStat(variable, key.level, key.heldItem)
                    loreFormatter.format(stat)
                }
            } else {
                match.value
            }
        }

        var baseItem = JsonParser.parseString(itemString).asJsonObject.let(::LazyItemStack) ?: return null

        val skin = key.skin
        if (skin != null) {
            val skin = SkyBlockItemsRepo.getLazyItemStack("PET_SKIN_${skin.removePrefix("PET_SKIN_")}")
            val skinRarity = skin?.let { LoreDataTypes.getRarityLine(it[DataComponents.LORE]) }?.second

            val newName = Text.join(
                baseItem[DataComponents.CUSTOM_NAME] ?: Text.of(""),
                Text.of(" ✦", skinRarity?.color ?: TextColor.LIGHT_PURPLE),
            ) {
                this.italic = false
            }

            baseItem = baseItem.withComponents {
                this[DataComponents.CUSTOM_NAME] = newName
                skin?.get(DataComponents.PROFILE)?.let { this[DataComponents.PROFILE] = it }
            }
        }

        return baseItem
    }

    public fun get(id: String): PetsAPI.Data? = ifInitialized { this.repo.getPet(id) }

    public data class Query(
        var id: String = "",
        var rarity: SkyBlockRarity = SkyBlockRarity.COMMON,
        var level: Int = 100,
        var skin: String? = null,
        var heldItem: String? = null,
        var showStatBounds: Boolean = false,
    ) {
        public constructor(id: String = "", rarity: SkyBlockRarity = SkyBlockRarity.COMMON, level: Int = 100, skin: String? = null, heldItem: String? = null): this(id, rarity, level, skin, heldItem, false)

        public fun create(): LazyItemStack? = create(this)
    }
}
