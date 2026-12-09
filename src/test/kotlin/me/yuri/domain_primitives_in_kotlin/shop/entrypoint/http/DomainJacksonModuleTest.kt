package me.yuri.domain_primitives_in_kotlin.shop.entrypoint.http

import me.yuri.domain_primitives_in_kotlin.shop.domain.Gold
import me.yuri.domain_primitives_in_kotlin.shop.domain.Hero
import me.yuri.domain_primitives_in_kotlin.shop.domain.HeroName
import me.yuri.domain_primitives_in_kotlin.shop.domain.Item
import me.yuri.domain_primitives_in_kotlin.shop.domain.ItemId
import me.yuri.domain_primitives_in_kotlin.shop.domain.Password
import me.yuri.domain_primitives_in_kotlin.shop.domain.Quantity
import me.yuri.domain_primitives_in_kotlin.shop.domain.Receipt
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ActiveProfiles
import tools.jackson.core.JacksonException
import tools.jackson.core.type.TypeReference
import tools.jackson.databind.ObjectMapper
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

@SpringBootTest
@ActiveProfiles("test")
class DomainJacksonModuleTest(@Autowired private val mapper: ObjectMapper) {
    data class PasswordEnvelope(val password: Password)

    private val hero = Hero(HeroName.of("Aria"), Gold(100), mapOf(ItemId("healing-potion") to Quantity(2)))
    private val item = Item(ItemId("healing-potion"), "Healing Potion", Gold(50))
    private val receipt = Receipt(hero.name, item.id, Quantity(2), Gold(100), Gold.ZERO)

    @Test
    fun `domain data classes round trip as plain JSON values`() {
        assertEquals(
            """{"name":"Aria","gold":100,"inventory":{"healing-potion":2}}""",
            mapper.writeValueAsString(hero),
        )
        assertEquals(hero, mapper.readValue(mapper.writeValueAsString(hero), Hero::class.java))
        assertEquals(
            """{"id":"healing-potion","name":"Healing Potion","price":50}""",
            mapper.writeValueAsString(item),
        )
        assertEquals(
            """{"hero":"Aria","itemId":"healing-potion","quantity":2,"total":100,"goldLeft":0}""",
            mapper.writeValueAsString(receipt),
        )
        assertEquals(item, mapper.readValue(mapper.writeValueAsString(item), Item::class.java))
        assertEquals(receipt, mapper.readValue(mapper.writeValueAsString(receipt), Receipt::class.java))
    }

    @Test
    fun `hero names are validated and normalized in values and map keys`() {
        assertEquals(HeroName.of("Aria"), mapper.readValue(""""aRiA"""", HeroName::class.java))
        val names = mapper.readValue("""{"aRiA":1}""", object : TypeReference<Map<HeroName, Int>>() {})
        assertEquals(mapOf(HeroName.of("Aria") to 1), names)
        assertEquals("""{"Aria":1}""", mapper.writeValueAsString(names))
        assertFailsWith<JacksonException> { mapper.readValue(""""<script>"""", HeroName::class.java) }
        assertFailsWith<JacksonException> {
            mapper.readValue("""{"<script>":1}""", object : TypeReference<Map<HeroName, Int>>() {})
        }
        assertFailsWith<JacksonException> { mapper.readValue("123", HeroName::class.java) }
        assertFailsWith<JacksonException> { mapper.readValue("""{"value":"Aria"}""", HeroName::class.java) }
    }

    @Test
    fun `passwords are validated on input and cannot be serialized`() {
        val password = mapper.readValue(""""Silver Moon"""", Password::class.java)
        assertTrue(password.matches(Password.of("silver moon")))
        val passwords = mapper.readValue("""{"Silver Moon":1}""", object : TypeReference<Map<Password, Int>>() {})
        assertEquals(mapOf(Password.of("silver moon") to 1), passwords)
        assertEquals(
            PasswordEnvelope(password),
            mapper.readValue("""{"password":"Silver Moon"}""", PasswordEnvelope::class.java),
        )
        assertFailsWith<JacksonException> { mapper.readValue(""""s3cret"""", Password::class.java) }
        assertFailsWith<JacksonException> {
            mapper.readValue("""{"s3cret":1}""", object : TypeReference<Map<Password, Int>>() {})
        }
        assertFailsWith<JacksonException> {
            mapper.readValue("""{"password":"s3cret"}""", PasswordEnvelope::class.java)
        }
        assertFailsWith<JacksonException> { mapper.readValue("123", Password::class.java) }
        assertFailsWith<JacksonException> { mapper.writeValueAsString(password) }
        assertFailsWith<JacksonException> { mapper.writeValueAsString(PasswordEnvelope(password)) }
        assertFailsWith<JacksonException> { mapper.writeValueAsString(mapOf(password to 1)) }
    }

    @Test
    fun `nested domain primitives reject invalid input`() {
        assertFailsWith<JacksonException> {
            mapper.readValue("""{"name":"<script>","gold":100,"inventory":{}}""", Hero::class.java)
        }
        assertFailsWith<JacksonException> {
            mapper.readValue("""{"name":"Aria","gold":-1,"inventory":{}}""", Hero::class.java)
        }
        assertFailsWith<JacksonException> {
            mapper.readValue("""{"name":"Aria","gold":100,"inventory":{"../bad":1}}""", Hero::class.java)
        }
        assertFailsWith<JacksonException> {
            mapper.readValue("""{"name":"Aria","gold":100,"inventory":{"healing-potion":-1}}""", Hero::class.java)
        }
    }
}
