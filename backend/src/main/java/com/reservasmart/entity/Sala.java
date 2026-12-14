package com.reservasmart.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "sala")
public class Sala {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false)
    private int capacidad;

    @Column(nullable = false)
    private boolean activa = true;

    protected Sala() {
    }

    public Sala(String nombre, int capacidad) {
        this.nombre = nombre.strip();
        this.capacidad = capacidad;
    }

    public void editar(String nombre, Integer capacidad) {
        if (nombre != null) {
            this.nombre = nombre.strip();
        }
        if (capacidad != null) {
            this.capacidad = capacidad;
        }
    }

    public void desactivar() {
        activa = false;
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public int getCapacidad() {
        return capacidad;
    }

    public boolean isActiva() {
        return activa;
    }
}
