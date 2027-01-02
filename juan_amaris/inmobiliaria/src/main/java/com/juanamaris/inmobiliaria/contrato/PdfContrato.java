package com.juanamaris.inmobiliaria.contrato;

import org.openpdf.text.*;
import org.openpdf.text.pdf.*;
import org.springframework.stereotype.Component;

import java.awt.Color;
import java.io.ByteArrayOutputStream;

/** Contrato en PDF tamaño carta, con encabezado de Nidal Inmuebles, pie legal y numeración en todas las páginas. */
@Component
public class PdfContrato {

    private static final Color NOCHE = new Color(0x0A2540), MARCA = new Color(0x0B4A6F), AMBAR = new Color(0xE9A23B),
            GRIS = new Color(0x5B6B7C), BORDE = new Color(0xC5D3DE), SUAVE = new Color(0xE6F0F6);
    private static final float MARGEN = 62;

    public byte[] crear(PlantillaContrato.Documento doc, String codigo) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document pdf = new Document(PageSize.LETTER, MARGEN, MARGEN, 78, 74);
        PdfWriter w = PdfWriter.getInstance(pdf, out);
        w.setPageEvent(new Marco(doc.pie()));
        pdf.addTitle("Contrato de arrendamiento de vivienda urbana " + codigo);
        pdf.addCreator("Nidal Inmuebles");
        pdf.open();
        w.setSpaceCharRatio(PdfWriter.NO_SPACE_CHAR_RATIO); // al justificar se abren los espacios, no las letras
        var cuerpo = doc.cuerpo();
        for (int i = 0; i < cuerpo.size(); i++) {
            var b = cuerpo.get(i);
            if (b.tipo() == PlantillaContrato.Tipo.SUBTITULO && b.lineas().get(0).get(0).texto().startsWith("ANEXO")) pdf.newPage();
            // "EL ARRENDADOR" va en la misma caja de su firma, para que no queden en páginas distintas
            boolean deFirma = i + 1 < cuerpo.size() && cuerpo.get(i + 1).tipo() == PlantillaContrato.Tipo.FIRMA
                    && b.tipo() == PlantillaContrato.Tipo.PARRAFO;
            if (deFirma) pdf.add(firma(b, cuerpo.get(++i)));
            else pdf.add(b.tipo() == PlantillaContrato.Tipo.FIRMA ? firma(null, b) : elemento(b));
        }
        pdf.close();
        return out.toByteArray();
    }

    private static Element elemento(PlantillaContrato.Bloque b) {
        switch (b.tipo()) {
            case TABLA: return tabla(b);
            default: {
                boolean titulo = b.tipo() == PlantillaContrato.Tipo.TITULO, sub = b.tipo() == PlantillaContrato.Tipo.SUBTITULO;
                Paragraph p;
                if (titulo || sub) {
                    p = new Paragraph(titulo ? 20 : 16);
                    for (var t : b.lineas().get(0)) p.add(new Chunk(t.texto(), fuente(titulo ? 15 : 11.5f, Font.BOLD, NOCHE)));
                    p.setAlignment(titulo ? Element.ALIGN_CENTER : Element.ALIGN_LEFT);
                    p.setSpacingBefore(titulo ? 0 : 14);
                    p.setSpacingAfter(titulo ? 8 : 2);
                    if (sub) p.setKeepTogether(true);
                    return p;
                }
                p = parrafo(b.lineas().get(0), 10, 14);
                p.setAlignment(Element.ALIGN_JUSTIFIED);
                p.setSpacingBefore(b.separado() ? 7 : 2);
                if (b.tipo() == PlantillaContrato.Tipo.VINETA) {
                    p.add(0, new Chunk("\u2022  ", fuente(10, Font.BOLD, MARCA)));
                    p.setIndentationLeft(20);
                    p.setFirstLineIndent(-10);
                } else if (b.tipo() == PlantillaContrato.Tipo.NUMERAL) {
                    p.setIndentationLeft(22);
                    p.setFirstLineIndent(-12);
                }
                return p;
            }
        }
    }

    private static PdfPTable firma(PlantillaContrato.Bloque parte, PlantillaContrato.Bloque b) {
        PdfPTable t = new PdfPTable(1);
        t.setWidthPercentage(100);
        t.setSpacingBefore(parte == null ? 0 : 10);
        PdfPCell c = new PdfPCell();
        c.setBorder(Rectangle.NO_BORDER);
        c.setPadding(0);
        if (parte != null) c.addElement(parrafo(parte.lineas().get(0), 10, 14));
        else c.setPaddingTop(30); // el espacio del primer párrafo de una celda no cuenta
        for (int i = 0; i < b.lineas().size(); i++) {
            Paragraph p = parrafo(b.lineas().get(i), 10, 14);
            if (i == 0) p.setSpacingBefore(30); // espacio para firmar
            c.addElement(p);
        }
        t.addCell(c);
        t.setSplitRows(false);
        return t;
    }

    private static PdfPTable tabla(PlantillaContrato.Bloque b) {
        int cols = b.filas().get(0).size();
        PdfPTable t = new PdfPTable(cols);
        t.setWidthPercentage(100);
        if (cols == 3) t.setWidths(new float[]{1.1f, 4, 4});
        t.setSpacingBefore(8);
        t.setSpacingAfter(4);
        t.setHeaderRows(1);
        for (int i = 0; i < b.filas().size(); i++) for (var celda : b.filas().get(i)) {
            Paragraph p = new Paragraph(13);
            for (var x : celda) p.add(new Chunk(x.texto(), i == 0 ? fuente(9.5f, Font.BOLD, NOCHE) : fuente(9.5f, Font.NORMAL, Color.BLACK)));
            PdfPCell c = new PdfPCell();
            c.addElement(p);
            c.setPaddingLeft(7);
            c.setPaddingRight(7);
            c.setPaddingTop(1);
            c.setPaddingBottom(6);
            c.setBorderColor(BORDE);
            if (i == 0) c.setBackgroundColor(SUAVE);
            t.addCell(c);
        }
        return t;
    }

    private static Paragraph parrafo(java.util.List<PlantillaContrato.Trozo> trozos, float tam, float alto) {
        Paragraph p = new Paragraph(alto);
        for (var t : trozos) p.add(new Chunk(t.texto(), fuente(tam, (t.negrita() ? Font.BOLD : 0) | (t.cursiva() ? Font.ITALIC : 0), Color.BLACK)));
        return p;
    }

    private static Font fuente(float tam, int estilo, Color color) { return FontFactory.getFont(FontFactory.HELVETICA, BaseFont.WINANSI, false, tam, estilo, color); }

    /** Encabezado, pie y "Página X de Y". */
    private static final class Marco extends PdfPageEventHelper {
        private final String pie;
        private PdfTemplate total;

        Marco(String pie) { this.pie = pie; }

        @Override public void onOpenDocument(PdfWriter w, Document d) { total = w.getDirectContent().createTemplate(30, 12); }

        @Override public void onEndPage(PdfWriter w, Document d) {
            PdfContentByte c = w.getDirectContent();
            float ancho = d.getPageSize().getWidth(), arriba = d.getPageSize().getHeight() - 34;
            c.saveState();
            // Logo: la casa de la marca
            c.setColorFill(MARCA);
            c.roundRectangle(MARGEN, arriba - 18, 22, 22, 5);
            c.fill();
            c.setLineCap(PdfContentByte.LINE_CAP_ROUND);
            c.setLineJoin(PdfContentByte.LINE_JOIN_ROUND);
            c.setLineWidth(1.9f);
            c.setColorStroke(AMBAR);
            c.moveTo(MARGEN + 5, arriba - 7);
            c.lineTo(MARGEN + 11, arriba - 1.5f);
            c.lineTo(MARGEN + 17, arriba - 7);
            c.stroke();
            c.setColorStroke(Color.WHITE);
            c.moveTo(MARGEN + 6, arriba - 10);
            c.curveTo(MARGEN + 8.5f, arriba - 14, MARGEN + 13.5f, arriba - 14, MARGEN + 16, arriba - 10);
            c.stroke();
            c.setLineWidth(1.2f);
            c.setColorStroke(AMBAR);
            c.moveTo(MARGEN, arriba - 25);
            c.lineTo(ancho - MARGEN, arriba - 25);
            c.stroke();
            c.setLineWidth(.5f);
            c.setColorStroke(BORDE);
            c.moveTo(MARGEN, 62);
            c.lineTo(ancho - MARGEN, 62);
            c.stroke();
            c.restoreState();
            ColumnText.showTextAligned(c, Element.ALIGN_LEFT, new Phrase("Nidal Inmuebles", fuente(12, Font.BOLD, NOCHE)), MARGEN + 29, arriba - 11, 0);
            ColumnText.showTextAligned(c, Element.ALIGN_RIGHT, new Phrase("nidalinmuebles.com", fuente(8.5f, Font.NORMAL, GRIS)), ancho - MARGEN, arriba - 11, 0);
            ColumnText t = new ColumnText(c);
            Paragraph p = new Paragraph(8, pie, fuente(6.5f, Font.NORMAL, GRIS));
            t.setSimpleColumn(MARGEN, 24, ancho - MARGEN - 75, 62);
            t.addElement(p);
            t.go();
            BaseFont f = fuente(8, Font.NORMAL, GRIS).getCalculatedBaseFont(false);
            String s = "Página " + w.getPageNumber() + " de ";
            float x = ancho - MARGEN - 10 - f.getWidthPoint(s, 8);
            c.beginText();
            c.setFontAndSize(f, 8);
            c.setColorFill(GRIS);
            c.setTextMatrix(x, 50);
            c.showText(s);
            c.endText();
            c.addTemplate(total, x + f.getWidthPoint(s, 8), 50);
        }

        @Override public void onCloseDocument(PdfWriter w, Document d) {
            BaseFont f = fuente(8, Font.NORMAL, GRIS).getCalculatedBaseFont(false);
            total.beginText();
            total.setFontAndSize(f, 8);
            total.setColorFill(GRIS);
            total.setTextMatrix(0, 0);
            total.showText(String.valueOf(w.getPageNumber() - 1));
            total.endText();
        }
    }
}
