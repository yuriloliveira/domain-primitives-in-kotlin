package me.yuri.domain_primitives_in_kotlin.shop.domain

/** A purchase or a withdrawal gave a password that doesn't match the hero's. */
class WrongPasswordException(heroName: HeroName) : RuntimeException("Wrong password for hero $heroName")
