package com.parwana.report;

import com.parwana.db.dao.ResourceDAOInterface;
import com.parwana.db.factory.DAOFactory;
import com.parwana.model.Resource;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * [GoF — Strategy] Concrete Strategy
 * Generates a resource inventory status PDF report.
 */
public class ResourceReportStrategy implements ReportStrategy {

    @Override
    public byte[] generateReport(LocalDate from, LocalDate to) {
        ResourceDAOInterface resourceDAO = DAOFactory.getResourceDAO();

        try (PDDocument doc = new PDDocument(); ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            PDPage page = new PDPage();
            doc.addPage(page);

            try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
                cs.beginText();
                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 18);
                cs.newLineAtOffset(50, 750);
                cs.showText("Parwana - Resource Inventory Report");

                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 11);
                cs.newLineAtOffset(0, -22);
                cs.showText("Period: " + from + " to " + to + "  |  Generated: " +
                        LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE));
                cs.newLineAtOffset(0, -30);

                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 13);
                cs.showText("Resource Inventory:");
                cs.newLineAtOffset(0, -18);
                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 10);

                List<Resource> resources = resourceDAO.findAll();
                int totalStock = 0;
                int urgentCount = 0;

                for (Resource r : resources) {
                    String line = String.format("  [%s] %s - Qty: %,d - Camp: %s - Status: %s",
                            r.getResourceType(), r.getResourceName(),
                            r.getQuantity(), r.getCampID(), r.getStatus());
                    cs.showText(line);
                    cs.newLineAtOffset(0, -14);
                    totalStock += r.getQuantity();
                    if ("Urgent".equals(r.getStatus()) || "Low_Stock".equals(r.getStatus())) {
                        urgentCount++;
                    }
                }

                cs.newLineAtOffset(0, -16);
                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 11);
                cs.showText(String.format("Total Stock: %,d units  |  Urgent/Low Stock Items: %d",
                        totalStock, urgentCount));

                cs.endText();
            }

            doc.save(baos);
            return baos.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException("Failed to generate resource report", e);
        }
    }
}
