package tech.thatgravyboat.skyblockapi.utils.extentions

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
import net.minecraft.world.inventory.Slot
import tech.thatgravyboat.skyblockapi.mixins.accessors.AbstractContainerScreenAccessor

//? if >= 26.4 {
import net.minecraft.client.gui.components.inventory.SlotWidget
import net.minecraft.client.gui.components.inventory.SlotGroup//?}

/**
 * This contains extensions of which accessors or interfaces are injected on vanilla classes.
 */

public fun AbstractContainerScreen<*>.getHoveredSlot(): Slot? {
    //? if >= 26.4 {
    return this.children().flatMap {
        when (it) {
            is SlotWidget -> listOf(it)
            is SlotGroup -> it.children()
            else -> emptyList()
        }
    }.find { it.isHighlighted }?.slot()
    //?} else
    //return (this as AbstractContainerScreenAccessor).hoveredSlot
}

public val AbstractContainerScreen<*>.left: Int get() = (this as AbstractContainerScreenAccessor).leftPos
public val AbstractContainerScreen<*>.top: Int get() = (this as AbstractContainerScreenAccessor).topPos

public val AbstractContainerScreen<*>.containerWidth: Int get() = (this as AbstractContainerScreenAccessor).containerWidth
public val AbstractContainerScreen<*>.containerHeight: Int get() = (this as AbstractContainerScreenAccessor).containerHeight

public val AbstractContainerScreen<*>.right: Int get() = left + containerWidth
public val AbstractContainerScreen<*>.bottom: Int get() = top + containerHeight
