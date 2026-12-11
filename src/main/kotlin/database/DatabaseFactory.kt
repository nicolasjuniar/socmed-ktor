package juniar.nicolas.ktor.socmed.database

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import io.ktor.server.config.ApplicationConfig
import org.flywaydb.core.Flyway
import javax.sql.DataSource

object DatabaseFactory {
    fun createDataSource(applicationConfig: ApplicationConfig): HikariDataSource {
        val hikariConfig = HikariConfig().apply {
            jdbcUrl = applicationConfig.property("database.url").getString()
            username = applicationConfig.property("database.user").getString()
            password = applicationConfig.property("database.password").getString()
            maximumPoolSize = 10
            poolName = "socmed-db-pool"
        }

        return HikariDataSource(hikariConfig)
    }

    fun migrate(dataSource: DataSource) {
        Flyway.configure()
            .dataSource(dataSource)
            .locations("classpath:db/migration")
            .load()
            .migrate()
    }
}