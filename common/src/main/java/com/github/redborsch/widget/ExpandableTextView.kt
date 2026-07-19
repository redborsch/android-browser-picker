package com.github.redborsch.widget

import android.content.Context
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatTextView
import com.github.redborsch.log.getLogger

class ExpandableTextView : AppCompatTextView {

    constructor(context: Context) : super(context)
    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs)
    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(
        context,
        attrs,
        defStyleAttr
    )

    private val log = getLogger()

    private val oldBackground: Drawable? = background

    private var oldMaxLines = 0
    private var isTruncated = false
        set(value) {
            field = value
            background = if (value || wasExpanded) {
                oldBackground
            } else {
                null
            }.also {
                log.d { "Background set to $it" }
            }
        }
    private var wasExpanded = false

    init {
        setOnClickListener {
            handleClick()
        }
    }

    private fun handleClick() {
        if (!(isTruncated || wasExpanded)) {
            return
        }

        if (wasExpanded) {
            maxLines = oldMaxLines
        } else {
            oldMaxLines = maxLines
            maxLines = Int.MAX_VALUE
        }
        wasExpanded = !wasExpanded
    }

    override fun onLayout(changed: Boolean, left: Int, top: Int, right: Int, bottom: Int) {
        super.onLayout(changed, left, top, right, bottom)

        updateIsTruncated()
    }

    private fun updateIsTruncated() {
        isTruncated = (0..<layout.lineCount).any {
            layout.getEllipsisCount(it) > 0
        }.also {
            log.d { "isTruncated = $it" }
        }
    }
}
