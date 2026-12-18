package com.example.mobile_apps_s00273433.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "projects")
data class Project(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val room: String = "",
    val notes: String = "",
    val photoPath: String? = null,
    val levelDegrees: Float? = null,
    val lux: Float? = null,
)
