package com.shary.app.core.variants

/**
 * Resolves which frontend variant a build is allowed to render.
 *
 * Research variants are only reachable from debug builds. Release builds always
 * resolve [UiVariant.BASELINE], even when a debug selection persisted earlier
 * on the same device.
 */
object UiVariantPolicy {
    fun activeVariant(isDebug: Boolean, stored: UiVariant): UiVariant =
        if (isDebug) stored else UiVariant.BASELINE
}
