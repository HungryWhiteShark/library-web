package com.example.app.model.dto

import com.example.app.db.UserInfo
import java.time.LocalDateTime


data class UserUpdateRequest(
    var id: Long = 0L,
    var email: String = "",
    var fullName: String = "",
    var avatar: String? = null,
    var birthdate: LocalDateTime? = null,
    var citizenId: String? = null,
    var gender: Boolean = true,
    var phoneNumber: String? = null,
    var timezone: String = ""
)


data class UserRegisterRequest(
    var email: String = "",
    var password: String = "",
    var fullName: String = "",
    var avatar: String? = null,
    var birthdate: LocalDateTime? = null,
    var citizenId: String? = null,
    var gender: Boolean = true,
    var phoneNumber: String? = null,
    var timezone: String = ""
)


data class UserAuthResponse(
    val id: Long = 0L,
    val email: String = "",
    val password: String = "",
    val role: Int = 2
)


data class UserInfoRequest(
    val email: String? = null,
    val phoneNumber: String? = null,
    val fullName: String? = null,
    val deleted: Boolean = false,
    val total: Boolean = false,
    val page: Int = 1,
    val size: Int = 10,
    val role: Int = 2,
    val sort: String? = null
)


class UserInfoResponse {
    var id: Long = 0L
    var citizenId: String? = null
    var fullName: String = ""
    var email: String = ""
    var birthdate: LocalDateTime? = null
    var gender: Boolean = true
    var phoneNumber: String? = null
    var role: Int = 0
    var avatar: String? = null
    var timezone: String = ""


    fun toUserInfo(): UserInfo {
        return UserInfo(
            id = this.id,
            fullName = this.fullName,
            email = this.email,
            gender = this.gender,
            citizenId = this.citizenId,
            birthdate = this.birthdate,
            phoneNumber = this.phoneNumber,
            role = this.role,
            avatar = this.avatar,
            timezone = this.timezone
        )
    }
}
