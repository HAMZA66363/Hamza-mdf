package com.example.data.repository

import com.example.data.local.*
import kotlinx.coroutines.flow.Flow

class MdfRepository(private val dao: MdfDao) {

    // Clients
    val allClients: Flow<List<ClientEntity>> = dao.getAllClients()

    suspend fun insertClient(client: ClientEntity): Long = dao.insertClient(client)

    suspend fun deleteClient(client: ClientEntity) = dao.deleteClient(client)

    // Projects
    val allProjects: Flow<List<ProjectEntity>> = dao.getAllProjects()

    suspend fun getProjectById(id: Long): ProjectEntity? = dao.getProjectById(id)

    suspend fun insertProject(project: ProjectEntity): Long = dao.insertProject(project)

    suspend fun updateProject(project: ProjectEntity) = dao.updateProject(project)

    suspend fun deleteProject(project: ProjectEntity) = dao.deleteProject(project)

    // Materials
    val allMaterials: Flow<List<MaterialItemEntity>> = dao.getAllMaterials()

    suspend fun insertMaterial(material: MaterialItemEntity): Long = dao.insertMaterial(material)

    suspend fun updateMaterial(material: MaterialItemEntity) = dao.updateMaterial(material)

    suspend fun deleteMaterial(material: MaterialItemEntity) = dao.deleteMaterial(material)

    // Cut Parts
    fun getCutPartsForProject(projectId: Long): Flow<List<CutPartEntity>> =
        dao.getCutPartsForProject(projectId)

    suspend fun saveCutPartsForProject(projectId: Long, parts: List<CutPartEntity>) {
        dao.deleteCutPartsForProject(projectId)
        dao.insertCutParts(parts)
    }

    suspend fun seedSampleDataIfEmpty() {
        // Will be called on first launch to prepopulate sample MDF sheets & Blum/Hettich accessories
    }
}
