package com.showroom.util;
import java.math.BigDecimal;
public final class Inputs {
    private Inputs() {}
    public static String text(String value, int max, String label) {
        if (value == null || value.trim().isEmpty() || value.trim().length() > max)
            throw new IllegalArgumentException("Invalid " + label + ".");
        return value.trim();
    }
    public static int integer(String value, int min, int max, String label) {
        try { int n = Integer.parseInt(value); if (n >= min && n <= max) return n; }
        catch (RuntimeException ignored) {} throw new IllegalArgumentException("Invalid " + label + ".");
    }
    public static BigDecimal decimal(String value, BigDecimal min, BigDecimal max, String label) {
        try { BigDecimal n = new BigDecimal(value); if (n.scale() <= 2 && n.compareTo(min)>=0 && n.compareTo(max)<=0) return n; }
        catch (RuntimeException ignored) {} throw new IllegalArgumentException("Invalid " + label + ".");
    }
    public static String escape(Object value) {
        return value == null ? "" : value.toString().replace("&","&amp;").replace("<","&lt;").replace(">","&gt;").replace("\"","&quot;").replace("'","&#39;");
    }
}
