package com.example.app

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.ConfigurationPropertiesScan
import org.springframework.boot.runApplication
import org.springframework.cache.annotation.EnableCaching
import org.springframework.scheduling.annotation.EnableScheduling



@EnableScheduling
@SpringBootApplication
@ConfigurationPropertiesScan
@EnableCaching
class LibraryWebApplication

fun main(args: Array<String>) {
	runApplication<LibraryWebApplication>(*args)
}
