/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package XML_DOM;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.File;
import java.io.FileWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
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
 * Ejemplo integrador para examen:
 * 1. Escritura de XML con DOM (con atributos y etiquetas hijas)
 * 2. Lectura de XML con DOM hacia objetos Java en memoria
 * 3. Conversión de formatos (XML -> List<Producto> -> JSON con Gson)
 *
 * @author adria
 */
public class Main_xml {

    private static final String RUTA_XML = "datos/productos.xml";
    private static final String RUTA_JSON = "datos/productos.json";

    public static void main(String[] args) {
        try {
            // Aseguramos que exista la carpeta 'datos'
            Files.createDirectories(Paths.get("datos"));

            // =========================================================================
            // PASO 1: ESCRITURA DE XML CON DOM (Págs. 61 y 63 de los apuntes)
            // =========================================================================
            List<Producto> productosIniciales = List.of(
                    new Producto(1, "Secador de pelo", 20.99),
                    new Producto(2, "Nokia N95", 920.99),
                    new Producto(3, "HP Otter", 1120.99)
            );

            DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = dbf.newDocumentBuilder();
            Document doc = builder.newDocument();

            // Elemento raíz <productos>
            Element raiz = doc.createElement("productos");
            doc.appendChild(raiz);

            // Construir el árbol de nodos en memoria
            for (Producto p : productosIniciales) {
                // Etiqueta <producto id="...">
                Element prodElem = doc.createElement("producto");
                prodElem.setAttribute("id", String.valueOf(p.getId()));

                // Etiqueta hija <nombre>
                Element nombreElem = doc.createElement("nombre");
                nombreElem.setTextContent(p.getNombre());
                prodElem.appendChild(nombreElem);

                // Etiqueta hija <precio>
                Element precioElem = doc.createElement("precio");
                precioElem.setTextContent(String.valueOf(p.getPrecio()));
                prodElem.appendChild(precioElem);

                // Enganchar <producto> a la raíz <productos>
                raiz.appendChild(prodElem);
            }

            // Volcar el árbol DOM al fichero físico UNA sola vez (fuera del bucle)
            Transformer transformer = TransformerFactory.newInstance().newTransformer();
            transformer.setOutputProperty(OutputKeys.INDENT, "yes");
            transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8");

            transformer.transform(
                    new DOMSource(doc),
                    new StreamResult(new File(RUTA_XML))
            );
            System.out.println("1. XML generado correctamente en: " + RUTA_XML);

            // =========================================================================
            // PASO 2: LECTURA DE XML CON DOM (Pág. 62 de los apuntes)
            // =========================================================================
            Document docLeido = builder.parse(new File(RUTA_XML));
            docLeido.getDocumentElement().normalize();

            NodeList listaNodos = docLeido.getElementsByTagName("producto");
            List<Producto> productosRecuperados = new ArrayList<>();

            System.out.println("\n2. Leyendo productos desde " + RUTA_XML + ":");
            for (int i = 0; i < listaNodos.getLength(); i++) {
                Node nodo = listaNodos.item(i);

                if (nodo.getNodeType() == Node.ELEMENT_NODE) {
                    Element elem = (Element) nodo;

                    // Leer atributo id="..."
                    int id = Integer.parseInt(elem.getAttribute("id"));
                    // Leer etiquetas hijas <nombre> y <precio>
                    String nombre = elem.getElementsByTagName("nombre").item(0).getTextContent();
                    double precio = Double.parseDouble(elem.getElementsByTagName("precio").item(0).getTextContent());

                    Producto p = new Producto(id, nombre, precio);
                    productosRecuperados.add(p);
                    System.out.println("   -> " + p);
                }
            }

            // =========================================================================
            // PASO 3: CONVERSIÓN XML -> JSON CON GSON (Págs. 66 y 70 de los apuntes)
            // =========================================================================
            Gson gson = new GsonBuilder().setPrettyPrinting().create();
            try (Writer writer = new FileWriter(RUTA_JSON, StandardCharsets.UTF_8)) {
                gson.toJson(productosRecuperados, writer);
            }
            System.out.println("\n3. Conversión completada. JSON generado en: " + RUTA_JSON);

        } catch (Exception e) {
            System.err.println("Error en el proceso XML/JSON: " + e.getMessage());
            e.printStackTrace();
        }
    }
}