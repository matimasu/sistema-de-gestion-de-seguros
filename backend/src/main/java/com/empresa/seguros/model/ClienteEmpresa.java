package com.empresa.seguros.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "cliente_empresa")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ClienteEmpresa extends Cliente {

    @Column(name = "razon_social", length = 150)
    private String razonSocial;

    @Column(unique = true, length = 20)
    private String cuit;

    @Column(name = "es_colegio", nullable = false)
    private boolean esColegio = false;
}
