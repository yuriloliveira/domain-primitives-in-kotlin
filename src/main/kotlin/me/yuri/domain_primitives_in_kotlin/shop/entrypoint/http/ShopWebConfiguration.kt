package me.yuri.domain_primitives_in_kotlin.shop.entrypoint.http

import me.yuri.domain_primitives_in_kotlin.shop.domain.HeroName
import org.springframework.context.annotation.Configuration
import org.springframework.format.FormatterRegistry
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer

@Configuration(proxyBeanMethods = false)
class ShopWebConfiguration : WebMvcConfigurer {
    override fun addFormatters(registry: FormatterRegistry) {
        registry.addConverter(String::class.java, HeroName::class.java, HeroName::of)
    }
}
