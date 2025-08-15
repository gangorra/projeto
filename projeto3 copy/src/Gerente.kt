package models

class Gerente(
    override var nome: String,
    override var idade: Int,
    override var endereco: String,
    override var id: Int, // Alterado de val para var
    override var cargo: String,
    override var salario: Double,
    override var departamento: String
) : Funcionario(nome, idade, endereco, id, cargo, salario, departamento) {
    override fun exibirInfo(): String {
        return "ID: $id | Nome: $nome | Idade: $idade | Endereço: $endereco | Cargo: $cargo | Salário: $salario | Departamento: $departamento | Tipo: Gerente"
    }
}