package com.example.app.model.dto

import com.example.app.db.UserInfo
import java.time.LocalDateTime


data class UserUpdateRequest(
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


class UserInfoResponse {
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
