package com.example.rewiring.domain.repository

import com.example.rewiring.data.usage.UsageStatesDataSources
import com.example.rewiring.domain.model.AppUsage

class UsageRepository (private val dataSource: UsageStatesDataSources){

    fun hasPermission(): Boolean =dataSource.hasUsagePermission()

    fun getUsage(): List<AppUsage> = dataSource.getTodayUsage()
}