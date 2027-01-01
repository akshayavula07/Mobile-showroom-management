package com.showroom.util;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import com.showroom.dao.AccessoryDAO;
import com.showroom.dao.CustomerDAO;
import com.showroom.dao.MobileDAO;
import com.showroom.dao.BillDAO;
import com.showroom.model.Accessory;
import com.showroom.model.Bill;
import com.showroom.model.Customer;
import com.showroom.model.Mobile;

import javax.servlet.ServletContext;
import java.io.ByteArrayOutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class InvoiceGenerator {
    
    public static byte[] generateInvoicePDF(int billId, ServletContext context) throws Exception {
        BillDAO billDAO = new BillDAO();
        CustomerDAO customerDAO = new CustomerDAO();
        MobileDAO mobileDAO = new MobileDAO();

        Bill bill = billDAO.getBillById(billId);
        if (bill == null) {
            throw new Exception("Bill not found.");
        }
        
        Customer customer = customerDAO.getCustomerById(bill.getCustomerId());
        Mobile mobile = mobileDAO.getMobileById(bill.getMobileId());

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        Document document = new Document();
        PdfWriter writer = PdfWriter.getInstance(document, baos);
        document.open();
        
        // Add Background Watermark Image
        try {
            String imgPath = mobile.getImageUrl();
            Image img;
            if (imgPath == null || !imgPath.matches("[A-Za-z0-9_. -]+") || imgPath.contains("..")) {
                throw new IllegalArgumentException("Not a packaged image");
            } else {
                imgPath = context.getRealPath("/images/" + (imgPath != null ? imgPath : ""));
                img = Image.getInstance(imgPath);
            }
            float width = document.getPageSize().getWidth();
            float height = document.getPageSize().getHeight();
            img.scaleToFit(400, 500);
            img.setAbsolutePosition((width - img.getScaledWidth()) / 2, (height - img.getScaledHeight()) / 2);
            
            com.itextpdf.text.pdf.PdfContentByte canvas = writer.getDirectContentUnder();
            com.itextpdf.text.pdf.PdfGState state = new com.itextpdf.text.pdf.PdfGState();
            state.setFillOpacity(0.15f);
            canvas.setGState(state);
            canvas.addImage(img);
        } catch (Exception watermarkEx) {
            System.out.println("Could not load watermark image: " + watermarkEx.getMessage());
        }
        
        // Header Table
        PdfPTable headerTable = new PdfPTable(2);
        headerTable.setWidthPercentage(100);
        headerTable.setWidths(new float[]{3f, 1f});

        PdfPCell leftCell = new PdfPCell();
        leftCell.setBorder(Rectangle.NO_BORDER);
        Font companyFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 24, BaseColor.BLUE);
        Font taglineFont = FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 12, BaseColor.DARK_GRAY);
        leftCell.addElement(new Paragraph("TILLU GADGETS", companyFont));
        leftCell.addElement(new Paragraph("Smart Deals, Smart Gadgets", taglineFont));
        headerTable.addCell(leftCell);

        PdfPCell rightCell = new PdfPCell();
        rightCell.setBorder(Rectangle.NO_BORDER);
        rightCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        try {
            String logoPath = context.getRealPath("/images/tillu_logo.png");
            Image logo = Image.getInstance(logoPath);
            logo.scaleToFit(80, 80);
            logo.setAlignment(Element.ALIGN_RIGHT);
            rightCell.addElement(logo);
        } catch (Exception logoEx) {
            System.out.println("Could not load logo image: " + logoEx.getMessage());
        }
        headerTable.addCell(rightCell);
        document.add(headerTable);

        // Horizontal Line
        document.add(new Paragraph(" "));
        com.itextpdf.text.pdf.draw.LineSeparator separator = new com.itextpdf.text.pdf.draw.LineSeparator();
        separator.setLineColor(BaseColor.LIGHT_GRAY);
        document.add(new Chunk(separator));
        document.add(new Paragraph(" "));

        // Invoice Title
        Font invoiceTitleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, BaseColor.BLACK);
        Paragraph invoiceTitle = new Paragraph("CANCELLED".equals(bill.getStatus()) ? "CANCELLED INVOICE" : "INVOICE", invoiceTitleFont);
        invoiceTitle.setAlignment(Element.ALIGN_CENTER);
        document.add(invoiceTitle);
        document.add(new Paragraph(" "));
        
        // Invoice & Customer Details
        Font regularFont = FontFactory.getFont(FontFactory.HELVETICA, 11, BaseColor.BLACK);
        document.add(new Paragraph("Invoice No: #" + billId, regularFont));
        document.add(new Paragraph("Date: " + new SimpleDateFormat("dd-MMM-yyyy").format(bill.getBillDate()), regularFont));
        document.add(new Paragraph(" ", regularFont));
        document.add(new Paragraph("Bill To:", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, BaseColor.BLACK)));
        document.add(new Paragraph("Name: " + customer.getName(), regularFont));
        document.add(new Paragraph("Mobile: " + customer.getMobileNumber(), regularFont));
        document.add(new Paragraph("Address: " + customer.getAddress(), regularFont));
        document.add(new Paragraph(" "));
        document.add(new Chunk(separator));
        
        // Item Table
        document.add(new Paragraph(" "));
        PdfPTable table = new PdfPTable(4);
        table.setWidthPercentage(100);
        table.addCell("Brand");
        table.addCell("Model");
        table.addCell("Quantity");
        table.addCell("Amount (INR)");
        
        table.addCell(mobile.getBrand());
        table.addCell(mobile.getModel());
        table.addCell(String.valueOf(bill.getQuantity()));
        table.addCell(String.format("Rs. %.2f", (bill.getUnitPrice() * bill.getQuantity())));
        
        document.add(table);
        
        // Accessories
        AccessoryDAO accDAO = new AccessoryDAO();
        List<Accessory> accList = accDAO.getAccessoriesByBillId(billId);
        
        if (!accList.isEmpty()) {
            document.add(new Paragraph(" "));
            document.add(new Paragraph("Accessories Attached:", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, BaseColor.DARK_GRAY)));
            
            PdfPTable accTable = new PdfPTable(3);
            accTable.setWidthPercentage(100);
            accTable.setWidths(new float[]{3f, 1f, 1f});
            
            for (Accessory acc : accList) {
                String nameDesc = acc.getName() + " (" + acc.getType() + ")";
                if (acc.getWatts() != null && acc.getWatts() > 0) {
                    nameDesc += " - " + acc.getWatts() + "W";
                }
                
                PdfPCell cellName = new PdfPCell(new Phrase(" - " + nameDesc));
                cellName.setBorder(Rectangle.NO_BORDER);
                accTable.addCell(cellName);
                
                PdfPCell cellQty = new PdfPCell(new Phrase(" "));
                cellQty.setBorder(Rectangle.NO_BORDER);
                accTable.addCell(cellQty);
                
                PdfPCell cellPrice = new PdfPCell(new Phrase(String.format("Rs. %.2f", acc.getPrice())));
                cellPrice.setBorder(Rectangle.NO_BORDER);
                cellPrice.setHorizontalAlignment(Element.ALIGN_RIGHT);
                accTable.addCell(cellPrice);
            }
            document.add(accTable);
        }
        
        // Horizontal Line Before Summary
        document.add(new Paragraph(" "));
        document.add(new Chunk(separator));
        
        // Subtotal & GST Calculation
        double subtotal = bill.getTotalAmount() / (1 + (bill.getGstPercentage() / 100));
        double gstAmount = bill.getTotalAmount() - subtotal;
        
        document.add(new Paragraph(" "));
        
        PdfPTable summaryTable = new PdfPTable(2);
        summaryTable.setWidthPercentage(40);
        summaryTable.setHorizontalAlignment(Element.ALIGN_RIGHT);
        
        PdfPCell subLabel = new PdfPCell(new Phrase("Subtotal:"));
        subLabel.setBorder(Rectangle.NO_BORDER);
        summaryTable.addCell(subLabel);
        
        PdfPCell subCell = new PdfPCell(new Phrase(String.format("Rs. %.2f", subtotal)));
        subCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        subCell.setBorder(Rectangle.NO_BORDER);
        summaryTable.addCell(subCell);
        
        PdfPCell gstLabel = new PdfPCell(new Phrase(String.format("GST (%.2f%%):", bill.getGstPercentage())));
        gstLabel.setBorder(Rectangle.NO_BORDER);
        summaryTable.addCell(gstLabel);
        
        PdfPCell gstCell = new PdfPCell(new Phrase(String.format("Rs. %.2f", gstAmount)));
        gstCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        gstCell.setBorder(Rectangle.NO_BORDER);
        summaryTable.addCell(gstCell);

        document.add(summaryTable);
        document.add(new Paragraph(" "));
        
        Font totalFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, BaseColor.RED);
        Paragraph total = new Paragraph(String.format("Final Total: Rs. %.2f", bill.getTotalAmount()), totalFont);
        total.setAlignment(Element.ALIGN_RIGHT);
        document.add(total);
        
        document.add(new Paragraph(" "));
        document.add(new Paragraph("Thank you for your purchase!"));
        
        document.close();
        
        return baos.toByteArray();
    }
}
