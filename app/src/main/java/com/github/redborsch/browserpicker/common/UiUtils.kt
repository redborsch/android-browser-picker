package com.github.redborsch.browserpicker.common

import android.content.res.Resources
import com.github.redborsch.browserpicker.R
import kotlin.math.roundToInt

val Resources.tryFabHeight: Int
    get() = getDimension(R.dimen.fab_height).roundToInt()
