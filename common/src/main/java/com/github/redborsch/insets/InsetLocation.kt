package com.github.redborsch.insets

@JvmInline
value class InsetLocation @PublishedApi internal constructor(
    private val value: Int,
) {

    operator fun plus(another: InsetLocation): InsetLocation =  InsetLocation(value + another.value)

    internal fun has(another: InsetLocation): Boolean = value and another.value == another.value

    companion object {
        inline val LEFT get() = InsetLocation(1 shl 0)
        inline val TOP get() = InsetLocation(1 shl 1)
        inline val RIGHT get() = InsetLocation(1 shl 2)
        inline val BOTTOM get() = InsetLocation(1 shl 3)

        /**
         * For convenience, to avoid prefixing each value. Can be used as follows:
         * ```
         * InsetLocation { LEFT + RIGHT }
         * ```
         */
        inline operator fun invoke(crossinline block: InsetLocationProvider): InsetLocation {
            return InsetLocation.block()
        }
    }
}

typealias InsetLocationProvider = InsetLocation.Companion.() -> InsetLocation

internal fun InsetLocation.apply(
    flag: InsetLocation,
    valueIfSelected: Int,
    valueIfUnselected: Int,
): Int =
    if (has(flag)) {
        valueIfSelected
    } else {
        valueIfUnselected
    }
