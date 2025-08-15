import models.Departamento
import models.Funcionario
import models.Operario
import services.PersistenciaService
import services.ValidadorEntrada
import javax.swing.*
import java.awt.*

class SistemaGestaoApp : JFrame() {
    private val service = PersistenciaService()
    private val funcionarios = mutableListOf<Funcionario>()
    private val listModel = DefaultListModel<String>()
    private val listaView = JList(listModel)

    private val nomeField = JTextField()
    private val idadeField = JTextField()
    private val enderecoField = JTextField()
    private val cargoField = JTextField()
    private val salarioField = JTextField()
    private val departamentoCombo = JComboBox<String>()
    private val turnoCombo = JComboBox(arrayOf("Manhã", "Tarde", "Noite"))
    private val searchField = JTextField()

    init {
        title = "Sistema de Gestão de Funcionários"
        defaultCloseOperation = JFrame.EXIT_ON_CLOSE
        setSize(900, 500)
        initUI()
        service.carregarTudo()
        carregarFuncionarios()
        carregarDepartamentos()
        println("Departamentos carregados no init: ${service.listarDepartamentos().map { it.toString() }}")
    }

    private fun initUI() {
        val mainPanel = JPanel(BorderLayout(10, 10))
        mainPanel.border = BorderFactory.createEmptyBorder(10, 10, 10, 10)

        val inputPanel = JPanel(GridLayout(8, 2, 5, 5))
        inputPanel.add(JLabel("Nome:")); inputPanel.add(nomeField)
        inputPanel.add(JLabel("Idade:")); inputPanel.add(idadeField)
        inputPanel.add(JLabel("Endereço:")); inputPanel.add(enderecoField)
        inputPanel.add(JLabel("Cargo:")); inputPanel.add(cargoField)
        inputPanel.add(JLabel("Salário:")); inputPanel.add(salarioField)
        inputPanel.add(JLabel("Departamento:")); inputPanel.add(departamentoCombo)
        inputPanel.add(JLabel("Turno (Operário):")); inputPanel.add(turnoCombo)
        inputPanel.add(JLabel("Buscar:")); inputPanel.add(searchField)

        val buttonsPanel = JPanel(FlowLayout(FlowLayout.LEFT))
        val btnAdicionar = JButton("Adicionar")
        val btnEditar = JButton("Editar")
        val btnRemover = JButton("Remover")
        val btnBuscar = JButton("Buscar")
        val btnLimpar = JButton("Limpar Campos")

        buttonsPanel.add(btnAdicionar)
        buttonsPanel.add(btnEditar)
        buttonsPanel.add(btnRemover)
        buttonsPanel.add(btnBuscar)
        buttonsPanel.add(btnLimpar)

        btnAdicionar.addActionListener { adicionarFuncionario() }
        btnEditar.addActionListener { editarFuncionario() }
        btnRemover.addActionListener { removerFuncionario() }
        btnBuscar.addActionListener { buscarFuncionario() }
        btnLimpar.addActionListener { limparCampos() }

        listaView.addListSelectionListener { e ->
            if (!e.valueIsAdjusting) preencherCamposSelecionado()
        }

        val leftPanel = JPanel(BorderLayout())
        leftPanel.add(inputPanel, BorderLayout.NORTH)
        leftPanel.add(buttonsPanel, BorderLayout.CENTER)

        mainPanel.add(leftPanel, BorderLayout.WEST)
        mainPanel.add(JScrollPane(listaView), BorderLayout.CENTER)
        add(mainPanel)
    }

    private fun recarregarDepartamentos() {
        service.carregarDepartamentos()
        carregarDepartamentos()
    }

    private fun carregarDepartamentos() {
        println("Iniciando carregarDepartamentos...")
        val departamentos = service.listarDepartamentos()
        departamentoCombo.removeAllItems()
        departamentoCombo.addItem("") // Opção vazia como padrão
        if (departamentos.isEmpty()) {
            println("Nenhum departamento encontrado no carregarDepartamentos. Verifique departamentos.txt.")
        } else {
            departamentos.forEach { dept ->
                val item = dept.nome // Usa apenas o nome do departamento
                departamentoCombo.addItem(item)
                println("Departamento carregado: $item")
            }
        }
        println("Fim de carregarDepartamentos. Total de itens no combo: ${departamentoCombo.itemCount}")
    }

