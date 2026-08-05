package com.empresa.seguros.mapper;

import com.empresa.seguros.model.Cliente;
import com.empresa.seguros.model.ClienteEmpresa;
import com.empresa.seguros.model.ClientePersona;

/** Resuelve el nombre "para mostrar" de un Cliente segun sea Persona o Empresa. */
public final class NombreHelper {

    private NombreHelper() {
    }

    public static String nombreCliente(Cliente cliente) {
        if (cliente == null) {
            return null;
        }
        if (cliente instanceof ClientePersona persona) {
            String nombre = (persona.getNombre() != null ? persona.getNombre() : "").trim();
            String apellido = (persona.getApellido() != null ? persona.getApellido() : "").trim();
            String full = (nombre + " " + apellido).trim();
            return full.isEmpty() ? cliente.getEmail() : full;
        }
        if (cliente instanceof ClienteEmpresa empresa) {
            return empresa.getRazonSocial() != null ? empresa.getRazonSocial() : cliente.getEmail();
        }
        return cliente.getEmail();
    }
}
