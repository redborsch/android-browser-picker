package com.github.redborsch.browserpicker

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.core.net.toUri
import androidx.fragment.app.FragmentActivity
import com.github.redborsch.browserpicker.chooser.AbstractChooserActivity
import com.github.redborsch.browserpicker.chooser.BottomSheetChooserActivity
import com.github.redborsch.browserpicker.chooser.MultiWindowChooserActivity
import com.github.redborsch.browserpicker.chooser.TaskCleaner
import com.github.redborsch.browserpicker.common.Settings
import com.github.redborsch.browserpicker.common.activityManager
import com.github.redborsch.browserpicker.common.makeCopyWithoutComponent
import com.github.redborsch.browserpicker.shared.repository.BrowserListSettings

class ChooserActivity : FragmentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        TaskCleaner().execute(activityManager, currentTaskId = taskId)

        processBrowserIntent(intent.makeCopyWithoutComponent())
    }

    private fun processBrowserIntent(intent: Intent) {
        val isExternalIntent = !intent.consumeForceInApp()
        val activityClass = if (isExternalIntent && isInMultiWindowMode) {
            MultiWindowChooserActivity::class
        } else {
            BottomSheetChooserActivity::class
        }
        val intent = AbstractChooserActivity.createIntent(this, activityClass.java, intent)
        if (isExternalIntent) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        startActivity(intent)
        finish()
    }

    /**
     * Don't pass the internal flag to the actual picker Activity.
     */
    private fun Intent.consumeForceInApp(): Boolean {
        val result = getBooleanExtra(EXTRA_FORCE_IN_APP, false)
        removeExtra(EXTRA_FORCE_IN_APP)
        return result
    }

    companion object {

        private val PREFIX get() = ChooserActivity::class.qualifiedName

        private val EXTRA_FORCE_IN_APP get() = "$PREFIX.force-in-app"

        fun createIntent(
            context: Context,
            url: String = Settings.getInstance(context).testUrl,
            customSettings: BrowserListSettings? = null,
        ) = Intent(context, ChooserActivity::class.java).apply {
            action = Intent.ACTION_VIEW
            data = url.toUri()
            if (customSettings != null) {
                AbstractChooserActivity.putCustomSettings(this, customSettings)
            }
            putExtra(EXTRA_FORCE_IN_APP, true)
        }
    }
}
