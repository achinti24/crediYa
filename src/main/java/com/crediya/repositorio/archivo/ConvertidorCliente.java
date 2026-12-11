package com.crediya.repositorio.archivo;

import com.crediya.model.Cliente;

// Formato de clientes.txt:  id|nombre|documento|correo|telefono
public class ConvertidorCliente implements ConvertidorLinea<Cliente> {

    @Override
    public String encabezado() {
        return "id|nombre|documento|correo|telefono";
    }

    @Override
    public String aLinea(Cliente cliente) {
        return RepositorioArchivo.unir(cliente.getId(), cliente.getNombre(), cliente.getDocumento(),
                cliente.getCorreo(), cliente.getTelefono());
    }

    @Override
    public Cliente desdeCampos(String[] campos) {
        Cliente cliente = new Cliente(campos[1], campos[2], campos[3], campos[4]);
        cliente.setId(Integer.parseInt(campos[0]));
        return cliente;
    }
}
