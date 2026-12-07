package me.yuri.domain_primitives_in_kotlin.shop.entrypoint.http

import me.yuri.domain_primitives_in_kotlin.shop.usecase.DepositGold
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
        depositGold("Aria", 1000)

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
        depositGold("Aria", 300)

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
