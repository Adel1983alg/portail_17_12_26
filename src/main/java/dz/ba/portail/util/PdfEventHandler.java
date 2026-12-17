package dz.ba.portail.util;

import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import javax.servlet.ServletContext;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.Image;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfPageEventHelper;
import com.lowagie.text.pdf.PdfWriter;

public class PdfEventHandler extends PdfPageEventHelper{
	
	private Font headerFont = new Font(Font.HELVETICA, 12, Font.BOLD);
    private Font footerFont = new Font(Font.HELVETICA, 10);
    private String headerText;
    
    private ServletContext servletContext;
    private URL url;

    public PdfEventHandler(ServletContext servletContext,URL url) {
       
        this.servletContext = servletContext;
        this.url=url;
    }
    
    
    @Override
    public void onStartPage(PdfWriter writer, Document document) {
        try {
            // Fetch servlet context and images
        //    URL im = servletContext.getResource("/resources/images/banq/" + sessionMB.getImage_small() + ".png");
            URL uba = servletContext.getResource("/resources/images/banq/BA_S.png");

            Image image = Image.getInstance(url);
            Image iba = Image.getInstance(uba);

            PdfPTable pdfT = new PdfPTable(3); // 3 columns for the header
            float tableWidth = document.getPageSize().getWidth() - document.leftMargin() - document.rightMargin();
            pdfT.setTotalWidth(tableWidth);
            pdfT.setLockedWidth(true);
            //pdfT.setWidthPercentage(100); // Set table width to 100% of the page not to use because errors occur

            // Left-aligned image
            PdfPCell c1 = new PdfPCell(image, false);
            c1.setPadding(0);
            c1.setHorizontalAlignment(PdfPCell.ALIGN_LEFT);
            c1.setBorder(PdfPCell.NO_BORDER);
            pdfT.addCell(c1);

            // Center-aligned image
            PdfPCell cba = new PdfPCell(iba, false);
            cba.setPadding(0);
            cba.setHorizontalAlignment(PdfPCell.ALIGN_CENTER);
            cba.setBorder(PdfPCell.NO_BORDER);
            pdfT.addCell(cba);

            // Right-aligned date
            LocalDate ldp = LocalDate.now();
            String dateS = ldp.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            PdfPCell dateCell = new PdfPCell(new Phrase("Alger le: " + dateS, new Font(Font.COURIER, 14, Font.BOLD)));
            dateCell.setBorder(PdfPCell.NO_BORDER);
            dateCell.setHorizontalAlignment(PdfPCell.ALIGN_RIGHT);
            pdfT.addCell(dateCell);

            // Add the table to the document
            pdfT.writeSelectedRows(0, -1, document.leftMargin(), document.top() + 30, writer.getDirectContent());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    @Override
    public void onEndPage(PdfWriter writer, Document document) {
       // PdfPTable header = new PdfPTable(1);
        PdfPTable footer = new PdfPTable(1);
        
     // Explicitly set the table's total width
        float tableWidth = document.getPageSize().getWidth() - document.leftMargin() - document.rightMargin();
      //  header.setTotalWidth(tableWidth);
        footer.setTotalWidth(tableWidth);
       // header.setWidthPercentage(100);
       // footer.setWidthPercentage(100);

        // Add header
	//	PdfPCell headerCell = new PdfPCell(new Phrase(headerText, headerFont));
	//	headerCell.setHorizontalAlignment(Element.ALIGN_CENTER);
	//	headerCell.setBorder(Rectangle.NO_BORDER);
	//	headerCell.setPadding(10f);
	//	header.addCell(headerCell);

		// Add footer with page number
		PdfPCell footerCell = new PdfPCell(new Phrase("Page " + writer.getPageNumber(), footerFont));
		footerCell.setHorizontalAlignment(Element.ALIGN_CENTER);
		footerCell.setBorder(Rectangle.NO_BORDER);
		footerCell.setPadding(10f);
		footer.addCell(footerCell);
		try {
		// Write header and footer to the document
	//	header.writeSelectedRows(0, -1, document.leftMargin(), document.top() + 30, writer.getDirectContent());
		footer.writeSelectedRows(0, -1, document.leftMargin(), document.bottomMargin() - 10, writer.getDirectContent());
		 } catch (Exception e) {
		        e.printStackTrace();
		    }
    }

}
