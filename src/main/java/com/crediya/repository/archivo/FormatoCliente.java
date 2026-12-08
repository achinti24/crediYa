package com.crediya.repository.archivo;

import com.crediya.model.Cliente;
import com.crediya.model.DatosPersona;

import java.util.List;

public class FormatoCliente implements FormatoLinea<Cliente> {

    @Override
    public List<String> columnas() {
        return List.of("id", "nombre", "documento", "correo", "telefono");
    }

    @Override
    public List<String> aCampos(Cliente cliente) {
        return List.of(String.valueOf(cliente.getId()), cliente.getNombre(), cliente.getDocumento(),
                cliente.getCorreo(), cliente.getTelefono());
    }

    @Override
    public Cliente desdeCampos(String[] campos) {
        Cliente cliente = new Cliente(new DatosPersona(campos[1], campos[2], campos[3]), campos[4]);
        cliente.asignarId(Integer.parseInt(campos[0]));
        return cliente;
    }
}
