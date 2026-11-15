package com.example.fitnessmealtracker.data.sensor

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.example.fitnessmealtracker.data.local.AppDatabase
import com.example.fitnessmealtracker.data.local.entity.DailyStepEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PedometerService : Service(), SensorEventListener {

    private lateinit var sensorManager: SensorManager
    private var stepSensor: Sensor? = null
    private val serviceScope = CoroutineScope(Dispatchers.IO)

    companion object {
        const val CHANNEL_ID = "pedometer_channel"
        const val NOTIFICATION_ID = 123
    }

    override fun onCreate() {
        super.onCreate()
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        stepSensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)

        stepSensor?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
        startForeground(NOTIFICATION_ID, createNotification("Броене на стъпки във фонов режим..."))
    }

    private fun createNotification(content: String): Notification {
        val channelId = CHANNEL_ID
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Smart Fitness Pedometer",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(channel)
        }

        return NotificationCompat.Builder(this, channelId)
            .setContentTitle("Smart Fitness Tracker")
            .setContentText(content)
            .setSmallIcon(android.R.drawable.ic_menu_mylocation)
            .setOngoing(true)
            .build()
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type == Sensor.TYPE_STEP_COUNTER) {
            val totalSteps = event.values[0]
            val currentDate = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(Date())

            val sharedPreferences = getSharedPreferences("pedometer_prefs", Context.MODE_PRIVATE)
            val savedDate = sharedPreferences.getString("saved_date", "") ?: ""
            var baselineSteps = sharedPreferences.getFloat("baseline_steps", -1f)

            if (savedDate.isNotEmpty() && savedDate != currentDate) {
                val lastSteps = sharedPreferences.getInt("last_step_count", 0)
                serviceScope.launch {
                    val db = AppDatabase.getDatabase(applicationContext)
                    db.stepDao().insertOrUpdate(DailyStepEntity(date = savedDate, steps = lastSteps))
                }
            }

            if (savedDate != currentDate || baselineSteps < 0f || totalSteps < baselineSteps) {
                baselineSteps = totalSteps
                sharedPreferences.edit()
                    .putString("saved_date", currentDate)
                    .putFloat("baseline_steps", baselineSteps)
                    .apply()
            }

            val calculatedSteps = (totalSteps - baselineSteps).toInt()
            val stepCount = if (calculatedSteps >= 0) calculatedSteps else 0

            sharedPreferences.edit().putInt("last_step_count", stepCount).apply()

            serviceScope.launch {
                val db = AppDatabase.getDatabase(applicationContext)
                db.stepDao().insertOrUpdate(DailyStepEntity(date = currentDate, steps = stepCount))
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        sensorManager.unregisterListener(this)
    }
}