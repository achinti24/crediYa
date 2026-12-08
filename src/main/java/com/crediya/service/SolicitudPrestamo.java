package com.crediya.service;

import com.crediya.model.CondicionesCredito;

public record SolicitudPrestamo(int clienteId, int empleadoId, CondicionesCredito condiciones) {
}
