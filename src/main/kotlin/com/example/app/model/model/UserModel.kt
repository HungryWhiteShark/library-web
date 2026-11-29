package com.example.app.model.model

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



@Service
class UserModel(@Value($$"${app.upload.dir}") private val uploadDir: String,
    private val userRepo: UserInfoRepo,
    private val passwordEncoder: PasswordEncoder) {

    fun registerUser(user: UserRegisterRequest): ResultDTO {
        return try {
            userRepo.getUserInfo(email = user.email, citizenId = user.citizenId).content.firstOrNull().let {
                if (it == null) {
                    val hashedPassword = passwordEncoder.encode(user.password)
                    val new = UserInfo(
                        email = user.email,
                        phoneNumber = user.phoneNumber,
                        citizenId = user.citizenId,
                        password = hashedPassword!!,
                        fullName = user.fullName,
                        birthdate = user.birthdate,
                        gender = user.gender,
                        avatar = uploadDir.split("/").last() + "/" + user.avatar,
                        role = 2
                    )
                    return ResultDTO("", 100, userRepo.addUser(new))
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


    fun getUserInfo(email: String?, citizenId: String?, deleted: Boolean, total: Boolean = false,
                    page: Int = 0, size: Int = 0, role: Int? = null): PaginationResponse<UserInfoResponse> {
        return try {
            println(role)
            return userRepo.getUserInfo(
                email = email, citizenId = citizenId, deleted = deleted,
                rawPage = page, rawSize = size, total = total, role = role
            )
        }
        catch (e: Exception) {
            LogUtils.logError(e.message.toString(), e)
            PaginationResponse()
        }
    }


    fun deleteUserInfo(email: String): ResultDTO {
        return try {
            userRepo.getUserInfo(email = email).content.firstOrNull().let {
                if (it != null) {
                    return ResultDTO("", 100, userRepo.deleteUser(it.toUserInfo()))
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


    fun updateUserInfo(req: UserUpdateRequest): ResultDTO {
        return try {
            userRepo.getUserInfo(email = req.email).content.firstOrNull().let {
                if (it != null) {
                    it.citizenId = req.citizenId
                    it.gender = req.gender
                    it.birthdate = req.birthdate
                    it.fullName = req.fullName
                    it.phoneNumber = req.phoneNumber
                    it.avatar = req.avatar
                    it.timezone = req.timezone

                    userRepo.addUser(it.toUserInfo())
                    return ResultDTO("", 100)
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


    fun changeUserPassword(email: String, oldPassword: String, newPassword: String): ResultDTO {
        return try {
            userRepo.findPassword(email = email).let {
                if (passwordEncoder.matches(oldPassword, it)) {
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
            val res = userRepo.getUserInfo(email = email).content.firstOrNull()
            return ResultDTO("", 100, res == null)
        }
        catch (e: Exception) {
            LogUtils.logError(e.message.toString(), e)
            ResultDTO(e.message.toString(), 101)
        }
    }

}
