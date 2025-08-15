package models

open class Funcionario(
    open var nome: String,
    open var idade: Int,
    open var endereco: String,
    open var id: Int,
    open var cargo: String,
    open var salario: Double,
    open var departamento: String
) {
    open fun exibirInfo(): String {
        return "ID: $id | Nome: $nome | Idade: $idade | Endereço: $endereco | Cargo: $cargo | Salário: $salario | Departamento: $departamento"
    }
}