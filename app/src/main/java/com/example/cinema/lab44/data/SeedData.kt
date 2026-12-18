package com.example.cinema.lab44.data

import com.example.cinema.lab44.data.db.MovieEntity
import com.example.cinema.lab44.data.db.SessionEntity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

object SeedData44 {
    private val fmt = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())

    private fun plus(hours: Int, minutes: Int = 0): String {
        val c = Calendar.getInstance().apply {
            add(Calendar.HOUR_OF_DAY, hours); add(Calendar.MINUTE, minutes)
        }
        return fmt.format(c.time)
    }

    val movies: List<MovieEntity> = listOf(
        MovieEntity(0, "Дюна: Часть вторая", "Фантастика",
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
        MovieEntity(0, "Оппенгеймер", "Биография",
            "История создателя атомной бомбы Роберта Оппенгеймера.", 180, "2.png"),
        MovieEntity(0, "Барби", "Комедия",
            "Барби отправляется в реальный мир искать истинное счастье.", 114, "3.png"),
        MovieEntity(0, "Интерстеллар", "Фантастика",
            "Группа исследователей отправляется сквозь червоточину в поисках нового дома для человечества.",
            169, "4.png"),
        MovieEntity(0, "Джон Уик 4", "Боевик",
            "Джон Уик ищет способ одолеть Правление и обрести свободу.", 169, "5.png"),
        MovieEntity(0, "Drive", "Триллер",
            "Каскадёр-водитель влюбляется в соседку и ввязывается в опасную игру.", 100, "6.png"),
    )

    fun sessions(ids: List<Long>): List<SessionEntity> = listOf(
        SessionEntity(0, ids[0], plus(2), "Зал 1", 450.0),
        SessionEntity(0, ids[0], plus(5, 30), "Зал 2", 520.0),
        SessionEntity(0, ids[1], plus(3, 15), "Зал 1", 480.0),
        SessionEntity(0, ids[1], plus(8), "Зал 2", 500.0),
        SessionEntity(0, ids[2], plus(4), "Зал 1", 380.0),
        SessionEntity(0, ids[2], plus(7), "Зал 2", 400.0),
        SessionEntity(0, ids[3], plus(6), "Зал 1", 520.0),
        SessionEntity(0, ids[4], plus(9, 15), "Зал 2", 490.0),
        SessionEntity(0, ids[5], plus(11), "Зал 1", 350.0),
        SessionEntity(0, ids[3], plus(24), "Зал 2", 480.0),
    )
}