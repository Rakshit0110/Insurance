<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<div class="breadcrumb"><a href="${pageContext.request.contextPath}/home.do">Home</a> &gt; Premium &gt; Receipt Reversal</div>
<h1 class="pageTitle">Authorized Premium Receipt Reversal</h1>
<p class="instructionText">Posted receipts are never deleted. Authorized Branch Managers may post a compensating reversal entry with an audit reason.</p>

<c:if test="${not empty receipt}">
    <fieldset>
        <legend>Receipt Under Reversal: <c:out value="${receipt.receiptNo}"/></legend>
        <table class="formTable">
            <tr>
                <td class="labelCell">Policy No:</td><td class="fieldCell"><c:out value="${receipt.policyNo}"/></td>
                <td class="labelCell">Amount:</td><td class="fieldCell"><strong><c:out value="${receipt.formattedAmountReceived}"/></strong></td>
            </tr>
            <tr>
                <td class="labelCell">Collection Date / Mode:</td><td class="fieldCell"><c:out value="${receipt.formattedCollectionDate}"/> / <c:out value="${receipt.paymentMode}"/></td>
                <td class="labelCell">Current Status:</td><td class="fieldCell"><span class="badgeStatus"><c:out value="${receipt.status}"/></span></td>
            </tr>
        </table>
    </fieldset>

    <c:if test="${receipt.status == 'POSTED'}">
        <html:form action="/premiumReversal" method="post">
            <html:hidden property="receiptId"/>
            <fieldset>
                <legend>Reversal Authorization</legend>
                <table class="formTable">
                    <tr>
                        <td class="labelCell"><span class="reqMark">*</span> Reversal Reason:</td>
                        <td colspan="3"><html:textarea property="reversalReason" rows="3"/></td>
                    </tr>
                </table>
                <div class="buttonBar">
                    <html:submit value="Authorize &amp; Post Reversal" styleClass="btnDanger" onclick="return confirmAction('Confirm reversal of receipt ${receipt.receiptNo}?');"/>
                    <input type="button" value="Back" class="btnSecondary" onclick="window.location='${pageContext.request.contextPath}/premiumHistory.do?policyNo=${receipt.policyNo}';">
                </div>
            </fieldset>
        </html:form>
    </c:if>
</c:if>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
