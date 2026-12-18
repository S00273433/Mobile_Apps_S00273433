package com.example.mobile_apps_s00273433.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ProjectDao {

    //reads all projects
    @Query("SELECT * FROM projects ORDER BY id DESC")
    fun observeAll(): Flow<List<Project>>

    //reads a project as a flow. updates detail screen after the room changes
    @Query("SELECT * FROM projects WHERE id = :id")
    fun observeById(id: Long): Flow<Project?>

    @Query("SELECT * FROM projects WHERE id = :id")
    suspend fun getById(id: Long): Project?

    //creates a row
    @Insert
    suspend fun insert(project: Project): Long

    //update a row matched to ID
    @Update
    suspend fun update(project: Project)

    //deletes a project
    @Delete
    suspend fun delete(project: Project)

    //update photo path
    @Query("UPDATE projects SET photoPath = :path WHERE id = :id")
    suspend fun setPhoto(id: Long, path: String)

    //updates the sensor info
    @Query("UPDATE projects SET levelDegrees = :degrees, lux = :lux WHERE id = :id")
    suspend fun setReadings(id: Long, degrees: Float?, lux: Float?)

    //when photos are still in use, so cleanup doesnt erase these files
    @Query("SELECT photoPath FROM projects WHERE photoPath IS NOT NULL")
    suspend fun getPhotoPaths(): List<String>

}