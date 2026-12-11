package juniar.nicolas.ktor.socmed

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.request.put
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.get
import io.ktor.server.routing.put
import io.ktor.server.routing.routing
import io.ktor.server.testing.testApplication
import juniar.nicolas.ktor.socmed.database.DatabaseFactory
import juniar.nicolas.ktor.socmed.model.post.Post
import juniar.nicolas.ktor.socmed.repository.PostRepository
import juniar.nicolas.ktor.socmed.routing.configurePostRouting
import kotlin.test.*

class ServerTest {

    @Test
    fun `invalid request body returns bad request`() = testApplication {
        application {
            configureSerialization()
            configureStatusPages()
            routing {
                put("/invalid-body") {
                    call.receive<Post>()
                    call.respond(HttpStatusCode.OK)
                }
            }
        }

        val response = client.put("/invalid-body") {
            contentType(ContentType.Application.Json)
            setBody("{")
        }

        assertEquals(HttpStatusCode.BadRequest, response.status)
        assertEquals("""{"error":"Invalid request body"}""", response.bodyAsText())
    }

    @Test
    fun `unhandled exception returns internal server error`() = testApplication {
        application {
            configureSerialization()
            configureStatusPages()
            routing {
                get("/failure") {
                    throw IllegalStateException("test exception")
                }
            }
        }

        val response = client.get("/failure")

        assertEquals(HttpStatusCode.InternalServerError, response.status)
        assertEquals("""{"error":"Internal server error"}""", response.bodyAsText())
    }

    @Test
    fun `posts are persisted and support CRUD operations`() {
        val dataSource = HikariDataSource(HikariConfig().apply {
            jdbcUrl = "jdbc:h2:mem:socmed_test;MODE=MySQL;DB_CLOSE_DELAY=-1"
            username = "sa"
            password = ""
            maximumPoolSize = 2
        })

        try {
            DatabaseFactory.migrate(dataSource)
            testApplication {
                application {
                    configureSerialization()
                    configurePostRouting(PostRepository(dataSource))
                }

                assertEquals(HttpStatusCode.OK, client.get("/posts").status)
                val created = client.post("/posts") {
                    contentType(ContentType.Application.Json)
                    setBody("""{"text":"hello database"}""")
                }
                assertEquals(HttpStatusCode.Created, created.status)
                val createdBody = created.bodyAsText()
                assertTrue(createdBody.contains("hello database"))

                val id = Regex("\\\"id\\\":(\\d+)").find(createdBody)?.groupValues?.get(1)
                assertNotNull(id)
                assertTrue(client.get("/posts/$id").bodyAsText().contains("hello database"))

                val updated = client.put("/posts/$id") {
                    contentType(ContentType.Application.Json)
                    setBody("""{"text":"updated post"}""")
                }
                assertEquals(HttpStatusCode.OK, updated.status)
                assertTrue(updated.bodyAsText().contains("updated post"))

                assertEquals(HttpStatusCode.NoContent, client.delete("/posts/$id").status)
                assertEquals(HttpStatusCode.NotFound, client.get("/posts/$id").status)
            }
        } finally {
            dataSource.close()
        }
    }
}
