package model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Sale {
    private int           id;
    private String        invoiceNo;
    private int           userId;
    private String        cashierName;
    private BigDecimal    totalAmount = BigDecimal.ZERO;
    private BigDecimal    discount    = BigDecimal.ZERO;
    private BigDecimal    grandTotal  = BigDecimal.ZERO;
    private BigDecimal    paidAmount  = BigDecimal.ZERO;
    private BigDecimal    changeAmt   = BigDecimal.ZERO;
    private String        paymentType = "cash";
    private LocalDateTime saleDate;
    private List<SaleItem> items      = new ArrayList<>();

    public int           getId()                      { return id; }
    public void          setId(int id)                { this.id = id; }

    public String        getInvoiceNo()               { return invoiceNo; }
    public void          setInvoiceNo(String n)       { this.invoiceNo = n; }

    public int           getUserId()                  { return userId; }
    public void          setUserId(int u)             { this.userId = u; }

    public String        getCashierName()             { return cashierName; }
    public void          setCashierName(String n)     { this.cashierName = n; }

    public BigDecimal    getTotalAmount()             { return totalAmount; }
    public void          setTotalAmount(BigDecimal t) { this.totalAmount = t; }

    public BigDecimal    getDiscount()                { return discount; }
    public void          setDiscount(BigDecimal d)    { this.discount = d; }

    public BigDecimal    getGrandTotal()              { return grandTotal; }
    public void          setGrandTotal(BigDecimal g)  { this.grandTotal = g; }

    public BigDecimal    getPaidAmount()              { return paidAmount; }
    public void          setPaidAmount(BigDecimal p)  { this.paidAmount = p; }

    public BigDecimal    getChangeAmt()               { return changeAmt; }
    public void          setChangeAmt(BigDecimal c)   { this.changeAmt = c; }

    public String        getPaymentType()             { return paymentType; }
    public void          setPaymentType(String t)     { this.paymentType = t; }

    public LocalDateTime getSaleDate()                { return saleDate; }
    public void          setSaleDate(LocalDateTime d) { this.saleDate = d; }

    public List<SaleItem> getItems()                  { return items; }
    public void           setItems(List<SaleItem> i)  { this.items = i; }
    public void           addItem(SaleItem item)      { items.add(item); }
}

class SaleItem {
    private int        id;
    private int        saleId;
    private int        productId;
    private String     productName;
    private int        qty;
    private BigDecimal unitPrice;
    private BigDecimal subtotal;

    public int        getId()                     { return id; }
    public void       setId(int id)               { this.id = id; }

    public int        getSaleId()                 { return saleId; }
    public void       setSaleId(int s)            { this.saleId = s; }

    public int        getProductId()              { return productId; }
    public void       setProductId(int p)         { this.productId = p; }

    public String     getProductName()            { return productName; }
    public void       setProductName(String n)    { this.productName = n; }

    public int        getQty()                    { return qty; }
    public void       setQty(int q)               { this.qty = q; }

    public BigDecimal getUnitPrice()              { return unitPrice; }
    public void       setUnitPrice(BigDecimal p)  { this.unitPrice = p; }

    public BigDecimal getSubtotal()               { return subtotal; }
    public void       setSubtotal(BigDecimal s)   { this.subtotal = s; }
}