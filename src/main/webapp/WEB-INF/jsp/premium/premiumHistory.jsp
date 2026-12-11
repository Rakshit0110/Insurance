<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<div class="breadcrumb"><a href="${pageContext.request.contextPath}/home.do">Home</a> &gt; Premium &gt; Premium History</div>
<h1 class="pageTitle">Policy Premium Ledger &amp; Receipt History</h1>

<html:form action="/premiumHistory" method="get">
    <fieldset>
        <legend>Lookup Policy</legend>
        <table class="formTable">
            <tr>
                <td class="labelCell">Policy No:</td>
                <td class="fieldCell"><html:text property="policyNo"/></td>
                <td colspan="2"><html:submit value="View History"/></td>
            </tr>
        </table>
    </fieldset>
</html:form>

<c:if test="${not empty policy}">
    <fieldset>
        <legend>Posted Receipts for <c:out value="${policy.policyNo}"/> (<c:out value="${policy.customerName}"/>)</legend>
        <table class="dataTable">
            <tr><th>Receipt No</th><th>Txn Ref</th><th>Date</th><th>Mode</th><th>Type</th><th>Amount</th><th>Status</th><th>Collected By</th><th>Actions</th></tr>
            <c:choose>
                <c:when test="${empty receipts}"><tr><td colspan="9">No receipts recorded.</td></tr></c:when>
                <c:otherwise>
                    <c:forEach items="${receipts}" var="r">
                        <tr>
                            <td><strong><c:out value="${r.receiptNo}"/></strong></td>
                            <td><c:out value="${r.txnRefNo}"/></td>
                            <td><c:out value="${r.formattedCollectionDate}"/></td>
                            <td><c:out value="${r.paymentMode}"/></td>
                            <td><c:out value="${r.receiptType}"/></td>
                            <td class="num"><c:out value="${r.formattedAmountReceived}"/></td>
                            <td><span class="badgeStatus"><c:out value="${r.status}"/></span></td>
                            <td><c:out value="${r.collectedBy}"/></td>
                            <td>
                                <a href="${pageContext.request.contextPath}/premiumReceipt.do?receiptId=${r.receiptId}">Print</a>
                                <c:if test="${r.status == 'POSTED' && (sessionScope.LIPAS_USER_SESSION.roleCodeString == 'BRANCH_MANAGER' || sessionScope.LIPAS_USER_SESSION.roleCodeString == 'SYS_ADMIN')}">
                                    | <a href="${pageContext.request.contextPath}/premiumReversal.do?receiptId=${r.receiptId}">Reverse</a>
                                </c:if>
                            </td>
                        </tr>
                    </c:forEach>
                </c:otherwise>
            </c:choose>
        </table>
    </fieldset>
</c:if>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