    private fun adicionarFuncionario() {
        val nome = nomeField.text
        val idade = idadeField.text
        val endereco = enderecoField.text
        val cargo = cargoField.text
        val salario = salarioField.text
        val departamento = departamentoCombo.selectedItem?.toString() ?: ""
        val turno = turnoCombo.selectedItem.toString()

        if (!ValidadorEntrada.validarNome(nome)) {
            JOptionPane.showMessageDialog(this, "Nome inválido! Deve ter pelo menos 2 caracteres.")
            return
        }
        if (!ValidadorEntrada.validarIdade(idade)) {
            JOptionPane.showMessageDialog(this, "Idade inválida! Deve ser maior ou igual a 16.")
            return
        }
        if (!ValidadorEntrada.validarEndereco(endereco)) {
            JOptionPane.showMessageDialog(this, "Endereço inválido! Não pode estar vazio.")
            return
        }
        if (!ValidadorEntrada.validarCargo(cargo)) {
            JOptionPane.showMessageDialog(this, "Cargo inválido! Não pode estar vazio.")
            return
        }
        if (!ValidadorEntrada.validarSalario(salario)) {
            JOptionPane.showMessageDialog(this, "Salário inválido! Deve ser um número positivo.")
            return
        }
        if (departamento.isBlank()) {
            JOptionPane.showMessageDialog(this, "Departamento inválido! Selecione um departamento.")
            return
        }
        if (!ValidadorEntrada.validarTurno(turno)) {
            JOptionPane.showMessageDialog(this, "Turno inválido! Escolha Manhã, Tarde ou Noite.")
            return
        }

        val id = if (funcionarios.isEmpty()) 1 else funcionarios.maxOf { it.id } + 1
        val f = Operario(nome, idade.toInt(), endereco, id, cargo, salario.toDouble(), departamento, turno)
        funcionarios.add(f)
        service.adicionarFuncionario(f)
        atualizarLista()
        JOptionPane.showMessageDialog(this, "Funcionário adicionado com ID: $id", "Sucesso", JOptionPane.INFORMATION_MESSAGE)
        limparCampos()
        carregarDepartamentos()
    }

    private fun editarFuncionario() {
        val selectedIndex = listaView.selectedIndex
        if (selectedIndex in funcionarios.indices) {
            val funcionario = funcionarios[selectedIndex]
            val nome = nomeField.text
            val idade = idadeField.text
            val endereco = enderecoField.text
            val cargo = cargoField.text
            val salario = salarioField.text
            val departamento = departamentoCombo.selectedItem?.toString() ?: ""
            val turno = turnoCombo.selectedItem.toString()

            if (!ValidadorEntrada.validarNome(nome)) {
                JOptionPane.showMessageDialog(this, "Nome inválido! Deve ter pelo menos 2 caracteres.")
                return
            }
            if (!ValidadorEntrada.validarIdade(idade)) {
                JOptionPane.showMessageDialog(this, "Idade inválida! Deve ser maior ou igual a 16.")
                return
            }
            if (!ValidadorEntrada.validarEndereco(endereco)) {
                JOptionPane.showMessageDialog(this, "Endereço inválido! Não pode estar vazio.")
                return
            }
            if (!ValidadorEntrada.validarCargo(cargo)) {
                JOptionPane.showMessageDialog(this, "Cargo inválido! Não pode estar vazio.")
                return
            }
            if (!ValidadorEntrada.validarSalario(salario)) {
                JOptionPane.showMessageDialog(this, "Salário inválido! Deve ser um número positivo.")
                return
            }
            if (departamento.isBlank()) {
                JOptionPane.showMessageDialog(this, "Departamento inválido! Selecione um departamento.")
                return
            }
            if (!ValidadorEntrada.validarTurno(turno)) {
                JOptionPane.showMessageDialog(this, "Turno inválido! Escolha Manhã, Tarde ou Noite.")
                return
            }

            val novoFuncionario = when (funcionario) {
                is Operario -> Operario(nome, idade.toInt(), endereco, funcionario.id, cargo, salario.toDouble(), departamento, turno)
                else -> Funcionario(nome, idade.toInt(), endereco, funcionario.id, cargo, salario.toDouble(), departamento)
            }

            funcionarios[selectedIndex] = novoFuncionario
            service.removerFuncionario(funcionario)
            service.adicionarFuncionario(novoFuncionario)
            carregarFuncionarios()
            atualizarLista()
            println("Lista após edição: ${funcionarios.map { it.exibirInfo() }}")
            limparCampos()
            carregarDepartamentos()
        }
    }

