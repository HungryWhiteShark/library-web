package com.example.app.db

import jakarta.persistence.*
import java.io.Serializable
import java.time.LocalDateTime



@Entity
@Table(name = UserInfo.TABLE)
data class UserInfo (
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long = 0L,

    @Column(columnDefinition = "text", nullable = false)
    var email: String = "",

    @Column(columnDefinition = "text", nullable = true)
    var citizenId: String? = null,

    @Column(columnDefinition = "text", nullable = false)
    var password: String = "",

    @Column(columnDefinition = "text", nullable = false)
    var fullName: String = "",

    @Column(updatable = true)
    var birthdate: LocalDateTime? = null,

    @Column(columnDefinition = "boolean", nullable = false)
    var gender: Boolean = true,

    @Column(columnDefinition = "text", nullable = true)
    var phoneNumber: String? = null,

    @Column(columnDefinition = "int")
    var role: Int = 2,

    @Column(columnDefinition = "text", nullable = true)
    var avatar: String? = null,

    @Column(columnDefinition = "varchar(255)", nullable = false)
    var timezone: String = "Asia/Ho_Chi_Minh",

    @Column(columnDefinition = "timestamp", updatable = false)
    var dateCreated: LocalDateTime = LocalDateTime.now(),

    @Column(columnDefinition = "timestamp", updatable = true)
    var dateUpdated: LocalDateTime = LocalDateTime.now(),

    @Column(columnDefinition = "timestamp", nullable = true)
    var deleted: LocalDateTime? = null

): Serializable {
    companion object {
        const val TABLE = "lib_user"
        const val DATE_UPDATED = "date_updated"
        const val DATE_CREATED = "date_created"
    }
}
