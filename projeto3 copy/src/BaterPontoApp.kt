package views

import models.RegistroPonto
import services.PersistenciaService
import services.RegistroPontoService
import services.ValidadorEntrada
import java.awt.*
import java.time.LocalDateTime
import javax.swing.*

class BaterPontoApp : JFrame() {
    private val service = PersistenciaService()
    private val registroService = RegistroPontoService(service)
    private val formatter = RegistroPonto.formatter

    init {
        title = "Registro de Ponto"
        defaultCloseOperation = JFrame.EXIT_ON_CLOSE
        setSize(400, 250)
        layout = GridLayout(4, 1, 5, 5)

        val idField = JTextField()
        val btnEntrada = JButton("Registrar Entrada")
        val btnSaida = JButton("Registrar Saída")
        val statusLabel = JLabel("", SwingConstants.CENTER)

        add(JLabel("ID do Funcionário:", SwingConstants.CENTER))
        add(idField)
        add(btnEntrada)
        add(btnSaida)
        add(statusLabel)

        btnEntrada.addActionListener {
            registrarPonto(idField, "ENTRADA", statusLabel)
        }

        btnSaida.addActionListener {
            registrarPonto(idField, "SAIDA", statusLabel)
        }

        // Carregar dados iniciais
        service.carregarTudo()
    }

    private fun registrarPonto(idField: JTextField, tipo: String, statusLabel: JLabel) {
        val id = idField.text
        if (!ValidadorEntrada.validarId(id)) {
            statusLabel.text = "ID inválido! Deve ser um número positivo."
            return
        }

        // Recarregar dados para garantir sincronização
        service.carregarFuncionarios()

        val funcionarios = service.listarFuncionarios()
        println("Funcionários disponíveis: ${funcionarios.map { "ID: ${it.id}, Nome: ${it.nome}" }}") // Log de depuração

        val funcionario = funcionarios.find { it.id == id.toInt() }
        if (funcionario == null) {
            statusLabel.text = "Funcionário não encontrado! IDs disponíveis: ${funcionarios.map { it.id }.joinToString()}"
            return
        }

        try {
            val dataHora = LocalDateTime.now()
            val registro = RegistroPonto(tipo, dataHora, id.toInt())
            registroService.salvarRegistro(registro)
            statusLabel.text = "$tipo registrada: ${dataHora.format(formatter)}"
        } catch (e: Exception) {
            statusLabel.text = "Erro ao registrar ponto: ${e.message}"
            println("Erro ao salvar registro: ${e.message}") // Log de depuração
        }
    }
}