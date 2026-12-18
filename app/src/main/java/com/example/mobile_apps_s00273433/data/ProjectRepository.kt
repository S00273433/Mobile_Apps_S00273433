package com.example.mobile_apps_s00273433.data

import kotlinx.coroutines.flow.Flow

class ProjectRepository(private val dao: ProjectDao)
{
    fun observeAll(): Flow<List<Project>> = dao.observeAll()
    fun observe(id: Long): Flow<Project?> = dao.observeById(id)

    suspend fun get(id: Long): Project? = dao.getById(id)
    suspend fun add(project: Project): Long = dao.insert(project)
    suspend fun update(project: Project) = dao.update(project)
    suspend fun delete(project: Project) = dao.delete(project)
    suspend fun savePhoto(id: Long, path: String) = dao.setPhoto(id, path)
    suspend fun saveReadings(id: Long, degrees: Float?, lux: Float?) = dao.setReadings(id, degrees, lux)
}
