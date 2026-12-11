<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<div class="breadcrumb"><a href="${pageContext.request.contextPath}/home.do">Home</a> &gt; <a href="${pageContext.request.contextPath}/maturityDueList.do">Maturity Due List</a> &gt; Calculation</div>
<h1 class="pageTitle">Maturity Benefit Calculation &amp; Verification: <c:out value="${maturityCase.maturityRefNo}"/></h1>

<c:if test="${not empty maturityCase}">
    <html:form action="/maturityCalculation" method="post">
        <html:hidden property="maturityId"/>
        <html:hidden property="policyId"/>
        <fieldset>
            <legend>Discharge &amp; Identity Verification</legend>
            <table class="formTable">
                <tr>
                    <td class="labelCell">Policy No / Holder:</td>
                    <td class="fieldCell"><strong><c:out value="${maturityCase.policyNo}"/></strong> - <c:out value="${maturityCase.customerName}"/></td>
                    <td class="labelCell">Maturity Date:</td>
                    <td class="fieldCell"><c:out value="${maturityCase.formattedMaturityDate}"/></td>
                </tr>
                <tr>
                    <td class="labelCell">Discharge Document:</td>
                    <td class="fieldCell"><html:checkbox property="dischargeDocReceived"/> Signed Discharge Form Received</td>
                    <td class="labelCell">Policyholder Identity:</td>
                    <td class="fieldCell"><html:checkbox property="identityVerified"/> Identity &amp; Bank Mandate Verified</td>
                </tr>
                <tr>
                    <td class="labelCell">Additional Deductions (INR):</td>
                    <td class="fieldCell"><html:text property="extraDeductions"/></td>
                    <td></td><td></td>
                </tr>
            </table>
        </fieldset>

        <fieldset>
            <legend>Maturity Benefit Component Breakdown</legend>
            <table class="dataTable">
                <tr><th>Component</th><th>Amount (INR)</th></tr>
                <tr><td>Sum Assured</td><td class="num"><c:out value="${maturityCase.formattedSumAssured}"/></td></tr>
                <tr><td>Accumulated Vested Bonus</td><td class="num"><c:out value="${maturityCase.formattedVestedBonus}"/></td></tr>
                <tr><td>Configured Terminal Bonus</td><td class="num"><c:out value="${maturityCase.formattedTerminalBonus}"/></td></tr>
                <tr><th>Gross Maturity Benefit</th><th class="num"><c:out value="${maturityCase.formattedGrossBenefit}"/></th></tr>
                <tr><td>Deductions (Policy Loan / Other)</td><td class="num">- <c:out value="${maturityCase.formattedDeductions}"/></td></tr>
                <tr><th>Net Maturity Benefit Payable</th><th class="num"><c:out value="${maturityCase.formattedNetBenefit}"/></th></tr>
            </table>
            <div class="buttonBar">
                <html:submit value="Recalculate &amp; Save Verification"/>
                <input type="button" value="Proceed to Approval" onclick="window.location='${pageContext.request.contextPath}/maturityApproval.do?maturityId=${maturityCase.maturityId}';">
                <input type="button" value="Back" class="btnSecondary" onclick="window.location='${pageContext.request.contextPath}/maturityDueList.do';">
            </div>
        </fieldset>
    </html:form>
</c:if>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
