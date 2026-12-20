package com.example.app.model.dto

import org.springframework.security.core.GrantedAuthority
import org.springframework.security.core.userdetails.UserDetails


data class CustomUserDetails(val id: Long, private val email: String,
    private val passwordHash: String?, private val authorities: Collection<GrantedAuthority>): UserDetails {
    override fun getUsername(): String = email
    override fun getPassword(): String? = passwordHash
    override fun getAuthorities(): Collection<GrantedAuthority> = authorities
    override fun isAccountNonExpired(): Boolean = true
    override fun isCredentialsNonExpired(): Boolean = true
}
