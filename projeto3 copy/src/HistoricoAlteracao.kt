package models

import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

data class HistoricoAlteracao(
    val id: Int,
    val descricao: String,
    val dataHora: LocalDateTime
) {
    companion object {
        val formatter: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")

        fun fromString(linha: String): HistoricoAlteracao? {
            return try {
                val partes = linha.split(";")
                if (partes.size == 3) {
                    HistoricoAlteracao(
                        id = partes[0].toInt(),
                        descricao = partes[1],
                        dataHora = LocalDateTime.parse(partes[2], formatter)
                    )
                } else null
            } catch (e: Exception) {
                null
            }
        }
    }

    override fun toString(): String {
        return "$id;$descricao;${dataHora.format(formatter)}"
    }
}