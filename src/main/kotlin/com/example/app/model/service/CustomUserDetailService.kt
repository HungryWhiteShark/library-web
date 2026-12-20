package com.example.app.model.service

import com.example.app.model.dto.CustomUserDetails
import com.example.app.model.enum.Role
import com.example.app.model.repo.UserInfoRepo
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.stereotype.Service



@Service
class CustomUserDetailService(private val userRepo: UserInfoRepo): UserDetailsService {

    override fun loadUserByUsername(email: String): UserDetails {
        val user = userRepo.getAuthUser(email = email) ?: throw UsernameNotFoundException("User not found: $email")

        val role = "ROLE_${Role.entries.toTypedArray()[user.role].name}"
        val authorities = listOf(SimpleGrantedAuthority(role))
        return CustomUserDetails(
            id = user.id, email = email, authorities = authorities, passwordHash = user.password
        )
    }
}
