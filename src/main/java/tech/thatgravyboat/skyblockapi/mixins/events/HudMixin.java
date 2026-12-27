package tech.thatgravyboat.skyblockapi.mixins.events;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.datafixers.util.Pair;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.gui.contextualbar.ContextualBar;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.scores.Objective;
import org.jetbrains.annotations.Nullable;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tech.thatgravyboat.skyblockapi.api.SkyBlockAPI;
import tech.thatgravyboat.skyblockapi.api.events.render.HudElement;
import tech.thatgravyboat.skyblockapi.api.events.render.RenderHudElementEvent;
import tech.thatgravyboat.skyblockapi.api.item.VisualItemAccessor;
import tech.thatgravyboat.skyblockapi.utils.text.Text;

//? if <26.4
//import net.minecraft.client.DeltaTracker;

@Mixin(Hud.class)
public abstract class HudMixin {

    @Shadow
    private Pair<Hud.ContextualInfo, ContextualBar> contextualInfoBar;
    @Unique
    @Nullable
    private Pair<Hud.ContextualInfo, ContextualBar> lastHidden;

    @Shadow
    public abstract boolean isHidden();

    @WrapWithCondition(
        method = "extractHotbarAndDecorations",
        at = @At(
            value = "INVOKE",
            //~ if >= 26.4 ';Lnet/minecraft/client/DeltaTracker;)' -> ';)'
            target = "Lnet/minecraft/client/gui/Hud;extractItemHotbar(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V"
        )
    )
        //~ if >=26.4 ', DeltaTracker deltaTracker)' -> ')'
    private boolean onRenderHotbar(Hud instance, GuiGraphicsExtractor graphics) {
        return !new RenderHudElementEvent(HudElement.HOTBAR, graphics).post(SkyBlockAPI.getEventBus());
    }

    @Inject(
        method = "extractHotbarAndDecorations",
        at = @At(
            value = "INVOKE",
            //~ if >= 26.4 ';Lnet/minecraft/client/DeltaTracker;)' -> ';)'
            target = "Lnet/minecraft/client/gui/contextualbar/ContextualBar;extractBackground(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V"
        )
    )
    private void onRenderBar(CallbackInfo ci, @Local(argsOnly = true) GuiGraphicsExtractor graphics) {
        var renderer = this.contextualInfoBar.getFirst();
        var type = switch (renderer) {
            case EXPERIENCE -> HudElement.EXPERIENCE;
            case JUMPABLE_VEHICLE -> HudElement.JUMP;
            case LOCATOR -> HudElement.LOCATOR;
            default -> null;
        };

        if (this.lastHidden != null && this.lastHidden.getFirst() != this.contextualInfoBar.getFirst()) {
            this.lastHidden = null;
        }

        if (type != null && new RenderHudElementEvent(type, graphics).post(SkyBlockAPI.getEventBus())) {
            if (this.lastHidden == null) {
                this.lastHidden = this.contextualInfoBar;
                this.contextualInfoBar = Pair.of(this.contextualInfoBar.getFirst(), ContextualBar.EMPTY);
            }
        } else if (this.lastHidden != null) {
            this.contextualInfoBar = this.lastHidden;
            this.lastHidden = null;
        }
    }

