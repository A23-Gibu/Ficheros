/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.ficheros.practicajson;

import java.io.Serializable;

/**
 * Representa al productor musical asociado a un álbum.
 * Implementa Serializable para permitir la persistencia completa del grafo de objetos.
 *
 * @author adria
 */
public class Productor implements Serializable {
    private static final long serialVersionUID = 1L;

    private String nombreArtistico;
    private String pais;

    public Productor(String nombreArtistico, String pais) {
        this.nombreArtistico = nombreArtistico;
        this.pais = pais;
    }

    @Override
    public String toString() {
        return nombreArtistico + " (" + pais + ")";
    }
}
