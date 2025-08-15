/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package clentServer;

import datastructures.*;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import java.io.FileOutputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.JOptionPane;
/**
 *
 * @author Alma Tech PC
 */
public class Report {
    // Method to establish the database connection
    private Connection connectToDB() throws Exception {
        return DriverManager.getConnection("jdbc:mysql://localhost:3306/hospitalmanagementsystem", "root", "");
    }

    // Method to add logo and generate header
    private void addHeader(Document document, String reportTitle) throws Exception {
        // Add Logo
        Image logo = Image.getInstance("C:\\Users\\Alma Tech PC\\OneDrive\\Desktop\\hospital.jpg");  // Update the path to your logo image
        logo.scaleToFit(150, 80);
        document.add(logo);

        // Add Title and Date
        Paragraph title = new Paragraph(reportTitle, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 22, BaseColor.BLUE));
        title.setAlignment(Element.ALIGN_CENTER);
        document.add(title);
        
        Paragraph date = new Paragraph("Generated on: " + java.time.LocalDate.now(), FontFactory.getFont(FontFactory.HELVETICA, 12, BaseColor.DARK_GRAY));
        date.setAlignment(Element.ALIGN_CENTER);
        document.add(date);

        document.add(new Paragraph(" "));  // Empty line
    }

    // Method to generate styled table
    private PdfPTable createStyledTable(int numColumns) throws Exception {
        PdfPTable table = new PdfPTable(numColumns);
        table.setWidthPercentage(100);

        // Set column widths (adjust accordingly)
        table.setWidths(new float[]{1, 2, 2, 2, 2, 2});

        // Table header style
        Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, BaseColor.WHITE);
        PdfPCell cell;

        // Example header cells (adjust for your report)
        cell = new PdfPCell(new Phrase("Appointment ID", headerFont));
        cell.setBackgroundColor(BaseColor.DARK_GRAY);
        table.addCell(cell);

        cell = new PdfPCell(new Phrase("Patient Name", headerFont));
        cell.setBackgroundColor(BaseColor.DARK_GRAY);
        table.addCell(cell);

        cell = new PdfPCell(new Phrase("Doctor Name", headerFont));
        cell.setBackgroundColor(BaseColor.DARK_GRAY);
        table.addCell(cell);

        cell = new PdfPCell(new Phrase("Appointment Date", headerFont));
        cell.setBackgroundColor(BaseColor.DARK_GRAY);
        table.addCell(cell);

        cell = new PdfPCell(new Phrase("Appointment Time", headerFont));
        cell.setBackgroundColor(BaseColor.DARK_GRAY);
        table.addCell(cell);

        cell = new PdfPCell(new Phrase("Status", headerFont));
        cell.setBackgroundColor(BaseColor.DARK_GRAY);
        table.addCell(cell);

        return table;
    }

    // Method to add footer (e.g., page numbers)
    private void addFooter(PdfWriter writer) {
        PdfContentByte cb = writer.getDirectContent();
        Phrase footer = new Phrase("Page " + writer.getPageNumber(), FontFactory.getFont(FontFactory.HELVETICA, 10, BaseColor.DARK_GRAY));
        Document document = new Document();
        ColumnText.showTextAligned(cb, Element.ALIGN_CENTER, footer, (document.right() - document.left()) / 2 + document.leftMargin(), document.bottom() - 10, 0);
    }

    // Method to generate the Appointments Report with all enhancements
    public void generateEnhancedAppointmentsReport(String reportName) {
        Document document = new Document();
        try {
            Connection con = connectToDB();
            String query = "SELECT a.appointment_id, p.first_name AS patient_fname, p.last_name AS patient_lname, " +
                           "d.first_name AS doctor_fname, d.last_name AS doctor_lname, a.appointment_date, a.appointment_time, a.status " +
                           "FROM appointments a " +
                           "JOIN patients p ON a.patient_id = p.patient_id " +
                           "JOIN doctors d ON a.doctor_id = d.doctor_id";
            PreparedStatement st = con.prepareStatement(query);
            ResultSet rs = st.executeQuery();

            PdfWriter writer = PdfWriter.getInstance(document, new FileOutputStream(reportName + ".pdf"));
            document.open();

            // Add Header with Logo
            addHeader(document, "Enhanced Appointments Report");

            // Add styled table
            PdfPTable table = createStyledTable(6);

            // Fetch data and populate the table
            while (rs.next()) {
                table.addCell(rs.getString("appointment_id"));
                table.addCell(rs.getString("patient_fname") + " " + rs.getString("patient_lname"));
                table.addCell(rs.getString("doctor_fname") + " " + rs.getString("doctor_lname"));
                table.addCell(rs.getString("appointment_date"));
                table.addCell(rs.getString("appointment_time"));
                table.addCell(rs.getString("status"));
            }

            document.add(table);
            
            // Add Footer
            addFooter(writer);

            document.close();
            JOptionPane.showMessageDialog(null, "Enhanced Appointments Report generated successfully!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        Report generator = new Report();
        generator.generateEnhancedAppointmentsReport("Enhanced_Appointments_Report");
        // You can create more reports (doctors, billing, admissions) with similar methods
    }
}
