/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */
package edu.ficheros.practicajson;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

/**
 *
 * @author adria
 */
public class PracticaJSON {

    private static final String RUTA_JSON = "datos/albumes.json";

    public static void main(String[] args) {
        try {
            Files.createDirectories(Paths.get("datos"));

            Gson gson = new GsonBuilder().setPrettyPrinting().create();

            // 1. Crear lista de álbumes (clases del Ejercicio 11)
            List<Album> lista = List.of(
                    new Album(1, "Random Access Memories", 2013, 19.99, "KEY-RAM-9981",
                            new Productor("Daft Punk", "Francia"),
                            List.of(
                                    new Cancion(1, "Give Life Back to Music", 274),
                                    new Cancion(2, "Get Lucky", 369)
                            )),
                    new Album(2, "El Mal Querer", 2018, 17.50, "KEY-EMQ-4412",
                            new Productor("El Guincho", "España"),
                            List.of(
                                    new Cancion(1, "Malamente", 150),
                                    new Cancion(2, "Pienso en tu mirá", 193)
                            ))
            );

            // 2. ESCRIBIR: Lista -> JSON
            try (Writer w = new FileWriter(RUTA_JSON, StandardCharsets.UTF_8)) {
                gson.toJson(lista, w);
            }
            System.out.println("Archivo JSON generado en: " + RUTA_JSON);

            // 3. LEER: JSON -> Array de Album
            System.out.println("\n--- Leyendo álbumes desde el JSON ---");
            try (Reader r = new FileReader(RUTA_JSON, StandardCharsets.UTF_8)) {
                Album[] albumesLeidos = gson.fromJson(r, Album[].class);
                for (Album a : albumesLeidos) {
                    System.out.println(a);
                }
            }

        } catch (IOException e) {
            System.err.println("Error de E/S: " + e.getMessage());
        }
    }
}