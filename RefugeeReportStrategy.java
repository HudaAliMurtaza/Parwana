package com.parwana.report;

import com.parwana.db.dao.RefugeeDAOInterface;
import com.parwana.db.factory.DAOFactory;
import com.parwana.model.Refugee;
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
 * Generates a refugee demographics/registry PDF report.
 */
public class RefugeeReportStrategy implements ReportStrategy {

    @Override
    public byte[] generateReport(LocalDate from, LocalDate to) {
        RefugeeDAOInterface refugeeDAO = DAOFactory.getRefugeeDAO();

        try (PDDocument doc = new PDDocument(); ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            PDPage page = new PDPage();
            doc.addPage(page);

            try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
                cs.beginText();
                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 18);
                cs.newLineAtOffset(50, 750);
                cs.showText("Parwana - Refugee Registry Report");

                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 11);
                cs.newLineAtOffset(0, -22);
                cs.showText("Period: " + from + " to " + to + "  |  Generated: " +
                        LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE));
                cs.newLineAtOffset(0, -30);

                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 13);
                cs.showText("Registered Refugees:");
                cs.newLineAtOffset(0, -18);
                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 10);

                List<Refugee> refugees = refugeeDAO.findAll();
                int verified = 0, pending = 0, flagged = 0;

                for (Refugee r : refugees) {
                    String campInfo = r.getCampID() != null ? r.getCampID() : "Unassigned";
                    String line = String.format("  %s - %s - %s - Family: %d - Camp: %s - %s",
                            r.getRefugeeID(), r.getFullName(), r.getCnic(),
                            r.getFamilySize(), campInfo, r.getStatus());
                    cs.showText(line);
                    cs.newLineAtOffset(0, -14);

                    switch (r.getStatus()) {
                        case "Verified": verified++; break;
                        case "Pending_Verification": pending++; break;
                        case "Flagged": flagged++; break;
                    }
                }

                cs.newLineAtOffset(0, -16);
                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 11);
                cs.showText(String.format("Total: %d  |  Verified: %d  |  Pending: %d  |  Flagged: %d",
                        refugees.size(), verified, pending, flagged));

                cs.endText();
            }

            doc.save(baos);
            return baos.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException("Failed to generate refugee report", e);
        }
    }
}
