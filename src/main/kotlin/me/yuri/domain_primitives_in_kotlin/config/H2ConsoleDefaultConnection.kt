package me.yuri.domain_primitives_in_kotlin.config

import org.springframework.beans.factory.config.BeanPostProcessor
import org.springframework.boot.autoconfigure.condition.ConditionalOnBooleanProperty
import org.springframework.boot.web.servlet.ServletRegistrationBean
import org.springframework.core.env.Environment
import org.springframework.stereotype.Component
import java.nio.file.Files
import java.nio.file.Path
import java.util.Properties
import kotlin.io.path.exists
import kotlin.io.path.outputStream

/**
 * Makes the H2 console (`/h2-console`) open with the application's own database already filled in,
 * taken from `spring.datasource.url` and `spring.datasource.username`.
 *
 * The console keeps its saved connections in a `.h2.server.properties` file, by default in the user's home.
 * This points it to the `data/` folder instead (next to the database, ignored by git) and seeds the file
 * there on the first start. The console updates it afterwards; delete `data/` to start fresh.
 */
@Component
@ConditionalOnBooleanProperty("spring.h2.console.enabled")
class H2ConsoleDefaultConnection(private val environment: Environment) : BeanPostProcessor {

    override fun postProcessBeforeInitialization(bean: Any, beanName: String): Any {
        if (beanName == H2_CONSOLE_BEAN && bean is ServletRegistrationBean<*>) {
            seedSettingsIfMissing()
            bean.addInitParameter("properties", SETTINGS_DIRECTORY.toString())
        }
        return bean
    }

    private fun seedSettingsIfMissing() {
        val settingsFile = SETTINGS_DIRECTORY.resolve(".h2.server.properties")
        if (settingsFile.exists()) return

        val url = environment.getRequiredProperty("spring.datasource.url")
        val username = environment.getProperty("spring.datasource.username", "")
        val settings = Properties().apply {
            // Format: name|driver class|JDBC URL|user name. Key "0" is the connection selected by default.
            setProperty("0", "Shop|org.h2.Driver|$url|$username")
        }
        Files.createDirectories(SETTINGS_DIRECTORY)
        settingsFile.outputStream().use { settings.store(it, "H2 Server Properties") }
    }

    private companion object {
        const val H2_CONSOLE_BEAN = "h2Console"
        val SETTINGS_DIRECTORY: Path = Path.of("data")
    }
}
