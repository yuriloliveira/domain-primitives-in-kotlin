package me.yuri.domain_primitives_in_kotlin.shop.entrypoint.http

import me.yuri.domain_primitives_in_kotlin.shop.usecase.DepositGold
import me.yuri.domain_primitives_in_kotlin.shop.usecase.ARIA
import me.yuri.domain_primitives_in_kotlin.shop.usecase.gold
import org.springframework.test.web.servlet.get
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.http.MediaType
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.post
import org.springframework.transaction.annotation.Transactional

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional // every test is rolled back, so tests don't see each other's purchases
class ShopControllerTest(
    @Autowired private val mvc: MockMvc,
    @Autowired private val depositGold: DepositGold,
) {

    @Test
    fun `buys an item with the hero's password`() {
        depositGold(ARIA, gold(1000))

        purchase(password = "silver moon").andExpect {
            status { isOk() }
            jsonPath("$.goldLeft") { value(950) }
        }
    }

    @Test
    fun `refuses a purchase with a wrong password, without echoing it`() {
        purchase(password = "guessing").andExpect {
            status { isForbidden() }
            jsonPath("$.detail") { value("Wrong password for hero Aria") }
        }
    }

    @Test
    fun `deposits gold without a password`() {
        post("/deposits", """{ "heroName": "Aria", "amount": 300 }""").andExpect {
            status { isOk() }
            jsonPath("$.gold") { value(300) }
        }
    }

    @Test
    fun `withdraws gold with the hero's password`() {
        depositGold(ARIA, gold(300))

        post("/withdrawals", """{ "heroName": "Aria", "password": "silver moon", "amount": 100 }""").andExpect {
            status { isOk() }
            jsonPath("$.gold") { value(200) }
        }
    }

    @Test
    fun `refuses a withdrawal with a wrong password`() {
        post("/withdrawals", """{ "heroName": "Aria", "password": "guessing", "amount": 100 }""").andExpect {
            status { isForbidden() }
        }
    }

    @Test
    fun `shows a hero as plain JSON values, whatever the case of the name it was asked for`() {
        depositGold(ARIA, gold(1000))
        purchase(password = "Silver Moon").andExpect { status { isOk() } }

        mvc.get("/heroes/aRiA").andExpect {
            status { isOk() }
            jsonPath("$.name") { value("Aria") }
            jsonPath("$.gold") { value(950) }
            jsonPath("$.inventory['healing-potion']") { value(1) }
        }
    }

    @Test
    fun `lists the items as plain JSON values`() {
        mvc.get("/items").andExpect {
            status { isOk() }
            jsonPath("$[0].id") { value("healing-potion") }
            jsonPath("$[0].price") { value(50) }
        }
    }

    @Test
    fun `answers 400 to a value that breaks a business rule, without echoing it`() {
        mvc.get("/heroes/<script>").andExpect {
            status { isBadRequest() }
            jsonPath("$.detail") { value("A hero name can only contain letters and must have at least 3 letters") }
        }
        post("/deposits", """{ "heroName": "Aria", "amount": -300 }""").andExpect {
            status { isBadRequest() }
            jsonPath("$.detail") { value("An amount of gold can never be negative") }
        }
        post("/purchases", """{ "heroName": "Aria", "password": "silver moon", "itemId": "../../etc/passwd", "quantity": 1 }""").andExpect {
            status { isBadRequest() }
            jsonPath("$.detail") { value("An item id can only contain letters, numbers and hyphens") }
        }
        post("/withdrawals", """{ "heroName": "Aria", "password": "s3cret", "amount": 1 }""").andExpect {
            status { isBadRequest() }
            jsonPath("$.detail") { value("A password can only contain letters and spaces") }
        }
    }

    @Test
    fun `rejects a hero name that exceeds the length limit`() {
        mvc.get("/heroes/${"a".repeat(101)}").andExpect {
            status { isBadRequest() }
            jsonPath("$.detail") { value("A hero name can have at most 100 letters") }
        }
    }

    private fun post(path: String, json: String) =
        mvc.post(path) {
            contentType = MediaType.APPLICATION_JSON
            content = json
        }

    private fun purchase(password: String) =
        mvc.post("/purchases") {
            contentType = MediaType.APPLICATION_JSON
            content = """{ "heroName": "Aria", "password": "$password", "itemId": "healing-potion", "quantity": 1 }"""
        }
}
