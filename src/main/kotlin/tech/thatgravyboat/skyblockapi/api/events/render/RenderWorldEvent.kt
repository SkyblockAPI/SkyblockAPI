package tech.thatgravyboat.skyblockapi.api.events.render

import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.renderer.SubmitNodeCollector
import net.minecraft.world.phys.Vec3
import org.joml.Quaternionf
import tech.thatgravyboat.skyblockapi.api.events.base.SkyBlockEvent
import tech.thatgravyboat.skyblockapi.helpers.McClient
import tech.thatgravyboat.skyblockapi.utils.extentions.pushPop

public sealed class RenderWorldEvent(
    public val poseStack: PoseStack,
    public val submitNodeCollector: SubmitNodeCollector,
) : SkyBlockEvent() {

    public val cameraPosition: Vec3 get() = McClient.self.gameRenderer.mainCamera().position()
    public val cameraRotation: Quaternionf get() = McClient.self.gameRenderer.mainCamera().rotation()

    //? if < 26.4 {
    /*@Deprecated("With Submits partialticks aren't important anymore")
    public val partialTicks: Float = 0f*///?}

    public object Start : SkyBlockEvent()

    public class BeforeGizmos(poseStack: PoseStack, submitNodeCollector: SubmitNodeCollector) : RenderWorldEvent(poseStack, submitNodeCollector) {
        //? if < 26.4 {
        /*@Deprecated("Don't need to be supplied anymore")
        public constructor(
            poseStack: PoseStack,
            submitNodeCollector: SubmitNodeCollector,
            cameraPosition: Vec3,
            cameraRotation: Quaternionf,
            partialTicks: Float,
        ) : this(poseStack, submitNodeCollector)*///?}
    }

    public class CollectSubmits(poseStack: PoseStack, submitNodeCollector: SubmitNodeCollector) : RenderWorldEvent(poseStack, submitNodeCollector) {
        //? if < 26.4 {
        /*@Deprecated("Don't need to be supplied anymore")
        public constructor(
            poseStack: PoseStack,
            submitNodeCollector: SubmitNodeCollector,
            cameraPosition: Vec3,
            cameraRotation: Quaternionf,
            partialTicks: Float,
        ) : this(poseStack, submitNodeCollector)*///?}
    }

    public fun pushPop(action: PoseStack.() -> Unit): Unit = this.poseStack.pushPop(action)
    public fun atCamera(action: PoseStack.() -> Unit): Unit = pushPop {
        translate(-cameraPosition.x, -cameraPosition.y, -cameraPosition.z)
        action()
    }


    //? if < 26.4 {
    /*@Deprecated("Use Submits instead", ReplaceWith("CollectSubmits"))
    public class AfterEntities(poseStack: PoseStack, submitNodeCollector: SubmitNodeCollector) : RenderWorldEvent(poseStack, submitNodeCollector) {
        @Deprecated("Don't need to be supplied anymore")
        public constructor(
            poseStack: PoseStack,
            submitNodeCollector: SubmitNodeCollector,
            cameraPosition: Vec3,
            cameraRotation: Quaternionf,
            partialTicks: Float,
        ) : this(poseStack, submitNodeCollector)
    }

    @Deprecated("Use Submits instead", ReplaceWith("CollectSubmits"))
    public class AfterTranslucent(poseStack: PoseStack, submitNodeCollector: SubmitNodeCollector) : RenderWorldEvent(poseStack, submitNodeCollector) {
        @Deprecated("Don't need to be supplied anymore")
        public constructor(
            poseStack: PoseStack,
            submitNodeCollector: SubmitNodeCollector,
            cameraPosition: Vec3,
            cameraRotation: Quaternionf,
            partialTicks: Float,
        ) : this(poseStack, submitNodeCollector)
    }*///?}
}
