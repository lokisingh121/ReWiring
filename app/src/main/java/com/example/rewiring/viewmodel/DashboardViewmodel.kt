package com.example.rewiring.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.rewiring.data.usage.UsageStatesDataSources
import com.example.rewiring.domain.model.AppUsage
import com.example.rewiring.domain.repository.UsageRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch


class DashboardViewmodel (
    application: Application

): AndroidViewModel(application){

    private val reprostory = UsageRepository(UsageStatesDataSources(application))

    private val _hasPermission = MutableStateFlow(false)
    val hasPermission: StateFlow<Boolean> = _hasPermission

    private val _usageList = MutableStateFlow<List<AppUsage>>(emptyList())
    val usageList: StateFlow<List<AppUsage>> = _usageList

    fun refreshPermission(){
        _hasPermission.value = reprostory.hasPermission()
    }

    fun loadUsage(){
        viewModelScope.launch {

            _usageList.value = reprostory.getUsage()
        }
    }

}