package me.yuri.domain_primitives_in_kotlin.shop.entrypoint.http

import me.yuri.domain_primitives_in_kotlin.shop.domain.HeroName
import me.yuri.domain_primitives_in_kotlin.shop.domain.WrongPasswordException
import org.slf4j.LoggerFactory
import org.springframework.core.convert.ConversionFailedException
import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException

@ControllerAdvice
class LoggingExceptionHandler {

    private val log = LoggerFactory.getLogger(javaClass)

    /** The message names the hero, never the password that was given. */
    @ExceptionHandler(WrongPasswordException::class)
    fun wrongPassword(e: WrongPasswordException): ProblemDetail =
        ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, e.message)
            .also { e.log() }

    /** A value that breaks a business rule. The message states the rule, never the value that was given. */
    @ExceptionHandler(IllegalArgumentException::class)
    fun invalidValue(e: IllegalArgumentException): ProblemDetail =
        ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.message)
            .also { e.log() }

    @ExceptionHandler(MethodArgumentTypeMismatchException::class)
    fun invalidParameter(e: MethodArgumentTypeMismatchException): ProblemDetail {
        val cause = (e.cause as? ConversionFailedException)?.cause
        if (e.requiredType == HeroName::class.java && cause is IllegalArgumentException) {
            return invalidValue(cause)
        }
        log.warn("Request parameter could not be converted to {}", e.requiredType?.simpleName)
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Invalid request parameter")
    }

    @ExceptionHandler(Exception::class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    fun handleException(e: Exception) {
        e.log()
    }

    private fun Exception.log() {
        log.error("Exception received in the controller: ", this)
    }

}
