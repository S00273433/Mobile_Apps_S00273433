package com.example.mobile_apps_s00273433.sensors

import android.content.Context
import android.hardware.*
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.*

fun Context.hasSensor(type: Int): Boolean =
    getSystemService(SensorManager::class.java)?.getDefaultSensor(type) != null

fun Context.sensorValues(type: Int): Flow<FloatArray> = callbackFlow {
    val manager = getSystemService(SensorManager::class.java)
    val sensor = manager?.getDefaultSensor(type)
    if (manager == null || sensor == null) {
        close()
        return@callbackFlow
    }  //live values, ends if the phone lacks that sensor

    val listener = object : SensorEventListener {
    override fun onSensorChanged(event: SensorEvent) {
        trySend(event.values.copyOf()) //array reused by OS
    }
    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
}
    manager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)
    awaitClose { manager.unregisterListener(listener) }
}.conflate() //only keeps newest ui reading