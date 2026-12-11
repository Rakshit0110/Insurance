package com.blac.lipas.service;

import com.blac.lipas.exception.BusinessRuleException;
import com.blac.lipas.model.Policy;
import com.blac.lipas.model.PremiumSchedule;
import com.blac.lipas.model.RevivalRequest;
import com.blac.lipas.security.RoleCode;
import com.blac.lipas.security.SecurityUtil;
import com.blac.lipas.security.UserSession;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import org.junit.Assert;
import org.junit.Test;

public class ServicingAndSecurityTest {

    @Test
    public void testRevivalQuoteProRataInterest() {
        ServicingAndRevivalService service = new ServicingAndRevivalService();
        Policy p = new Policy();
        p.setPolicyId(103L);
        p.setPolicyNo("BLAC0000003");
        p.setStatus("LAPSED");

        PremiumSchedule overdue = new PremiumSchedule();
        overdue.setInstallmentNo(9);
        overdue.setDueDate(LocalDate.of(2004, 10, 15));
        overdue.setBalanceDue(new BigDecimal("10000.00"));
        overdue.setStatus("OVERDUE");

        // 73 days late at 10% p.a. = 10000 * 10 * 73 / 36500 = 200.00
        RevivalRequest quote = service.calculateRevivalQuote(
                p, Collections.singletonList(overdue), new BigDecimal("10.00"), 60, LocalDate.of(2004, 12, 27));
        Assert.assertEquals(new BigDecimal("10000.00"), quote.getOverduePremiumAmt());
        Assert.assertEquals(new BigDecimal("200.00"), quote.getLateFeeInterest());
        Assert.assertEquals(new BigDecimal("10200.00"), quote.getTotalRevivalDue());
    }

    @Test(expected = BusinessRuleException.class)
    public void testRevivalRejectedWhenPolicyIsInForce() {
        ServicingAndRevivalService service = new ServicingAndRevivalService();
        Policy p = new Policy();
        p.setPolicyNo("BLAC0000001");
        p.setStatus("IN_FORCE");
        service.calculateRevivalQuote(p, Collections.<PremiumSchedule>emptyList(),
                new BigDecimal("9.00"), 60, LocalDate.of(2005, 3, 15));
    }

    @Test
    public void testSaltedPbkdf2HashingAndRbac() {
        String salt = SecurityUtil.generateSaltBase64();
        String hash = SecurityUtil.hashPassword("Lipas@2004", salt);
        Assert.assertTrue(SecurityUtil.verifyPassword("Lipas@2004", salt, hash));
        Assert.assertFalse(SecurityUtil.verifyPassword("WrongPass1", salt, hash));
        Assert.assertNotNull(SecurityUtil.validatePasswordStrength("short"));
        Assert.assertNull(SecurityUtil.validatePasswordStrength("StrongPass9"));

        UserSession session = new UserSession();
        session.setRoleCode(RoleCode.BRANCH_CLERK);
        Assert.assertTrue(session.hasAnyRole(RoleCode.BRANCH_CLERK, RoleCode.BRANCH_MANAGER));
        Assert.assertFalse(session.hasAnyRole(RoleCode.UNDERWRITER, RoleCode.SYS_ADMIN));
    }
}
