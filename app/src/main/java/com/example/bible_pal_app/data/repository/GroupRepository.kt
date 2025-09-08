package com.example.bible_pal_app.data.repository

import com.example.bible_pal_app.data.api.ApiService
import com.example.bible_pal_app.data.model.*

interface GroupRepository {
    suspend fun getGroups(): Result<List<Group>>
    suspend fun getCommunityGroups(): Result<List<Group>>
    suspend fun createGroup(name: String, description: String, isPrivate: Boolean = false, maxMembers: Int? = null): Result<Group>
    suspend fun joinGroup(groupId: String): Result<Unit>
    suspend fun leaveGroup(groupId: String): Result<Unit>
    suspend fun getUserGroups(): Result<List<Group>>
    suspend fun getDiscoverableGroups(): Result<List<Group>>
    suspend fun getPastors(): Result<List<User>>
}

class GroupRepositoryImpl(
    private val apiService: ApiService
) : GroupRepository {
    
    override suspend fun getGroups(): Result<List<Group>> {
        return try {
            val response = apiService.getGroups()
            if (response.isSuccessful) {
                val groups = response.body()
                if (groups != null) {
                    Result.success(groups)
                } else {
                    Result.failure(Exception("No groups found"))
                }
            } else {
                Result.failure(Exception(response.message()))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun getCommunityGroups(): Result<List<Group>> {
        return try {
            val response = apiService.getCommunityGroups()
            if (response.isSuccessful) {
                val groups = response.body()
                if (groups != null) {
                    Result.success(groups)
                } else {
                    Result.failure(Exception("No community groups found"))
                }
            } else {
                Result.failure(Exception(response.message()))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun createGroup(
        name: String,
        description: String,
        isPrivate: Boolean,
        maxMembers: Int?
    ): Result<Group> {
        return try {
            val response = apiService.createGroup(
                GroupRequest(name, description, isPrivate)
            )
            if (response.isSuccessful) {
                val group = response.body()
                if (group != null) {
                    Result.success(group)
                } else {
                    Result.failure(Exception("Failed to create group"))
                }
            } else {
                Result.failure(Exception(response.message()))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun joinGroup(groupId: String): Result<Unit> {
        return try {
            val response = apiService.joinGroup(groupId)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(response.message()))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun leaveGroup(groupId: String): Result<Unit> {
        return try {
            val response = apiService.leaveGroup(groupId)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(response.message()))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun getUserGroups(): Result<List<Group>> {
        return try {
            val response = apiService.getUserGroups()
            if (response.isSuccessful) {
                val groups = response.body() ?: emptyList()
                Result.success(groups)
            } else {
                Result.failure(Exception(response.message()))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun getDiscoverableGroups(): Result<List<Group>> {
        return try {
            val response = apiService.getDiscoverableGroups()
            if (response.isSuccessful) {
                val groups = response.body() ?: emptyList()
                Result.success(groups)
            } else {
                Result.failure(Exception(response.message()))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun getPastors(): Result<List<User>> {
        return try {
            val response = apiService.getPastors()
            if (response.isSuccessful) {
                val pastors = response.body() ?: emptyList()
                Result.success(pastors)
            } else {
                Result.failure(Exception(response.message()))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
