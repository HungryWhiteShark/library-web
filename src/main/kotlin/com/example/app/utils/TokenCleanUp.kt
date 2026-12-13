package com.example.app.utils

import com.example.app.db.RefreshToken
import io.jsonwebtoken.ExpiredJwtException
import org.hibernate.exception.ConstraintViolationException
import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.http.ResponseEntity
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice



@RestControllerAdvice
class GlobalExceptionHandler {
    @ExceptionHandler(ExpiredJwtException::class)
    fun handleExpiredJwt(e: ExpiredJwtException): ResponseEntity<*> {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
            .body(mapOf("error" to "Token has expired. Please refresh your session."))
    }


    @ExceptionHandler(NoSuchElementException::class)
    fun handleNotFound(ex: NoSuchElementException): ProblemDetail =
        ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.message ?: "Resource Not Found")


    @ExceptionHandler(ConstraintViolationException::class)
    fun handleNotFound(ex: ConstraintViolationException): ProblemDetail =
        ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.message ?: "Invalid request parameter")
}



@Component
class TokenCleanUp(private val jdbc: NamedParameterJdbcTemplate) {

    @Scheduled(fixedRate = 3600000) // runs every 60 mins
    fun deleteExpiryToken() {

        val params = hashMapOf<String, Any>()
        val sql = buildString {
            append(" delete from ${RefreshToken.TABLE} where expiry_date < :now ")
            params["now"] = System.currentTimeMillis()
        }

        val deleted = jdbc.update(sql, params)
        if (deleted > 0) {
            LogUtils.logInfo("Delete $deleted expired refresh tokens.")
        }
    }

}
