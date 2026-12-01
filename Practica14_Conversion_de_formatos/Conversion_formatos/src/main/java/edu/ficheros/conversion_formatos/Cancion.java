/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.ficheros.conversion_formatos;

/**
 *
 * @author adria
 */
public class Cancion {
    private int numeroPista;
    private String titulo;
    private int duracionSegundos;

    public Cancion(int numeroPista, String titulo, int duracionSegundos) {
        this.numeroPista = numeroPista;
        this.titulo = titulo;
        this.duracionSegundos = duracionSegundos;
    }

    public int getNumeroPista() { return numeroPista; }
    public String getTitulo() { return titulo; }
    public int getDuracionSegundos() { return duracionSegundos; }

    @Override
    public String toString() {
        return String.format("%d. %s (%d:%02d)", numeroPista, titulo, duracionSegundos / 60, duracionSegundos % 60);
    }
}
