package com.showroom.controller;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import com.showroom.dao.AccessoryDAO;
import com.showroom.dao.BillDAO;
import com.showroom.dao.CustomerDAO;
import com.showroom.dao.MobileDAO;
import com.showroom.model.Accessory;
import com.showroom.model.Bill;
import com.showroom.model.Customer;
import com.showroom.model.Mobile;
import com.showroom.util.EmailService;
import com.showroom.util.InvoiceGenerator;

import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;

@WebServlet("/BillingServlet")
public class BillingServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private CustomerDAO customerDAO;
    private MobileDAO mobileDAO;
    private BillDAO billDAO;

    public void init() {
        customerDAO = new CustomerDAO();
        mobileDAO = new MobileDAO();
        billDAO = new BillDAO();
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        String action = request.getParameter("action");
        if ("process".equals(action)) {
            try {
                // Customer Details
                String name = request.getParameter("name");
                String mobileNumber = request.getParameter("mobile");
                String email = request.getParameter("email");
                String aadhar = request.getParameter("aadhar");
                String address = request.getParameter("address");

                if (name == null || name.trim().isEmpty() || mobileNumber == null || mobileNumber.trim().isEmpty() || email == null || email.trim().isEmpty()) {
                    throw new Exception("Customer Name, Mobile Number, and Email are required.");
                }

                Customer customer = new Customer(0, name, mobileNumber, email, aadhar, address);
                int customerId = customerDAO.addCustomerAndGetId(customer);
                
                if (customerId <= 0) {
                    throw new Exception("Database Error: Failed to save customer details.");
                }

                // Bill Details
                String mobileIdStr = request.getParameter("mobile_id");
                if (mobileIdStr == null || mobileIdStr.trim().isEmpty()) {
                    throw new Exception("Please select a mobile model.");
                }
                int mobileId = Integer.parseInt(mobileIdStr);
                
                int quantity = 1;
                try {
                    quantity = Integer.parseInt(request.getParameter("quantity"));
                    if (quantity < 1) throw new Exception("Quantity must be at least 1");
                } catch (NumberFormatException e) {
                    throw new Exception("Invalid quantity value.");
                }
                
                double totalAmount = 0.0;
                try {
                    totalAmount = Double.parseDouble(request.getParameter("total_amount"));
                } catch (NumberFormatException e) {
                    throw new Exception("Invalid total amount. Please check product selection." + request.getParameter("total_amount"));
                }

                double gstPercentage = 0;
                try {
                    if (request.getParameter("gst") != null && !request.getParameter("gst").isEmpty()) {
                        gstPercentage = Double.parseDouble(request.getParameter("gst"));
                    }
                } catch (Exception ignored) {}

                if (mobileDAO.updateStock(mobileId, quantity)) {
                    Bill bill = new Bill(0, customerId, mobileId, quantity, totalAmount, gstPercentage, null);
                    int billId = billDAO.addBillAndGetId(bill);

                    if (billId > 0) {
                        // Process Accessories Linkage & Stock Deduction
                        String[] accessoryIds = request.getParameterValues("accessoryIds");
                        if (accessoryIds != null) {
                            AccessoryDAO accDAO = new AccessoryDAO();
                            for (String accIdStr : accessoryIds) {
                                try {
                                    int accId = Integer.parseInt(accIdStr);
                                    Accessory acc = accDAO.getAccessoryById(accId);
                                    if (acc != null && acc.getStock() > 0) {
                                        accDAO.updateStock(accId, 1);
                                        accDAO.linkAccessoryToBill(billId, accId, acc.getPrice());
                                    }
                                } catch (Exception ignored) {}
                            }
                        }
                        // Send Email Real-time
                        boolean emailSent = false;
                        try {
                            byte[] pdfBytes = InvoiceGenerator.generateInvoicePDF(billId, getServletContext());
                            emailSent = EmailService.sendInvoiceEmail(customer.getEmail(), customer.getName(), pdfBytes, billId);
                        } catch (Exception e) {
                            e.printStackTrace();
                            System.err.println("Error generating PDF for email attachment.");
                        }

                        if (emailSent) {
                            response.sendRedirect("invoice.jsp?billId=" + billId + "&emailSent=true");
                        } else {
                            response.sendRedirect("invoice.jsp?billId=" + billId + "&emailSent=false");
                        }
                    } else {
                        throw new Exception("Bill Generation Failed in Database.");
                    }
                } else {
                    throw new Exception("Insufficient Stock for the selected mobile.");
                }
            } catch (Exception e) {
                e.printStackTrace();
                String errorMsg = e.getMessage() != null ? e.getMessage() : "Unknown Error Ocurred";
                response.sendRedirect("billing.jsp?error=" + java.net.URLEncoder.encode(errorMsg, "UTF-8"));
            }
        }
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        if ("download".equals(action)) {
            int billId = Integer.parseInt(request.getParameter("billId"));
            Bill bill = billDAO.getBillById(billId);
            
            if (bill != null) {
                Customer customer = customerDAO.getCustomerById(bill.getCustomerId());
                Mobile mobile = mobileDAO.getMobileById(bill.getMobileId());
                
                response.setContentType("application/pdf");
                response.setHeader("Content-Disposition", "attachment; filename=\"Invoice_" + billId + ".pdf\"");
                
                try {
                    Document document = new Document();
                    PdfWriter writer = PdfWriter.getInstance(document, response.getOutputStream());
                    document.open();
                    
                    // Add Background Watermark Image
                    try {
                        String imgPath = mobile.getImageUrl();
                        Image img;
                        if (imgPath != null && imgPath.toLowerCase().startsWith("http")) {
                            img = Image.getInstance(new java.net.URL(imgPath));
                        } else {
                            imgPath = getServletContext().getRealPath("/images/" + imgPath);
                            img = Image.getInstance(imgPath);
                        }
                        
                        // Scale and position the watermark in the center
                        float width = document.getPageSize().getWidth();
                        float height = document.getPageSize().getHeight();
                        img.scaleToFit(400, 500);
                        img.setAbsolutePosition((width - img.getScaledWidth()) / 2, (height - img.getScaledHeight()) / 2);
                        
                        // Make it transparent (watermark effect)
                        com.itextpdf.text.pdf.PdfContentByte canvas = writer.getDirectContentUnder();
                        com.itextpdf.text.pdf.PdfGState state = new com.itextpdf.text.pdf.PdfGState();
                        state.setFillOpacity(0.15f); // 15% opacity
                        canvas.setGState(state);
                        canvas.addImage(img);
                    } catch (Exception watermarkEx) {
                        System.out.println("Could not load watermark image: " + watermarkEx.getMessage());
                        // Proceed without watermark if image fails to load
                    }
                    
                    // Header Table (Company Name + Logo)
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
                        String logoPath = getServletContext().getRealPath("/images/tillu_logo.png");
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
                    Paragraph invoiceTitle = new Paragraph("INVOICE", invoiceTitleFont);
                    invoiceTitle.setAlignment(Element.ALIGN_CENTER);
                    document.add(invoiceTitle);
                    document.add(new Paragraph(" "));
                    
                    // Invoice & Customer Details
                    Font regularFont = FontFactory.getFont(FontFactory.HELVETICA, 11, BaseColor.BLACK);
                    document.add(new Paragraph("Invoice No: #" + billId, regularFont));
                    document.add(new Paragraph("Date: " + new SimpleDateFormat("dd-MMM-yyyy").format(new Date()), regularFont));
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
                    table.addCell(String.format("Rs. %.2f", (mobile.getPrice() * bill.getQuantity())));
                    
                    document.add(table);
                    
                    // Fetch and Add Accessories Table if applicable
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
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }
}
