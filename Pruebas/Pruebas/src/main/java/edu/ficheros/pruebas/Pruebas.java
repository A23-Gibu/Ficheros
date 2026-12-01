/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */
package edu.ficheros.pruebas;

import java.io.EOFException;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

/**
 *
 * @author adria
 */
public class Pruebas {

    static File rutaProductos = new File("datos/productos.dat");

    public static void main(String[] args) throws IOException, ClassNotFoundException {

        Producto secador = new Producto(1, "Secador de pelo", 20.99, "1LP");
        Producto telefono = new Producto(2, "Telefono Sony", 220.99, "2QC");

        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(rutaProductos))) {
            oos.writeObject(secador);
            oos.writeObject(telefono);

            System.out.println("Objectos guardados correctamente");
        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
        }

        Producto lampara = new Producto(3, "Lampara Cartier", 1220.99, "5WP");

        ObjectOutputStream oos;

        if (rutaProductos.exists()) {
            // Append: sin cabecera nueva
            oos = new MyObjectOutputStream(
                    new FileOutputStream(rutaProductos, true));
        } else {
            // Fichero nuevo: cabecera normal
            oos = new ObjectOutputStream(
                    new FileOutputStream(rutaProductos));
        }

        oos.writeObject(lampara);
        oos.close();

        Producto.iva = 0.10;


        // 1. El try-with-resources va FUERA del bucle (abre el archivo UNA sola vez)
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(rutaProductos))) {
            // 2. El while(true) va DENTRO para ir avanzando por los objetos
            while (true) {
                Producto p = (Producto) ois.readObject();
                System.out.println(p); // Llama a toString() y muestra nombre, precio, iva y codigoInterno
            }
        } catch (EOFException e) {
            // 3. Señal normal de que ya no quedan más objetos en el fichero
            System.out.println("--- Fin de lectura de productos ---");
        } catch (ClassNotFoundException | IOException e) {
            System.err.println("Error al leer: " + e.getMessage());
        }

    }
}
