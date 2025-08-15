package services

import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

object ValidadorEntrada {
    fun validarNome(nome: String): Boolean {
        return nome.isNotBlank() && nome.length >= 2
    }

    fun validarIdade(idade: String): Boolean {
        return try {
            idade.toInt() >= 16
        } catch (e: NumberFormatException) {
            false
        }
    }

    fun validarEndereco(endereco: String): Boolean {
        return endereco.isNotBlank()
    }

    fun validarCargo(cargo: String): Boolean {
        return cargo.isNotBlank()
    }

    fun validarSalario(salario: String): Boolean {
        return try {
            salario.toDouble() > 0
        } catch (e: NumberFormatException) {
            false
        }
    }

    fun validarDepartamento(departamento: String): Boolean {
        return departamento.isNotBlank()
    }

    fun validarTurno(turno: String): Boolean {
        return turno in listOf("Manhã", "Tarde", "Noite")
    }

    fun validarId(id: String): Boolean {
        return try {
            id.toInt() > 0
        } catch (e: NumberFormatException) {
            false
        }
    }

    fun validarDataHora(dataHora: String): Boolean {
        return try {
            LocalDateTime.parse(dataHora, DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"))
            true
        } catch (e: Exception) {
            false
        }
    }
}