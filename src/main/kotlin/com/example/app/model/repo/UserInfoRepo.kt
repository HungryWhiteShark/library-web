package com.example.app.model.repo

import com.example.app.db.UserInfo
import com.example.app.model.dto.PaginationResponse
import com.example.app.model.dto.UserInfoResponse
import com.example.app.model.service.DatabaseService
import jakarta.transaction.Transactional
import org.springframework.jdbc.core.BeanPropertyRowMapper
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate
import org.springframework.stereotype.Repository
import java.time.LocalDateTime
import kotlin.collections.set


@Repository
@Transactional
class UserInfoRepo(private val jdbc: NamedParameterJdbcTemplate, private val db: DatabaseService) {
    fun getUserInfo(password: String? = null, email: String? = null, total: Boolean = false,
                    citizenId: String? = null, role: Int? = null, deleted: Boolean = false, rawPage: Int = 0, rawSize: Int = 20): PaginationResponse<UserInfoResponse> {
        val params = hashMapOf<String, Any>()
        val page = rawPage.coerceAtLeast(0)
        val size = rawSize.coerceIn(1, 100)

        fun sql(total: Boolean = false) = buildString {
            if (total) {
                append(" select count(*) from ${UserInfo.TABLE} where 1 = 1 ")
            }
            else {
                append(" select * from ${UserInfo.TABLE} where 1 = 1 ")
            }
            email?.let {
                append(" and ${UserInfo::email.name} = :email ")
                params["email"] = it
            }
            if (deleted) {
                append(" and ${UserInfo::deleted.name} is not null ")
            }
            else append(" and ${UserInfo::deleted.name} is null ")
            citizenId?.let {
                append(" and ${UserInfo::citizenId.name} = :citizen ")
                params["citizen"] = it
            }
            password?.let {
                append(" and ${UserInfo::password.name} = :password ")
                params["password"] = it
            }
            role?.let {

                append(" and ${UserInfo::role.name} = :role ")
                params["role"] = it
            }

            if (!total) {
                append(" order by ${UserInfo.DATE_UPDATED} desc, ${UserInfo.DATE_CREATED} desc ")
                append(" limit :size offset :offset ")
                params["size"] = size
                params["offset"] = size * page
            }
        }.trimIndent()

        val content = jdbc.query(
            sql(false), params,
            BeanPropertyRowMapper(UserInfoResponse::class.java)
        )

        val totalCount = jdbc.queryForObject(sql(true), params, Long::class.java) ?: 0L
        val totalPages = if (totalCount == 0L) 0 else ((totalCount + size - 1) / size).toInt()
        return PaginationResponse(content, page, size, totalCount, totalPages)

    }


    fun findPassword(email: String): String? {
        val params = hashMapOf<String, Any>()

        val sql = " select password from ${UserInfo.TABLE} where ${UserInfo::deleted.name} is null " +
                " and ${UserInfo::email.name} = :email "
        params["email"] = email

        return jdbc.queryForObject(sql, params, String::class.java)
    }


    fun updatePassword(email: String, password: String): Boolean {
        val params = hashMapOf<String, Any>()
        val updateSql = " update ${UserInfo.TABLE} set ${UserInfo::password.name} = :pass " +
                " where ${UserInfo::email.name} = :email and ${UserInfo::deleted.name} is not null"

        params["email"] = email
        params["pass"] = password
        val rowsAffected = jdbc.update(updateSql, params)
        return rowsAffected == 1
    }


    fun addUser(data: UserInfo): UserInfo? = db.save(data)


    fun deleteUser(data: UserInfo): UserInfo? {
        data.deleted = LocalDateTime.now()
        return db.save(data)
    }

}
