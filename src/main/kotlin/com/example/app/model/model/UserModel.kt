package com.example.app.model.model

import com.example.app.config.ManualCacheService
import com.example.app.db.UserInfo
import com.example.app.model.dto.PaginationResponse
import com.example.app.model.dto.UserUpdateRequest
import com.example.app.model.dto.UserInfoResponse
import com.example.app.model.dto.UserRegisterRequest
import com.example.app.model.repo.UserInfoRepo
import com.example.app.model.service.ResultDTO
import com.example.app.utils.LogUtils
import org.springframework.beans.factory.annotation.Value
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Duration



@Service
class UserModel(@Value($$"${app.upload.dir}") private val uploadDir: String, private val userRepo: UserInfoRepo,
    private val passwordEncoder: PasswordEncoder, private val manualCacheService: ManualCacheService) {

    companion object {
        private val PROFILE_CACHE_TTL: Duration = Duration.ofMinutes(10)
        private fun profileKey(id: Long): String = "user:profile:v1:$id"
        private fun emailToIdKey(email: String): String = "user:profile:v1:${email.trim().lowercase()}"
    }


    @Transactional
    fun registerUser(user: UserRegisterRequest): ResultDTO {
        return try {
            manualCacheService.getCache(user.email, UserInfoResponse::class.java)?.let {
                return ResultDTO("user-already-exist", 101)
            }

            userRepo.getOneUser(email = user.email).let {
                if (it == null) {
                    val hashedPassword = passwordEncoder.encode(user.password)
                    val new = UserInfoResponse()
                    new.citizenId = user.citizenId
                    new.fullName = user.fullName
                    new.email = user.email
                    new.birthdate = user.birthdate
                    new.gender = user.gender
                    new.phoneNumber = user.phoneNumber
                    new.role = 2
                    new.avatar = uploadDir.split("/").last() + "/" + user.avatar
                    new.timezone = user.timezone

                    val data: UserInfo = new.toUserInfo()
                    data.password = hashedPassword!!

                    userRepo.addUser(data)
                    return ResultDTO("", 100, new)
                }
            }

            LogUtils.logInfo("user-already-exist")
            ResultDTO("user-already-exist", 101)
        }
        catch (e: Exception) {
            LogUtils.logError(e.message.toString(), e)
            ResultDTO(e.message.toString(), 101)
        }
    }


    fun getAllUser(
        email: String?, fullName: String? = null, phoneNumber: String? = null, deleted: Boolean, total: Boolean? = false,
        page: Int = 0, size: Int = 0, role: Int? = null, sort: String? = null): PaginationResponse<UserInfoResponse> {
        return try {
            return userRepo.getAllUser(
                email = email, phoneNumber = phoneNumber, deleted = deleted, fullName = fullName,
                rawPage = page, rawSize = size, total = total ?: false, role = role, sort = sort
            )
        }
        catch (e: Exception) {
            LogUtils.logError(e.message.toString(), e)
            PaginationResponse()
        }
    }


    fun getUserById(id: Long): UserInfoResponse {
        val key = profileKey(id)
        manualCacheService.getCache(key, UserInfoResponse::class.java)?.let { cached ->
            return cached
        }

        userRepo.getOneUser(id = id).let {
            if (it != null) {
                manualCacheService.setCache(key, it, PROFILE_CACHE_TTL)
            }
            return it ?: throw NoSuchElementException("User not found with id: $id")
        }
    }


    fun getUserByEmail(email: String): UserInfoResponse {
        val normalizedEmail = email.trim().lowercase()
        val emailKey = emailToIdKey(normalizedEmail)

        val cacheId = manualCacheService.getCache(emailKey, String::class.java)?.toLong()
        if (cacheId != null) return getUserById(cacheId)

        userRepo.getOneUser(id = cacheId, email = email).let {
            if (it != null) {
                manualCacheService.setCache(emailKey, it.id, PROFILE_CACHE_TTL)
                manualCacheService.setCache(profileKey(it.id), it, PROFILE_CACHE_TTL)
            }
            return it ?: throw NoSuchElementException("User not found with email: $normalizedEmail")
        }
    }


    @Transactional
    fun deleteUserInfo(id: Long): ResultDTO {
        return try {
            userRepo.getOneUser(id = id).let {
                if (it != null) {
                    val data = userRepo.deleteUser(it.toUserInfo())
                    data?.let { d ->
                        manualCacheService.deleteCache(emailToIdKey(d.email))
                    }
                    manualCacheService.deleteCache(profileKey(id))

                    return ResultDTO("", 100, data?.deleted ?: false)
                }
            }

            LogUtils.logInfo("user-info-not-found")
            ResultDTO("user-info-not-found", 101)
        }
        catch (e: Exception) {
            LogUtils.logError(e.message.toString(), e)
            ResultDTO(e.message.toString(), 101)
        }
    }


    @Transactional
    fun updateUserInfo(req: UserUpdateRequest): ResultDTO {
        return try {
            userRepo.getOneUser(id = req.id).let {
                if (it != null) {
                    it.citizenId = req.citizenId
                    it.gender = req.gender
                    it.birthdate = req.birthdate
                    it.fullName = req.fullName
                    it.phoneNumber = req.phoneNumber
                    it.avatar = req.avatar
                    it.timezone = req.timezone

                    val data = userRepo.addUser(it.toUserInfo())
                    manualCacheService.deleteCache(profileKey(req.id))

                    return ResultDTO("", 100, data)
                }
            }

            LogUtils.logInfo("user-info-not-found")
            ResultDTO("user-info-not-found", 101)
        }
        catch (e: Exception) {
            LogUtils.logError(e.message.toString(), e)
            ResultDTO(e.message.toString(), 101)
        }
    }


    @Transactional
    fun changeUserPassword(email: String, oldPassword: String, newPassword: String): ResultDTO {
        return try {
            userRepo.findPassword(email).let {
                val id = it?.get("id") as Long
                if (passwordEncoder.matches(oldPassword, it["password"] as String?)) {
                    val new = passwordEncoder.encode(newPassword)!!
                    return ResultDTO("", 100, userRepo.updatePassword(email, new))
                }
            }

            LogUtils.logInfo("password-not-correct")
            ResultDTO("password-not-correct", 101)
        }
        catch (e: Exception) {
            LogUtils.logError(e.message.toString(), e)
            ResultDTO(e.message.toString(), 101)
        }
    }


    fun checkAvailableEmail(email: String): ResultDTO {
        return try {
            val res = userRepo.getOneUser(email = email)
            return ResultDTO("", 100, res == null)
        }
        catch (e: Exception) {
            LogUtils.logError(e.message.toString(), e)
            ResultDTO(e.message.toString(), 101)
        }
    }

}
