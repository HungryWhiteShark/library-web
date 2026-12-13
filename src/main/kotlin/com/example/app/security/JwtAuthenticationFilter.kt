package com.example.app.security

import com.example.app.config.JwtUtil
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.core.userdetails.User
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter
import org.springframework.web.servlet.HandlerExceptionResolver
import org.springframework.security.core.userdetails.UserDetails



@Component
class JwtAuthenticationFilter(private val jwtUtil: JwtUtil,
    @Qualifier("handlerExceptionResolver") private val exceptionResolver: HandlerExceptionResolver): OncePerRequestFilter() {
    override fun doFilterInternal(request: HttpServletRequest, response: HttpServletResponse, filterChain: FilterChain) {
        try {
            val authHeader: String? = request.getHeader("Authorization")
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                filterChain.doFilter(request, response)
                return
            }

            val token = authHeader.substring(7)
            val userEmail = jwtUtil.extractEmail(token)

            if (userEmail != null && SecurityContextHolder.getContext().authentication == null) {
                val role = jwtUtil.getAllClaims(token).id
                val normalizedRole = if (role.startsWith("ROLE_")) role else "ROLE_$role"
                val authorities = listOf(SimpleGrantedAuthority(normalizedRole))
                val userDetail: UserDetails = User(userEmail, "", authorities)

                if (jwtUtil.isTokenValid(token, userEmail)) {
                    val authToken = UsernamePasswordAuthenticationToken(
                        userDetail, null, userDetail.authorities)

                    authToken.details = WebAuthenticationDetailsSource().buildDetails(request)
                    SecurityContextHolder.getContext().authentication = authToken
                }
            }

            filterChain.doFilter(request, response)
        }
        catch (e: Exception) {
            // 2. Catch ExpiredJwtException (or any JWT exception) here and send it to your GlobalExceptionHandler
            exceptionResolver.resolveException(request, response, null, e)
        }
    }
}