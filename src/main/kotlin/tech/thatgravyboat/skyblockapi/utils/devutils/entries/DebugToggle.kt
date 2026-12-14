@file:OptIn(ExperimentalTypeInference::class)

package tech.thatgravyboat.skyblockapi.utils.devutils.entries

import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.resources.Identifier
import tech.thatgravyboat.skyblockapi.utils.devutils.DevUtils
import tech.thatgravyboat.skyblockapi.utils.text.Text
import tech.thatgravyboat.skyblockapi.utils.text.Text.send
import tech.thatgravyboat.skyblockapi.utils.text.TextBuilder.append
import tech.thatgravyboat.skyblockapi.utils.text.TextBuilder.appendLine
import tech.thatgravyboat.skyblockapi.utils.text.TextColor
import tech.thatgravyboat.skyblockapi.utils.text.TextStyle.color
import tech.thatgravyboat.skyblockapi.utils.text.TextStyle.hover
import kotlin.contracts.InvocationKind
import kotlin.contracts.contract
import kotlin.experimental.ExperimentalTypeInference
import kotlin.reflect.KProperty

public class DebugToggle @JvmOverloads constructor(
    override val location: Identifier,
    override val description: String,
    override val devUtils: DevUtils,
    prefix: String = location.toString(),
) : DebugEntry {

    public val prefix: MutableComponent = Text.of(prefix) {
        color = TextColor.DARK_PURPLE
        hover = Text.of {
            if (hasDescription()) {
                appendLine(description)
                appendLine()
            }
            append("Added by: ", TextColor.YELLOW)
            append(devUtils.namespace)
        }
    }

    //region Debug Messages
    @OverloadResolutionByLambdaReturnType
    @JvmName("messageString")
    public inline fun message(provider: () -> String) {
        contract {
            callsInPlace(provider, InvocationKind.AT_MOST_ONCE)
        }
        message { Text.of(provider()) }
    }

    @OverloadResolutionByLambdaReturnType
    public inline fun message(provider: () -> Component) {
        contract {
            callsInPlace(provider, InvocationKind.AT_MOST_ONCE)
        }
        if (get()) {
            Text.join("<", prefix, "> ", provider()).send()
        }
    }
    //endregion

    private var state: Boolean = false

    init {
        devUtils.register(this)
    }

    public fun get(): Boolean = state

    public fun set(value: Boolean) {
        state = value
    }

    public fun toggle() {
        set(!get())
    }

    public fun reset() {
        set(false)
    }

    public fun getDefault(): Boolean = devUtils.getDefaultToggle(location)
    public fun toggleDefault(): Unit = devUtils.setToggleDefault(location, !getDefault())

    public operator fun getValue(any: Nothing?, property: KProperty<*>): Boolean = get()

    public operator fun getValue(any: Any?, property: KProperty<*>): Boolean = get()
}
