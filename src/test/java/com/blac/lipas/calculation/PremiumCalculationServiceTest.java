package com.blac.lipas.calculation;

import com.blac.lipas.exception.BusinessRuleException;
import com.blac.lipas.model.PremiumQuoteResult;
import com.blac.lipas.model.PremiumSchedule;
import com.blac.lipas.model.Product;
import com.blac.lipas.model.ProductRate;
import com.blac.lipas.service.PremiumCalculationService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

public class PremiumCalculationServiceTest {
    private PremiumCalculationService service;
    private Product endowmentProduct;
    private ProductRate rateBand;

    @Before
    public void setUp() {
        service = new PremiumCalculationService();
        endowmentProduct = new Product();
        endowmentProduct.setProductId(1L);
        endowmentProduct.setProductCode("ENDOW_PAR_20");
        endowmentProduct.setProductName("BLAC Jeevan Sampatti");
        endowmentProduct.setMinEntryAge(18);
        endowmentProduct.setMaxEntryAge(55);
        endowmentProduct.setMinTermYears(10);
        endowmentProduct.setMaxTermYears(30);
        endowmentProduct.setMinSumAssured(new BigDecimal("50000.00"));
        endowmentProduct.setMaxSumAssured(new BigDecimal("5000000.00"));
        endowmentProduct.setTaxLevyPct(new BigDecimal("0.00"));
        endowmentProduct.setActive(true);

        rateBand = new ProductRate();
        rateBand.setRatePerThousand(new BigDecimal("50.0000"));
        rateBand.setHalfYearlyFactor(new BigDecimal("0.5100"));
        rateBand.setQuarterlyFactor(new BigDecimal("0.2600"));
        rateBand.setMonthlyFactor(new BigDecimal("0.0875"));
        rateBand.setRateVersion("TARIFF-2002-V1");
    }

    @Test
    public void testIllustrativeEndowmentAnnualQuote() {
        PremiumQuoteResult quote = service.calculateQuote(
                endowmentProduct, rateBand, 29, new BigDecimal("1000000.00"),
                20, 15, "ANNUAL", BigDecimal.ZERO, LocalDate.of(2005, 3, 15));

        Assert.assertEquals(new BigDecimal("50000.00"), quote.getAnnualBasePremium());
        Assert.assertEquals(new BigDecimal("50000.00"), quote.getTotalModalPremium());
        Assert.assertEquals("TARIFF-2002-V1", quote.getRateVersion());
    }

    @Test
    public void testHalfYearlyQuoteWithUnderwritingLoading() {
        PremiumQuoteResult quote = service.calculateQuote(
                endowmentProduct, rateBand, 29, new BigDecimal("1000000.00"),
                20, 15, "HALF_YEARLY", new BigDecimal("10.00"), LocalDate.of(2005, 3, 15));

        // 50,000 * 0.51 = 25,500 base; +10% loading = 2,550; total = 28,050
        Assert.assertEquals(new BigDecimal("25500.00"), quote.getModalBasePremium());
        Assert.assertEquals(new BigDecimal("2550.00"), quote.getLoadingAmount());
        Assert.assertEquals(new BigDecimal("28050.00"), quote.getTotalModalPremium());
    }

    @Test(expected = BusinessRuleException.class)
    public void testRejectPptExceedingPolicyTerm() {
        service.calculateQuote(endowmentProduct, rateBand, 30, new BigDecimal("1000000.00"),
                15, 20, "ANNUAL", BigDecimal.ZERO, LocalDate.of(2005, 3, 15));
    }

    @Test
    public void testScheduleGeneration() {
        List<PremiumSchedule> schedule = service.generatePremiumSchedule(
                new BigDecimal("50000.00"), BigDecimal.ZERO, BigDecimal.ZERO, new BigDecimal("50000.00"),
                15, "ANNUAL", LocalDate.of(2001, 4, 1));
        Assert.assertEquals(15, schedule.size());
        Assert.assertEquals(LocalDate.of(2001, 4, 1), schedule.get(0).getDueDate());
        Assert.assertEquals(LocalDate.of(2015, 4, 1), schedule.get(14).getDueDate());
        Assert.assertEquals("DUE", schedule.get(0).getStatus());
    }
}
