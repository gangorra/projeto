package models

data class Departamento(
    val id: Int,
    val nome: String,
    val descricao: String
) {
    override fun toString(): String {
        return "ID: $id | Nome: $nome | Descrição: $descricao"
    }
}