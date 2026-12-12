package com.deskclock.app.ui

/** Preserve sub-frame precision even after months of device uptime. Convert only final pixels to Float. */
internal fun frameSeconds(frameNanos: Long): Double = frameNanos / 1_000_000_000.0
