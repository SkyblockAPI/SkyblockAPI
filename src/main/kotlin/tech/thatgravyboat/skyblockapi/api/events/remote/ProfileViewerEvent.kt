package tech.thatgravyboat.skyblockapi.api.events.remote

import com.google.gson.JsonElement
import com.google.gson.JsonObject
import net.minecraft.world.item.ItemStack
import org.intellij.lang.annotations.Language
import tech.thatgravyboat.skyblockapi.api.events.base.SkyBlockEvent
import tech.thatgravyboat.skyblockapi.helpers.McPlayer
import tech.thatgravyboat.skyblockapi.utils.extentions.toDashlessString
import tech.thatgravyboat.skyblockapi.utils.json.getPath

/**
 * This event is fired when the user opens the SkyBlockPv/Skyblocker viewer on their own profile.
 *
 * @param modId The ModId of what Viewer was opened, e.g. `skyblocker` or `skyblockpv`
 * @param reason The reason for the event posting
 */
@ProfileViewerRequired
public sealed class ProfileViewerEvent(public val modId: String, public val reason: Reason) : SkyBlockEvent() {
    /**
     * @param profileData The profile response from the currently selected profile.
     */
    public class Opened(public val profileData: JsonObject, modId: String, reason: Reason) : ProfileViewerEvent(modId, reason) {
        /** member data of the McPlayer in the currently selected profile */
        public val member: JsonObject = profileData.getPath("members.${McPlayer.uuid.toDashlessString()}")?.asJsonObject!!

        public fun getPath(@Language("JSONPATH") path: String): JsonElement? = profileData.getPath(path)
        public fun getProfilePath(@Language("JSONPath") path: String): JsonElement? = member.getPath(path)
    }

    public class MuseumOpened(public val entries: List<MuseumEntry>, modId: String, reason: Reason) : ProfileViewerEvent(modId, reason)


    public data class MuseumEntry(
        val id: String,
        val stacks: List<Lazy<ItemStack>>,
    )

    public enum class Reason {
        OPEN,
        BACKGROUND_SYNC,
        OTHER,
    }
}


@RequiresOptIn(
    message = """
        This event only gets fired SkyBlockPv/SkyBlocker is actually installed and used.
        It should serve as a fallback for data fetching and not as a replacement.
    """,
    level = RequiresOptIn.Level.WARNING,
)
@Retention(AnnotationRetention.BINARY)
@Target(AnnotationTarget.CLASS)
public annotation class ProfileViewerRequired
