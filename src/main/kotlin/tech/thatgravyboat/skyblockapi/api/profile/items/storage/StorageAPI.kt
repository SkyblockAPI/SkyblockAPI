package tech.thatgravyboat.skyblockapi.api.profile.items.storage

import com.google.gson.JsonObject
import me.owdding.ktmodules.Module
import net.minecraft.world.item.ItemStack
import tech.thatgravyboat.skyblockapi.api.data.stored.PlayerStorageStorage
import tech.thatgravyboat.skyblockapi.api.events.base.Subscription
import tech.thatgravyboat.skyblockapi.api.events.base.predicates.OnlyOnSkyBlock
import tech.thatgravyboat.skyblockapi.api.events.remote.ProfileViewerEvent
import tech.thatgravyboat.skyblockapi.api.events.remote.ProfileViewerRequired
import tech.thatgravyboat.skyblockapi.api.events.remote.SkyBlockPvOpenedEvent
import tech.thatgravyboat.skyblockapi.api.events.remote.SkyBlockPvRequired
import tech.thatgravyboat.skyblockapi.api.events.screen.ContainerInitializedEvent
import tech.thatgravyboat.skyblockapi.api.events.screen.InventoryChangeEvent
import tech.thatgravyboat.skyblockapi.api.remote.LoadedData
import tech.thatgravyboat.skyblockapi.api.remote.PvLoadingHelper
import tech.thatgravyboat.skyblockapi.api.remote.hypixel.parseInvData
import tech.thatgravyboat.skyblockapi.helpers.McScreen
import tech.thatgravyboat.skyblockapi.utils.extentions.since
import tech.thatgravyboat.skyblockapi.utils.extentions.toIntValue
import tech.thatgravyboat.skyblockapi.utils.json.getPath
import tech.thatgravyboat.skyblockapi.utils.regex.RegexGroup
import tech.thatgravyboat.skyblockapi.utils.regex.RegexUtils.match

@Module
public object StorageAPI {

    private val inventoryGroup = RegexGroup.INVENTORY.group("storage")

    private val enderchestRegex = inventoryGroup.create("enderchest", "Ender Chest \\((?<page>\\d+)/\\d+\\)")
    private val backpackRegex = inventoryGroup.create("backpack", ".* Backpack (?:✦ )?\\(Slot #(?<page>\\d+)\\)")
    private val riftStorageRegex = inventoryGroup.create("rift", "Rift Storage(?: \\((?<page>\\d+)/\\d+\\))?")


    /**
     * Note: The index of the storage are stored in the PlayerStorageInstance and the index in the list is not representative of the page.
     */
    public val enderchests: List<PlayerStorageInstance> get(): List<PlayerStorageInstance> = PlayerStorageStorage.enderchests

    /**
     * Note: The index of the storage are stored in the PlayerStorageInstance and the index in the list is not representative of the page.
     */
    public val backpacks: List<PlayerStorageInstance> get(): List<PlayerStorageInstance> = PlayerStorageStorage.backpacks

    /**
     * Note: The index of the storage are stored in the PlayerStorageInstance and the index in the list is not representative of the page.
     */
    public val riftStorage: List<PlayerStorageInstance> get(): List<PlayerStorageInstance> = PlayerStorageStorage.riftStorage

    @Subscription
    internal fun onInventoryLoad(event: ContainerInitializedEvent) {
        val size = McScreen.asMenu?.menu?.slots?.size?.let { it - 36 } ?: return
        enderchestRegex.match(event.title, "page") { [page] ->
            val pageId = page.toIntValue().takeIf { it > 0 } ?: return@match
            val items = event.itemStacks.take(size).drop(9)
            PlayerStorageStorage.setEnderchest(PlayerStorageInstance(pageId - 1, items.toMutableList()))
        }

        backpackRegex.match(event.title, "page") { [page] ->
            val pageId = page.toIntValue().takeIf { it > 0 } ?: return@match
            val items = event.itemStacks.take(size).drop(9)
            PlayerStorageStorage.setBackpack(PlayerStorageInstance(pageId - 1, items.toMutableList()))
        }

        riftStorageRegex.match(event.title) { matcher ->
            val page = matcher["page"]?.toIntValue() ?: 1
            val pageId = page.takeIf { it > 0 } ?: return@match
            val items = event.itemStacks.take(size).drop(9)
            PlayerStorageStorage.setRiftStorage(PlayerStorageInstance(pageId - 1, items.toMutableList()))
        }
    }

