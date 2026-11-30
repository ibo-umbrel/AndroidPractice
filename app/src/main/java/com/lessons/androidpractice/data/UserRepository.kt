package com.lessons.androidpractice.data

import com.lessons.androidpractice.di.IoDispatcher
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

interface UserRepository
{
    suspend fun users(perPage: Int): ApiResult<List<User>>

    suspend fun user(login: String): ApiResult<User>
}

// Loads users from GitHub and keeps a copy in Room. When the network fails the cached list is returned.
class GitHubUserRepository @Inject constructor(
    private val service: GitHubService,
    private val userDao: UserDao,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : UserRepository
{
    init
    {
        println("created GitHubUserRepository")
    }

    override suspend fun users(perPage: Int): ApiResult<List<User>> = withContext(ioDispatcher) {
        val result = safeApiCall { service.users(perPage) }
        when (result)
        {
            is ApiResult.Success -> userDao.insertAll(result.data)
            is ApiResult.NetworkError ->
            {
                val cached = userDao.getAll()
                if (cached.isNotEmpty())
                {
                    return@withContext ApiResult.Success(cached)
                }
            }
            is ApiResult.HttpError -> Unit
        }
        result
    }

    override suspend fun user(login: String): ApiResult<User> = withContext(ioDispatcher) {
        safeApiCall { service.user(login) }
    }
}
