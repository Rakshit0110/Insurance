package com.blac.lipas.calculation;

import com.blac.lipas.model.MaturityCase;
import com.blac.lipas.model.Policy;
import com.blac.lipas.model.SurrenderCalculation;
import com.blac.lipas.service.BenefitCalculationService;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

public class BenefitCalculationServiceTest {
    private BenefitCalculationService service;

    @Before
    public void setUp() {
        service = new BenefitCalculationService();
    }

    @Test
    public void testAnnualBonusCalculation() {
        BigDecimal bonus = service.calculateAnnualBonus(new BigDecimal("1000000.00"), new BigDecimal("42.0000"));
        Assert.assertEquals(new BigDecimal("42000.00"), bonus);
    }

    @Test
    public void testSurrenderComponentCalculation() {
        SurrenderCalculation calc = service.calculateSurrenderValues(
                101L, 4, new BigDecimal("200000.00"), new BigDecimal("0.3000"),
                new BigDecimal("78000.00"), new BigDecimal("0.4000"), new BigDecimal("5000.00"),
                LocalDate.of(2005, 3, 15), "servicing01");

        // GSV = 200000 * 0.30 = 60000; BSV = 78000 * 0.40 = 31200; Net = 91200 - 5000 = 86200
        Assert.assertEquals(new BigDecimal("60000.00"), calc.getGuaranteedSurrVal());
        Assert.assertEquals(new BigDecimal("31200.00"), calc.getBonusSurrVal());
        Assert.assertEquals(new BigDecimal("86200.00"), calc.getNetSurrenderValue());
    }

    @Test
    public void testMaturityBenefitCalculation() {
        Policy p = new Policy();
        p.setPolicyId(104L);
        p.setPolicyNo("BLAC0000004");
        p.setSumAssured(new BigDecimal("400000.00"));
        p.setMaturityDate(LocalDate.of(2005, 4, 10));

        MaturityCase mc = service.calculateMaturityBenefit(
                p, new BigDecimal("31200.00"), BigDecimal.ZERO, new BigDecimal("1200.00"), true, true);

        Assert.assertEquals(new BigDecimal("431200.00"), mc.getGrossBenefit());
        Assert.assertEquals(new BigDecimal("430000.00"), mc.getNetBenefit());
    }

    @Test
    public void testProvisionalDeathBenefitCalculation() {
        BigDecimal net = service.calculateProvisionalDeathBenefit(
                new BigDecimal("800000.00"), new BigDecimal("40000.00"),
                new BigDecimal("10.00"), new BigDecimal("32000.00"), BigDecimal.ZERO);
        // max(800,000, 400,000) + 32,000 = 832,000
        Assert.assertEquals(new BigDecimal("832000.00"), net);
    }
}
