package com.example.rewiring.data.usage

import android.content.Context
import android.app.AppOpsManager
import android.app.usage.UsageStatsManager
import android.provider.CalendarContract
import android.util.Log
import androidx.compose.foundation.interaction.HoverInteraction
import com.example.rewiring.domain.model.AppUsage
import java.util.Calendar

class UsageStatesDataSources (
    private val context: Context
){

    fun hasUsagePermission(): Boolean{


        val appOps =
            context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager

        val mode = appOps.checkOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            android.os.Process.myUid(),
            context.packageName
        )

        return mode == AppOpsManager.MODE_ALLOWED    }




    fun getTodayUsage(): List<AppUsage>{

        val usageStateManager = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager

        val calendar = Calendar.getInstance()

        val endTime = calendar.timeInMillis

        calendar.apply {

            set(Calendar.HOUR_OF_DAY,0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val startTime = calendar.timeInMillis

        val stats = usageStateManager.queryUsageStats(UsageStatsManager.INTERVAL_DAILY,startTime,endTime)

        if(stats.isNullOrEmpty()){

            Log.w("UsageTracker","no usage stats available")
            return emptyList()
        }

        val pm = context.packageManager

        return stats.filter { it.totalTimeInForeground >0}.mapNotNull {usage->

            try {
                val appInfo = pm.getApplicationInfo(usage.packageName,0)
                val appName = pm.getApplicationLabel(appInfo).toString()

                AppUsage(
                    packageName = usage.packageName,
                    appName = appName,
                    usageTimeMillis = usage.totalTimeInForeground,
                )
            }catch (e: Exception){
                null
            }




        }.sortedByDescending { it.usageTimeMillis }




    }

}