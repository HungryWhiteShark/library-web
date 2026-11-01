package com.example.app.utils

import org.springframework.context.annotation.Configuration
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer



@Configuration
class WebConfig: WebMvcConfigurer {
    override fun addResourceHandlers(handler: ResourceHandlerRegistry) {
        handler.addResourceHandler("/avatars/**")
            .addResourceLocations("file:uploads/avatars/")

    }

}
