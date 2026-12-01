/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.ficheros.pruebas;

import java.io.IOException;
import java.io.ObjectOutputStream;
import java.io.OutputStream;

/**
 *
 * @author adria
 */
public class MyObjectOutputStream extends ObjectOutputStream {

    public MyObjectOutputStream(
            OutputStream out)
            throws IOException {
        super(out);
    }

    @Override
    protected void writeStreamHeader()
            throws IOException {
        // No escribir cabecera al hacer append
    }

   
}
