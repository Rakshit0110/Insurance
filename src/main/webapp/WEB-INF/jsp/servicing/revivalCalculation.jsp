<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<div class="breadcrumb"><a href="${pageContext.request.contextPath}/home.do">Home</a> &gt; Policy Servicing &gt; Revival Calculation</div>
<h1 class="pageTitle">Revival Quotation Calculator</h1>

<form action="${pageContext.request.contextPath}/revivalCalculation.do" method="get">
    <fieldset>
        <legend>Policy Lookup</legend>
        <table class="formTable">
            <tr>
                <td class="labelCell">Policy No:</td>
                <td class="fieldCell"><input type="text" name="policyNo" value="<c:out value='${servicingForm.policyNo}'/>"></td>
                <td colspan="2"><input type="submit" value="Calculate"></td>
            </tr>
        </table>
    </fieldset>
</form>

<c:if test="${not empty revivalQuote}">
    <fieldset>
        <legend>Revival Breakdown for <c:out value="${revivalQuote.policyNo}"/></legend>
        <table class="dataTable">
            <tr><th>Component</th><th>Amount / Detail</th></tr>
            <tr><td>Overdue Installments</td><td><c:out value="${revivalQuote.overdueInstallments}"/></td></tr>
            <tr><td>Overdue Premium Principal</td><td class="num"><c:out value="${revivalQuote.formattedOverduePremiumAmt}"/></td></tr>
            <tr><td>Configured Interest Rate</td><td><c:out value="${revivalQuote.interestRatePct}"/>% p.a. (pro-rata simple interest)</td></tr>
            <tr><td>Late Fee / Interest</td><td class="num"><c:out value="${revivalQuote.formattedLateFeeInterest}"/></td></tr>
            <tr><th>Total Revival Amount Payable</th><th class="num"><c:out value="${revivalQuote.formattedTotalRevivalDue}"/></th></tr>
        </table>
        <div class="buttonBar">
            <input type="button" value="Proceed to Revival Application" onclick="window.location='${pageContext.request.contextPath}/revivalApplication.do?policyNo=${revivalQuote.policyNo}';">
            <input type="button" value="Print View" class="btnSecondary" onclick="printCurrentPage();">
        </div>
    </fieldset>
</c:if>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
