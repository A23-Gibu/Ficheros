/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package edu.ficheros.conversion_formatos;

/**
 *
 * @author adria
 */
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

/**
 * Conversor bidireccional entre JSON y XML (XML <-> JSON) usando DOM y Gson
 * aplicado a las clases del Ejercicio 11 (Album, Productor, Cancion).
 *
 * @author adria
 */
public class Conversion_formatos {

    private static final String RUTA_JSON_ORIGEN = "datos/albumes_inicial.json";
    private static final String RUTA_XML_GENERADO = "datos/albumes_convertido.xml";
    private static final String RUTA_JSON_FINAL = "datos/albumes_final.json";

    public static void main(String[] args) {
        try {
            Files.createDirectories(Paths.get("datos"));

            // 0. Crear fichero JSON de partida para probar ambas direcciones
            crearJsonInicial();

            // =========================================================================
            // CONVERSIÓN 1: JSON -> XML
            // =========================================================================
            System.out.println("=== 1. CONVERSIÓN JSON -> XML ===");
            List<Album> listaDesdeJson = leerJson(RUTA_JSON_ORIGEN);
            escribirXml(listaDesdeJson, RUTA_XML_GENERADO);
            System.out.println("Convertido correctamente: " + RUTA_JSON_ORIGEN + " -> " + RUTA_XML_GENERADO);

            // =========================================================================
            // CONVERSIÓN 2: XML -> JSON
            // =========================================================================
            System.out.println("\n=== 2. CONVERSIÓN XML -> JSON ===");
            List<Album> listaDesdeXml = leerXml(RUTA_XML_GENERADO);
            listaDesdeXml.forEach(System.out::println);
            escribirJson(listaDesdeXml, RUTA_JSON_FINAL);
            System.out.println("Convertido correctamente: " + RUTA_XML_GENERADO + " -> " + RUTA_JSON_FINAL);

        } catch (Exception e) {
            System.err.println("Error durante la conversión: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // --- MÉTODOS JSON (GSON) ---

    private static void crearJsonInicial() throws Exception {
        List<Album> iniciales = List.of(
                new Album(1, "Random Access Memories", 2013, 19.99,
                        new Productor("Daft Punk", "Francia"),
                        List.of(
                                new Cancion(1, "Give Life Back to Music", 274),
                                new Cancion(2, "Get Lucky", 369)
                        )),
                new Album(2, "El Mal Querer", 2018, 17.50,
                        new Productor("El Guincho", "España"),
                        List.of(
                                new Cancion(1, "Malamente", 150),
                                new Cancion(2, "Pienso en tu mirá", 193)
                        ))
        );
        escribirJson(iniciales, RUTA_JSON_ORIGEN);
    }

    public static void escribirJson(List<Album> albumes, String ruta) throws Exception {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        try (Writer writer = new FileWriter(ruta, StandardCharsets.UTF_8)) {
            gson.toJson(albumes, writer);
        }
    }

    public static List<Album> leerJson(String ruta) throws Exception {
        Gson gson = new Gson();
        try (Reader reader = new FileReader(ruta, StandardCharsets.UTF_8)) {
            Album[] array = gson.fromJson(reader, Album[].class);
            return new ArrayList<>(Arrays.asList(array));
        }
    }

    // --- MÉTODOS XML (DOM) ---

    public static void escribirXml(List<Album> albumes, String ruta) throws Exception {
        DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
        Document doc = dbf.newDocumentBuilder().newDocument();

        Element raiz = doc.createElement("albumes");
        doc.appendChild(raiz);

        for (Album a : albumes) {
            Element albumElem = doc.createElement("album");
            albumElem.setAttribute("id", String.valueOf(a.getId()));

            agregarElementoTexto(doc, albumElem, "titulo", a.getTitulo());
            agregarElementoTexto(doc, albumElem, "anio", String.valueOf(a.getAnio()));
            agregarElementoTexto(doc, albumElem, "precio", String.valueOf(a.getPrecio()));

            // Objeto anidado: <productor>
            Element prodElem = doc.createElement("productor");
            agregarElementoTexto(doc, prodElem, "nombreArtistico", a.getProductor().getNombreArtistico());
            agregarElementoTexto(doc, prodElem, "pais", a.getProductor().getPais());
            albumElem.appendChild(prodElem);

            // Lista anidada: <canciones><cancion numeroPista="...">...</cancion></canciones>
            Element cancionesElem = doc.createElement("canciones");
            for (Cancion c : a.getCanciones()) {
                Element cancionElem = doc.createElement("cancion");
                cancionElem.setAttribute("numeroPista", String.valueOf(c.getNumeroPista()));
                agregarElementoTexto(doc, cancionElem, "titulo", c.getTitulo());
                agregarElementoTexto(doc, cancionElem, "duracionSegundos", String.valueOf(c.getDuracionSegundos()));
                cancionesElem.appendChild(cancionElem);
            }
            albumElem.appendChild(cancionesElem);

            raiz.appendChild(albumElem);
        }

        Transformer transformer = TransformerFactory.newInstance().newTransformer();
        transformer.setOutputProperty(OutputKeys.INDENT, "yes");
        transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
        transformer.transform(new DOMSource(doc), new StreamResult(new File(ruta)));
    }

    public static List<Album> leerXml(String ruta) throws Exception {
        List<Album> lista = new ArrayList<>();
        DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
        Document doc = dbf.newDocumentBuilder().parse(new File(ruta));
        doc.getDocumentElement().normalize();

        NodeList nodosAlbum = doc.getElementsByTagName("album");

        for (int i = 0; i < nodosAlbum.getLength(); i++) {
            Node nodo = nodosAlbum.item(i);
            if (nodo.getNodeType() == Node.ELEMENT_NODE) {
                Element albumElem = (Element) nodo;

                int id = Integer.parseInt(albumElem.getAttribute("id"));
                // OJO: item(0) coge el primer <titulo> que encuentra dentro de <album>, que es el del álbum
                String titulo = albumElem.getElementsByTagName("titulo").item(0).getTextContent();
                int anio = Integer.parseInt(albumElem.getElementsByTagName("anio").item(0).getTextContent());
                double precio = Double.parseDouble(albumElem.getElementsByTagName("precio").item(0).getTextContent());

                // Leer <productor>
                Element prodElem = (Element) albumElem.getElementsByTagName("productor").item(0);
                String nombreProd = prodElem.getElementsByTagName("nombreArtistico").item(0).getTextContent();
                String paisProd = prodElem.getElementsByTagName("pais").item(0).getTextContent();
                Productor productor = new Productor(nombreProd, paisProd);

                // Leer lista de <cancion> dentro de este álbum
                NodeList nodosCancion = albumElem.getElementsByTagName("cancion");
                List<Cancion> canciones = new ArrayList<>();
                for (int j = 0; j < nodosCancion.getLength(); j++) {
                    Element cancionElem = (Element) nodosCancion.item(j);
                    int numPista = Integer.parseInt(cancionElem.getAttribute("numeroPista"));
                    String tituloCancion = cancionElem.getElementsByTagName("titulo").item(0).getTextContent();
                    int duracion = Integer.parseInt(cancionElem.getElementsByTagName("duracionSegundos").item(0).getTextContent());
                    canciones.add(new Cancion(numPista, tituloCancion, duracion));
                }

                lista.add(new Album(id, titulo, anio, precio, productor, canciones));
            }
        }
        return lista;
    }

    /** Método auxiliar para evitar repetir createElement + setTextContent + appendChild */
    private static void agregarElementoTexto(Document doc, Element padre, String etiqueta, String valor) {
        Element elem = doc.createElement(etiqueta);
        elem.setTextContent(valor);
        padre.appendChild(elem);
    }
}
