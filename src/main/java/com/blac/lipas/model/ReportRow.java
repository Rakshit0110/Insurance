package com.blac.lipas.model;

import java.io.Serializable;
import java.math.BigDecimal;
import com.blac.lipas.util.MoneyUtil;

public class ReportRow implements Serializable {
    private static final long serialVersionUID = 1L;
    private String col1;
    private String col2;
    private String col3;
    private String col4;
    private String col5;
    private String col6;
    private String col7;
    private BigDecimal amount1;
    private BigDecimal amount2;
    private int count1;

    public String getFormattedAmount1() { return MoneyUtil.formatInr(amount1); }
    public String getFormattedAmount2() { return MoneyUtil.formatInr(amount2); }

    public String getCol1() { return col1; }
    public void setCol1(String col1) { this.col1 = col1; }
    public String getCol2() { return col2; }
    public void setCol2(String col2) { this.col2 = col2; }
    public String getCol3() { return col3; }
    public void setCol3(String col3) { this.col3 = col3; }
    public String getCol4() { return col4; }
    public void setCol4(String col4) { this.col4 = col4; }
    public String getCol5() { return col5; }
    public void setCol5(String col5) { this.col5 = col5; }
    public String getCol6() { return col6; }
    public void setCol6(String col6) { this.col6 = col6; }
    public String getCol7() { return col7; }
    public void setCol7(String col7) { this.col7 = col7; }
    public BigDecimal getAmount1() { return amount1; }
    public void setAmount1(BigDecimal amount1) { this.amount1 = amount1; }
    public BigDecimal getAmount2() { return amount2; }
    public void setAmount2(BigDecimal amount2) { this.amount2 = amount2; }
    public int getCount1() { return count1; }
    public void setCount1(int count1) { this.count1 = count1; }
}
