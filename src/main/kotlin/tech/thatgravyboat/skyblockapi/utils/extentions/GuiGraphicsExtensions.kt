package tech.thatgravyboat.skyblockapi.utils.extentions

import net.minecraft.client.gui.GuiGraphicsExtractor
import tech.thatgravyboat.skyblockapi.platform.pushPop
import tech.thatgravyboat.skyblockapi.platform.scale
import tech.thatgravyboat.skyblockapi.platform.translate

public inline fun GuiGraphicsExtractor.scissor(x: Int, y: Int, width: Int, height: Int, action: () -> Unit) {
    this.enableScissor(x, y, x + width, y + height)
    action()
    this.disableScissor()
}

public inline fun GuiGraphicsExtractor.scissor(x: IntRange, y: IntRange, action: () -> Unit) {
    this.enableScissor(x.first, y.first, x.last, y.last)
    action()
    this.disableScissor()
}

public inline fun GuiGraphicsExtractor.translated(x: Number = 0, y: Number = 0, action: () -> Unit) {
    this.pushPop {
        this.translate(x.toFloat(), y.toFloat())
        action()
    }
}

public inline fun GuiGraphicsExtractor.scaled(x: Number = 1, y: Number = 1, action: () -> Unit) {
    this.pushPop {
        this.scale(x.toFloat(), y.toFloat())
        action()
    }
}

//? if >= 26.4 {
public inline fun GuiGraphicsExtractor.withMousePos(mouseX: Int, mouseY: Int, action: () -> Unit) {
    val oldX = this.mouseX
    val oldY = this.mouseY
    this.mouseX = mouseX
    this.mouseY = mouseY
    action()
    this.mouseX = oldX
    this.mouseY = oldY
}//?}
