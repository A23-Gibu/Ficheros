/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.ficheros.conversion_formatos;

/**
 *
 * @author adria
 */
public class Productor {
    private String nombreArtistico;
    private String pais;

    public Productor(String nombreArtistico, String pais) {
        this.nombreArtistico = nombreArtistico;
        this.pais = pais;
    }

    public String getNombreArtistico() { return nombreArtistico; }
    public String getPais() { return pais; }

    @Override
    public String toString() { return nombreArtistico + " (" + pais + ")"; }
}
