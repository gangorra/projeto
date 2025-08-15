package services

import models.Departamento
import models.Funcionario
import models.Gerente
import models.HistoricoAlteracao
import models.Operario
import models.RegistroPonto
import java.io.File
import java.io.IOException
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class PersistenciaService {
    val funcionarios = mutableListOf<Funcionario>()
    val gerentes = mutableListOf<Gerente>()
    val registrosPonto = mutableListOf<RegistroPonto>()
    val departamentos = mutableListOf<Departamento>()
    val historico = mutableListOf<HistoricoAlteracao>()
    val formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")

    fun carregarTudo() {
        carregarFuncionarios()
        carregarGerentes()
        carregarRegistrosPonto()
        carregarDepartamentos()
        println("Dados carregados com sucesso.")
    }

    fun carregarFuncionarios() {
        try {
            funcionarios.clear()
            File("funcionarios.txt").takeIf { it.exists() }?.readLines()?.forEach { line ->
                val parts = line.split(";")
                if (parts.size == 7) {
                    val nome = parts[0]
                    val idade = parts[1].toInt()
                    val endereco = parts[2]
                    val id = parts[3].toInt()
                    val cargo = parts[4]
                    val salario = parts[5].toDouble()
                    val departamento = parts[6]
                    val funcionario = Funcionario(nome, idade, endereco, id, cargo, salario, departamento)
                    funcionarios.add(funcionario)
                }
            }
        } catch (e: IOException) {
            println("Erro ao carregar funcionários: ${e.message}")
        } catch (e: NumberFormatException) {
            println("Erro ao converter valores numéricos para funcionários: ${e.message}")
        }
    }

    fun carregarGerentes() {
        try {
            gerentes.clear()
            File("gerentes.txt").takeIf { it.exists() }?.readLines()?.forEach { line ->
                val parts = line.split(";")
                if (parts.size == 7) {
                    val nome = parts[0]
                    val idade = parts[1].toInt()
                    val endereco = parts[2]
                    val id = parts[3].toInt()
                    val cargo = parts[4]
                    val salario = parts[5].toDouble()
                    val departamento = parts[6]
                    val gerente = Gerente(nome, idade, endereco, id, cargo, salario, departamento)
                    gerentes.add(gerente)
                }
            }
        } catch (e: IOException) {
            println("Erro ao carregar gerentes: ${e.message}")
        } catch (e: NumberFormatException) {
            println("Erro ao converter valores numéricos para gerentes: ${e.message}")
        }
    }

    fun carregarRegistrosPonto() {
        try {
            registrosPonto.clear()
            File("registrosPonto.txt").takeIf { it.exists() }?.readLines()?.forEach { line ->
                val parts = line.split(";")
                if (parts.size == 4) {
                    val idFuncionario = parts[0].toInt()
                    val tipo = parts[1]
                    val dataHora = LocalDateTime.parse(parts[2], formatter)
                    val aprovado = parts[3].toBoolean()
                    val registro = RegistroPonto(tipo, dataHora, idFuncionario, aprovado)
                    registrosPonto.add(registro)
                }
            }
        } catch (e: IOException) {
            println("Erro ao carregar registros de ponto: ${e.message}")
        } catch (e: Exception) {
            println("Erro ao parsear registros de ponto: ${e.message}")
        }
    }

    fun carregarDepartamentos() {
        try {
            departamentos.clear()
            val file = File("departamentos.txt")
            println("Verificando arquivo: ${file.absolutePath}, existe: ${file.exists()}")
            file.takeIf { it.exists() }?.readLines()?.forEach { line ->
                println("Linha bruta lida: '$line'")
                val parts = line.trim().split(";")
                println("Partes após split: ${parts.joinToString(", ")}")
                if (parts.size == 3) {
                    val id = parts[0].toIntOrNull()
                    println("Tentando converter ID: '${parts[0]}' -> $id")
                    val nome = parts[1]
                    val descricao = parts[2]
                    if (id != null) {
                        val departamento = Departamento(id, nome, descricao)
                        departamentos.add(departamento)
                        println("Departamento adicionado: $departamento")
                    } else {
                        println("ID inválido na linha: '$line'")
                    }
                } else {
                    println("Linha inválida ou incompleta: '$line' (esperado 3 partes)")
                }
            }
            println("Total de departamentos carregados: ${departamentos.size}")
        } catch (e: IOException) {
            println("Erro ao carregar departamentos (IO): ${e.message}")
        } catch (e: NumberFormatException) {
            println("Erro ao converter ID de departamentos: ${e.message}")
        }
    }

    fun listarFuncionarios(): List<Funcionario> = funcionarios.toList()
    fun listarGerentes(): List<Gerente> = gerentes.toList()
    fun listarRegistrosPonto(): List<RegistroPonto> = registrosPonto.toList()
    fun listarDepartamentos(): List<Departamento> = departamentos.toList()
    fun listarHistorico(): List<HistoricoAlteracao> = historico.toList()

    fun adicionarFuncionario(funcionario: Funcionario) {
        funcionarios.removeIf { it.id == funcionario.id }
        funcionarios.add(funcionario)
        salvarFuncionarios()
        registrarHistorico("Funcionário adicionado/promovido: ID=${funcionario.id}")
    }

    fun adicionarGerente(gerente: Gerente) {
        gerentes.removeIf { it.id == gerente.id }
        gerentes.add(gerente)
        salvarGerentes()
        registrarHistorico("Gerente adicionado: ID=${gerente.id}")
    }

    fun removerFuncionario(funcionario: Funcionario) {
        funcionarios.removeIf { it.id == funcionario.id }
        salvarFuncionarios()
        registrarHistorico("Funcionário removido: ID=${funcionario.id}")
    }

    fun adicionarRegistroPonto(registro: RegistroPonto) {
        registrosPonto.add(registro)
        salvarRegistrosPonto()
        registrarHistorico("Registro de ponto adicionado: ID=${registro.idFuncionario}, DataHora=${registro.dataHora.format(formatter)}")
    }

    fun aprovarRegistroPonto(idFuncionario: Int, dataHora: String) {
        try {
            val dataHoraParsed = LocalDateTime.parse(dataHora, formatter)
            val registro = registrosPonto.find { it.idFuncionario == idFuncionario && it.dataHora == dataHoraParsed }
            if (registro != null) {
                registro.aprovado = true
                salvarRegistrosPonto()
                registrarHistorico("Registro de ponto aprovado: ID=$idFuncionario, DataHora=$dataHora")
                println("Registro aprovado: ID=$idFuncionario, DataHora=$dataHora")
            } else {
                throw IllegalArgumentException("Registro não encontrado ou já aprovado.")
            }
        } catch (e: Exception) {
            println("Erro ao aprovar o registro: ${e.message}")
            throw e
        }
    }

    fun adicionarDepartamento(departamento: Departamento) {
        departamentos.removeIf { it.id == departamento.id }
        departamentos.add(departamento)
        salvarDepartamentos()
        registrarHistorico("Departamento adicionado: ID=${departamento.id}, Nome=${departamento.nome}")
    }

    private fun registrarHistorico(descricao: String) {
        val novoId = if (historico.isEmpty()) 1 else historico.maxOf { it.id } + 1
        val registro = HistoricoAlteracao(novoId, descricao, LocalDateTime.now())
        historico.add(registro)
    }

    private fun salvarFuncionarios() {
        try {
            File("funcionarios.txt").writeText(funcionarios.joinToString("\n") { "${it.nome};${it.idade};${it.endereco};${it.id};${it.cargo};${it.salario};${it.departamento}" })
        } catch (e: IOException) {
            println("Erro ao salvar funcionários: ${e.message}")
        }
    }

    private fun salvarGerentes() {
        try {
            File("gerentes.txt").writeText(gerentes.joinToString("\n") { "${it.nome};${it.idade};${it.endereco};${it.id};${it.cargo};${it.salario};${it.departamento}" })
        } catch (e: IOException) {
            println("Erro ao salvar gerentes: ${e.message}")
        }
    }

    private fun salvarRegistrosPonto() {
        try {
            File("registrosPonto.txt").writeText(registrosPonto.joinToString("\n") { "${it.idFuncionario};${it.tipo};${it.dataHora.format(formatter)};${it.aprovado}" })
        } catch (e: IOException) {
            println("Erro ao salvar registros de ponto: ${e.message}")
        }
    }

    private fun salvarDepartamentos() {
        try {
            File("departamentos.txt").writeText(departamentos.joinToString("\n") { "${it.id};${it.nome};${it.descricao}" })
        } catch (e: IOException) {
            println("Erro ao salvar departamentos: ${e.message}")
        }
    }
}