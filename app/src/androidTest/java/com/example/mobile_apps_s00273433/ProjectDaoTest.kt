package com.example.mobile_apps_s00273433

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.mobile_apps_s00273433.data.AppDatabase
import com.example.mobile_apps_s00273433.data.Project
import com.example.mobile_apps_s00273433.data.ProjectDao
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

// Crud tests using a fresh room DB
@RunWith(AndroidJUnit4::class)
class ProjectDaoTest {

    private lateinit var db: AppDatabase
    private lateinit var dao: ProjectDao

    @Before
    fun createDb() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java,
        ).allowMainThreadQueries().build()
        dao = db.projectDao()
    }

    @After
    fun closeDb() {
        db.close()
    }

    @Test
    fun insertThenRead_returnsSameProject() = runBlocking {
        val id = dao.insert(Project(title = "Hang shelves", room = "Bedroom"))
        val loaded = requireNotNull(dao.getById(id))
        assertEquals("Hang shelves", loaded.title)
        assertEquals("Bedroom", loaded.room)
    }

    @Test
    fun update_changesStoredRow() = runBlocking {
        val id = dao.insert(Project(title = "Old title"))
        val existing = requireNotNull(dao.getById(id))
        dao.update(existing.copy(title = "New title"))
        val updated = requireNotNull(dao.getById(id))
        assertEquals("New title", updated.title)
    }

    @Test
    fun delete_removesRow() = runBlocking {
        val id = dao.insert(Project(title = "Temporary"))
        val existing = requireNotNull(dao.getById(id))
        dao.delete(existing)
        assertNull(dao.getById(id))
    }

    @Test
    fun observeAll_listsNewestFirst() = runBlocking {
        dao.insert(Project(title = "First"))
        dao.insert(Project(title = "Second"))
        assertEquals(listOf("Second", "First"), dao.observeAll().first().map { it.title })
    }

    @Test
    fun setReadings_changesOnlyTheReadings() = runBlocking {
        val id = dao.insert(Project(title = "Shelf", notes = "keep me"))
        dao.setReadings(id, 0.4f, 300f)
        val project = requireNotNull(dao.getById(id))
        assertEquals(0.4f, project.levelDegrees ?: 0f, 0.001f)
        assertEquals(300f, project.lux ?: 0f, 0.001f)
        assertEquals("keep me", project.notes)
    }

    @Test
    fun getPhotoPaths_skipsProjectsWithoutPhotos() = runBlocking {
        dao.insert(Project(title = "With photo", photoPath = "/photos/a.jpg"))
        dao.insert(Project(title = "No photo"))
        assertEquals(listOf("/photos/a.jpg"), dao.getPhotoPaths())
    }
}
