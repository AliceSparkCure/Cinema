package com.example.cinema.lab44.data.api

import com.google.gson.Gson
import fi.iki.elonen.NanoHTTPD
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.atomic.AtomicLong

class MockServer(port: Int = 8080) : NanoHTTPD("127.0.0.1", port) {

    private val gson = Gson()
    private val idGen = AtomicLong(1000)
    private val movies = mutableListOf<MovieDto>()
    private val sessions = mutableListOf<SessionDto>()
    private val lock = Any()

    init { seed() }

    private fun seed() {
        val fmt = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
        fun plus(h: Int, m: Int = 0): String {
            val c = Calendar.getInstance().apply {
                add(Calendar.HOUR_OF_DAY, h); add(Calendar.MINUTE, m)
            }
            return fmt.format(c.time)
        }
        movies.addAll(listOf(
            MovieDto(1, "Дюна: Часть вторая", "Фантастика",
                "Пол Атрейдес объединяется с фрименами, чтобы отомстить заговорщикам, уничтожившим его семью. " +
                        "Вместе с Чани и Стилгаром он отправляется в опасное путешествие, ведущее к мести. " +
                        "Ему предстоит столкнуться с выбором между любовью всей своей жизни и судьбой вселенной, " +
                        "а также предотвратить ужасное будущее, которое способен увидеть только он. " +
                        "На фоне борьбы за власть над планетой Арракис и пряностью — ценнейшим ресурсом галактики — " +
                        "Пол становится мессией для угнетённых народов и ключевой фигурой в войне, которая определит " +
                        "будущее человечества на тысячи лет вперёд. Величественные пейзажи пустыни, " +
                        "эпические сражения и сложные политические интриги переплетаются в этой истории о власти, " +
                        "предательстве, любви и цене пророчества.",
                166, "1.png"),
            MovieDto(2, "Оппенгеймер", "Биография",
                "История создателя атомной бомбы Роберта Оппенгеймера.", 180, "2.png"),
            MovieDto(3, "Барби", "Комедия",
                "Барби отправляется в реальный мир искать истинное счастье.", 114, "3.png"),
            MovieDto(4, "Интерстеллар", "Фантастика",
                "Группа исследователей отправляется сквозь червоточину в поисках нового дома для человечества.",
                169, "4.png"),
            MovieDto(5, "Джон Уик 4", "Боевик",
                "Джон Уик ищет способ одолеть Правление и обрести свободу.", 169, "5.png"),
            MovieDto(6, "Drive", "Триллер",
                "Каскадёр-водитель влюбляется в соседку и ввязывается в опасную игру.", 100, "6.png"),
        ))

        fun session(movieId: Long, dt: String, hall: String, price: Double): SessionDto {
            val mv = movies.first { it.id == movieId }
            return SessionDto(
                id = idGen.getAndIncrement(),
                movieId = mv.id,
                movieTitle = mv.title,
                genre = mv.genre,
                description = mv.description,
                durationMin = mv.duration,
                poster = mv.poster,
                dateTime = dt, hall = hall, price = price
            )
        }
        sessions.addAll(listOf(
            session(1, plus(2), "Зал 1", 450.0),
            session(1, plus(5, 30), "Зал 2", 520.0),
            session(2, plus(3, 15), "Зал 1", 480.0),
            session(2, plus(8), "Зал 2", 500.0),
            session(3, plus(4), "Зал 1", 380.0),
            session(3, plus(7), "Зал 2", 400.0),
            session(4, plus(6), "Зал 1", 520.0),
            session(5, plus(9, 15), "Зал 2", 490.0),
            session(6, plus(11), "Зал 1", 350.0),
            session(4, plus(24), "Зал 2", 480.0),
        ))
    }

    override fun serve(session: IHTTPSession): Response {
        val uri = session.uri
        val method = session.method
        return try {
            when {
                uri == "/api/movies" && method == Method.GET ->
                    json(200, gson.toJson(snapshotMovies()))

                uri == "/api/sessions" && method == Method.GET ->
                    json(200, gson.toJson(snapshotSessions()))

                uri == "/api/sessions" && method == Method.POST -> {
                    val body = readBody(session)
                    val dto = gson.fromJson(body, SessionDto::class.java)
                    val created = dto.copy(id = idGen.getAndIncrement())
                    synchronized(lock) { sessions.add(created) }
                    json(200, gson.toJson(created))
                }

                uri.startsWith("/api/sessions/") && (method == Method.PUT || method == Method.DELETE) -> {
                    val id = uri.substringAfterLast('/').toLongOrNull()
                    if (id == null) json(400, """{"error":"bad id"}""")
                    else when (method) {
                        Method.PUT -> {
                            val body = readBody(session)
                            val dto = gson.fromJson(body, SessionDto::class.java).copy(id = id)
                            synchronized(lock) {
                                val idx = sessions.indexOfFirst { it.id == id }
                                if (idx < 0) {
                                    json(404, """{"error":"not found"}""")
                                } else {
                                    sessions[idx] = dto
                                    json(200, gson.toJson(dto))
                                }
                            }
                        }
                        Method.DELETE -> {
                            synchronized(lock) { sessions.removeAll { it.id == id } }
                            json(200, """{"ok":true}""")
                        }
                        else -> json(405, """{"error":"method"}""")
                    }
                }

                else -> json(404, """{"error":"not found"}""")
            }
        } catch (e: Exception) {
            json(500, """{"error":"${e.message}"}""")
        }
    }

    private fun snapshotMovies(): List<MovieDto> = synchronized(lock) { movies.toList() }
    private fun snapshotSessions(): List<SessionDto> = synchronized(lock) { sessions.toList() }

    private fun readBody(session: IHTTPSession): String {
        return try {
            val contentLength = session.headers["content-length"]?.toLongOrNull() ?: 0L
            if (contentLength <= 0) return "{}"
            val buffer = ByteArray(contentLength.toInt())
            session.inputStream.read(buffer, 0, buffer.size)
            String(buffer, Charsets.UTF_8)
        } catch (e: Exception) {
            "{}"
        }
    }

    private fun json(code: Int, body: String): Response =
        newFixedLengthResponse(
            Response.Status.lookup(code) ?: Response.Status.OK,
            "application/json",
            body
        )
}