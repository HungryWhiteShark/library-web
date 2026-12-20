package com.example.app.model.repo

import com.example.app.db.UserInfo
import com.example.app.model.dto.PaginationResponse
import com.example.app.model.dto.UserAuthResponse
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
    fun getAllUser(password: String? = null, email: String? = null, total: Boolean = false,
                    phoneNumber: String? = null, fullName: String? = null, role: Int? = null, sort: String? = null, deleted: Boolean = false,
                    rawPage: Int = 0, rawSize: Int = 20): PaginationResponse<UserInfoResponse> {
        val params = hashMapOf<String, Any>()
        val page = rawPage.coerceAtLeast(0)
        val size = rawSize.coerceIn(1, 100)

        fun sql(totalCount: Boolean = false) = buildString {
            if (totalCount) {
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

            fullName?.let {
                append(" and lower(${sortColumnMap[UserInfo::fullName.name]}) like '%' || :fullName || '%' ")
                params["fullName"] = it.lowercase()
            }

            phoneNumber?.let {
                append(" and ${sortColumnMap[UserInfo::phoneNumber.name]}  like '%' || :phoneNumber || '%' ")
                params["phoneNumber"] = it
            }
            password?.let {
                append(" and ${UserInfo::password.name} = :password ")
                params["password"] = it
            }
            role?.let {
                append(" and ${UserInfo::role.name} = :role ")
                params["role"] = it
            }

            if (!totalCount) {
                sort?.let {
                    val expr = sortExpression(it)
                    append(" $expr ")
                } ?: {
                    append(" order by ${UserInfo.DATE_UPDATED} desc, ${UserInfo.DATE_CREATED} desc ")
                }
                append(" limit :size offset :offset ")
                params["size"] = size
                params["offset"] = size * page
            }
        }.trimIndent()

        val content = jdbc.query(sql(false), params,
            BeanPropertyRowMapper(UserInfoResponse::class.java)
        )

        if (total) {
            val totalUsers = jdbc.queryForObject(sql(true), params, Long::class.java) ?: 0L
            val totalPages = if (totalUsers == 0L) 0 else ((totalUsers + size - 1) / size).toInt()
            return PaginationResponse(content, page, size, totalUsers, totalPages)
        }

        return PaginationResponse(content, 0, 0, 0, 0)
    }


    fun getOneUser(email: String? = null, id: Long? = null): UserInfoResponse? {
        val params = hashMapOf<String, Any>()

        val sql = buildString {
            append(" select * from ${UserInfo.TABLE} where ${UserInfo::deleted.name} is null ")
            email?.let {
                append(" and ${UserInfo::email.name} = :email ")
                params["email"] = it
            }
            id?.let {
                append(" and ${UserInfo::id.name} = :id ")
                params["id"] = id
            }
        }

        return jdbc.query(sql, params,
            BeanPropertyRowMapper(UserInfoResponse::class.java)
        ).firstOrNull()
    }


    fun getAuthUser(email: String): UserAuthResponse? {
        val params = hashMapOf<String, Any>()

        val sql = buildString {
            append(" select id, email, password, role from ${UserInfo.TABLE} where ${UserInfo::deleted.name} is null ")
            append(" and ${UserInfo::email.name} = :email ")
            params["email"] = email
        }

        return jdbc.query(sql, params,
            BeanPropertyRowMapper(UserAuthResponse::class.java)
        ).firstOrNull()
    }


    fun findPassword(email: String): HashMap<*, *>? {
        val params = hashMapOf<String, Any>("email" to email)
        val sql = " select id, password from ${UserInfo.TABLE} where ${UserInfo::deleted.name} is null " +
                " and ${UserInfo::email.name} = :email ".trimIndent()

        return jdbc.queryForObject(sql, params, HashMap::class.java)
    }


    fun updatePassword(email: String, password: String): Boolean {
        val params = hashMapOf<String, Any>()
        val updateSql = " update ${UserInfo.TABLE} set ${UserInfo::password.name} = :password " +
                " where ${UserInfo::email.name} = :email and ${UserInfo::deleted.name} is not null"

        params["email"] = email
        params["password"] = password
        val rowsAffected = jdbc.update(updateSql, params)
        return rowsAffected == 1
    }


    fun addUser(data: UserInfo): UserInfo? = db.save(data)


    fun deleteUser(data: UserInfo): UserInfo? {
        data.deleted = LocalDateTime.now()
        return db.save(data)
    }


    fun sortExpression(sort: String): String {
        val parts = sort.split(",")
        val columnName = sortColumnMap[parts[0]]
        val order = parts[1]
        return "order by lower($columnName) $order nulls last"
    }


    private val sortColumnMap: Map<String, String> = mapOf(
        "fullName" to "full_name",
        "email" to "email",
        "phoneNumber" to "phone_number"
    )

}
