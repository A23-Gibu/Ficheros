/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.ficheros.conversion_formatos;

/**
 *
 * @author adria
 */
import java.util.List;

public class Album {
    private int id;
    private String titulo;
    private int anio;
    private double precio;
    private Productor productor;
    private List<Cancion> canciones;

    public Album(int id, String titulo, int anio, double precio, Productor productor, List<Cancion> canciones) {
        this.id = id;
        this.titulo = titulo;
        this.anio = anio;
        this.precio = precio;
        this.productor = productor;
        this.canciones = canciones;
    }

    public int getId() { return id; }
    public String getTitulo() { return titulo; }
    public int getAnio() { return anio; }
    public double getPrecio() { return precio; }
    public Productor getProductor() { return productor; }
    public List<Cancion> getCanciones() { return canciones; }

    @Override
    public String toString() {
        return "Álbum [ID=" + id + ", Título='" + titulo + "' (" + anio + "), Precio=" + precio + "€" +
               " | Productor: " + productor + " | Canciones: " + canciones + "]";
    }
}
