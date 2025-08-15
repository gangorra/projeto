package ui

import models.Departamento
import models.Funcionario
import models.Gerente
import models.HistoricoAlteracao
import models.Operario
import models.RegistroPonto
import services.PersistenciaService
import services.ValidadorEntrada
import java.awt.BorderLayout
import java.awt.GridLayout
import java.time.format.DateTimeFormatter
import javax.swing.*

class GerenteViewApp : JFrame() {
    private val service = PersistenciaService()
    private val areaTexto = JTextArea(20, 40)
    private val btnVisualizarFuncionarios = JButton("Visualizar Funcionários")
    private val btnVisualizarRegistrosPonto = JButton("Visualizar Registros de Ponto")
    private val btnGerenciarDepartamentos = JButton("Gerenciar Departamentos")
    private val btnGerarRelatorios = JButton("Gerar Relatórios")
    private val btnPromoverDemitir = JButton("Promover/Demitir Funcionários")
    private val btnAprovarHorarios = JButton("Aprovar Horários")
    private val btnAdicionarGerentes = JButton("Adicionar Gerentes")
    private val btnHistoricoAlteracoes = JButton("Histórico de Alterações")
    private val formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")

    init {
        title = "Painel do Gerente"
        defaultCloseOperation = EXIT_ON_CLOSE
        setSize(900, 600)
        layout = BorderLayout(10, 10)

        val panelBotoes = JPanel(GridLayout(8, 1, 5, 5))
        panelBotoes.add(btnVisualizarFuncionarios)
        panelBotoes.add(btnVisualizarRegistrosPonto)
        panelBotoes.add(btnGerenciarDepartamentos)
        panelBotoes.add(btnGerarRelatorios)
        panelBotoes.add(btnPromoverDemitir)
        panelBotoes.add(btnAprovarHorarios)
        panelBotoes.add(btnAdicionarGerentes)
        panelBotoes.add(btnHistoricoAlteracoes)

        areaTexto.isEditable = false
        val scrollArea = JScrollPane(areaTexto)
        add(panelBotoes, BorderLayout.WEST)
        add(scrollArea, BorderLayout.CENTER)

        try {
            service.carregarTudo()
            println("Dados carregados com sucesso no init")
        } catch (e: Exception) {
            areaTexto.text = "Erro ao carregar dados iniciais: ${e.message}"
            println("Erro no init: ${e.message}")
        }

        btnVisualizarFuncionarios.addActionListener {
            try {
                val funcionarios = service.listarFuncionarios()
                areaTexto.text = if (funcionarios.isEmpty()) "Nenhum funcionário cadastrado." else funcionarios.joinToString("\n") { it.exibirInfo() }
                println("Funcionários exibidos: ${funcionarios.size}")
            } catch (e: Exception) {
                areaTexto.text = "Erro ao listar funcionários: ${e.message}"
                println("Erro ao listar funcionários: ${e.message}")
            }
        }

        btnVisualizarRegistrosPonto.addActionListener {
            try {
                val registros = service.listarRegistrosPonto()
                areaTexto.text = if (registros.isEmpty()) "Nenhum registro de ponto." else registros.joinToString("\n") { "${it.idFuncionario};${it.tipo};${it.dataHora.format(formatter)};Aprovado=${it.aprovado}" }
                println("Registros de ponto exibidos: ${registros.size}")
            } catch (e: Exception) {
                areaTexto.text = "Erro ao listar registros: ${e.message}"
                println("Erro ao listar registros: ${e.message}")
            }
        }

        btnGerenciarDepartamentos.addActionListener {
            try {
                val opcoes = arrayOf("Adicionar Departamento", "Visualizar Departamentos")
                val opcao = JOptionPane.showOptionDialog(
                    this,
                    "Escolha uma ação:",
                    "Gerenciar Departamentos",
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.INFORMATION_MESSAGE,
                    null,
                    opcoes,
                    opcoes[0]
                )

                when (opcao) {
                    0 -> adicionarDepartamento()
                    1 -> visualizarDepartamentos()
                }
            } catch (e: Exception) {
                areaTexto.text = "Erro ao gerenciar departamentos: ${e.message}"
                println("Erro ao gerenciar departamentos: ${e.message}")
            }
        }

        btnPromoverDemitir.addActionListener {
            try {
                val idField = JTextField(5)
                val cargoField = JTextField(15)
                val salarioField = JTextField(10)
                val opcoes = arrayOf("Promover", "Demitir")
                val opcaoCombo = JComboBox(opcoes)

                val panel = JPanel(GridLayout(4, 2))
                panel.add(JLabel("ID do Funcionário:"))
                panel.add(idField)
                panel.add(JLabel("Ação:"))
                panel.add(opcaoCombo)
                panel.add(JLabel("Novo Cargo (se promover):"))
                panel.add(cargoField)
                panel.add(JLabel("Novo Salário (se promover):"))
                panel.add(salarioField)

                val result = JOptionPane.showConfirmDialog(
                    this,
                    panel,
                    "Promover/Demitir Funcionário",
                    JOptionPane.OK_CANCEL_OPTION
                )

                if (result == JOptionPane.OK_OPTION) {
                    val id = idField.text
                    if (!ValidadorEntrada.validarId(id)) {
                        areaTexto.text = "ID inválido! Deve ser um número positivo."
                        println("Erro: ID inválido ($id)")
                        return@addActionListener
                    }

                    val funcionario = service.listarFuncionarios().find { it.id == id.toInt() }
                    if (funcionario == null) {
                        areaTexto.text = "Funcionário não encontrado!"
                        println("Funcionário não encontrado: ID=$id")
                        return@addActionListener
                    }

                    when (opcaoCombo.selectedItem.toString()) {
                        "Promover" -> {
                            if (!ValidadorEntrada.validarCargo(cargoField.text)) {
                                areaTexto.text = "Cargo inválido! Não pode estar vazio."
                                println("Erro: Cargo inválido (${cargoField.text})")
                                return@addActionListener
                            }
                            if (!ValidadorEntrada.validarSalario(salarioField.text)) {
                                areaTexto.text = "Salário inválido! Deve ser um número positivo."
                                println("Erro: Salário inválido (${salarioField.text})")
                                return@addActionListener
                            }

                            val novoFuncionario = when (funcionario) {
                                is Operario -> Operario(
                                    funcionario.nome, funcionario.idade, funcionario.endereco,
                                    funcionario.id, cargoField.text, salarioField.text.toDouble(),
                                    funcionario.departamento, (funcionario as Operario).turno
                                )
                                else -> Funcionario(
                                    funcionario.nome, funcionario.idade, funcionario.endereco,
                                    funcionario.id, cargoField.text, salarioField.text.toDouble(),
                                    funcionario.departamento
                                )
                            }
                            service.removerFuncionario(funcionario)
                            service.adicionarFuncionario(novoFuncionario)
                            areaTexto.text = "Funcionário promovido: ${novoFuncionario.exibirInfo()}"
                            println("Funcionário promovido: ID=${novoFuncionario.id}")
                        }
                        "Demitir" -> {
                            service.removerFuncionario(funcionario)
                            areaTexto.text = "Funcionário demitido: ID=${funcionario.id}, Nome=${funcionario.nome}"
                            println("Funcionário demitido: ID=${funcionario.id}")
                        }
                    }
                }
            } catch (e: Exception) {
                areaTexto.text = "Erro ao processar promoção/demissão: ${e.message}"
                println("Erro em promover/demitir: ${e.message}")
            }
        }

        btnAprovarHorarios.addActionListener {
            try {
                val idField = JTextField(5)
                val dataHoraField = JTextField(20)
                val panel = JPanel(GridLayout(2, 2))
                panel.add(JLabel("ID do Funcionário:"))
                panel.add(idField)
                panel.add(JLabel("Data/Hora (dd/MM/yyyy HH:mm:ss):"))
                panel.add(dataHoraField)

                val result = JOptionPane.showConfirmDialog(
                    this,
                    panel,
                    "Aprovar Horário",
                    JOptionPane.OK_CANCEL_OPTION
                )

                if (result == JOptionPane.OK_OPTION) {
                    val id = idField.text.toIntOrNull()
                    val dataHora = dataHoraField.text
                    if (id == null || !ValidadorEntrada.validarId(id.toString()) || !ValidadorEntrada.validarDataHora(dataHora)) {
                        areaTexto.text = "ID ou Data/Hora inválidos!"
                        return@addActionListener
                    }
                    service.aprovarRegistroPonto(id, dataHora)
                    areaTexto.text = "Horário aprovado para ID $id em $dataHora"
                }
            } catch (e: Exception) {
                areaTexto.text = "Erro ao aprovar horário: ${e.message}"
                println("Erro ao aprovar horário: ${e.message}")
            }
        }

        btnAdicionarGerentes.addActionListener {
            try {
                val idField = JTextField(5)
                val nomeField = JTextField(15)
                val idadeField = JTextField(5)
                val enderecoField = JTextField(20)
                val cargoField = JTextField(15)
                val salarioField = JTextField(10)
                val departamentoField = JTextField(15)

                val panel = JPanel(GridLayout(7, 2))
                panel.add(JLabel("ID:"))
                panel.add(idField)
                panel.add(JLabel("Nome:"))
                panel.add(nomeField)
                panel.add(JLabel("Idade:"))
                panel.add(idadeField)
                panel.add(JLabel("Endereço:"))
                panel.add(enderecoField)
                panel.add(JLabel("Cargo:"))
                panel.add(cargoField)
                panel.add(JLabel("Salário:"))
                panel.add(salarioField)
                panel.add(JLabel("Departamento:"))
                panel.add(departamentoField)

                val result = JOptionPane.showConfirmDialog(
                    this,
                    panel,
                    "Adicionar Gerente",
                    JOptionPane.OK_CANCEL_OPTION
                )

                if (result == JOptionPane.OK_OPTION) {
                    val id = idField.text.toIntOrNull()
                    val nome = nomeField.text
                    val idade = idadeField.text.toIntOrNull()
                    val endereco = enderecoField.text
                    val cargo = cargoField.text
                    val salario = salarioField.text.toDoubleOrNull()
                    val departamento = departamentoField.text

                    if (id == null || !ValidadorEntrada.validarId(id.toString()) ||
                        idade == null || !ValidadorEntrada.validarIdade(idade.toString()) ||
                        !ValidadorEntrada.validarNome(nome) ||
                        !ValidadorEntrada.validarEndereco(endereco) ||
                        !ValidadorEntrada.validarCargo(cargo) ||
                        salario == null || !ValidadorEntrada.validarSalario(salario.toString()) ||
                        !ValidadorEntrada.validarDepartamento(departamento)
                    ) {
                        areaTexto.text = "Dados inválidos! Verifique os campos."
                        return@addActionListener
                    }

                    val gerente = Gerente(nome, idade, endereco, id, cargo, salario, departamento)
                    service.adicionarGerente(gerente)
                    areaTexto.text = "Gerente adicionado: ${gerente.exibirInfo()}"
                    println("Gerente adicionado: ${gerente.exibirInfo()}")
                }
            } catch (e: Exception) {
                areaTexto.text = "Erro ao adicionar gerente: ${e.message}"
                println("Erro ao adicionar gerente: ${e.message}")
            }
        }

        btnHistoricoAlteracoes.addActionListener {
            try {
                val historico = service.listarHistorico()
                areaTexto.text = if (historico.isEmpty()) "Nenhum histórico de alterações." else historico.joinToString("\n") { "${it.id}: ${it.descricao} em ${it.dataHora.format(formatter)}" }
                println("Histórico exibido: ${historico.size} itens")
            } catch (e: Exception) {
                areaTexto.text = "Erro ao listar histórico: ${e.message}"
                println("Erro ao listar histórico: ${e.message}")
            }
        }

        btnGerarRelatorios.addActionListener {
            try {
                val relatorio = StringBuilder("Relatório Geral\n")
                relatorio.append("------------------------\n")

                // Departamentos
                val departamentos = service.listarDepartamentos()
                relatorio.append("Departamentos:\n")
                if (departamentos.isEmpty()) relatorio.append("Nenhum departamento cadastrado.\n")
                else departamentos.forEach { relatorio.append("${it.id} - ${it.nome}: ${it.descricao}\n") }

                // Funcionários
                val funcionarios = service.listarFuncionarios()
                relatorio.append("\nFuncionários:\n")
                if (funcionarios.isEmpty()) relatorio.append("Nenhum funcionário cadastrado.\n")
                else funcionarios.forEach { relatorio.append("${it.exibirInfo()}\n") }

                // Registros de Ponto
                val registros = service.listarRegistrosPonto()
                relatorio.append("\nRegistros de Ponto:\n")
                if (registros.isEmpty()) relatorio.append("Nenhum registro de ponto.\n")
                else registros.forEach { relatorio.append("${it.idFuncionario};${it.tipo};${it.dataHora.format(formatter)};Aprovado=${it.aprovado}\n") }

                // Histórico de Alterações
                val historico = service.listarHistorico()
                relatorio.append("\nHistórico de Alterações:\n")
                if (historico.isEmpty()) relatorio.append("Nenhum histórico.\n")
                else historico.forEach { relatorio.append("${it.id}: ${it.descricao} em ${it.dataHora.format(formatter)}\n") }

                areaTexto.text = relatorio.toString()
                println("Relatório gerado com sucesso.")
            } catch (e: Exception) {
                areaTexto.text = "Erro ao gerar relatório: ${e.message}"
                println("Erro ao gerar relatório: ${e.message}")
            }
        }
    }