    private fun removerFuncionario() {
        val selectedIndex = listaView.selectedIndex
        if (selectedIndex >= 0) {
            val confirmacao = JOptionPane.showConfirmDialog(
                this,
                "Deseja realmente remover este funcionário?",
                "Confirmar Remoção",
                JOptionPane.YES_NO_OPTION
            )
            if (confirmacao == JOptionPane.YES_OPTION) {
                val f = funcionarios.removeAt(selectedIndex)
                service.removerFuncionario(f)
                carregarFuncionarios()
                atualizarLista()
                println("Lista após remoção: ${funcionarios.map { it.exibirInfo() }}")
                limparCampos()
                carregarDepartamentos()
            }
        }
    }

    private fun buscarFuncionario() {
        val termo = searchField.text.lowercase()
        if (termo.isNotBlank()) {
            val resultados = funcionarios.filter {
                it.nome.lowercase().contains(termo) ||
                        it.cargo.lowercase().contains(termo) ||
                        it.departamento.lowercase().contains(termo) ||
                        it.id.toString() == termo
            }
            atualizarListaComResultados(resultados)
        } else {
            atualizarLista()
        }
    }

    private fun limparCampos() {
        nomeField.text = ""
        idadeField.text = ""
        enderecoField.text = ""
        cargoField.text = ""
        salarioField.text = ""
        departamentoCombo.selectedIndex = 0
        turnoCombo.selectedIndex = 0
        searchField.text = ""
    }

    private fun preencherCamposSelecionado() {
        val selectedIndex = listaView.selectedIndex
        if (selectedIndex in funcionarios.indices) {
            val f = funcionarios[selectedIndex]
            nomeField.text = f.nome
            idadeField.text = f.idade.toString()
            enderecoField.text = f.endereco
            cargoField.text = f.cargo
            salarioField.text = f.salario.toString()
            val deptText = "${f.id} - ${f.departamento}"
            for (i in 0 until departamentoCombo.itemCount) {
                if (departamentoCombo.getItemAt(i) == deptText) {
                    departamentoCombo.selectedIndex = i
                    break
                }
            }
            turnoCombo.selectedItem = if (f is Operario) f.turno else "Manhã"
        }
    }

    private fun carregarFuncionarios() {
        funcionarios.clear()
        service.carregarFuncionarios()
        funcionarios.addAll(service.listarFuncionarios())
        println("Funcionários carregados na interface: ${funcionarios.map { it.exibirInfo() }}")
        atualizarLista()
    }

    private fun atualizarLista() {
        listModel.clear()
        funcionarios.forEach { listModel.addElement(it.exibirInfo()) }
        println("Lista atualizada na interface: ${listModel.size()} elementos")
    }

    private fun atualizarListaComResultados(resultados: List<Funcionario>) {
        listModel.clear()
        resultados.forEach { listModel.addElement(it.exibirInfo()) }
        println("Lista de busca atualizada: ${resultados.size} resultados")
    }
}

fun main() {
    SwingUtilities.invokeLater {
        val frame = SistemaGestaoApp()
        frame.setLocationRelativeTo(null)
        frame.isVisible = true
    }
}