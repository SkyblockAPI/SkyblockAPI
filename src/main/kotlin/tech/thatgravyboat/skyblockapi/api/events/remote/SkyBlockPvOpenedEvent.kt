package tech.thatgravyboat.skyblockapi.api.events.remote

//? if < 27.1 {
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import org.intellij.lang.annotations.Language
import tech.thatgravyboat.skyblockapi.api.events.base.SkyBlockEvent
import tech.thatgravyboat.skyblockapi.helpers.McPlayer
import tech.thatgravyboat.skyblockapi.utils.extentions.toDashlessString
import tech.thatgravyboat.skyblockapi.utils.json.getPath

@Deprecated("Use ProfileViewerEvent.Opened instead")
public data class SkyBlockPvOpenedEvent(val profileData: JsonObject) : SkyBlockEvent() {
    val member: JsonObject = profileData.getPath("members.${McPlayer.uuid.toDashlessString()}")?.asJsonObject!!

    public fun getPath(@Language("JSONPATH") path: String): JsonElement? = profileData.getPath(path)
    public fun getProfilePath(@Language("JSONPath") path: String): JsonElement? = member.getPath(path)
}

@RequiresOptIn(
    message = """
        This event only gets fired when SkyBlockPv is actually installed.
        It should serve as a fallback for data fetching and not as a replacement.
    """,
    level = RequiresOptIn.Level.WARNING,
)
@Retention(AnnotationRetention.BINARY)
@Target(AnnotationTarget.CLASS)
@Deprecated("Use ProfileViewerEvent instead")
public annotation class SkyBlockPvRequired//?}
