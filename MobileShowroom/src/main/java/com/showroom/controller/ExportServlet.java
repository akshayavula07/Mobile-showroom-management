package com.showroom.controller;

import com.showroom.dao.BillDAO;
import com.showroom.model.Bill;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet("/ExportServlet")
public class ExportServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private BillDAO billDAO;

    public void init() {
        billDAO = new BillDAO();
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        List<Bill> bills = billDAO.getAllBills();
        
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=\"Sales_Report.xlsx\"");
        
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Sales Report");
            
            // Header Row
            Row headerRow = sheet.createRow(0);
            String[] columns = {"Bill ID", "Customer Name", "Customer Mobile", "Brand", "Model", "Price", "Quantity", "Total Amount (INR)", "Date", "Status"};
            
            CellStyle headerStyle = workbook.createCellStyle();
            Font font = workbook.createFont();
            font.setBold(true);
            headerStyle.setFont(font);
            
            for (int i = 0; i < columns.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(columns[i]);
                cell.setCellStyle(headerStyle);
            }
            
            // Data Rows
            int rowNum = 1;
            for (Bill bill : bills) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(bill.getId());
                row.createCell(1).setCellValue(bill.getCustomer().getName());
                row.createCell(2).setCellValue(bill.getCustomer().getMobileNumber());
                row.createCell(3).setCellValue(bill.getMobile().getBrand());
                row.createCell(4).setCellValue(bill.getMobile().getModel());
                row.createCell(5).setCellValue(bill.getMobile().getPrice());
                row.createCell(6).setCellValue(bill.getQuantity());
                row.createCell(7).setCellValue(bill.getTotalAmount());
                row.createCell(8).setCellValue(bill.getBillDate().toString());
                row.createCell(9).setCellValue(bill.getStatus());
            }
            
            // Auto size columns
            for (int i = 0; i < columns.length; i++) {
                sheet.autoSizeColumn(i);
            }
            
            workbook.write(response.getOutputStream());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
