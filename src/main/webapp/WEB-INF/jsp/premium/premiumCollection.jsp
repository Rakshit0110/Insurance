<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<div class="breadcrumb"><a href="${pageContext.request.contextPath}/home.do">Home</a> &gt; Premium &gt; Collect Premium</div>
<h1 class="pageTitle">Branch Counter Premium Collection</h1>
<p class="instructionText">Enter a Policy Number and click Lookup Policy to view open due installments before posting payment.</p>

<form action="${pageContext.request.contextPath}/premiumCollection.do" method="get">
    <input type="hidden" name="cmd" value="lookup">
    <fieldset>
        <legend>Step 1: Locate Policy</legend>
        <table class="formTable">
            <tr>
                <td class="labelCell"><span class="reqMark">*</span> Policy No:</td>
                <td class="fieldCell"><input type="text" name="policyNo" value="<c:out value='${premiumForm.policyNo}'/>"></td>
                <td colspan="2"><input type="submit" value="Lookup Policy"></td>
            </tr>
        </table>
    </fieldset>
</form>

<c:if test="${not empty policy}">
    <fieldset>
        <legend>Policy &amp; Open Installments: <c:out value="${policy.policyNo}"/> (<span class="badgeStatus"><c:out value="${policy.status}"/></span>)</legend>
        <table class="formTable">
            <tr>
                <td class="labelCell">Policyholder:</td>
                <td class="fieldCell"><c:out value="${policy.customerName}"/></td>
                <td class="labelCell">Modal Premium:</td>
                <td class="fieldCell"><strong><c:out value="${policy.formattedModalPremium}"/></strong></td>
            </tr>
        </table>
        <table class="dataTable">
            <tr><th>Inst #</th><th>Due Date</th><th>Total Due</th><th>Balance Due</th><th>Status</th></tr>
            <c:forEach items="${schedule}" var="s">
                <c:if test="${s.status != 'PAID'}">
                    <tr>
                        <td><c:out value="${s.installmentNo}"/></td>
                        <td><c:out value="${s.formattedDueDate}"/></td>
                        <td class="num"><c:out value="${s.formattedTotalDue}"/></td>
                        <td class="num"><strong><c:out value="${s.formattedBalanceDue}"/></strong></td>
                        <td><span class="badgeStatus"><c:out value="${s.status}"/></span></td>
                    </tr>
                </c:if>
            </c:forEach>
        </table>
    </fieldset>

    <html:form action="/premiumCollection" method="post">
        <html:hidden property="policyNo"/>
        <html:hidden property="idempotencyKey"/>
        <fieldset>
            <legend>Step 2: Record Payment</legend>
            <table class="formTable">
                <tr>
                    <td class="labelCell"><span class="reqMark">*</span> Collection Date:</td>
                    <td class="fieldCell"><html:text property="collectionDate"/> (dd-MMM-yyyy)</td>
                    <td class="labelCell"><span class="reqMark">*</span> Amount Received (INR):</td>
                    <td class="fieldCell"><html:text property="amountReceived"/></td>
                </tr>
                <tr>
                    <td class="labelCell"><span class="reqMark">*</span> Payment Mode:</td>
                    <td class="fieldCell">
                        <html:select property="paymentMode" onchange="toggleChequeFields(this);">
                            <html:option value="CASH">CASH</html:option>
                            <html:option value="CHEQUE">CHEQUE</html:option>
                            <html:option value="DEMAND_DRAFT">DEMAND_DRAFT</html:option>
                        </html:select>
                    </td>
                    <td class="labelCell">Instrument No / Bank:</td>
                    <td class="fieldCell" id="instrumentRow">
                        <html:text property="instrumentNo" style="width:90px;"/>
                        <html:text property="bankName" style="width:95px;"/>
                    </td>
                </tr>
            </table>
            <div class="buttonBar">
                <html:submit value="Post Collection &amp; Generate Receipt" onclick="return confirmAction('Post premium collection for ${policy.policyNo}?');"/>
                <input type="button" value="Cancel" class="btnSecondary" onclick="window.location='${pageContext.request.contextPath}/home.do';">
            </div>
        </fieldset>
    </html:form>
</c:if>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
