package tech.thatgravyboat.skyblockapi.impl.events

import com.google.common.cache.CacheBuilder
import me.owdding.ktmodules.Module
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents
import net.fabricmc.fabric.api.event.Event
import net.fabricmc.fabric.api.event.player.AttackBlockCallback
import net.fabricmc.fabric.api.event.player.AttackEntityCallback
import net.fabricmc.fabric.api.event.player.UseBlockCallback
import net.fabricmc.fabric.api.event.player.UseEntityCallback
import net.fabricmc.fabric.api.event.player.UseItemCallback
import net.minecraft.core.BlockPos
import net.minecraft.network.chat.Component
import net.minecraft.util.Util
import net.minecraft.world.InteractionResult
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import tech.thatgravyboat.skyblockapi.api.SkyBlockAPI
import tech.thatgravyboat.skyblockapi.api.area.mining.MiningBlockFamily
import tech.thatgravyboat.skyblockapi.api.events.base.Subscription
import tech.thatgravyboat.skyblockapi.api.events.chat.ActionBarReceivedEvent
import tech.thatgravyboat.skyblockapi.api.events.chat.ChatReceivedEvent
import tech.thatgravyboat.skyblockapi.api.events.chat.TitleReceivedEvent
import tech.thatgravyboat.skyblockapi.api.events.level.BlockChangeEvent
import tech.thatgravyboat.skyblockapi.api.events.level.BlockMinedEvent
import tech.thatgravyboat.skyblockapi.api.events.level.LeftClickBlockEvent
import tech.thatgravyboat.skyblockapi.api.events.level.LeftClickEntityEvent
import tech.thatgravyboat.skyblockapi.api.events.level.RightClickBlockEvent
import tech.thatgravyboat.skyblockapi.api.events.level.RightClickEntityEvent
import tech.thatgravyboat.skyblockapi.api.events.level.RightClickItemEvent
import tech.thatgravyboat.skyblockapi.api.events.location.ServerDisconnectEvent
import tech.thatgravyboat.skyblockapi.api.events.misc.RegisterCommandsEvent
import tech.thatgravyboat.skyblockapi.api.events.render.RenderHudEvent
import tech.thatgravyboat.skyblockapi.api.events.render.RenderWorldEvent
import tech.thatgravyboat.skyblockapi.api.events.screen.ItemDebugTooltipEvent
import tech.thatgravyboat.skyblockapi.api.events.time.TickEvent
import tech.thatgravyboat.skyblockapi.helpers.McClient
import tech.thatgravyboat.skyblockapi.helpers.McLevel
import tech.thatgravyboat.skyblockapi.impl.events.chat.ChatComponentExtension
import tech.thatgravyboat.skyblockapi.platform.Identifiers
import java.util.UUID
import kotlin.time.Duration.Companion.seconds
import kotlin.time.toJavaDuration

@Module
public object MiscEventHandler {

    private val phase = Identifiers.of("skyblockapi", "phase")

    private val blocksClicked = CacheBuilder.newBuilder()
        .maximumSize(50)
        .expireAfterWrite(5.seconds.toJavaDuration())
        .build<BlockPos, Unit>()
    private var lastBlockClicked: BlockPos = BlockPos.ZERO

