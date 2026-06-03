package com.example.practica.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "PEDIDO_TABLE")
public class Pedido {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id_pedido;
    @NotBlank
    private String producto;
    @NotNull
    private Integer cantidad;
    @NotNull
    private Double precio;
    @NotNull
    @ManyToOne
    @JoinColumn(name = "cliente")
    private Cliente cliente;
}
