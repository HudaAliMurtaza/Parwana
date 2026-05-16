package com.parwana.util;

import com.parwana.db.dao.FundSourceDAOInterface;
import com.parwana.db.dao.ResourceDAOInterface;
import com.parwana.db.factory.DAOFactory;
import com.parwana.model.FundSource;
import com.parwana.model.Resource;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class PdfReportGenerator {

    public static void generatePdfReport(String filePath) {
        // Use DAOFactory instead of direct DAO instantiation
        ResourceDAOInterface resourceDAO = DAOFactory.getResourceDAO();
        FundSourceDAOInterface fundDAO = DAOFactory.getFundSourceDAO();

        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage();
            document.addPage(page);

            try (PDPageContentStream contentStream = new PDPageContentStream(document, page)) {
                contentStream.beginText();
                // Set font according to PDFBox 3.x
                contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 18);
                contentStream.newLineAtOffset(50, 750);
                contentStream.showText("Parwana Sovereign Response - Transparency Audit");

                contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 12);
                contentStream.newLineAtOffset(0, -20);
                contentStream.showText("Generated: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
                contentStream.newLineAtOffset(0, -30);

                contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 14);
                contentStream.showText("Resource Ledger Ledger:");
                contentStream.newLineAtOffset(0, -20);

                contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 10);
                List<Resource> resources = resourceDAO.findAll();

                for (Resource r : resources) {
                    String line = String.format("• [%s] %s - Qty: %d Units - %s",
                            r.getResourceType(), r.getResourceName(), r.getQuantity(), r.getStatus());
                    contentStream.showText(line);
                    contentStream.newLineAtOffset(0, -15);
                }

                contentStream.newLineAtOffset(0, -20);
                contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 14);
                contentStream.showText("Fund Allocations:");
                contentStream.newLineAtOffset(0, -20);

                contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 10);
                List<FundSource> funds = fundDAO.findAll();

                for (FundSource f : funds) {
                    String line = String.format("• %s | Balance: $%,.2f / Initial: $%,.2f",
                            f.getSourceName(), f.getBalance(), f.getInitialAmount());
                    contentStream.showText(line);
                    contentStream.newLineAtOffset(0, -15);
                }

                contentStream.endText();
            }

            document.save(new File(filePath));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
