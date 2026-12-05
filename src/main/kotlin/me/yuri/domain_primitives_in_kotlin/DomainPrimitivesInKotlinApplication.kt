package me.yuri.domain_primitives_in_kotlin

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.scheduling.annotation.EnableAsync

@SpringBootApplication
@EnableAsync
class DomainPrimitivesInKotlinApplication

fun main(args: Array<String>) {
	runApplication<DomainPrimitivesInKotlinApplication>(*args)
}
