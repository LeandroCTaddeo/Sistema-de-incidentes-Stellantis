package ar.com.sistemaincidentes.api.incidentes;

import ar.com.sistemaincidentes.api.web.ConflictoOperacionException;

record EstadoCaso(String estado, Integer responsable) {
    void exigirPendiente() {
        if ("RESUELTO".equalsIgnoreCase(estado)) {
            throw new ConflictoOperacionException("El expediente ya se encuentra resuelto.");
        }
    }

    void exigirResponsable(int administradorId) {
        if (responsable == null || responsable != administradorId) {
            throw new ConflictoOperacionException(
                    "Sólo el administrador responsable puede modificar o resolver este caso."
            );
        }
    }
}