    @WrapWithCondition(
        method = "extractHotbarAndDecorations",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/contextualbar/ContextualBar;extractExperienceLevel(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/gui/Font;I)V"
        )
    )
    private boolean onRenderExperienceLevel(GuiGraphicsExtractor graphics, Font font, int experienceLevel) {
        return this.contextualInfoBar.getFirst().ordinal() != 1 || this.contextualInfoBar.getSecond() != ContextualBar.EMPTY;
    }

    @WrapWithCondition(
        method = "extractHotbarAndDecorations",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/Hud;extractVehicleHealth(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V"
        )
    )
    private boolean onRenderVehicleHealth(Hud instance, GuiGraphicsExtractor graphics) {
        return !new RenderHudElementEvent(HudElement.HEALTH, graphics).post(SkyBlockAPI.getEventBus());
    }

    @WrapWithCondition(
        method = "extractPlayerHealth",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/Hud;extractHearts(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/world/entity/player/Player;IIIIFIIIZ)V"
        )
    )
    private boolean onRenderHealth(
        Hud instance,
        GuiGraphicsExtractor graphics,
        Player player,
        int xLeft,
        int yLineBase,
        int healthRowHeight,
        int heartOffsetIndex,
        float maxHealth,
        int currentHealth,
        int oldHealth,
        int absorption,
        boolean blink
    ) {
        return !new RenderHudElementEvent(HudElement.HEALTH, graphics).post(SkyBlockAPI.getEventBus());
    }

    @WrapWithCondition(
        method = "extractPlayerHealth",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/Hud;extractArmor(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/world/entity/player/Player;IIII)V"
        )
    )
    private boolean onRenderArmor(GuiGraphicsExtractor graphics, Player player, int yLineBase, int numHealthRows, int healthRowHeight, int xLeft) {
        return !new RenderHudElementEvent(HudElement.ARMOR, graphics).post(SkyBlockAPI.getEventBus());
    }

    @WrapWithCondition(
        method = "extractPlayerHealth",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/Hud;extractFood(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/world/entity/player/Player;II)V"
        )
    )
    private boolean onRenderFood(Hud instance, GuiGraphicsExtractor graphics, Player player, int yLineBase, int xRight) {
        return !new RenderHudElementEvent(HudElement.FOOD, graphics).post(SkyBlockAPI.getEventBus());
    }

    @WrapWithCondition(
        method = "extractPlayerHealth",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/Hud;extractAirBubbles(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/world/entity/player/Player;III)V"
        )
    )
    private boolean onRenderAir(Hud instance, GuiGraphicsExtractor graphics, Player player, int vehicleHearts, int yLineAir, int xRight) {
        return !new RenderHudElementEvent(HudElement.AIR, graphics).post(SkyBlockAPI.getEventBus());
    }


    @ModifyArg(
        method = "extractPlayerHealth",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Hud;extractHearts(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/world/entity/player/Player;IIIIFIIIZ)V"),
        index = 9
    )
    private int modifyRenderAbsorptionHearts(int absorption, @Local(argsOnly = true, name = "graphics") GuiGraphicsExtractor graphics) {
        var isCancelled = new RenderHudElementEvent(HudElement.ABSORPTION_HEARTS, graphics).post(SkyBlockAPI.getEventBus());
        return isCancelled ? 0 : absorption;
    }


    @Inject(method = "extractChat", at = @At("HEAD"), cancellable = true)
    private void onChatRender(CallbackInfo ci, @Local(argsOnly = true) GuiGraphicsExtractor graphics) {
        if (new RenderHudElementEvent(HudElement.CHAT, graphics).post(SkyBlockAPI.getEventBus())) {
            ci.cancel();
        }
    }

    @Inject(method = "displayScoreboardSidebar", at = @At("HEAD"), cancellable = true)
    private void onScoreboardRender(GuiGraphicsExtractor graphics, Objective objective, CallbackInfo ci) {
        if (new RenderHudElementEvent(HudElement.SCOREBOARD, graphics).post(SkyBlockAPI.getEventBus())) {
            ci.cancel();
        }
    }


    @Inject(method = "extractEffects", at = @At("HEAD"), cancellable = true)
    private void onEffectsRender(CallbackInfo ci, @Local(argsOnly = true) GuiGraphicsExtractor graphics) {
        if (new RenderHudElementEvent(HudElement.EFFECTS, graphics).post(SkyBlockAPI.getEventBus())) {
            ci.cancel();
        }
    }

    @ModifyExpressionValue(
        method = "extractSelectedItemName",
        at = @At(value = "FIELD", target = "Lnet/minecraft/client/gui/Hud;lastToolHighlight:Lnet/minecraft/world/item/ItemStack;", opcode = Opcodes.GETFIELD)
    )
    private ItemStack extractSelectedItemName(ItemStack original) {
        var item = VisualItemAccessor.getVisualItemAccessor(original).skyblockapi$getVisualItem();
        return item != null ? item : original;
    }
}
