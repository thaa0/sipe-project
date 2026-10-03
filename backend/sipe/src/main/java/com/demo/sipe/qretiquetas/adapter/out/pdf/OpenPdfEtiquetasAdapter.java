package com.demo.sipe.qretiquetas.adapter.out.pdf;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;

import org.springframework.stereotype.Component;

import com.demo.sipe.qretiquetas.application.port.out.GeradorPdfEtiquetasPort;
import com.demo.sipe.qretiquetas.domain.model.Etiqueta;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.Image;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

/**
 * Etiquetas em A4: 3 colunas × 8 linhas (24 por página), cada uma com o QR e o código legível embaixo.
 * Contorno pontilhado claro para servir de guia de corte.
 */
@Component
class OpenPdfEtiquetasAdapter implements GeradorPdfEtiquetasPort {

    private static final int COLUNAS = 3;
    private static final float MILIMETRO = 72f / 25.4f;
    private static final float MARGEM = 8 * MILIMETRO;
    private static final float ALTURA_ETIQUETA = (PageSize.A4.getHeight() - 2 * MARGEM) / 8;
    /** QR + código precisam caber na altura da etiqueta (~35 mm): acima disso o código é cortado. */
    private static final float LADO_QR = 26 * MILIMETRO;
    private static final Font FONTE_CODIGO = new Font(Font.HELVETICA, 11, Font.BOLD);

    @Override
    public byte[] gerar(List<Etiqueta> etiquetas) {
        ByteArrayOutputStream saida = new ByteArrayOutputStream();
        Document documento = new Document(PageSize.A4, MARGEM, MARGEM, MARGEM, MARGEM);
        try {
            PdfWriter.getInstance(documento, saida);
            documento.addTitle("Etiquetas de extintores — SIPE");
            documento.open();
            PdfPTable grade = new PdfPTable(COLUNAS);
            grade.setWidthPercentage(100);
            for (Etiqueta etiqueta : etiquetas) {
                grade.addCell(celula(etiqueta));
            }
            grade.completeRow();
            documento.add(grade);
        } catch (DocumentException e) {
            throw new IllegalStateException("Falha ao montar o PDF de etiquetas.", e);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } finally {
            documento.close();
        }
        return saida.toByteArray();
    }

    private static PdfPCell celula(Etiqueta etiqueta) throws IOException {
        Image qr = Image.getInstance(etiqueta.qrPng());
        qr.scaleAbsolute(LADO_QR, LADO_QR);
        qr.setAlignment(Element.ALIGN_CENTER);
        Paragraph codigo = new Paragraph(13, etiqueta.codExtintor(), FONTE_CODIGO);
        codigo.setAlignment(Element.ALIGN_CENTER);

        PdfPCell celula = new PdfPCell();
        celula.setFixedHeight(ALTURA_ETIQUETA);
        celula.setVerticalAlignment(Element.ALIGN_MIDDLE);
        celula.setBorder(Rectangle.BOX);
        celula.setBorderColor(new Color(210, 210, 210));
        celula.setBorderWidth(0.5f);
        celula.setPadding(3);
        celula.addElement(qr);
        celula.addElement(codigo);
        return celula;
    }
}
