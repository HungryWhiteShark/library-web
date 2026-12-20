package com.example.app.controller

import com.example.app.base.BaseController
import com.example.app.model.dto.UserInfoRequest
import com.example.app.model.dto.UserUpdateRequest
import com.example.app.model.model.UserModel
import com.example.app.model.service.AuthenticationService
import com.example.app.model.service.ImageService
import com.example.app.utils.LogUtils
import jakarta.servlet.http.HttpServletResponse
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.web.bind.annotation.*
import org.springframework.web.multipart.MultipartFile



@RestController
@RequestMapping("/user")
class UserController(private val userModel: UserModel, private val imageService: ImageService,
                     private val authService: AuthenticationService): BaseController() {

    @PostMapping(value = ["/user"])
    fun getUserInfo(@RequestBody req: UserInfoRequest): ResponseEntity<Any> {
        return try {
            responseData(userModel.getAllUser(req.email, req.fullName, req.phoneNumber,
                req.deleted, req.total, req.page, req.size, req.role, req.sort))
        }
        catch (e: Exception) {
            LogUtils.logError(e.message.toString())
            response(500, "system-error")
        }
    }


    @GetMapping(value = ["/me"])
    fun getCurrentUser(@AuthenticationPrincipal principal: UserDetails): ResponseEntity<Any> {
        val id = userModel.getUserByEmail(principal.username).id

        return responseData(userModel.getUserById(id))
    }


    @PutMapping(value = ["/profile"], consumes = [MediaType.MULTIPART_FORM_DATA_VALUE])
    fun updateUserInfo(@RequestPart("user") req: UserUpdateRequest,
                       @RequestPart("file", required = false) file: MultipartFile?): ResponseEntity<Any> {
        return try {
            file?.let {
                req.avatar = imageService.updateAvatar(req.email, it)
            }

            val res = userModel.updateUserInfo(req)
            if (!res.success) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(mapOf("error" to "Update profile fail"))
            }
            return ResponseEntity.ok(mapOf("message" to "Update profile successfully"))
        }
        catch (e: Exception) {
            LogUtils.logError(e.message.toString())
            response(500, "system-error")
        }
    }


    @DeleteMapping(value = ["/delete"])
    fun deleteUserInfo(@RequestParam id: Long): ResponseEntity<Any> {
        return try {
            val result = userModel.deleteUserInfo(id)
            return if (result.success) responseData(result.data)
            else response(result.code, result.message)
        }
        catch (e: Exception) {
            LogUtils.logError(e.message.toString())
            response(500, "system-error")
        }
    }


    @PostMapping(value = ["/change-password"])
    fun changeUserPassword(@AuthenticationPrincipal user: UserDetails, response: HttpServletResponse,
                           @RequestParam oldPassword: String, @RequestParam newPassword: String): ResponseEntity<Any> {
        return try {
            val result = userModel.changeUserPassword(user.username, oldPassword, newPassword)
            if (!result.success) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(mapOf("error" to "Current password is incorrect"))
            }

            authService.deleteRefreshToken(email = user.username)
            val cookie = authService.createCookie(null, 0)
            response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString())

            return ResponseEntity.ok(mapOf("message" to "Password updated successfully"))
        }
        catch (e: Exception) {
            LogUtils.logError(e.message.toString())
            response(500, "system-error")
        }
    }

}
