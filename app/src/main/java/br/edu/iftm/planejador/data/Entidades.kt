package br.edu.iftm.planejador.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class DiaSemana(val rotulo: String, val abreviado: String) {
    SEGUNDA("Segunda-feira", "Seg"),
    TERCA("Terça-feira", "Ter"),
    QUARTA("Quarta-feira", "Qua"),
    QUINTA("Quinta-feira", "Qui"),
    SEXTA("Sexta-feira", "Sex"),
    SABADO("Sábado", "Sáb"),
    DOMINGO("Domingo", "Dom")
}

enum class Categoria(val rotulo: String) {
    ACADEMICO("Acadêmico/Provas"),
    TRABALHO("Trabalho/Estudo"),
    FINANCEIRO("Financeiro/Pagamentos"),
    PESSOAL("Pessoal/Saúde")
}

enum class Status(val rotulo: String) {
    AGENDADO("Agendado"),
    REALIZADO("Realizado")
}

/** Horários em minutos desde 00:00 (ex.: 08:30 = 510). */
@Entity(tableName = "compromissos")
data class Compromisso(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val usuarioId: String,
    val dia: DiaSemana,
    val titulo: String,
    val categoria: Categoria,
    val inicioMin: Int,
    val duracaoMin: Int,
    val status: Status = Status.AGENDADO
)

val Compromisso.fimMin: Int get() = inicioMin + duracaoMin

@Entity(tableName = "limites_dia", primaryKeys = ["usuarioId", "dia"])
data class LimiteDia(
    val usuarioId: String,
    val dia: DiaSemana,
    val limiteMin: Int
)
