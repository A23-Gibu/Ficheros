/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.ficheros.practicajson;

import java.io.Serializable;

/**
 * Representa una pista individual dentro de la lista de canciones de un álbum.
 *
 * @author adria
 */
public class Cancion implements Serializable {
    private static final long serialVersionUID = 1L;

    private int numeroPista;
    private String titulo;
    private int duracionSegundos;

    public Cancion(int numeroPista, String titulo, int duracionSegundos) {
        this.numeroPista = numeroPista;
        this.titulo = titulo;
        this.duracionSegundos = duracionSegundos;
    }

    @Override
    public String toString() {
        int min = duracionSegundos / 60;
        int seg = duracionSegundos % 60;
        return String.format("%d. %s (%d:%02d)", numeroPista, titulo, min, seg);
    }
}
