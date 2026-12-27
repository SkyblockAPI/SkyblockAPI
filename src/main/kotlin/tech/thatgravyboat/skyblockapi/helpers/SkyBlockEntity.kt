package tech.thatgravyboat.skyblockapi.helpers

import me.owdding.ktmodules.Module
import net.minecraft.network.chat.Component
import net.minecraft.world.entity.Entity
import tech.thatgravyboat.skyblockapi.api.events.base.Subscription
import tech.thatgravyboat.skyblockapi.api.events.base.predicates.OnlyOnSkyBlock
import tech.thatgravyboat.skyblockapi.api.events.entity.NameChangedEvent
import tech.thatgravyboat.skyblockapi.helpers.EntityAttachmentAccessor.Companion.asAccessor
import tech.thatgravyboat.skyblockapi.utils.regex.RegexGroup
import tech.thatgravyboat.skyblockapi.utils.text.TextProperties.stripped
import java.lang.ref.WeakReference

@Module
public object SkyBlockEntity {
    public val mobLevelRegex: Regex = RegexGroup.ENTITY.create("mob_level", ".*(\\[Lv\\d+]).*")

    @Subscription
    @OnlyOnSkyBlock
    internal fun event(event: NameChangedEvent) {
        event.infoLineEntity.asAccessor().`skyblockapi$attachToClosest`()
    }

    @JvmStatic
    public fun getAttachedLines(entity: Entity): List<Component> = entity.getAttachedLines()
    @JvmStatic
    public fun getAttachedEntities(entity: Entity): List<WeakReference<Entity>> = entity.asAccessor().`skyblockapi$getAttachments`()
}

internal interface EntityAttachmentAccessor {

    fun `skyblockapi$attachToClosest`()
    fun `skyblockapi$getAttachments`(): List<WeakReference<Entity>>
    fun `skyblockapi$getAttachedTo`(): Entity?

    companion object {
        fun Entity.asAccessor(): EntityAttachmentAccessor {
            return this as EntityAttachmentAccessor
        }
    }

}

public fun Entity.getMobLevel(): Int? {
    return this.getAttachedLines().mapNotNull {
        it.string.replace(SkyBlockEntity.mobLevelRegex, "$1").takeIf(String::isNotBlank)
    }.map { it.filter { char -> char.isDigit() } }.map { it.toInt() }.firstOrNull()
}
public fun Entity.getAttachedEntities(): List<Entity> = this.asAccessor().`skyblockapi$getAttachments`().mapNotNull { it.get() }
public fun Entity.getAttachedTo(): Entity? = this.asAccessor().`skyblockapi$getAttachedTo`()
public fun Entity.getStrippedAttachedLines(): List<String> = this.getAttachedLines().map { it.stripped }
public fun Entity.getAttachedLines(): List<Component> = getAttachedEntities().mapNotNull { it.customName }
