package models

import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

data class RegistroPonto(
    val tipo: String,
    val dataHora: LocalDateTime,
    val idFuncionario: Int,
    var aprovado: Boolean = false
) {
    companion object {
        val formatter: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")

        fun fromString(linha: String): RegistroPonto? {
            return try {
                val partes = linha.split(";")
                if (partes.size >= 3) {
                    RegistroPonto(
                        tipo = partes[1],
                        dataHora = LocalDateTime.parse(partes[2], formatter),
                        idFuncionario = partes[0].toInt(),
                        aprovado = partes.getOrNull(3)?.toBoolean() ?: false
                    )
                } else null
            } catch (e: Exception) {
                null
            }
        }
    }

    override fun toString(): String {
        return "$idFuncionario;$tipo;${dataHora.format(formatter)};$aprovado"
    }
}