    fun adicionarDepartamento() {
        val idField = JTextField(5)
        val nomeField = JTextField(15)
        val descricaoField = JTextField(20)

        val panel = JPanel(GridLayout(3, 2))
        panel.add(JLabel("ID do Departamento:"))
        panel.add(idField)
        panel.add(JLabel("Nome:"))
        panel.add(nomeField)
        panel.add(JLabel("Descrição:"))
        panel.add(descricaoField)

        val result = JOptionPane.showConfirmDialog(
            this,
            panel,
            "Adicionar Departamento",
            JOptionPane.OK_CANCEL_OPTION
        )

        if (result == JOptionPane.OK_OPTION) {
            val id = idField.text.toIntOrNull()
            val nome = nomeField.text
            val descricao = descricaoField.text

            if (id == null || id <= 0) {
                areaTexto.text = "ID inválido! Deve ser um número positivo."
                return
            }
            if (nome.isBlank()) {
                areaTexto.text = "Nome inválido! Não pode estar vazio."
                return
            }
            if (descricao.isBlank()) {
                areaTexto.text = "Descrição inválida! Não pode estar vazia."
                return
            }

            val departamento = Departamento(id, nome, descricao)
            service.adicionarDepartamento(departamento)
            areaTexto.text = "Departamento adicionado: ${departamento.toString()}"
            println("Departamento adicionado: ${departamento.toString()}")
        }
    }

    fun visualizarDepartamentos() {
        try {
            val departamentos = service.listarDepartamentos()
            areaTexto.text = if (departamentos.isEmpty()) "Nenhum departamento cadastrado." else departamentos.joinToString("\n") { it.toString() }
            println("Departamentos exibidos: ${departamentos.size}")
        } catch (e: Exception) {
            areaTexto.text = "Erro ao visualizar departamentos: ${e.message}"
            println("Erro ao visualizar departamentos: ${e.message}")
        }
    }
}

fun main() {
    SwingUtilities.invokeLater {
        val frame = GerenteViewApp()
        frame.setLocationRelativeTo(null)
        frame.isVisible = true
    }
}