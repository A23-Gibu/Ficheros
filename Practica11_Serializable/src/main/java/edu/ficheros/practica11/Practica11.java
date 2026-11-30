/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */
package edu.ficheros.practica11;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * Clase ejecutable que demuestra las operaciones CRUD mediante serialización
 * de objetos en binario ('datos/albumes.dat') y exporta el resultado final
 * a formato JSON ('datos/albumes.json') utilizando la librería Gson.
 *
 * @author adria
 */
public class Practica11 {

    private static final String RUTA_DAT = "datos/albumes.dat";
    private static final String RUTA_JSON = "datos/albumes.json";

    public static void main(String[] args) {
        try {
            // Crear carpeta 'datos' si no existe y limpiar ejecución previa
            Files.createDirectories(Paths.get("datos"));
            Files.deleteIfExists(Paths.get(RUTA_DAT));

            System.out.println("=== 1. CREATE (Creación inicial de registros en binario) ===");
            Album a1 = new Album(1, "Random Access Memories", 2013, 19.99, "KEY-RAM-9981",
                    new Productor("Daft Punk", "Francia"),
                    List.of(new Cancion(1, "Give Life Back to Music", 274), new Cancion(2, "Get Lucky", 369)));

            Album a2 = new Album(2, "El Mal Querer", 2018, 17.50, "KEY-EMQ-4412",
                    new Productor("El Guincho", "España"),
                    List.of(new Cancion(1, "Malamente", 150), new Cancion(2, "Pienso en tu mirá", 193)));

            guardarConAppend(a1);
            guardarConAppend(a2);
            leerTodos().forEach(System.out::println);

            System.out.println("\n=== 2. UPDATE / APPEND (Añadir nuevo álbum al final sin sobrescribir) ===");
            Album a3 = new Album(3, "Currents", 2015, 22.00, "KEY-CUR-7723",
                    new Productor("Kevin Parker", "Australia"),
                    List.of(new Cancion(1, "Let It Happen", 466), new Cancion(2, "The Less I Know the Better", 216)));

            guardarConAppend(a3);

            // Modificamos el campo static en memoria para demostrar que no se serializó
            Album.selloGlobal = "Sony Music Entertainment";
            System.out.println("-> Tras añadir el ID 3 y cambiar la variable static en memoria:");
            leerTodos().forEach(System.out::println);

            System.out.println("\n=== 3. UPDATE (Modificar precio del álbum con ID 2) ===");
            actualizarPrecio(2, 14.95);
            leerTodos().forEach(System.out::println);

            System.out.println("\n=== 4. DELETE (Eliminar álbum con ID 1) ===");
            eliminarAlbum(1);
            List<Album> listaFinal = leerTodos();
            listaFinal.forEach(System.out::println);

            System.out.println("\n=== 5. EXPORTACIÓN A JSON CON GSON ===");
            exportarAJson(listaFinal);

        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error durante la ejecución: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * CREATE / APPEND: Escribe un objeto Album en el fichero binario.
     * Si el fichero ya tiene datos, utiliza MiObjectOutputStream para no duplicar cabeceras.
     */
    public static void guardarConAppend(Album album) throws IOException {
        File fichero = new File(RUTA_DAT);
        boolean existeConDatos = fichero.exists() && fichero.length() > 0;

        if (existeConDatos) {
            try (MiObjectOutputStream moos = new MiObjectOutputStream(new FileOutputStream(fichero, true))) {
                moos.writeObject(album);
            }
        } else {
            try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(fichero))) {
                oos.writeObject(album);
            }
        }
    }

    /**
     * READ: Recupera todos los álbumes almacenados en el fichero binario hasta capturar EOFException.
     */
    public static List<Album> leerTodos() throws IOException, ClassNotFoundException {
        List<Album> lista = new ArrayList<>();
        File fichero = new File(RUTA_DAT);
        if (!fichero.exists()) return lista;

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(fichero))) {
            while (true) {
                Album album = (Album) ois.readObject();
                lista.add(album);
            }
        } catch (EOFException e) {
            // Fin del fichero alcanzado de forma esperada
        }
        return lista;
    }

    /**
     * UPDATE: Lee todos los registros, actualiza el precio del álbum indicado y reescribe el fichero.
     */
    public static void actualizarPrecio(int idBuscar, double nuevoPrecio) throws IOException, ClassNotFoundException {
        List<Album> albumes = leerTodos();
        for (Album a : albumes) {
            if (a.getId() == idBuscar) {
                a.setPrecio(nuevoPrecio);
                break;
            }
        }
        reescribirFichero(albumes);
    }

    /**
     * DELETE: Lee todos los registros, filtra el álbum por ID y reescribe el fichero sin él.
     */
    public static void eliminarAlbum(int idEliminar) throws IOException, ClassNotFoundException {
        List<Album> albumes = leerTodos();
        albumes.removeIf(a -> a.getId() == idEliminar);
        reescribirFichero(albumes);
    }

    /**
     * Sobrescribe el fichero binario desde cero con la lista actualizada de objetos.
     */
    private static void reescribirFichero(List<Album> albumes) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(RUTA_DAT, false))) {
            for (Album a : albumes) {
                oos.writeObject(a);
            }
        }
    }

    /**
     * Exporta la lista final de álbumes a un archivo JSON legible mediante Gson.
     */
    public static void exportarAJson(List<Album> albumes) throws IOException {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        Path ruta = Paths.get(RUTA_JSON);

        try (Writer writer = Files.newBufferedWriter(ruta, StandardCharsets.UTF_8)) {
            gson.toJson(albumes, writer);
        }
        System.out.println("Archivo JSON generado correctamente en: " + ruta.toAbsolutePath());
    }
}