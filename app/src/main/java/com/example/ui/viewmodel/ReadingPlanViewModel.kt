package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.AppDatabase
import com.example.data.database.entities.ReadingPlanDay
import com.example.data.database.entities.ReadingPlanEntity
import com.example.data.database.entities.ReadingPlanProgressEntity
import com.example.data.repository.ReaderRepository
import com.example.notification.NotificationHelper
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ReadingPlanViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ReaderRepository(AppDatabase.getDatabase(application))

    val plans: StateFlow<List<ReadingPlanEntity>> = repository.allReadingPlans
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalDaysCompleted: StateFlow<Int> = repository.totalDaysCompleted
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    private val _selectedPlanId = MutableStateFlow<String?>(null)
    val selectedPlanId: StateFlow<String?> = _selectedPlanId.asStateFlow()

    private val _selectedPlan = MutableStateFlow<ReadingPlanEntity?>(null)
    val selectedPlan: StateFlow<ReadingPlanEntity?> = _selectedPlan.asStateFlow()

    private val _planDays = MutableStateFlow<List<ReadingPlanDay>>(emptyList())
    val planDays: StateFlow<List<ReadingPlanDay>> = _planDays.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val currentPlanProgress: StateFlow<List<ReadingPlanProgressEntity>> = _selectedPlanId
        .flatMapLatest { planId ->
            if (planId != null) {
                repository.getProgressForPlan(planId)
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Notification Reminder state
    private val _isReminderEnabled = MutableStateFlow(true)
    val isReminderEnabled: StateFlow<Boolean> = _isReminderEnabled.asStateFlow()

    private val _reminderTimeStr = MutableStateFlow("08:00 AM")
    val reminderTimeStr: StateFlow<String> = _reminderTimeStr.asStateFlow()

    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()

    init {
        viewModelScope.launch {
            plans.collect { planList ->
                if (planList.isNotEmpty() && _selectedPlanId.value == null) {
                    selectPlan(planList.first().id)
                } else if (planList.isEmpty()) {
                    _selectedPlanId.value = null
                    _selectedPlan.value = null
                    _planDays.value = emptyList()
                }
            }
        }
    }

    fun selectPlan(planId: String) {
        _selectedPlanId.value = planId
        viewModelScope.launch {
            val plan = repository.getPlanById(planId)
            _selectedPlan.value = plan
            if (plan != null) {
                _planDays.value = parsePlanDays(plan.daysJson)
            }
        }
    }

    fun toggleDayCompleted(dayNumber: Int, isCompletedNow: Boolean) {
        val planId = _selectedPlanId.value ?: return
        viewModelScope.launch {
            repository.toggleDayCompleted(planId, dayNumber, isCompletedNow)
        }
    }

    fun setReminderEnabled(enabled: Boolean) {
        _isReminderEnabled.value = enabled
    }

    fun setReminderTime(timeStr: String) {
        _reminderTimeStr.value = timeStr
    }

    fun triggerTestNotification() {
        val planTitle = _selectedPlan.value?.title ?: "Foundations of Faith"
        NotificationHelper.sendDailyReadingReminder(getApplication(), planTitle)
    }

    private fun parsePlanDays(json: String): List<ReadingPlanDay> {
        return try {
            val type = Types.newParameterizedType(List::class.java, ReadingPlanDay::class.java)
            val adapter = moshi.adapter<List<ReadingPlanDay>>(type)
            adapter.fromJson(json) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }
}
