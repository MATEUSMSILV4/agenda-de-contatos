package br.com.agenda.relatorio;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.FontFactory;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;

import br.com.agenda.model.Contato;

/** Gera o relatório de contatos em PDF usando iText 5. */

public class RelatorioPdf {

    private static final String PASTA = "relatorios";

    private static final Font FONTE_TITULO = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
    private static final Font FONTE_CABECALHO = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, BaseColor.WHITE);
    private static final Font FONTE_TEXTO = FontFactory.getFont(FontFactory.HELVETICA, 10);
    private static final Font FONTE_RODAPE = FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 9);

    /** Gera o PDF na pasta "relatorios" e devolve o arquivo criado. */
    
    public File gerar(List<Contato> contatos) throws IOException, DocumentException {
        File pasta = new File(PASTA);
        if (!pasta.exists() && !pasta.mkdirs()) {
            throw new IOException("Não foi possível criar a pasta " + pasta.getAbsolutePath());
        }

        String carimbo = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        File arquivo = new File(pasta, "contatos_" + carimbo + ".pdf");

        Document documento = new Document(PageSize.A4, 36, 36, 36, 36);
        try (FileOutputStream saida = new FileOutputStream(arquivo)) {
            PdfWriter.getInstance(documento, saida);
            
            try {
                documento.open();

                Paragraph titulo = new Paragraph("Agenda de Contatos", FONTE_TITULO);
                titulo.setAlignment(Element.ALIGN_CENTER);
                titulo.setSpacingAfter(4);
                documento.add(titulo);

                String data = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
                Paragraph subtitulo = new Paragraph("Gerado em " + data, FONTE_RODAPE);
                subtitulo.setAlignment(Element.ALIGN_CENTER);
                subtitulo.setSpacingAfter(14);
                documento.add(subtitulo);

                documento.add(montarTabela(contatos));

                Paragraph total = new Paragraph("Total de contatos: " + contatos.size(), FONTE_RODAPE);
                total.setSpacingBefore(10);
                documento.add(total);
            } finally {
                if (documento.isOpen()) {
                    documento.close();
                }
            }
        }
        return arquivo;
    }

    private PdfPTable montarTabela(List<Contato> contatos) throws DocumentException {
        PdfPTable tabela = new PdfPTable(new float[] {3f, 3.5f, 2f, 2f});
        tabela.setWidthPercentage(100);
        tabela.setHeaderRows(1); 

        for (String titulo : new String[] {"Nome", "Email", "Telefone 1", "Telefone 2"}) {
            PdfPCell cabecalho = new PdfPCell(new Phrase(titulo, FONTE_CABECALHO));
            cabecalho.setBackgroundColor(new BaseColor(52, 73, 94));
            cabecalho.setPadding(6);
            tabela.addCell(cabecalho);
        }

        boolean zebra = false;
        for (Contato c : contatos) {
            BaseColor fundo = zebra ? new BaseColor(236, 240, 241) : BaseColor.WHITE;
            tabela.addCell(celula(c.getNome(), fundo));
            tabela.addCell(celula(c.getEmail(), fundo));
            tabela.addCell(celula(c.getTelefone1(), fundo));
            tabela.addCell(celula(c.getTelefone2(), fundo));
            zebra = !zebra;
        }
        return tabela;
    }

    private PdfPCell celula(String texto, BaseColor fundo) {
        PdfPCell celula = new PdfPCell(new Phrase(texto == null ? "" : texto, FONTE_TEXTO));
        celula.setBackgroundColor(fundo);
        celula.setPadding(5);
        return celula;
    }
}
