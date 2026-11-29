package com.example.fitnessmealtracker.ui.workouts

import android.app.Application
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorManager
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import com.example.fitnessmealtracker.data.local.AppDatabase
import com.example.fitnessmealtracker.data.local.entity.DailyStepEntity
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PedometerViewModel(application: Application) : AndroidViewModel(application) {

    private val sensorManager = application.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val stepSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)

    private val database = AppDatabase.getDatabase(application)
    private val stepDao = database.stepDao()

    var isSensorAvailable by mutableStateOf(stepSensor != null)
        private set

    private val currentDate = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(Date())

    // Наблюдаваме стъпките за текущия ден директно от Room базата данни,
    // която се актуализира от фоновата услуга (PedometerService).
    val todaySteps: Flow<Int?> = stepDao.getStepsForDate(currentDate)

    val allStepHistory: Flow<List<DailyStepEntity>> = stepDao.getAllStepHistory()
}
