package tech.thatgravyboat.skyblockapi.mixins.events;

import com.google.gson.JsonObject;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import tech.thatgravyboat.skyblockapi.api.events.remote.ProfileViewerEvent;
import tech.thatgravyboat.skyblockapi.impl.imc.ImcHandler;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Supplier;

@Pseudo
@Mixin(targets = "de.hysky.skyblocker.utils.ProfileUtils")
public class SkyblockerProfileUtilsMixin {
    @Unique
    private static final StackWalker sbapi$WALKER = StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE);

    @Unique
    private static ThreadLocal<ProfileViewerEvent.Reason> sbapi$profile_reason = ThreadLocal.withInitial(() -> ProfileViewerEvent.Reason.OTHER);

    @Unique
    private static ProfileViewerEvent.Reason sbapi$tryDetectReason() {
        try {
            var firstNonProfileUtils = sbapi$WALKER.walk(s -> s.filter(it -> !it.getDeclaringClass().getName().equals("de.hysky.skyblocker.utils.ProfileUtils")).findFirst());
            //noinspection OptionalIsPresent
            if (firstNonProfileUtils.isEmpty()) {
                return ProfileViewerEvent.Reason.OTHER;
            }

            return switch (firstNonProfileUtils.get().getDeclaringClass().getName()) {
                case "de.hysky.skyblocker.skyblock.dungeon.DungeonScore" -> ProfileViewerEvent.Reason.BACKGROUND_SYNC;
                case "de.hysky.skyblocker.skyblock.profileviewer.ProfileViewerScreen",
                     "de.hysky.skyblocker.skyblock.profileviewer2.ProfileViewer" -> ProfileViewerEvent.Reason.OPEN;
                default -> ProfileViewerEvent.Reason.OTHER;
            };
        } catch (Exception e) {
            return ProfileViewerEvent.Reason.OTHER;
        }
    }

    @WrapOperation(
        method = {
            "fetchProfileMember",
            "fetchFullProfile",
            "fetchFullProfileByUuid",
        },
        at = @At(
            value = "INVOKE",
            target = "Ljava/util/concurrent/CompletableFuture;supplyAsync(Ljava/util/function/Supplier;Ljava/util/concurrent/Executor;)Ljava/util/concurrent/CompletableFuture;"
        ),
        require = 0
    )
    private static <U> CompletableFuture<U> skyblockapi$inject_reason(Supplier<U> supplier, Executor executor, Operation<CompletableFuture<U>> original) {
        var reason = sbapi$tryDetectReason();
        return original.call((Supplier<U>) () -> {
            sbapi$profile_reason.set(reason);
            return supplier.get();
        }, executor);
    }

    @Inject(method = "fetchProfilesInternal", at = @At("RETURN"), require = 0)
    private static void onFetchProfilesInternal(
        String uuid,
        CallbackInfoReturnable<@Nullable JsonObject> cir
    ) {
        ImcHandler.onSkyblockerPvOpened(uuid, cir.getReturnValue(), sbapi$profile_reason.get());
    }
}