    @Subscription
    internal fun onInventoryChange(event: InventoryChangeEvent) {
        if (event.isInPlayerInventory) return
        if (event.isInTopRow) return
        val index = event.slot.index

        enderchestRegex.match(event.title, "page") { [page] ->
            val pageId = page.toIntValue().takeIf { it > 0 } ?: return@match
            val instance = PlayerStorageStorage.enderchests.find { it.index == pageId - 1 } ?: return@match
            instance.items.setAt(index - 9, event.item)
            PlayerStorageStorage.setEnderchest(instance)
        }

        backpackRegex.match(event.title, "page") { [page] ->
            val pageId = page.toIntValue().takeIf { it > 0 } ?: return@match
            val instance = PlayerStorageStorage.backpacks.find { it.index == pageId - 1 } ?: return@match
            instance.items.setAt(index - 9, event.item)
            PlayerStorageStorage.setBackpack(instance)
        }

        riftStorageRegex.match(event.title) { matcher ->
            val page = matcher["page"]?.toIntValue() ?: 1
            val pageId = page.takeIf { it > 0 } ?: return@match
            val instance = PlayerStorageStorage.riftStorage.find { it.index == pageId - 1 } ?: return@match
            instance.items.setAt(index - 9, event.item)
            PlayerStorageStorage.setRiftStorage(instance)
        }
    }

    @OptIn(ProfileViewerRequired::class)
    @Subscription
    @OnlyOnSkyBlock
    private fun ProfileViewerEvent.Opened.parseEnderChest() {
        val rawEnderchestData = member.getPath("inventory.ender_chest_contents") as? JsonObject ?: return
        val enderchestData = rawEnderchestData.parseInvData().takeUnless { it.isEmpty() } ?: return
        val enderchest = enderchestData.chunked(45)

        enderchest.forEachIndexed { index, items ->
            val lastUpdate = enderchests.find { it.index == index }?.lastUpdated
            val isInvalid = lastUpdate?.since()?.let { it < PvLoadingHelper.timeToLive } == true
            if (isInvalid) {
                return@forEachIndexed
            }

            PvLoadingHelper.markLoaded(LoadedData.ENDERCHEST)
            PlayerStorageStorage.setEnderchest(PlayerStorageInstance(index, items.toMutableList()))
        }
    }

    @OptIn(ProfileViewerRequired::class)
    @Subscription
    @OnlyOnSkyBlock
    private fun ProfileViewerEvent.Opened.parseBackPacks() {
        val rawBackPackData = member.getPath("inventory.backpack_contents") as? JsonObject ?: return
        rawBackPackData.entrySet().forEach { [index, json] ->
            val index = index.toIntValue()
            val lastUpdate = backpacks.find { it.index == index }?.lastUpdated
            val isInvalid = lastUpdate?.since()?.let { it < PvLoadingHelper.timeToLive } == true
            if (isInvalid) {
                return@forEach
            }
            val data = (json as? JsonObject)?.parseInvData() ?: return@forEach

            PvLoadingHelper.markLoaded(LoadedData.BACKPACK)
            PlayerStorageStorage.setBackpack(PlayerStorageInstance(index, data.toMutableList()))
        }
    }

    private fun MutableList<ItemStack>.setAt(index: Int, item: ItemStack) {
        if (index < size) {
            this[index] = item
        } else {
            while (size <= index + 1) {
                add(ItemStack.EMPTY)
            }
            this[index] = item
        }
    }
}
