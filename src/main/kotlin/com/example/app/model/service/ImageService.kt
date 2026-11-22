package com.example.app.model.service

import com.example.app.model.repo.UserInfoRepo
import jakarta.transaction.Transactional
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.web.multipart.MultipartFile
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths
import java.nio.file.StandardCopyOption
import java.util.UUID



@Service
class ImageService(@Value($$"${app.upload.dir}") private val uploadDir: String,
                   private val userRepo: UserInfoRepo) {
    val path: Path = Paths.get(uploadDir).toAbsolutePath().normalize()

    init {
        Files.createDirectories(path)
    }


    @Transactional
    fun updateAvatar(email: String, file: MultipartFile): String {
        userRepo.getUserInfo(email = email).content.firstOrNull().let {
            it?.avatar?.let { old ->
                val oldFile = path.resolve(old).normalize()
                if (Files.exists(oldFile) && oldFile.startsWith(path)) {
                    Files.delete(oldFile)
                }
            }
        }

        val originalFileName = file.originalFilename ?: "avatar.png"
        val fileExtension = originalFileName.substringAfterLast(".", "png")
        val cleanEmail = email.trim().replace(Regex("[^A-Za-z0-9_.-]"), "_")
        val uniqueFileName = "${cleanEmail}_${UUID.randomUUID()}.$fileExtension"

        val savedPath = path.resolve(uniqueFileName)
        Files.copy(file.inputStream, savedPath, StandardCopyOption.REPLACE_EXISTING)
        return uniqueFileName
    }
}
