package tech.thatgravyboat.skyblockapi.platform

import net.minecraft.nbt.CompoundTag
import net.minecraft.util.ProblemReporter
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.level.storage.TagValueOutput
import tech.thatgravyboat.skyblockapi.api.SkyBlockAPI

public fun Entity.save(): CompoundTag {
    val collector = ProblemReporter.ScopedCollector(SkyBlockAPI)
    val valueOutput = TagValueOutput.createWithoutContext(collector)
    valueOutput.putString("id", EntityType.getKey(this.type).toString())
    valueOutput.putString("entity_id", this.id.toString())
    // the glowing tag doesn't get set client-side, only the shared fla
    if (this.isCurrentlyGlowing) {
        valueOutput.putBoolean("Glowing", true)
    }

    this.saveWithoutId(valueOutput)
    collector.close()
    return valueOutput.buildResult()
}

