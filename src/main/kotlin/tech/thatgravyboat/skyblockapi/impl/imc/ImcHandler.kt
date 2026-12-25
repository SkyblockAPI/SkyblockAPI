@file:Suppress("DEPRECATION")
package tech.thatgravyboat.skyblockapi.impl.imc

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import me.owdding.ktmodules.Module
import net.fabricmc.loader.api.FabricLoader
import tech.thatgravyboat.skyblockapi.api.events.base.Subscription
import tech.thatgravyboat.skyblockapi.api.events.remote.ProfileViewerEvent
import tech.thatgravyboat.skyblockapi.api.events.remote.ProfileViewerRequired
import tech.thatgravyboat.skyblockapi.api.events.remote.SkyBlockPvOpenedEvent
import tech.thatgravyboat.skyblockapi.api.profile.profile.ProfileAPI
import tech.thatgravyboat.skyblockapi.helpers.McPlayer
import tech.thatgravyboat.skyblockapi.utils.Logger
import java.util.UUID
import java.util.function.Consumer
import kotlin.uuid.Uuid
import kotlin.uuid.toJavaUuid

@Module
@Suppress("UNCHECKED_CAST")
@OptIn(ProfileViewerRequired::class)
public object ImcHandler {

    // Specific active Profile
    //? if < 27.1
    private val PV_PROFILE = registerChannel<JsonObject>("pv-profile")

    // Specific active Profile, ModId, Reason/Context
    private val PV_PROFILE_V2 = registerChannel<JsonObject, String, String>("pv-profile/v2")

    //? if < 27.1 {
    @Subscription
    private fun SkyBlockPvOpenedEvent.onPv() = PV_PROFILE.invoke(this.profileData)//?}

    @Subscription
    private fun ProfileViewerEvent.Opened.onPv2() = PV_PROFILE_V2.invoke(this.profileData, this.modId, this.reason.name)


    @JvmStatic
    @JvmName("onSkyblockerPvOpened")
    internal fun onSkyblockerPvOpened(uuid: String, response: JsonObject?, reason: ProfileViewerEvent.Reason) {
        runCatching {
            if (response == null) return
            if (Uuid.parse(uuid).toJavaUuid() != McPlayer.uuid) return
            if (!ProfileAPI.isLoaded) return

            val profileData = when {
                response.get("profiles") is JsonArray -> {
                    response.getAsJsonArray("profiles").find {
                        it.asJsonObject.get("profile_id").asString == ProfileAPI.profileId?.toString()
                    }?.asJsonObject ?: return
                }

                response.get("members") is JsonObject -> response
                else -> return@runCatching
            }

            ProfileViewerEvent.Opened(profileData, "skyblocker", reason).post()
            println(reason)
        }.onFailure {
            Logger.error("Failed to post SkyBlocker Pv Opened Event!", it)
        }
    }


    private typealias Function3<First, Second, Third> = (First, Second, Third) -> Unit

    private fun <First, Second, Third> registerChannel(channel: String): Function3<First, Second, Third> {
        val invokers = runCatching {
            FabricLoader.getInstance()
                .getEntrypoints("skyblockapi:imc/$channel", Function3::class.java)
        }
            .onFailure(Throwable::printStackTrace)
            .getOrDefault(listOf())

        return { first: First, second: Second, third: Third ->
            for (invoker in invokers) {
                runCatching {
                    (invoker as Function3<First, Second, Third>).invoke(first, second, third)
                }.onFailure(Throwable::printStackTrace)
            }
        }
    }

    @Suppress("UNCHECKED_CAST")
    private fun <T> registerChannel(channel: String, deprecated: Boolean = false): ((T) -> Unit) {
        val invokers = runCatching {
            FabricLoader.getInstance()
                .getEntrypoints("skyblockapi:imc/$channel", Consumer::class.java)
        }
            .onFailure(Throwable::printStackTrace)
            .getOrDefault(listOf())

        return { message: T ->
            if (invokers.isNotEmpty() && deprecated) {
                Logger.error("---------------------------------")
                Logger.error("Entrypoint $channel is deprecated.")
                invokers.forEach {
                    Logger.error("- ${it::class.qualifiedName}")
                }
                Logger.error("---------------------------------")
            }
            for (invoker in invokers) {
                runCatching { (invoker as Consumer<T>).accept(message) }.onFailure(Throwable::printStackTrace)
            }
        }
    }
}
