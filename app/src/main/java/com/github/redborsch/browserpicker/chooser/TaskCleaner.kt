package com.github.redborsch.browserpicker.chooser

import android.app.ActivityManager
import android.os.Build
import com.github.redborsch.log.getLogger

class TaskCleaner {

    private val log = getLogger()

    fun execute(
        activityManager: ActivityManager,
        currentTaskId: Int,
    ) {
        log.d { "Current task id: $currentTaskId" }
        activityManager.appTasks
            .asSequence()
            .mapNotNull(TaskWrapper::maybeWrap)
            .ignoreTask(currentTaskId)
            .forEachIndexed { index, wrapper ->
                log.v { "Task $index ${wrapper.info}" }
                if (AbstractChooserActivity.isChooserIntent(wrapper.info.baseIntent)) {
                    log.d { "Closing task $index" }
                    wrapper.task.finishAndRemoveTask()
                }
            }
    }

    private fun Sequence<TaskWrapper>.ignoreTask(taskId: Int) = filter {
        it.id != taskId
    }
}

private class TaskWrapper private constructor(
    val task: ActivityManager.AppTask,
    val info: ActivityManager.RecentTaskInfo,
) {

    val id: Int get() = info.taskIdCompat

    companion object {
        fun maybeWrap(task: ActivityManager.AppTask): TaskWrapper? =
            task.taskInfo?.let { TaskWrapper(task, it) }

        private val ActivityManager.RecentTaskInfo.taskIdCompat: Int
            get() = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                taskId
            } else {
                @Suppress("DEPRECATION")
                id
            }
    }
}
