package tech.thatgravyboat.skyblockapi.api.profile.currency

import me.owdding.ktcodecs.FieldNames
import me.owdding.ktcodecs.GenerateCodec

// TODO: move somewhere else once its internal in all versions
@GenerateCodec
//~ if >= 26.4 'public' -> 'internal'
internal data class CurrencyData(
    var purse: Double = 0.0,
    var purseType: PurseType = PurseType.UNKNOWN,
    var personalBank: Long = 0,
    var coopBank: Long = 0,
    var motes: Long = 0,
    var bits: Long = 0,
    var gems: Long = 0,
    @FieldNames("brass", "copper") var brass: Long = 0,
    var sowdust: Long = 0,
    var northStars: Long = 0,
    var soulflow: Long = 0,
    var kernels: Long = 0,
) {
    //? if < 26.4 {
    /*@Deprecated("Use brass instead")
    var copper: Long by ::brass*///?}
}
