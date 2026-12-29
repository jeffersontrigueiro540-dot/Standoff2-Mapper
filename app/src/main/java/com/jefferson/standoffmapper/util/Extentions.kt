package com.jefferson.standoffmapper.util

import android.view.KeyEvent
import com.jefferson.standoffmapper.domain.KEYCODE_LMC
import com.jefferson.standoffmapper.domain.KEYCODE_MMC
import com.jefferson.standoffmapper.domain.KEYCODE_RMC

fun String.capitalizeFirst():String{
    return this.lowercase().replaceFirstChar { it.titlecaseChar() }
}
fun Int.keyCodeToString():String{
    return when(this){
        KEYCODE_LMC -> "LMB"
        KEYCODE_RMC -> "RMB"
        KEYCODE_MMC -> "MMB"
        else-> KeyEvent.keyCodeToString(this).replace("KEYCODE_","").takeIf { it!="1001" }?:"Unknown"
    }
}