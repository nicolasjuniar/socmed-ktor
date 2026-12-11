# ktor-socmed

This project was created using the [Ktor Project Generator](https://start.ktor.io).

Here are some useful links to get you started:

* [Ktor Documentation](https://ktor.io/docs/home.html)
* [Ktor GitHub page](https://github.com/ktorio/ktor)
* [Ktor Slack chat](https://app.slack.com/client/T09229ZC6/C0A974TJ9). [Request an invite](https://surveys.jetbrains.com/s3/kotlin-slack-sign-up).

## Features

Here's a list of features included in this project:

| Name | Description |
|------|-------------|

## MySQL database

Posts are stored in MySQL database `socmed_db`. Create the database once in MySQL; Flyway creates the `posts` table and applies future schema changes when the application starts:

```sql
CREATE DATABASE socmed_db;
```

Database connection settings are in `src/main/resources/application.yaml`. The default configuration uses the local MySQL database `socmed_db`, user `root`, and an empty password; update those values there if needed, then start the server:

```sh
./gradlew run
```

The MySQL user needs permission to create and modify tables in `socmed_db` for Flyway migrations. Migration scripts live in `src/main/resources/db/migration`. Using `root` is convenient for local learning, but for a real deployment create a dedicated MySQL user with access only to this database. Do not put a real password in a configuration file that is committed to version control.

## Building & Running

To build or run the project, use one of the following tasks:

| Task              | Description       |
|-------------------|-------------------|
| `./gradlew test`  | Run the tests     |
| `./gradlew build` | Build the project |
| `./gradlew run`   | Run the server    |

If the server starts successfully, you'll see the following output:

```
2024-12-04 14:32:45.584 [main] INFO  Application - Application started in 0.303 seconds.
2024-12-04 14:32:45.682 [main] INFO  Application - Responding at http://0.0.0.0:8080
```
