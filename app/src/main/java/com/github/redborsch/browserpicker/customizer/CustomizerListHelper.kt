package com.github.redborsch.browserpicker.customizer

import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.RecyclerView
import com.github.redborsch.browserpicker.customizer.model.CustomizerViewModel
import com.github.redborsch.lifecycle.launchOnEachStart
import com.github.redborsch.recyclerview.setupVerticalLinearLayoutManager

class CustomizerListHelper(
    private val viewModel: CustomizerViewModel,
    private val lifecycleOwner: LifecycleOwner,
) {

    private val adapter = CustomizerAdapter(lifecycleOwner.lifecycleScope)

    fun setUp(list: RecyclerView) {
        list.setupVerticalLinearLayoutManager()
        list.adapter = adapter

        lifecycleOwner.updateBrowserList()
    }

    private fun LifecycleOwner.updateBrowserList() = launchOnEachStart {
        viewModel.data.collect {
            adapter.data = it
        }
    }
}
