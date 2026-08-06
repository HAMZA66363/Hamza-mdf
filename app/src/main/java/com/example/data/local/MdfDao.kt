package com.example.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface MdfDao {

    // Clients
    @Query("SELECT * FROM clients ORDER BY createdAt DESC")
    fun getAllClients(): Flow<List<ClientEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClient(client: ClientEntity): Long

    @Delete
    suspend fun deleteClient(client: ClientEntity)

    // Projects
    @Query("SELECT * FROM projects ORDER BY createdAt DESC")
    fun getAllProjects(): Flow<List<ProjectEntity>>

    @Query("SELECT * FROM projects WHERE id = :id")
    suspend fun getProjectById(id: Long): ProjectEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProject(project: ProjectEntity): Long

    @Update
    suspend fun updateProject(project: ProjectEntity)

    @Delete
    suspend fun deleteProject(project: ProjectEntity)

    // Materials
    @Query("SELECT * FROM materials ORDER BY name ASC")
    fun getAllMaterials(): Flow<List<MaterialItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMaterial(material: MaterialItemEntity): Long

    @Update
    suspend fun updateMaterial(material: MaterialItemEntity)

    @Delete
    suspend fun deleteMaterial(material: MaterialItemEntity)

    // Cut Parts
    @Query("SELECT * FROM cut_parts WHERE projectId = :projectId")
    fun getCutPartsForProject(projectId: Long): Flow<List<CutPartEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCutPart(part: CutPartEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCutParts(parts: List<CutPartEntity>)

    @Query("DELETE FROM cut_parts WHERE projectId = :projectId")
    suspend fun deleteCutPartsForProject(projectId: Long)
}
