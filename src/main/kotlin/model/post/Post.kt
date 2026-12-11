package juniar.nicolas.ktor.socmed.model.post

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Post(
    @SerialName("id") val id: Int? = null,
    @SerialName("text") val text: String
)