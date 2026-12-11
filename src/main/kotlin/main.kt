package juniar.nicolas.ktor.socmed

import io.ktor.serialization.kotlinx.json.json
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.Application
import io.ktor.server.application.ApplicationStopped
import io.ktor.server.application.install
import io.ktor.server.plugins.BadRequestException
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.plugins.ContentTransformationException
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.response.respond
import juniar.nicolas.ktor.socmed.database.DatabaseFactory
import juniar.nicolas.ktor.socmed.model.ApiResponse
import juniar.nicolas.ktor.socmed.repository.PostRepository
import juniar.nicolas.ktor.socmed.routing.configurePostRouting
import kotlinx.serialization.json.Json

fun main(args: Array<String>) {
    io.ktor.server.netty.EngineMain.main(args)
}

fun Application.module() {
    val dataSource = DatabaseFactory.createDataSource(environment.config)
    try {
        DatabaseFactory.migrate(dataSource)
    } catch (exception: Exception) {
        dataSource.close()
        throw exception
    }
    monitor.subscribe(ApplicationStopped) { dataSource.close() }
    val postRepository = PostRepository(dataSource)

    configureSerialization()
    configureStatusPages()
    configurePostRouting(postRepository)
}

fun Application.configureSerialization() {
    install(ContentNegotiation) {
        json(
            Json {
                explicitNulls = false
                prettyPrint = true
                ignoreUnknownKeys = true
            }
        )
    }
}

fun Application.configureStatusPages() {
    install(StatusPages) {
        exception<ContentTransformationException> { call, _ ->
            call.respond<ApiResponse<Nothing>>(
                HttpStatusCode.BadRequest,
                ApiResponse(
                    "Invalid request body"
                )
            )
        }

        exception<BadRequestException> { call, _ ->
            call.respond<ApiResponse<Nothing>>(
                HttpStatusCode.BadRequest,
                ApiResponse(
                    "Invalid request body"
                )
            )
        }

        exception<Throwable> { call, _ ->
            call.respond<ApiResponse<Nothing>>(
                HttpStatusCode.InternalServerError,
                ApiResponse(
                    "Internal server error"
                )
            )
        }
    }
}