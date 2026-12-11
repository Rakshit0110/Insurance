<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<div class="breadcrumb"><a href="${pageContext.request.contextPath}/home.do">Home</a> &gt; Benefits &gt; Surrender Quotation</div>
<h1 class="pageTitle">Surrender Value Quotation: <c:out value="${surrender.surrenderRefNo}"/> (<span class="badgeStatus"><c:out value="${surrender.status}"/></span>)</h1>

<c:if test="${not empty surrender.calculation}">
    <c:set var="sc" value="${surrender.calculation}"/>
    <fieldset>
        <legend>Component-Wise Surrender Breakdown (Formula: <c:out value="${sc.formulaVersion}"/>)</legend>
        <table class="dataTable">
            <tr><th>Component</th><th>Calculation Basis / Factor</th><th>Amount (INR)</th></tr>
            <tr>
                <td>Policy / Customer</td>
                <td><c:out value="${surrender.policyNo}"/> - <c:out value="${surrender.customerName}"/> (Elapsed: <c:out value="${sc.elapsedYears}"/> yrs)</td>
                <td></td>
            </tr>
            <tr>
                <td>Eligible Premiums Paid</td>
                <td>Posted premium receipts sum</td>
                <td class="num"><c:out value="${sc.formattedEligiblePremPaid}"/></td>
            </tr>
            <tr>
                <td>Guaranteed Surrender Value (GSV)</td>
                <td>Eligible Premiums &times; Configured GSV Factor (<c:out value="${sc.gsvFactor}"/>)</td>
                <td class="num"><c:out value="${sc.formattedGuaranteedSurrVal}"/></td>
            </tr>
            <tr>
                <td>Vested Reversionary Bonus</td>
                <td>Accumulated vested bonus &times; BSV Factor (<c:out value="${sc.bsvFactor}"/>)</td>
                <td class="num"><c:out value="${sc.formattedBonusSurrVal}"/> (of <c:out value="${sc.formattedVestedBonus}"/>)</td>
            </tr>
            <tr>
                <td>Deductions (Outstanding Loan / Charges)</td>
                <td>Policy loan / configured deductions</td>
                <td class="num">- <c:out value="${sc.formattedDeductions}"/></td>
            </tr>
            <tr>
                <th colspan="2">Net Surrender Value Payable (Illustrative Sample Calculation)</th>
                <th class="num"><c:out value="${sc.formattedNetSurrenderValue}"/></th>
            </tr>
        </table>
    </fieldset>
</c:if>

<div class="buttonBar noPrint">
    <input type="button" value="Print Quotation" onclick="printCurrentPage();">
    <c:if test="${surrender.status == 'PENDING_APPROVAL'}">
        <input type="button" value="Proceed to Approval" onclick="window.location='${pageContext.request.contextPath}/surrenderApproval.do?surrenderId=${surrender.surrenderId}';">
    </c:if>
    <input type="button" value="Back" class="btnSecondary" onclick="window.location='${pageContext.request.contextPath}/surrenderRequest.do';">
</div>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
