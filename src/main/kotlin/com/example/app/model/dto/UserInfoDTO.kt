package com.example.app.model.dto

import com.example.app.db.UserInfo
import java.time.LocalDateTime


data class UserInfoRequest(
    var email: String = "",
    var password: String = "",
    var citizenId: String? = null,
    var fullName: String = "",
    var birthdate: LocalDateTime? = null,
    var gender: Boolean = true,
    var phoneNumber: String? = null,
    var avatar: String? = null,
    var role: Int = 2
)


class UserInfoResponse {
    var citizenId: String? = null
    var fullName: String = ""
    var email: String = ""
    var password: String = ""
    var birthdate: LocalDateTime? = null
    var gender: Boolean = true
    var phoneNumber: String? = null
    var role: Int = 0
    var avatar: String? = null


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
            password = this.password
        )
    }
}
