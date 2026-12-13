package com.example.app.model.service

import com.example.app.model.repo.UserInfoRepo
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate
import org.springframework.security.core.userdetails.User
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.stereotype.Service



@Service
class CustomUserDetailService(private val jdbc: NamedParameterJdbcTemplate, private val db: DatabaseService): UserDetailsService {

    override fun loadUserByUsername(email: String): UserDetails {
        val data = UserInfoRepo(jdbc, db).findPassword(email) ?:
            throw UsernameNotFoundException("User not found: $email")
        
        return User.builder().username(email)
            .password(data["password"] as String?)
            // .roles(this.role.toString())
            .build()
    }
}
