package edu.ficheros.ejercicio10_randomaccessfile;

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Scanner;

/**
 * Aplicación con menú de texto que realiza operaciones CRUD sobre el fichero
 * binario de acceso aleatorio 'datos/cuentas.dat' utilizando RandomAccessFile.
 *
 * @author adria
 * @version 1.0
 */
public class Ejercicio10_RandomAccessFile {

    /** Ruta relativa al archivo binario de cuentas. */
    private static final String RUTA_ARCHIVO = "datos/cuentas.dat";

    /**
     * Tamaño fijo total de cada registro en bytes:
     * 4 (int id) + 1 (boolean activo) + 10 (5 chars fecha) + 50 (25 chars concepto)
     * + 10 (5 chars valor) + 8 (double importe) + 8 (double saldo) = 91 bytes.
     */
    private static final int TAM_REGISTRO = 91;

    /**
     * Método principal que ejecuta el menú interactivo de operaciones CRUD.
     *
     * @param args Argumentos de línea de comandos (no utilizados).
     */
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int opcion;

        do {
            mostrarMenu();
            System.out.print("Selecciona una opción: ");
            while (!sc.hasNextInt()) {
                System.out.print("Introduce un número válido: ");
                sc.next();
            }
            opcion = sc.nextInt();
            sc.nextLine(); // Limpiar salto de línea

            switch (opcion) {
                case 1:
                    insertarDatosIniciales();
                    break;
                case 2:
                    leerTodosLosRegistros();
                    break;
                case 3:
                    System.out.print("Introduce el ID del registro a eliminar (ej. 4): ");
                    int idEliminar = sc.nextInt();
                    sc.nextLine();
                    eliminarRegistroLogico(idEliminar);
                    break;
                case 4:
                    System.out.print("Introduce el ID del registro a modificar (ej. 2): ");
                    int idModificar = sc.nextInt();
                    sc.nextLine();
                    System.out.print("Introduce el nuevo concepto (ej. Ingreso): ");
                    String nuevoConcepto = sc.nextLine();
                    modificarConcepto(idModificar, nuevoConcepto);
                    break;
                case 5:
                    mostrarEstadisticasFichero();
                    break;
                case 6:
                    ejecutarSecuenciaEnunciado();
                    break;
                case 0:
                    System.out.println("Programa finalizado.");
                    break;
                default:
                    System.out.println("Opción incorrecta.");
            }
        } while (opcion != 0);

