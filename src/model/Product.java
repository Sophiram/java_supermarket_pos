package model;

import java.math.BigDecimal;

public class Product {
    private int        id;
    private String     barcode;
    private String     name;
    private int        categoryId;
    private String     categoryName;
    private String     unit;
    private BigDecimal costPrice;
    private BigDecimal sellPrice;
    private int        stockQty;
    private int        minStock;
    private boolean    active;

    public Product() {}

    public int        getId()                     { return id; }
    public void       setId(int id)               { this.id = id; }

    public String     getBarcode()                { return barcode; }
    public void       setBarcode(String b)        { this.barcode = b; }

    public String     getName()                   { return name; }
    public void       setName(String n)           { this.name = n; }

    public int        getCategoryId()             { return categoryId; }
    public void       setCategoryId(int c)        { this.categoryId = c; }

    public String     getCategoryName()           { return categoryName; }
    public void       setCategoryName(String c)   { this.categoryName = c; }

    public String     getUnit()                   { return unit; }
    public void       setUnit(String u)           { this.unit = u; }

    public BigDecimal getCostPrice()              { return costPrice; }
    public void       setCostPrice(BigDecimal p)  { this.costPrice = p; }

    public BigDecimal getSellPrice()              { return sellPrice; }
    public void       setSellPrice(BigDecimal p)  { this.sellPrice = p; }

    public int        getStockQty()               { return stockQty; }
    public void       setStockQty(int q)          { this.stockQty = q; }

    public int        getMinStock()               { return minStock; }
    public void       setMinStock(int m)          { this.minStock = m; }

    public boolean    isActive()                  { return active; }
    public void       setActive(boolean a)        { this.active = a; }

    public boolean    isLowStock()                { return stockQty <= minStock; }

    @Override public String toString()            { return name; }
}