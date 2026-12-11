package juniar.nicolas.ktor.socmed.routing

import io.ktor.http.HttpStatusCode
import io.ktor.server.application.*
import io.ktor.server.request.receive
import io.ktor.server.response.*
import io.ktor.server.routing.*
import juniar.nicolas.ktor.socmed.model.ApiResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import juniar.nicolas.ktor.socmed.model.post.Post
import juniar.nicolas.ktor.socmed.repository.PostRepository

fun Application.configurePostRouting(repository: PostRepository) {

    routing {
        route("/posts") {
            get {
                val posts = withContext(Dispatchers.IO) { repository.getAll() }
                call.respond(
                    HttpStatusCode.OK,
                    ApiResponse(
                        message = "Posts retrieved successfully.",
                        data = posts
                    )
                )
            }

            get("/{id}") {
                val id = call.parameters["id"]?.toIntOrNull()
                    ?: return@get call.respondInvalidPostId()

                val post = withContext(Dispatchers.IO) { repository.getById(id) }
                    ?: return@get call.respondPostNotFound(id)

                call.respond(
                    HttpStatusCode.OK, ApiResponse(
                        message = "Post retrieved successfully.",
                        data = post
                    )
                )
            }

            post {
                val request = call.receive<Post>()

                if (request.text.isBlank()) {
                    return@post call.respondEmptyPostContent()
                }

                val created = withContext(Dispatchers.IO) {
                    repository.create(request.text)
                }

                call.respond(
                    HttpStatusCode.Created, ApiResponse(
                        message = "Post created successfully.",
                        data = created
                    )
                )
            }

            put("/{id}") {
                val id = call.parameters["id"]?.toIntOrNull()
                    ?: return@put call.respondInvalidPostId()

                val request = call.receive<Post>()
                if (request.text.isBlank()) {
                    return@put call.respondEmptyPostContent()
                }

                val updated = withContext(Dispatchers.IO) { repository.update(id = id, text = request.text) }
                    ?: return@put call.respondPostNotFound(id)

                call.respond(
                    HttpStatusCode.OK, ApiResponse(
                        message = "Post updated successfully.",
                        data = updated
                    )
                )
            }

            delete("/{id}") {
                val id = call.parameters["id"]?.toIntOrNull()
                    ?: return@delete call.respondInvalidPostId()

                val deleted = withContext(Dispatchers.IO) { repository.delete(id) }
                if (!deleted) {
                    return@delete call.respondPostNotFound(id)
                }

                call.respond(HttpStatusCode.NoContent)
            }
        }
    }
}

private suspend fun RoutingCall.respondInvalidPostId() = respond<ApiResponse<Nothing>>(
    HttpStatusCode.BadRequest,
    ApiResponse(
        message = "The post ID must be a valid number."
    )
)

private suspend fun RoutingCall.respondPostNotFound(id: Int) = respond<ApiResponse<Nothing>>(
    HttpStatusCode.NotFound,
    ApiResponse(
        message = "Post with ID $id was not found."
    )
)

private suspend fun RoutingCall.respondEmptyPostContent() = respond<ApiResponse<Nothing>>(
    HttpStatusCode.BadRequest,
    ApiResponse(
        message = "Post content cannot be empty."
    )
)