    init {
        ClientTickEvents.END_CLIENT_TICK.register {
            TickEvent.post(SkyBlockAPI.eventBus)
        }
        ClientCommandRegistrationCallback.EVENT.register { dispatcher, context ->
            RegisterCommandsEvent(dispatcher, context).post()
        }
        ItemTooltipCallback.EVENT.register { stack, _, flags, list ->
            if (flags.isAdvanced) {
                ItemDebugTooltipEvent(stack, list).post(SkyBlockAPI.eventBus)
            }
        }
        UseItemCallback.EVENT.register { player, _, hand ->
            val stack = player.getItemInHand(hand)
            if (RightClickItemEvent(stack).post(SkyBlockAPI.eventBus)) {
                InteractionResult.FAIL
            } else {
                InteractionResult.PASS
            }
        }
        UseBlockCallback.EVENT.register { player, _, hand, result ->
            val stack = player.getItemInHand(hand)
            if (RightClickBlockEvent(result.blockPos, stack).post(SkyBlockAPI.eventBus)) {
                InteractionResult.FAIL
            } else {
                InteractionResult.PASS
            }
        }
        UseEntityCallback.EVENT.register { player, _, hand, entity, _ ->
            val stack = player.getItemInHand(hand)
            if (RightClickEntityEvent(entity, stack).post(SkyBlockAPI.eventBus)) {
                InteractionResult.FAIL
            } else {
                InteractionResult.PASS
            }
        }
        AttackEntityCallback.EVENT.register { player, _, hand, entity, _ ->
            val stack = player.getItemInHand(hand)
            if (LeftClickEntityEvent(entity, stack).post(SkyBlockAPI.eventBus)) {
                InteractionResult.FAIL
            } else {
                InteractionResult.PASS
            }
        }
        AttackBlockCallback.EVENT.register { player, _, hand, pos, _ ->
            val stack = player.getItemInHand(hand)
            if (LeftClickBlockEvent(pos, stack).post(SkyBlockAPI.eventBus)) {
                return@register InteractionResult.FAIL
            }
            blocksClicked.put(pos, Unit)
            lastBlockClicked = pos
            InteractionResult.PASS
        }

        HudElementRegistry.attachElementBefore(
            VanillaHudElements.SLEEP,
            SkyBlockAPI.id("render_gui"),
            //~ if >= 26.4 'graphics, delta' -> 'graphics'
        ) { graphics ->
            if (McClient.hud.isHidden) return@attachElementBefore
            //~ if >= 26.4 'delta' -> 'graphics.deltaTracker()'
            val partialTicks: Float = graphics.deltaTracker().getGameTimeDeltaPartialTick(false)
            RenderHudEvent(graphics, partialTicks).post(SkyBlockAPI.eventBus)
        }

        LevelRenderEvents.BEFORE_GIZMOS.register { ctx ->
            RenderWorldEvent.BeforeGizmos(ctx.poseStack(), ctx.submitNodeCollector()).post()
        }
        LevelRenderEvents.COLLECT_SUBMITS.register { ctx ->
            RenderWorldEvent.CollectSubmits(ctx.poseStack(), ctx.submitNodeCollector()).post()
        }

        //region Chat Events
        ClientReceiveMessageEvents.ALLOW_GAME.addPhaseOrdering(phase, Event.DEFAULT_PHASE)
        ClientReceiveMessageEvents.MODIFY_GAME.addPhaseOrdering(phase, Event.DEFAULT_PHASE)
        ClientReceiveMessageEvents.GAME_CANCELED.addPhaseOrdering(phase, Event.DEFAULT_PHASE)
        ClientReceiveMessageEvents.GAME.addPhaseOrdering(phase, Event.DEFAULT_PHASE)
        ClientReceiveMessageEvents.ALLOW_TITLE.addPhaseOrdering(phase, Event.DEFAULT_PHASE)
        ClientReceiveMessageEvents.ALLOW_SUBTITLE.addPhaseOrdering(phase, Event.DEFAULT_PHASE)
        ClientReceiveMessageEvents.MODIFY_TITLE.addPhaseOrdering(phase, Event.DEFAULT_PHASE)
        ClientReceiveMessageEvents.MODIFY_SUBTITLE.addPhaseOrdering(phase, Event.DEFAULT_PHASE)
        ClientReceiveMessageEvents.TITLE.addPhaseOrdering(phase, Event.DEFAULT_PHASE)
        ClientReceiveMessageEvents.SUBTITLE.addPhaseOrdering(phase, Event.DEFAULT_PHASE)
        ClientReceiveMessageEvents.TITLE_CANCELED.addPhaseOrdering(phase, Event.DEFAULT_PHASE)
        ClientReceiveMessageEvents.SUBTITLE_CANCELED.addPhaseOrdering(phase, Event.DEFAULT_PHASE)

        data class MessageFuture(val original: Component, val parent: MessageFuture?, val id: UUID = UUID.randomUUID())

        var future: MessageFuture? = null

        fun MessageFuture.close() {
            future = this.parent
        }

        fun Component.push() {
            future = MessageFuture(this, future)
        }

        fun id(): UUID = future?.id ?: Util.NIL_UUID

        ClientReceiveMessageEvents.ALLOW_GAME.register(phase) { message, overlay ->
            if (overlay) {
                !ActionBarReceivedEvent.preparePre(message).post()
            } else {
                message.push()
                if (ChatReceivedEvent.Pre(message, id()).post()) {
                    SkyBlockAPI.logger.info("[Cancelled] [CHAT] {}", message.string)
                    false
                } else {
                    true
                }
            }
        }
        ClientReceiveMessageEvents.GAME_CANCELED.register(phase) { message: Component, overlay: Boolean ->
            if (overlay) {
                ActionBarReceivedEvent.Cancelled(message).post()
                return@register
            }
            ChatReceivedEvent.Cancelled(message, id()).post()
            future?.close()
        }
        ClientReceiveMessageEvents.GAME.register(phase) { message: Component, overlay: Boolean ->
            if (overlay) {
                ActionBarReceivedEvent.Sent(message).post()
                return@register
            }
            ChatReceivedEvent.Sent(message, id()).post()
            future?.close()
        }
        ClientReceiveMessageEvents.MODIFY_GAME.register(phase) { message, overlay ->
            if (overlay) {
                ActionBarReceivedEvent.preparePost(message).let { event ->
                    event.post()
                    event.component
                }
            } else {
                ChatReceivedEvent.Post(message, messageId = id()).let { event ->
                    event.post()
                    (McClient.chat as ChatComponentExtension).`skyblockapi$setIdForMessage`(event.id)
                    event.component
                }
            }
        }
        ClientReceiveMessageEvents.ALLOW_TITLE.register(phase) { component ->
            if (TitleReceivedEvent.Title.Pre(component).post()) {
                SkyBlockAPI.logger.info("[Cancelled] [TITLE] {}", component.string)
                false
            } else {
                true
            }
        }
        ClientReceiveMessageEvents.ALLOW_SUBTITLE.register(phase) { component ->
            if (TitleReceivedEvent.Subtitle.Pre(component).post()) {
                SkyBlockAPI.logger.info("[Cancelled] [SUBTITLE] {}", component.string)
                false
            } else {
                true
            }
        }
        ClientReceiveMessageEvents.TITLE_CANCELED.register(phase) { component ->
            TitleReceivedEvent.Title.Cancelled(component).post()
        }
        ClientReceiveMessageEvents.SUBTITLE_CANCELED.register(phase) { component ->
            TitleReceivedEvent.Subtitle.Cancelled(component).post()
        }
        ClientReceiveMessageEvents.TITLE.register(phase) { component ->
            TitleReceivedEvent.Title.Sent(component).post()
        }
        ClientReceiveMessageEvents.SUBTITLE.register(phase) { component ->
            TitleReceivedEvent.Subtitle.Sent(component).post()
        }
        ClientReceiveMessageEvents.MODIFY_TITLE.register(phase) { component ->
            TitleReceivedEvent.Title.Post(component).let { event ->
                event.post()
                event.component
            }
        }
        ClientReceiveMessageEvents.MODIFY_SUBTITLE.register(phase) { component ->
            TitleReceivedEvent.Subtitle.Post(component).let { event ->
                event.post()
                event.component
            }
        }
        //endregion

        // Server Disconnect
        ClientPlayConnectionEvents.DISCONNECT.register { _, _ ->
            ServerDisconnectEvent.post()
        }
    }

