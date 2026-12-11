package com.blac.lipas.calculation;

import com.blac.lipas.util.DateUtil;
import com.blac.lipas.util.MoneyUtil;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.Assert;
import org.junit.Test;

public class MoneyAndDateUtilTest {

    @Test
    public void testInrFormattingAndRounding() {
        Assert.assertEquals("Rs. 10,00,000.00", MoneyUtil.formatInr(new BigDecimal("1000000")));
        Assert.assertEquals("Rs. 50,000.00", MoneyUtil.formatInr(new BigDecimal("50000")));
        Assert.assertEquals("Rs. 1,234.57", MoneyUtil.formatInr(new BigDecimal("1234.565")));
        Assert.assertEquals("-Rs. 500.00", MoneyUtil.formatInr(new BigDecimal("-500")));
    }

    @Test
    public void testDateParsingAndMonthEndClamping() {
        LocalDate jan31Leap = DateUtil.parseDate("31-Jan-2004");
        Assert.assertEquals(LocalDate.of(2004, 1, 31), jan31Leap);
        Assert.assertEquals(LocalDate.of(2004, 2, 29), DateUtil.addMonthsWithAnchor(jan31Leap, 1));
        Assert.assertEquals(LocalDate.of(2004, 3, 31), DateUtil.addMonthsWithAnchor(jan31Leap, 2));

        LocalDate jan31NonLeap = DateUtil.parseDate("31-Jan-2005");
        Assert.assertEquals(LocalDate.of(2005, 2, 28), DateUtil.addMonthsWithAnchor(jan31NonLeap, 1));
    }

    @Test
    public void testAgeAndDurationCalculation() {
        LocalDate dob = LocalDate.of(1972, 6, 15);
        LocalDate asOf = LocalDate.of(2001, 4, 1);
        Assert.assertEquals(28, DateUtil.calculateAge(dob, asOf));
        Assert.assertEquals(4, DateUtil.completedYearsBetween(LocalDate.of(2001, 4, 1), LocalDate.of(2005, 4, 1)));
    }
}
