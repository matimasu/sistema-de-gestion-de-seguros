package com.empresa.seguros.repository.spec;

import com.empresa.seguros.model.Cliente;
import com.empresa.seguros.model.ClienteEmpresa;
import com.empresa.seguros.model.ClientePersona;
import com.empresa.seguros.model.Formulario;
import com.empresa.seguros.model.enums.EstadoLectura;
import com.empresa.seguros.model.enums.EstadoOperativo;
import com.empresa.seguros.model.enums.TipoFormulario;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;

/**
 * Filtros dinamicos de la bandeja de siniestros (seccion 12 del informe: mover a backend los
 * filtros que hoy resuelve React con `.filter()`). Cada metodo devuelve null cuando el filtro no
 * aplica; Specification.where(...).and(...) ignora los null (no agregan restriccion).
 */
public final class FormularioSpecifications {

    private FormularioSpecifications() {
    }

    public static Specification<Formulario> estadoLectura(EstadoLectura estado) {
        return (root, query, cb) -> estado == null ? null : cb.equal(root.get("estadoLectura"), estado);
    }

    public static Specification<Formulario> estadoOperativo(EstadoOperativo estado) {
        return (root, query, cb) -> estado == null ? null : cb.equal(root.get("estadoOperativo"), estado);
    }

    public static Specification<Formulario> tipoFormulario(TipoFormulario tipo) {
        return (root, query, cb) -> tipo == null ? null : cb.equal(root.get("tipoFormulario"), tipo);
    }

    public static Specification<Formulario> clienteId(Long clienteId) {
        return (root, query, cb) -> clienteId == null ? null : cb.equal(root.get("cliente").get("id"), clienteId);
    }

    public static Specification<Formulario> desde(LocalDateTime desde) {
        return (root, query, cb) -> desde == null ? null : cb.greaterThanOrEqualTo(root.get("fechaEnvio"), desde);
    }

    public static Specification<Formulario> hasta(LocalDateTime hasta) {
        return (root, query, cb) -> hasta == null ? null : cb.lessThanOrEqualTo(root.get("fechaEnvio"), hasta);
    }

    /**
     * Busca el texto contra el mismo conjunto de campos que NombreHelper.nombreCliente usa para
     * mostrar el nombre del cliente (email, o nombre/apellido de Persona, o razon social de
     * Empresa) ya que "clienteNombre" no es una columna: se arma en Java.
     */
    public static Specification<Formulario> clienteTexto(String texto) {
        return (root, query, cb) -> {
            if (texto == null || texto.isBlank()) {
                return null;
            }
            String like = "%" + texto.toLowerCase() + "%";
            Join<Formulario, Cliente> cliente = root.join("cliente", JoinType.LEFT);
            return cb.or(
                    cb.like(cb.lower(cliente.get("email")), like),
                    cb.like(cb.lower(cb.coalesce(cb.treat(cliente, ClientePersona.class).get("nombre"), "")), like),
                    cb.like(cb.lower(cb.coalesce(cb.treat(cliente, ClientePersona.class).get("apellido"), "")), like),
                    cb.like(cb.lower(cb.coalesce(cb.treat(cliente, ClienteEmpresa.class).get("razonSocial"), "")), like)
            );
        };
    }
}
