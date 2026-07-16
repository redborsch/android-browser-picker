package com.github.redborsch.recyclerview

import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

fun RecyclerView.setupVerticalLinearLayoutManager() {
    layoutManager = LinearLayoutManager(
        context,
        RecyclerView.VERTICAL,
        false,
    )
}
