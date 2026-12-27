package tech.thatgravyboat.skyblockapi.api.remote

import me.owdding.ktmodules.Module
import net.minecraft.network.chat.MutableComponent
import tech.thatgravyboat.skyblockapi.api.SkyBlockAPI
import tech.thatgravyboat.skyblockapi.api.events.base.Subscription
import tech.thatgravyboat.skyblockapi.api.events.base.Subscription.Companion.LOWEST
import tech.thatgravyboat.skyblockapi.api.events.remote.ProfileViewerEvent
import tech.thatgravyboat.skyblockapi.api.events.remote.ProfileViewerRequired
import tech.thatgravyboat.skyblockapi.helpers.McClient
import tech.thatgravyboat.skyblockapi.utils.builders.TooltipBuilder
import tech.thatgravyboat.skyblockapi.utils.text.Text
import tech.thatgravyboat.skyblockapi.utils.text.TextBuilder.append
import tech.thatgravyboat.skyblockapi.utils.text.TextColor
import tech.thatgravyboat.skyblockapi.utils.text.TextStyle.color
import tech.thatgravyboat.skyblockapi.utils.text.TextStyle.hover
import kotlin.time.Duration.Companion.minutes

@Module
@OptIn(ProfileViewerRequired::class)
internal object PvLoadingHelper {

    val timeToLive = 10.minutes

    private val list: MutableSet<LoadedData> = mutableSetOf()

    fun markLoaded(data: LoadedData) = list.add(data)

    @Subscription(priority = LOWEST)
    private fun postPvLoad(event: ProfileViewerEvent.Opened) = McClient.runNextTick { sendAndReset(event.modId, event.reason) }

    @Subscription(priority = LOWEST)
    private fun postMuseumLoad(event: ProfileViewerEvent.MuseumOpened) = McClient.runNextTick { sendAndReset(event.modId, event.reason) }

    private fun sendAndReset(modId: String, reason: ProfileViewerEvent.Reason) {
        if (list.isEmpty()) return

        if (reason == ProfileViewerEvent.Reason.BACKGROUND_SYNC) return SkyBlockAPI.logger.info("Loaded $list from $modId!")

        Text.sendDebug("Loaded some data from pv! ") {
            append("(hover)") {
                this.color = TextColor.GRAY
            }
            this.hover = TooltipBuilder.multiline {
                add("The following data was loaded from $modId:") {
                    this.color = TextColor.GRAY
                }
                list.forEach { data ->
                    add("- ${data.text}", TextColor.GRAY)
                }
            }
        }
        list.clear()
    }
}

internal enum class LoadedData(val text: String) {
    TROPHY_FISH("Trophy Fish Data"),
    SLAYER("Slayer Progress"),
    ENDERCHEST("Storage (Ender Chest)"),
    BACKPACK("Storage (Backpack)"),
    SACKS("Sacks"),
    MUSEUM("Museum"),
    ATTRIBUTES("Attributes"),
    PROFILE_DATA("Profile Data"),
}
