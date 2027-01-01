package com.showroom;

import com.showroom.security.Passwords;
import com.showroom.dao.BillDAO;
import com.showroom.model.Bill;
import com.showroom.service.SalesService;
import com.showroom.util.*;
import org.junit.*;
import java.math.BigDecimal;
import java.sql.*;
import java.util.*;
import static org.junit.Assert.*;

public class SalesServiceTest {
    @Before public void setup() throws Exception {
        System.setProperty("showroom.demo","true");
        System.setProperty("showroom.demo.url","jdbc:h2:mem:"+UUID.randomUUID()+";MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1");
        try(Connection c=DBConnection.getConnection()){
            DatabaseInitializer.executeResource(c,"/schema.sql");
            DatabaseInitializer.executeResource(c,"/demo-data.sql");
        }
    }
    @After public void cleanup() throws Exception {
        try(Connection c=DBConnection.getConnection(); Statement s=c.createStatement()){ s.execute("SHUTDOWN"); }
        finally {System.clearProperty("showroom.demo");System.clearProperty("showroom.demo.url");}
    }
    @Test public void createsBillUsingStoredPricesAndDeductsStock() throws Exception {
        int mobile = value("SELECT id FROM mobiles WHERE model='iPhone 15'");
        int accessory = value("SELECT id FROM accessories WHERE name='20W USB-C Power Adapter'");
        int count = value("SELECT quantity FROM mobiles WHERE id="+mobile);
        int stock = value("SELECT stock FROM accessories WHERE id="+accessory);
        int id = SalesService.checkout("Demo Buyer","9999999999","buyer@example.com","Sample address",mobile,2,new BigDecimal("18"),Arrays.asList(accessory,accessory));
        Bill b=new BillDAO().getBillById(id);
        assertEquals(193048.00,b.getTotalAmount(),0.001);
        assertEquals(79900.0,b.getUnitPrice(),0.001);
        assertEquals(count-2,value("SELECT quantity FROM mobiles WHERE id="+mobile));
        assertEquals(stock-2,value("SELECT stock FROM accessories WHERE id="+accessory));
        SalesService.revise(id,"Demo Buyer Updated",1);
        assertEquals(98766.00,new BillDAO().getBillById(id).getTotalAmount(),0.001);
        assertEquals(count-1,value("SELECT quantity FROM mobiles WHERE id="+mobile));
        SalesService.cancel(id);
        assertEquals("CANCELLED",new BillDAO().getBillById(id).getStatus());
        assertEquals(count,value("SELECT quantity FROM mobiles WHERE id="+mobile));
        assertEquals(stock,value("SELECT stock FROM accessories WHERE id="+accessory));
        try{SalesService.cancel(id);fail("Double cancellation must fail");}catch(IllegalArgumentException expected){}
        assertEquals(count,value("SELECT quantity FROM mobiles WHERE id="+mobile));
    }
    @Test public void incompatibleAccessoryRollsBackAllChanges() throws Exception {
        int mobile=value("SELECT id FROM mobiles WHERE model='iPhone 15'");
        int accessory=value("SELECT id FROM accessories WHERE compatible_model='OnePlus 11R' LIMIT 1");
        int before=value("SELECT quantity FROM mobiles WHERE id="+mobile);
        try{SalesService.checkout("Test Buyer","9999999999","","",mobile,1,new BigDecimal("18"),Arrays.asList(accessory));fail("Expected rejection");}catch(IllegalArgumentException expected){}
        assertEquals(before,value("SELECT quantity FROM mobiles WHERE id="+mobile));
        assertEquals(0,value("SELECT COUNT(*) FROM bills"));
        assertEquals(0,value("SELECT COUNT(*) FROM customers"));
    }
    @Test public void overstockIsRejected() throws Exception {
        int mobile=value("SELECT id FROM mobiles WHERE model='iPhone 15'");
        try{SalesService.checkout("Test Buyer","9999999999","","",mobile,1000,new BigDecimal("18"),Collections.emptyList());fail("Expected rejection");}catch(IllegalArgumentException expected){}
        assertEquals(0,value("SELECT COUNT(*) FROM bills"));
    }
    @Test public void hashesPasswordsAndRejectsPlaintext(){
        String hash=Passwords.hash("TestPassword-123!");
        assertTrue(Passwords.verify("TestPassword-123!",hash));
        assertFalse(Passwords.verify("wrong",hash));
        assertFalse(Passwords.verify("admin123","admin123"));
    }
    private int value(String sql)throws SQLException{
        try(Connection c=DBConnection.getConnection(); Statement s=c.createStatement(); ResultSet r=s.executeQuery(sql)){r.next();return r.getInt(1);}
    }
}
