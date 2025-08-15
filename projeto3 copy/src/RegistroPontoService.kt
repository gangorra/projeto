package services

import models.RegistroPonto

class RegistroPontoService(private val persistencia: PersistenciaService) {
    fun salvarRegistro(registro: RegistroPonto) {
        persistencia.adicionarRegistroPonto(registro)
    }

    fun listarRegistros(): List<RegistroPonto> {
        return persistencia.listarRegistrosPonto()
    }
}