package com.showroom.service;

import com.showroom.util.*;
import java.math.*;
import java.sql.*;
import java.util.*;

/** All stock movements and invoice changes share a single database transaction. */
public final class SalesService {
    private static final BigDecimal HUNDRED = new BigDecimal("100");
    private SalesService() {}
    public static BigDecimal total(BigDecimal unit, int qty, BigDecimal accessories, BigDecimal gst) {
        if (qty < 1 || unit.signum() < 0 || accessories.signum() < 0 || gst.signum() < 0 || gst.compareTo(HUNDRED)>0)
            throw new IllegalArgumentException("Invalid invoice values.");
        return unit.multiply(BigDecimal.valueOf(qty)).add(accessories)
            .multiply(BigDecimal.ONE.add(gst.divide(HUNDRED))).setScale(2, RoundingMode.HALF_UP);
    }

    public static int checkout(String name, String phone, String email, String address, int mobileId,
                               int quantity, BigDecimal gst, List<Integer> chosen) throws SQLException {
        name = Inputs.text(name,100,"customer name");
        phone = Inputs.text(phone,15,"phone number");
        if (!phone.matches("[+0-9 -]{7,15}")) throw new IllegalArgumentException("Invalid phone number.");
        email = email == null ? "" : email.trim();
        if (!email.isEmpty() && (email.length()>254 || !email.matches("[^\\s@,;]+@[^\\s@,;]+\\.[^\\s@,;]+")))
            throw new IllegalArgumentException("Invalid email address.");
        address = address == null ? "" : address.trim();
        if (address.length()>500 || quantity<1 || quantity>10000 || chosen.size()>100 ||
            gst.scale()>2 || gst.signum()<0 || gst.compareTo(HUNDRED)>0)
            throw new IllegalArgumentException("Invalid quantity, tax, address or accessory selection.");
        try (Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                BigDecimal unit; String model;
                try (PreparedStatement p = c.prepareStatement("SELECT price,model,quantity FROM mobiles WHERE id=? FOR UPDATE")) {
                    p.setInt(1,mobileId);
                    try (ResultSet r=p.executeQuery()) {
                        if (!r.next() || r.getInt("quantity") < quantity) throw new IllegalArgumentException("Insufficient mobile stock.");
                        unit = r.getBigDecimal("price"); model = r.getString("model");
                    }
                }
                adjustMobile(c,mobileId,-quantity);
                Map<Integer,Integer> counts=new TreeMap<>();
                for (Integer id:chosen) { if (id==null || id<1) throw new IllegalArgumentException("Invalid accessory."); counts.merge(id,1,Integer::sum); }
                BigDecimal extra=BigDecimal.ZERO;
                Map<Integer,BigDecimal> prices=new TreeMap<>();
                for (Map.Entry<Integer,Integer> item:counts.entrySet()) {
                    try (PreparedStatement p=c.prepareStatement("SELECT price,stock,compatible_model FROM accessories WHERE id=? FOR UPDATE")) {
                        p.setInt(1,item.getKey()); try(ResultSet r=p.executeQuery()) {
                            if (!r.next() || !model.equals(r.getString("compatible_model")) || r.getInt("stock")<item.getValue())
                                throw new IllegalArgumentException("Accessory unavailable or incompatible with selected model.");
                            BigDecimal price=r.getBigDecimal("price"); prices.put(item.getKey(),price);
                            extra=extra.add(price.multiply(BigDecimal.valueOf(item.getValue())));
                        }
                    }
                    adjustAccessory(c,item.getKey(),-item.getValue());
                }
                BigDecimal amount=total(unit,quantity,extra,gst);
                int cid;
                try (PreparedStatement p=c.prepareStatement("INSERT INTO customers(name,mobile_number,email,address) VALUES (?,?,?,?)",Statement.RETURN_GENERATED_KEYS)) {
                    p.setString(1,name);p.setString(2,phone);p.setString(3,email.isEmpty()?null:email);p.setString(4,address);p.executeUpdate();cid=generated(p);
                }
                int bid;
                try (PreparedStatement p=c.prepareStatement("INSERT INTO bills(customer_id,mobile_id,quantity,unit_price,total_amount,gst_percentage,status) VALUES (?,?,?,?,?,?,'ACTIVE')",Statement.RETURN_GENERATED_KEYS)) {
                    p.setInt(1,cid);p.setInt(2,mobileId);p.setInt(3,quantity);p.setBigDecimal(4,unit);
                    p.setBigDecimal(5,amount);p.setBigDecimal(6,gst);p.executeUpdate();bid=generated(p);
                }
                try (PreparedStatement p=c.prepareStatement("INSERT INTO bill_accessories(bill_id,accessory_id,price) VALUES (?,?,?)")) {
                    for (Integer id:chosen) { p.setInt(1,bid);p.setInt(2,id);p.setBigDecimal(3,prices.get(id));p.addBatch(); }
                    p.executeBatch();
                }
                c.commit(); return bid;
            } catch (SQLException|RuntimeException e) { c.rollback(); throw e; }
        }
    }

    public static void revise(int billId, String customerName, int quantity) throws SQLException {
        customerName=Inputs.text(customerName,100,"customer name");
        if(quantity<1 || quantity>10000) throw new IllegalArgumentException("Invalid quantity.");
        try(Connection c=DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                int old,mid,cid; BigDecimal price,gst;
                try(PreparedStatement p=c.prepareStatement("SELECT mobile_id,customer_id,quantity,unit_price,gst_percentage,status FROM bills WHERE id=? FOR UPDATE")) {
                    p.setInt(1,billId);try(ResultSet r=p.executeQuery()) {
                        if(!r.next() || !"ACTIVE".equals(r.getString("status"))) throw new IllegalArgumentException("Active invoice not found.");
                        old=r.getInt("quantity");mid=r.getInt("mobile_id");cid=r.getInt("customer_id");price=r.getBigDecimal("unit_price");gst=r.getBigDecimal("gst_percentage");
                    }
                }
                adjustMobile(c,mid,old-quantity);
                BigDecimal extra;
                try(PreparedStatement p=c.prepareStatement("SELECT COALESCE(SUM(price),0) FROM bill_accessories WHERE bill_id=?")) {
                    p.setInt(1,billId);try(ResultSet r=p.executeQuery()){r.next();extra=r.getBigDecimal(1);}
                }
                try(PreparedStatement p=c.prepareStatement("UPDATE bills SET quantity=?,total_amount=? WHERE id=?")) {
                    p.setInt(1,quantity);p.setBigDecimal(2,total(price,quantity,extra,gst));p.setInt(3,billId);p.executeUpdate();
                }
                try(PreparedStatement p=c.prepareStatement("UPDATE customers SET name=? WHERE id=?")) {
                    p.setString(1,customerName);p.setInt(2,cid);p.executeUpdate();
                }
                c.commit();
            }catch(SQLException|RuntimeException e){c.rollback();throw e;}
        }
    }
    public static void cancel(int billId) throws SQLException {
        try(Connection c=DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                int mid,qty;
                try(PreparedStatement p=c.prepareStatement("SELECT mobile_id,quantity,status FROM bills WHERE id=? FOR UPDATE")){
                    p.setInt(1,billId);try(ResultSet r=p.executeQuery()){
                        if(!r.next()||!"ACTIVE".equals(r.getString("status")))throw new IllegalArgumentException("Active invoice not found.");
                        mid=r.getInt("mobile_id");qty=r.getInt("quantity");
                    }
                }
                adjustMobile(c,mid,qty);
                try(PreparedStatement p=c.prepareStatement("SELECT accessory_id,COUNT(*) AS items FROM bill_accessories WHERE bill_id=? GROUP BY accessory_id ORDER BY accessory_id")){
                    p.setInt(1,billId);try(ResultSet r=p.executeQuery()){while(r.next())adjustAccessory(c,r.getInt(1),r.getInt(2));}
                }
                try(PreparedStatement p=c.prepareStatement("UPDATE bills SET status='CANCELLED' WHERE id=?")){
                    p.setInt(1,billId);p.executeUpdate();
                }
                c.commit();
            }catch(SQLException|RuntimeException e){c.rollback();throw e;}
        }
    }
    private static void adjustMobile(Connection c,int id,int delta)throws SQLException{
        try(PreparedStatement p=c.prepareStatement("UPDATE mobiles SET quantity=quantity+? WHERE id=? AND quantity+?>=0")){
            p.setInt(1,delta);p.setInt(2,id);p.setInt(3,delta);
            if(p.executeUpdate()!=1) throw new IllegalArgumentException("Insufficient mobile stock or model missing.");
        }
    }
    private static void adjustAccessory(Connection c,int id,int delta)throws SQLException{
        try(PreparedStatement p=c.prepareStatement("UPDATE accessories SET stock=stock+? WHERE id=? AND stock+?>=0")){
            p.setInt(1,delta);p.setInt(2,id);p.setInt(3,delta);
            if(p.executeUpdate()!=1)throw new IllegalArgumentException("Insufficient accessory stock.");
        }
    }
    private static int generated(PreparedStatement p)throws SQLException{
        try(ResultSet r=p.getGeneratedKeys()){if(!r.next())throw new SQLException("Missing generated identifier.");return r.getInt(1);}
    }
}