        sc.close();
    }

    /**
     * Muestra por consola las opciones del menú de texto.
     */
    private static void mostrarMenu() {
        System.out.println("\n================ GESTIÓN DE CUENTAS (cuentas.dat) ================");
        System.out.println("1. [CREATE] Insertar los apuntes bancarios iniciales");
        System.out.println("2. [READ]   Mostrar todos los registros del fichero");
        System.out.println("3. [DELETE] Eliminar un registro por ID (Baja lógica)");
        System.out.println("4. [UPDATE] Modificar el concepto de un registro por ID");
        System.out.println("5. [INFO]   Mostrar número de registros y tamaño del fichero");
        System.out.println("6. [AUTO]   Ejecutar automáticamente todos los pasos del enunciado");
        System.out.println("0. Salir");
        System.out.println("==================================================================");
    }

    /**
     * Paso 2 del enunciado: Crea el directorio 'datos' si no existe e inserta
     * los 7 apuntes bancarios de la imagen en 'datos/cuentas.dat'.
     */
    public static void insertarDatosIniciales() {
        String[] fecha = {"01-01", "05-01", "10-01", "15-01", "20-01", "25-01", "31-01"};
        String[] concepto = {"Saldo anterior", "Pago fra. teléfono", "Ingreso en efectivo",
            "Pago de préstamo", "Cargo compra", "Tranf. a su favor", "Reintegro cajero autom."};
        double[] importe = {0.0, -91.57, 150.00, -392.61, -123.45, 721.27, -80.00};
        double saldo = 3528.76;

        Path ruta = Paths.get("datos");
        try {
            Files.createDirectories(ruta);
        } catch (IOException e) {
            System.err.println("Error creando carpeta: " + e.getMessage());
        }

        File fichero = new File(RUTA_ARCHIVO);
        if (fichero.exists()) {
            fichero.delete();
        }

        try (RandomAccessFile raf = new RandomAccessFile(fichero, "rw")) {
            for (int i = 0; i < fecha.length; i++) {
                raf.writeInt(i + 1);       // 4 bytes (ID)
                raf.writeBoolean(true);    // 1 byte (activo = true)

                // Fecha: 5 chars = 10 bytes
                StringBuffer sbFecha = new StringBuffer(fecha[i]);
                sbFecha.setLength(5);
                raf.writeChars(sbFecha.toString());

                // Concepto: 25 chars = 50 bytes
                StringBuffer sbConcepto = new StringBuffer(concepto[i]);
                sbConcepto.setLength(25);
                raf.writeChars(sbConcepto.toString());

                // Valor: 5 chars = 10 bytes (vacío "" en el primer apunte)
                String textoValor = (i == 0) ? "" : fecha[i];
                StringBuffer sbValor = new StringBuffer(textoValor);
                sbValor.setLength(5);
                raf.writeChars(sbValor.toString());

                // Importe (8 bytes) y Saldo actualizado (8 bytes)
                raf.writeDouble(importe[i]);
                saldo += importe[i];
                raf.writeDouble(saldo);
            }
            System.out.println("-> Datos insertados correctamente en '" + RUTA_ARCHIVO + "'.");
        } catch (IOException e) {
            System.err.println("Error escribiendo el fichero: " + e.getMessage());
        }
    }

    /**
     * Paso 6 del enunciado: Abre 'cuentas.dat' en modo lectura, recorre todos
     * los registros mostrando sus campos y calcula el total de registros activos
     * y el nuevo saldo final.
     */
    public static void leerTodosLosRegistros() {
        File fichero = new File(RUTA_ARCHIVO);
        if (!fichero.exists()) {
            System.out.println("El fichero no existe. Ejecuta primero la opción 1.");
            return;
        }

        try (RandomAccessFile raf = new RandomAccessFile(fichero, "r")) {
            int registrosActivos = 0;
            double ultimoSaldoActivo = 0.0;

            System.out.println("\n------------------------------------------------------------------------------------------");
            System.out.printf("%-4s | %-7s | %-6s | %-25s | %-6s | %10s | %10s%n",
                    "ID", "ACTIVO", "FECHA", "CONCEPTO", "VALOR", "IMPORTE", "SALDO");
            System.out.println("------------------------------------------------------------------------------------------");

            while (raf.getFilePointer() < raf.length()) {
                int id = raf.readInt();
                boolean activo = raf.readBoolean();

                StringBuffer sbFecha = new StringBuffer();
                for (int i = 0; i < 5; i++) {
                    sbFecha.append(raf.readChar());
                }

                StringBuffer sbConcepto = new StringBuffer();
                for (int i = 0; i < 25; i++) {
                    sbConcepto.append(raf.readChar());
                }

                StringBuffer sbValor = new StringBuffer();
                for (int i = 0; i < 5; i++) {
                    sbValor.append(raf.readChar());
                }

                double leerImporte = raf.readDouble();
                double leerSaldo = raf.readDouble();

                if (activo) {
                    registrosActivos++;
                    ultimoSaldoActivo = leerSaldo;
                }

                System.out.printf("%-4d | %-7b | %-6s | %-25s | %-6s | %10.2f | %10.2f%n",
                        id, activo, sbFecha.toString().trim(), sbConcepto.toString().trim(),
                        sbValor.toString().trim(), leerImporte, leerSaldo);
            }

            System.out.println("------------------------------------------------------------------------------------------");
            System.out.printf("Registros físicos totales: %d | Registros activos: %d | Saldo final: %.2f €%n",
                    (raf.length() / TAM_REGISTRO), registrosActivos, ultimoSaldoActivo);

        } catch (IOException e) {
            System.err.println("Error leyendo el fichero: " + e.getMessage());
        }
    }

    /**
     * Paso 3 del enunciado: Realiza una baja lógica marcando el campo boolean
     * 'activo' a false en el registro correspondiente al ID indicado.
     *
     * @param idEliminar Identificador del registro a eliminar.
     */
    public static void eliminarRegistroLogico(int idEliminar) {
        try (RandomAccessFile raf = new RandomAccessFile(RUTA_ARCHIVO, "rw")) {
            long totalRegistros = raf.length() / TAM_REGISTRO;
            if (idEliminar < 1 || idEliminar > totalRegistros) {
                System.out.println("ID no válido. Debe estar entre 1 y " + totalRegistros);
                return;
            }

            // Posición = inicio del registro + 4 bytes del campo id
            long posActivo = (long) (idEliminar - 1) * TAM_REGISTRO + 4;
            raf.seek(posActivo);
            raf.writeBoolean(false);

            System.out.println("-> Registro con ID " + idEliminar + " eliminado (baja lógica aplicada).");
        } catch (IOException e) {
            System.err.println("Error al eliminar el registro: " + e.getMessage());
        }
    }

    /**
     * Paso 4 del enunciado: Modifica directamente el campo 'concepto' de un
     * registro concreto posicionándose con seek().
     *
     * @param idModificar   Identificador del registro a modificar.
     * @param nuevoConcepto Nuevo texto para el campo concepto.
     */
    public static void modificarConcepto(int idModificar, String nuevoConcepto) {
        try (RandomAccessFile raf = new RandomAccessFile(RUTA_ARCHIVO, "rw")) {
            long totalRegistros = raf.length() / TAM_REGISTRO;
            if (idModificar < 1 || idModificar > totalRegistros) {
                System.out.println("ID no válido. Debe estar entre 1 y " + totalRegistros);
                return;
            }

            // Desplazamiento: 4B (id) + 1B (activo) + 10B (fecha) = 15 bytes
            long posConcepto = (long) (idModificar - 1) * TAM_REGISTRO + 15;
            raf.seek(posConcepto);

            StringBuffer sb = new StringBuffer(nuevoConcepto);
            sb.setLength(25);
            raf.writeChars(sb.toString());

            System.out.println("-> Concepto del registro ID " + idModificar + " modificado a '" + nuevoConcepto + "'.");
        } catch (IOException e) {
            System.err.println("Error al modificar el concepto: " + e.getMessage());
        }
    }

    /**
     * Paso 5 del enunciado: Muestra el número total de registros y el tamaño
     * total en bytes del archivo 'cuentas.dat'.
     */
    public static void mostrarEstadisticasFichero() {
        try (RandomAccessFile raf = new RandomAccessFile(RUTA_ARCHIVO, "r")) {
            long tamBytes = raf.length();
            long numRegistros = tamBytes / TAM_REGISTRO;

            System.out.println("\n--- ESTADÍSTICAS DEL FICHERO ---");
            System.out.println("Tamaño total del fichero: " + tamBytes + " bytes");
            System.out.println("Número de registros: " + numRegistros);
        } catch (IOException e) {
            System.err.println("Error al consultar estadísticas: " + e.getMessage());
        }
    }

    /**
     * Ejecuta en orden todos los pasos requeridos por el enunciado (2 al 6),
     * cerrando el fichero en cada operación mediante try-with-resources.
     */
    private static void ejecutarSecuenciaEnunciado() {
        insertarDatosIniciales();          // Paso 2
        eliminarRegistroLogico(4);        // Paso 3
        modificarConcepto(2, "Ingreso");  // Paso 4
        mostrarEstadisticasFichero();     // Paso 5
        leerTodosLosRegistros();          // Paso 6
    }
}