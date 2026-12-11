<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<div class="breadcrumb"><a href="${pageContext.request.contextPath}/home.do">Home</a> &gt; Policy Servicing &gt; Revival Application</div>
<h1 class="pageTitle">Policy Revival Application</h1>

<form action="${pageContext.request.contextPath}/revivalApplication.do" method="get">
    <fieldset>
        <legend>Step 1: Check Lapsed Policy Eligibility</legend>
        <table class="formTable">
            <tr>
                <td class="labelCell"><span class="reqMark">*</span> Lapsed Policy No:</td>
                <td class="fieldCell"><input type="text" name="policyNo" value="<c:out value='${servicingForm.policyNo}'/>"></td>
                <td colspan="2"><input type="submit" value="Calculate Revival Quote"></td>
            </tr>
        </table>
    </fieldset>
</form>

<c:if test="${not empty revivalQuote}">
    <html:form action="/revivalApplication" method="post">
        <input type="hidden" name="cmd" value="apply">
        <html:hidden property="policyNo"/>
        <fieldset>
            <legend>Step 2: Revival Quotation &amp; Health Declaration</legend>
            <table class="dataTable">
                <tr><th>Policyholder</th><td><c:out value="${revivalQuote.customerName}"/></td><th>Overdue Installments</th><td><c:out value="${revivalQuote.overdueInstallments}"/></td></tr>
                <tr><th>Overdue Premiums</th><td class="num"><c:out value="${revivalQuote.formattedOverduePremiumAmt}"/></td><th>Interest Rate (p.a.)</th><td><c:out value="${revivalQuote.interestRatePct}"/>%</td></tr>
                <tr><th>Late Fee / Interest</th><td class="num"><c:out value="${revivalQuote.formattedLateFeeInterest}"/></td><th>Total Revival Payable</th><th class="num"><c:out value="${revivalQuote.formattedTotalRevivalDue}"/></th></tr>
            </table>
            <table class="formTable">
                <tr>
                    <td class="labelCell"><span class="reqMark">*</span> Health Declaration:</td>
                    <td colspan="3"><html:checkbox property="healthDeclReceived"/> Signed Declaration of Good Health received and verified</td>
                </tr>
            </table>
            <div class="buttonBar">
                <html:submit value="Submit Revival Application"/>
            </div>
        </fieldset>
    </html:form>
</c:if>

<fieldset>
    <legend>Recent Revival Requests</legend>
    <table class="dataTable">
        <tr><th>Revival Ref</th><th>Policy No</th><th>Customer</th><th>Total Due</th><th>Status</th><th>Action</th></tr>
        <c:forEach items="${revivals}" var="r">
            <tr>
                <td><strong><c:out value="${r.revivalRefNo}"/></strong></td>
                <td><c:out value="${r.policyNo}"/></td>
                <td><c:out value="${r.customerName}"/></td>
                <td class="num"><c:out value="${r.formattedTotalRevivalDue}"/></td>
                <td><span class="badgeStatus"><c:out value="${r.status}"/></span></td>
                <td>
                    <c:if test="${r.status == 'PENDING_APPROVAL'}"><a href="${pageContext.request.contextPath}/revivalApproval.do?revivalId=${r.revivalId}">Review/Approve</a></c:if>
                    <c:if test="${r.status == 'APPROVED'}"><a href="${pageContext.request.contextPath}/revivalReceipt.do?revivalId=${r.revivalId}">Collect Revival Payment</a></c:if>
                </td>
            </tr>
        </c:forEach>
    </table>
</fieldset>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
