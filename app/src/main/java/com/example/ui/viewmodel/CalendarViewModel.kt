package com.example.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.core.calendar.CalendarNotificationHelper
import com.example.core.calendar.IslamicCalendarEngine
import com.example.core.i18n.AppLanguage
import com.example.data.local.CalendarDao
import com.example.data.local.CalendarEventEntity
import com.example.data.local.FastingLogEntity
import com.example.data.local.RajDatabase
import com.example.data.local.SessionPreferences
import com.example.data.local.UserSessionPrefs
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.UUID

@OptIn(ExperimentalCoroutinesApi::class)
class CalendarViewModel(
    private val appContext: Context,
    private val calendarDao: CalendarDao,
    private val sessionPreferences: SessionPreferences,
    private val userId: String
) : ViewModel() {

    private var currentLanguage: AppLanguage = AppLanguage.BENGALI

    val sessionPrefs: StateFlow<UserSessionPrefs> = sessionPreferences.prefsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), UserSessionPrefs())

    val events: StateFlow<List<CalendarEventEntity>> = calendarDao.observeCalendarEvents(userId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), emptyList())

    private val _targetRamadanYear = MutableStateFlow(computeCurrentTargetRamadanYear(0))

    val fastingLogs: StateFlow<List<FastingLogEntity>> = _targetRamadanYear
        .flatMapLatest { year -> calendarDao.observeFastingLogs(userId, year) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), emptyList())

    private val _feedback = MutableStateFlow<String?>(null)
    val feedback: StateFlow<String?> = _feedback.asStateFlow()

    fun syncLanguage(language: AppLanguage) {
        currentLanguage = language
    }

    fun updateRamadanTargetYear(offsetDays: Int) {
        _targetRamadanYear.value = computeCurrentTargetRamadanYear(offsetDays)
    }

    fun clearFeedback() {
        _feedback.value = null
    }

    fun selectCity(cityId: String) {
        viewModelScope.launch {
            sessionPreferences.setCalendarCityId(cityId)
            val city = IslamicCalendarEngine.cityById(cityId)
            _feedback.value = triText(
                bn = "লোকেশন আপডেট হয়েছে: ${city.nameBn}",
                ar = "تم تحديث الموقع: ${city.nameAr}",
                en = "Location updated: ${city.nameEn}"
            )
        }
    }

    fun toggleClockFormat(use24Hour: Boolean) {
        viewModelScope.launch {
            sessionPreferences.setUse24HourClock(use24Hour)
        }
    }

    fun setHijriOffset(offset: Int) {
        viewModelScope.launch {
            val clamped = offset.coerceIn(-2, 2)
            sessionPreferences.setHijriOffsetDays(clamped)
            updateRamadanTargetYear(clamped)
        }
    }

    fun toggleFastingDay(hijriYear: Int, ramadanDay: Int, currentlyFasted: Boolean) {
        viewModelScope.launch {
            val id = "${userId}_${hijriYear}_$ramadanDay"
            calendarDao.upsertFastingLog(
                FastingLogEntity(
                    id = id,
                    userId = userId,
                    hijriYear = hijriYear,
                    ramadanDay = ramadanDay,
                    isFasted = !currentlyFasted
                )
            )
        }
    }

    fun addCalendarEvent(
        title: String,
        category: String,
        year: Int,
        month: Int,
        day: Int,
        hour24: Int,
        minute: Int,
        notifyEnabled: Boolean,
        isRecurringYearly: Boolean
    ) {
        val clean = title.trim()
        if (clean.isEmpty()) return
        val event = CalendarEventEntity(
            id = UUID.randomUUID().toString(),
            userId = userId,
            title = clean,
            category = category,
            year = year,
            month = month.coerceIn(1, 12),
            day = day.coerceIn(1, 31),
            hour24 = hour24.coerceIn(0, 23),
            minute = minute.coerceIn(0, 59),
            notifyEnabled = notifyEnabled,
            isRecurringYearly = isRecurringYearly
        )
        viewModelScope.launch {
            calendarDao.insertCalendarEvent(event)
            if (notifyEnabled) {
                val body = IslamicCalendarEngine.formatGregorianDate(year, month, day, currentLanguage)
                CalendarNotificationHelper.scheduleEventAlarm(appContext, event, body)
            }
            _feedback.value = triText(
                bn = "সংরক্ষিত হয়েছে: $clean",
                ar = "تم الحفظ: $clean",
                en = "Saved: $clean"
            )
        }
    }

    fun toggleEventNotify(event: CalendarEventEntity) {
        val next = !event.notifyEnabled
        viewModelScope.launch {
            calendarDao.setEventNotify(event.id, next)
            val updated = event.copy(notifyEnabled = next)
            if (next) {
                val body = IslamicCalendarEngine.formatGregorianDate(event.year, event.month, event.day, currentLanguage)
                CalendarNotificationHelper.scheduleEventAlarm(appContext, updated, body)
            } else {
                CalendarNotificationHelper.cancelEventAlarm(appContext, event.id)
            }
        }
    }

    fun toggleEventCompleted(event: CalendarEventEntity) {
        val next = !event.isCompleted
        viewModelScope.launch {
            calendarDao.setEventCompleted(event.id, next)
            if (next) {
                CalendarNotificationHelper.cancelEventAlarm(appContext, event.id)
            }
        }
    }

    fun deleteEvent(eventId: String) {
        viewModelScope.launch {
            CalendarNotificationHelper.cancelEventAlarm(appContext, eventId)
            calendarDao.deleteCalendarEvent(eventId)
            _feedback.value = triText(
                bn = "তারিখ ও অ্যালার্ম মুছে ফেলা হয়েছে।",
                ar = "تم حذف الموعد والتنبيه.",
                en = "Event and alarm removed."
            )
        }
    }

    fun triggerInstantNotification(title: String, body: String) {
        val shown = CalendarNotificationHelper.showNotification(
            context = appContext,
            notificationId = (System.currentTimeMillis() % 100000).toInt(),
            title = title,
            body = body
        )
        _feedback.value = if (shown) {
            triText(
                bn = "নোটিফিকেশন পাঠানো হয়েছে!",
                ar = "تم إرسال الإشعار بنجاح!",
                en = "Notification sent!"
            )
        } else {
            triText(
                bn = "অ্যাপ অ্যালার্ট প্রস্তুত। সিস্টেম নোটিফিকেশনের জন্য অনুমতি দিন।",
                ar = "التنبيه جاهز. يرجى منح إذن الإشعارات.",
                en = "Alert ready. Enable notification permission for system tray alerts."
            )
        }
    }

    private fun triText(bn: String, ar: String, en: String): String = when (currentLanguage) {
        AppLanguage.BENGALI -> bn
        AppLanguage.ARABIC -> ar
        else -> en
    }

    companion object {
        private fun computeCurrentTargetRamadanYear(offsetDays: Int): Int {
            val cal = IslamicCalendarEngine.nowBangladeshCalendar()
            return IslamicCalendarEngine.getTargetRamadanHijriYear(
                todayYear = cal.get(Calendar.YEAR),
                todayMonth = cal.get(Calendar.MONTH) + 1,
                todayDay = cal.get(Calendar.DAY_OF_MONTH),
                offsetDays = offsetDays
            )
        }

        fun factory(context: Context, userId: String): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val appCtx = context.applicationContext
                val db = RajDatabase.getInstance(appCtx)
                CalendarViewModel(
                    appContext = appCtx,
                    calendarDao = db.calendarDao(),
                    sessionPreferences = SessionPreferences(appCtx),
                    userId = userId
                )
            }
        }
    }
}
