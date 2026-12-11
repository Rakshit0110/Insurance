<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<div class="breadcrumb"><a href="${pageContext.request.contextPath}/home.do">Home</a> &gt; Policy Servicing &gt; Revival Payment &amp; Receipt</div>
<h1 class="pageTitle">Revival Collection &amp; Policy Restoration</h1>

<c:if test="${not empty revival}">
    <fieldset>
        <legend>Approved Revival Summary: <c:out value="${revival.revivalRefNo}"/> (<span class="badgeStatus"><c:out value="${revival.status}"/></span>)</legend>
        <table class="formTable">
            <tr>
                <td class="labelCell">Policy No:</td><td class="fieldCell"><strong><c:out value="${revival.policyNo}"/></strong></td>
                <td class="labelCell">Policyholder:</td><td class="fieldCell"><c:out value="${revival.customerName}"/></td>
            </tr>
            <tr>
                <td class="labelCell">Overdue Principal:</td><td class="fieldCell"><c:out value="${revival.formattedOverduePremiumAmt}"/></td>
                <td class="labelCell">Total Revival Payable:</td><td class="fieldCell"><strong><c:out value="${revival.formattedTotalRevivalDue}"/></strong></td>
            </tr>
        </table>
    </fieldset>

    <c:if test="${revival.status == 'APPROVED'}">
        <html:form action="/revivalReceipt" method="post">
            <html:hidden property="revivalId"/>
            <html:hidden property="idempotencyKey"/>
            <fieldset>
                <legend>Post Revival Collection</legend>
                <table class="formTable">
                    <tr>
                        <td class="labelCell"><span class="reqMark">*</span> Payment Mode:</td>
                        <td class="fieldCell">
                            <html:select property="paymentMode">
                                <html:option value="CASH">CASH</html:option>
                                <html:option value="CHEQUE">CHEQUE</html:option>
                                <html:option value="DEMAND_DRAFT">DEMAND_DRAFT</html:option>
                            </html:select>
                        </td>
                        <td class="labelCell">Instrument / Bank:</td>
                        <td class="fieldCell"><html:text property="instrumentNo" style="width:90px;"/> <html:text property="bankName" style="width:95px;"/></td>
                    </tr>
                </table>
                <div class="buttonBar">
                    <html:submit value="Collect &amp; Restore Policy to IN_FORCE" onclick="return confirmAction('Confirm revival payment and restore policy?');"/>
                </div>
            </fieldset>
        </html:form>
    </c:if>
</c:if>

<c:if test="${not empty receipt}">
    <fieldset>
        <legend>Revival Receipt Generated: <c:out value="${receipt.receiptNo}"/></legend>
        <p>Policy <strong><c:out value="${receipt.policyNo}"/></strong> has been restored to <strong>IN_FORCE</strong>. Amount collected: <strong><c:out value="${receipt.formattedAmountReceived}"/></strong>.</p>
        <input type="button" value="Print Official Receipt" onclick="window.location='${pageContext.request.contextPath}/premiumReceipt.do?receiptId=${receipt.receiptId}';">
    </fieldset>
</c:if>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
