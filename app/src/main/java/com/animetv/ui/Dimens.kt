package com.animetv.ui

import android.content.Context
import android.view.View

/** Density-independent pixels to whole screen pixels; the one copy of what four screens each defined. */
fun Context.dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

fun View.dp(value: Int): Int = context.dp(value)
