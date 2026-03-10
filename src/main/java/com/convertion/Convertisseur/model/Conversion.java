/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.convertion.Convertisseur.model;

/**
 *
 * @author AQUARIAN
 */

import java.io.File;

public class Conversion {
    private final File outputFile;
    private final File previewPdf;

    public Conversion(File outputFile, File previewPdf) {
        this.outputFile = outputFile;
        this.previewPdf = previewPdf;
    }

    public File getOutputFile() {
        return outputFile;
    }

    public File getPreviewPdf() {
        return previewPdf;
    }

    public boolean hasPreview() {
        return previewPdf != null && previewPdf.exists();
    }
}
