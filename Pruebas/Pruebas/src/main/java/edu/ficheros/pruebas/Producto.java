/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.ficheros.pruebas;

import java.io.Serializable;

/**
 *
 * @author adria
 */
public class Producto implements Serializable{
     private static final long serialVersionUID = 1L;
     
     private int id;
     private String nombre;
     private double precio;
     
     public static double iva = 0.21;
     
     private transient String codigoInterno;

    public Producto(int id, String nombre, double precio, String codigoInterno) {
        this.id = id;
        this.nombre = nombre;
        this.precio = precio;
        this.codigoInterno = codigoInterno;
    }
     
     

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }

    public static double getIva() {
        return iva;
    }

    public static void setIva(double iva) {
        Producto.iva = iva;
    }

    public String getCodigoInterno() {
        return codigoInterno;
    }

    public void setCodigoInterno(String codigoInterno) {
        this.codigoInterno = codigoInterno;
    }

    @Override
    public String toString() {
        return nombre + "|" + precio + "|" + iva + "|" + codigoInterno; 
    }
     
    
    
}
