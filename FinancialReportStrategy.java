package com.parwana.report;

import com.parwana.db.dao.DistributionTransactionDAOInterface;
import com.parwana.db.dao.FundAllocationDAOInterface;
import com.parwana.db.dao.FundSourceDAOInterface;
import com.parwana.db.factory.DAOFactory;
import com.parwana.model.DistributionTransaction;
import com.parwana.model.FundAllocation;
import com.parwana.model.FundSource;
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
 * Generates a financial/fund allocation PDF report.
 */
public class FinancialReportStrategy implements ReportStrategy {

    @Override
    public byte[] generateReport(LocalDate from, LocalDate to) {
        FundSourceDAOInterface fundDAO = DAOFactory.getFundSourceDAO();
        FundAllocationDAOInterface allocDAO = DAOFactory.getFundAllocationDAO();
        DistributionTransactionDAOInterface distDAO = DAOFactory.getDistributionTransactionDAO();

        try (PDDocument doc = new PDDocument(); ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            PDPage page = new PDPage();
            doc.addPage(page);

            try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
                cs.beginText();
                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 18);
                cs.newLineAtOffset(50, 750);
                cs.showText("Parwana - Transparency Audit Report");

                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 11);
                cs.newLineAtOffset(0, -22);
                cs.showText("Period: " + from + " to " + to + "  |  Generated: " +
                        LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE));
                cs.newLineAtOffset(0, -30);

                // Fund Sources
                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 13);
                cs.showText("Financial Liquidity (Fund Sources):");
                cs.newLineAtOffset(0, -18);
                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 10);

                List<FundSource> sources = fundDAO.findAll();
                for (FundSource fs : sources) {
                    cs.showText(String.format("  %s  |  Initial: $%,.0f  |  Balance: $%,.0f",
                            fs.getSourceName(), fs.getInitialAmount(), fs.getBalance()));
                    cs.newLineAtOffset(0, -14);
                }

                cs.newLineAtOffset(0, -16);
                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 13);
                cs.showText("Recent Fund Allocations:");
                cs.newLineAtOffset(0, -18);
                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 10);

                List<FundAllocation> allocs = allocDAO.findAll();
                for (FundAllocation fa : allocs) {
                    cs.showText(String.format("  %s  |  $%,.0f  ->  %s  |  %s",
                            fa.getAllocationID(), fa.getAmount(),
                            fa.getRecipientEntity(),
                            fa.getAllocationDate() != null ? fa.getAllocationDate().toString() : "N/A"));
                    cs.newLineAtOffset(0, -14);
                }

                // Distributions
                cs.newLineAtOffset(0, -16);
                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 13);
                cs.showText("Resource Distributions (UC7):");
                cs.newLineAtOffset(0, -18);
                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 10);

                List<DistributionTransaction> dists = distDAO.findAll();
                for (DistributionTransaction dt : dists) {
                    cs.showText(String.format("  %s  |  %d Units of %s  ->  Refugee: %s  |  %s",
                            dt.getDistributionID(), dt.getQuantity(),
                            dt.getResourceID(), dt.getRefugeeID(),
                            dt.getDate().toString()));
                    cs.newLineAtOffset(0, -14);
                }

                cs.endText();
            }

            doc.save(baos);
            return baos.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException("Failed to generate financial report", e);
        }
    }
}
