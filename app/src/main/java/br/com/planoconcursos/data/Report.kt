package br.com.planoconcursos.data

const val FIVE_DAYS_MS = 5L * 24 * 60 * 60 * 1000

/** Médias por sessão; percent = acertos sobre o total de questões. */
data class TopicAverage(val hits: Double, val misses: Double) {
    val total get() = hits + misses
    val percent get() = if (total == 0.0) 0.0 else hits * 100 / total
}

data class Report(
    val sessions: Int, val questions: Int,
    val specific: TopicAverage, val math: TopicAverage, val portuguese: TopicAverage,
)

fun buildReport(list: List<Session>): Report {
    val n = list.size.coerceAtLeast(1).toDouble() // evita divisão por zero
    fun avg(pick: (Session) -> Score) =
        TopicAverage(list.sumOf { pick(it).hits } / n, list.sumOf { pick(it).misses } / n)
    return Report(
        list.size,
        list.sumOf { it.specific.total + it.math.total + it.portuguese.total },
        avg { it.specific }, avg { it.math }, avg { it.portuguese },
    )
}

fun formatDuration(seconds: Long): String =
    "%02d:%02d:%02d".format(seconds / 3600, seconds % 3600 / 60, seconds % 60)
