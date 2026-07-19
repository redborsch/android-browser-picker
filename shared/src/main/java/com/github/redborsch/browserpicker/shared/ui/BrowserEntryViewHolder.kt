package com.github.redborsch.browserpicker.shared.ui

import android.content.Context
import androidx.recyclerview.widget.RecyclerView
import com.github.redborsch.browserpicker.shared.databinding.ItemBrowserEntryBinding
import com.github.redborsch.browserpicker.shared.model.BrowserData
import com.github.redborsch.browserpicker.shared.model.loadBrowserNameWithFallback
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

class BrowserEntryViewHolder(
    private val binding: ItemBrowserEntryBinding,
    private val onBrowserSelectedListener: OnBrowserSelectedListener?,
) : RecyclerView.ViewHolder(binding.root) {

    private var lastJob: Job? = null
        set(value) {
            field?.cancel()
            field = value
        }

    private var browserData: BrowserData? = null

    init {
        if (onBrowserSelectedListener != null) {
            binding.root.setOnClickListener {
                browserData?.let {
                    onBrowserSelectedListener.onBrowserSelected(it)
                }
            }
        }
    }

    fun bind(browserData: BrowserData, lifecycleScope: CoroutineScope) {
        this.browserData = browserData

        val context = binding.root.context

        binding.browserIcon.setImageDrawable(null)
        lastJob = lifecycleScope.launch {
            asyncLoadBrowserName(context, browserData).start()
            asyncLoadBrowserIcon(context, browserData).start()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun CoroutineScope.asyncLoadBrowserName(context: Context, browserData: BrowserData) = async {
        val (name, continuation) = loadBrowserNameWithFallback(context, browserData, 10.milliseconds)
        binding.browserName.text = name
        if (continuation != null) {
            binding.browserName.text = continuation.await()
        }
    }

    private fun CoroutineScope.asyncLoadBrowserIcon(context: Context, browserData: BrowserData) = async {
        binding.browserIcon.setImageDrawable(browserData.loadIcon(context))
    }

    fun recycle() {
        browserData = null
        binding.browserIcon.setImageDrawable(null)
        lastJob = null
    }
}
