/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.ficheros.practicajson;

import java.io.Serializable;
import java.util.List;

/**
 * Clase principal serializable que modela un álbum discográfico.
 * Incluye atributos propios, un atributo static, un atributo transient,
 * referencia a un objeto Productor y una lista de objetos Cancion.
 *
 * @author adria
 */
public class Album implements Serializable {
    private static final long serialVersionUID = 1L;

    /** Atributo static: pertenece a la clase y NO se serializa. */
    public static String selloGlobal = "Universal Music";

    /** Atributo transient: se excluye del flujo binario (se recupera como null). */
    private transient String codigoDescargaPrivado;

    /** Atributos propios de instancia. */
    private int id;
    private String titulo;
    private int anio;
    private double precio;

    /** Referencia a un objeto de otra clase. */
    private Productor productor;

    /** Referencia a una lista de objetos de otra clase. */
    private List<Cancion> canciones;

    public Album(int id, String titulo, int anio, double precio, String codigoDescargaPrivado,
                 Productor productor, List<Cancion> canciones) {
        this.id = id;
        this.titulo = titulo;
        this.anio = anio;
        this.precio = precio;
        this.codigoDescargaPrivado = codigoDescargaPrivado;
        this.productor = productor;
        this.canciones = canciones;
    }

    public int getId() { return id; }
    public String getTitulo() { return titulo; }
    public void setPrecio(double precio) { this.precio = precio; }

    @Override
    public String toString() {
        return "Álbum [ID=" + id + ", Título='" + titulo + "' (" + anio + "), Precio=" + precio + "€" +
               ", Sello(static)=" + selloGlobal +
               ", CódigoPrivado(transient)=" + codigoDescargaPrivado +
               "\n   -> Productor: " + productor +
               "\n   -> Canciones: " + canciones + "]";
    }
}