    private fun validMineChange(old: Block, new: Block): Boolean {
        if (old == new) return false
        if (old in listOf(Blocks.AIR, Blocks.BEDROCK)) return false
        if (new in listOf(Blocks.AIR, Blocks.BEDROCK)) return true

        if (new == Blocks.COBBLESTONE && old == Blocks.STONE) return true
        if (new == Blocks.STONE && old == Blocks.COBBLESTONE) return false
        if (new == Blocks.POLISHED_DIORITE && old in MiningBlockFamily.MITHRIL.blocks) return true
        if (new == Blocks.STONE && (old in MiningBlockFamily.VANILLA_ORES.blocks || old in MiningBlockFamily.VANILLA_BLOCKS.blocks)) return true
        if (new == Blocks.RED_SANDSTONE && old == Blocks.RED_SAND) return true
        if (new == Blocks.DYED_TERRACOTTA.gray && old == Blocks.MYCELIUM) return true

        return false
    }

    @Subscription
    internal fun onBlockChange(event: BlockChangeEvent) {
        @Suppress("SENSELESS_COMPARISON")
        if (
            (blocksClicked.getIfPresent(event.pos) != null || event.pos.distSqr(lastBlockClicked) < 25 /* maybe check if 5 block range is good enough */)
            && validMineChange(McLevel[event.pos].block, event.state.block)
        ) {
            blocksClicked.invalidate(event.pos)
            BlockMinedEvent(event.pos, McLevel[event.pos], event.pos != lastBlockClicked).post(SkyBlockAPI.eventBus)
        }
    }
}
