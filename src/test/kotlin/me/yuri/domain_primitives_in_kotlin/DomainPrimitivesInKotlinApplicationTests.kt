package me.yuri.domain_primitives_in_kotlin

import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.SpringBootTest

// Don't process (and move) the real files in ./orders while running the tests.
@SpringBootTest(properties = ["shop.orders.import-on-startup=false"])
class DomainPrimitivesInKotlinApplicationTests {

	@Test
	fun contextLoads() {
	}

}
