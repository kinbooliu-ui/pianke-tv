// SPDX-License-Identifier: GPL-3.0-only
package com.hongguotv.nativeapp
import android.content.Context
import android.graphics.Typeface
internal object DesignTypography {
 private var font:Typeface?=null
 fun regular(context:Context):Typeface = font ?: Typeface.createFromAsset(context.assets,"design-regular.otf").also{font=it}
}
