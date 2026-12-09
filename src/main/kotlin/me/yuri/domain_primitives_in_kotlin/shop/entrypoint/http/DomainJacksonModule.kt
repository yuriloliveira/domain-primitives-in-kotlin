package me.yuri.domain_primitives_in_kotlin.shop.entrypoint.http

import me.yuri.domain_primitives_in_kotlin.shop.domain.HeroName
import me.yuri.domain_primitives_in_kotlin.shop.domain.Password
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import tools.jackson.core.JsonGenerator
import tools.jackson.core.JsonParser
import tools.jackson.core.JsonToken
import tools.jackson.databind.DeserializationContext
import tools.jackson.databind.KeyDeserializer
import tools.jackson.databind.SerializationContext
import tools.jackson.databind.ValueDeserializer
import tools.jackson.databind.ValueSerializer
import tools.jackson.databind.module.SimpleModule

@Configuration(proxyBeanMethods = false)
class DomainJacksonConfiguration {
    @Bean
    fun domainJacksonModule(): SimpleModule =
        SimpleModule("shop-domain").apply {
            addSerializer(HeroName::class.java, HeroNameSerializer())
            addDeserializer(HeroName::class.java, HeroNameDeserializer())
            addKeyDeserializer(HeroName::class.java, HeroNameKeyDeserializer())
            addSerializer(Password::class.java, PasswordSerializer())
            addKeySerializer(Password::class.java, PasswordSerializer())
            addDeserializer(Password::class.java, PasswordDeserializer())
            addKeyDeserializer(Password::class.java, PasswordKeyDeserializer())
        }
}

private class HeroNameSerializer : ValueSerializer<HeroName>() {
    override fun serialize(value: HeroName, generator: JsonGenerator, context: SerializationContext) {
        generator.writeString(value.value)
    }
}

private class HeroNameDeserializer : ValueDeserializer<HeroName>() {
    override fun deserialize(parser: JsonParser, context: DeserializationContext): HeroName {
        if (!parser.hasToken(JsonToken.VALUE_STRING)) {
            return context.reportInputMismatch(HeroName::class.java, "A hero name must be a string")
        }
        return validated(HeroName::class.java, context) { HeroName.of(parser.string) }
    }
}

private class HeroNameKeyDeserializer : KeyDeserializer() {
    override fun deserializeKey(key: String, context: DeserializationContext): HeroName =
        validated(HeroName::class.java, context) { HeroName.of(key) }
}

private class PasswordSerializer : ValueSerializer<Password>() {
    override fun serialize(value: Password, generator: JsonGenerator, context: SerializationContext) {
        context.reportMappingProblem("Passwords cannot be serialized")
    }
}

private class PasswordDeserializer : ValueDeserializer<Password>() {
    override fun deserialize(parser: JsonParser, context: DeserializationContext): Password {
        if (!parser.hasToken(JsonToken.VALUE_STRING)) {
            return context.reportInputMismatch(Password::class.java, "A password must be a string")
        }
        return validated(Password::class.java, context) { Password.of(parser.string) }
    }
}

private class PasswordKeyDeserializer : KeyDeserializer() {
    override fun deserializeKey(key: String, context: DeserializationContext): Password =
        validated(Password::class.java, context) { Password.of(key) }
}

private inline fun <T> validated(type: Class<T>, context: DeserializationContext, create: () -> T): T =
    try {
        create()
    } catch (e: IllegalArgumentException) {
        context.reportInputMismatch(type, "%s", e.message)
    }
