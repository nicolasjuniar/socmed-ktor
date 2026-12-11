package juniar.nicolas.ktor.socmed.repository

import juniar.nicolas.ktor.socmed.model.post.Post
import java.sql.Statement
import javax.sql.DataSource

class PostRepository(private val dataSource: DataSource) {

    fun getAll(): List<Post> {
        return dataSource.connection.use { connection ->
            connection.prepareStatement("SELECT id, text FROM posts ORDER BY id").use { statement ->
                statement.executeQuery().use { resultSet ->
                    buildList {
                        while (resultSet.next()) {
                            add(Post(id = resultSet.getInt("id"), text = resultSet.getString("text")))
                        }
                    }
                }
            }
        }
    }

    fun getById(id: Int): Post? {
        return dataSource.connection.use { connection ->
            connection.prepareStatement("SELECT id, text FROM posts WHERE id = ?").use { statement ->
                statement.setInt(1, id)
                statement.executeQuery().use { resultSet ->
                    if (resultSet.next()) {
                        Post(id = resultSet.getInt("id"), text = resultSet.getString("text"))
                    } else {
                        null
                    }
                }
            }
        }
    }

    fun create(text: String): Post {
        return dataSource.connection.use { connection ->
            connection.prepareStatement(
                "INSERT INTO posts (text) VALUES (?)",
                Statement.RETURN_GENERATED_KEYS
            ).use { statement ->
                statement.setString(1, text)
                statement.executeUpdate()
                statement.generatedKeys.use { generatedKeys ->
                    check(generatedKeys.next()) { "Database did not return the generated post ID" }
                    Post(id = generatedKeys.getInt(1), text = text)
                }
            }
        }
    }

    fun update(
        id: Int,
        text: String
    ): Post? {
        return dataSource.connection.use { connection ->
            connection.prepareStatement("UPDATE posts SET text = ? WHERE id = ?").use { statement ->
                statement.setString(1, text)
                statement.setInt(2, id)
                if (statement.executeUpdate() == 0) null else Post(id = id, text = text)
            }
        }
    }

    fun delete(id: Int): Boolean {
        return dataSource.connection.use { connection ->
            connection.prepareStatement("DELETE FROM posts WHERE id = ?").use { statement ->
                statement.setInt(1, id)
                statement.executeUpdate() > 0
            }
        }
    }
}