package tech.thatgravyboat.skyblockapi.api.events.remote

//? if < 27.1 {
import net.minecraft.world.item.ItemStack
import tech.thatgravyboat.skyblockapi.api.events.base.SkyBlockEvent

@Deprecated("Use ProfileViewerEvent.MuseumOpened instead")
public data class MuseumEntry(
    val id: String,
    val stacks: List<Lazy<ItemStack>>,
)

@Deprecated("Use ProfileViewerEvent.MuseumOpened instead")
public data class SkyBlockPvMuseumOpenedEvent(
    @Suppress("DEPRECATION")
    val entries: List<MuseumEntry>,
) : SkyBlockEvent()//?}
