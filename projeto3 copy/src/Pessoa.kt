package models

abstract class Pessoa(
    open var nome: String,
    open var idade: Int,
    open var endereco: String
) {
    abstract fun exibirInfo(): String
}