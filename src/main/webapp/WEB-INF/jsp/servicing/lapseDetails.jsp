<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<div class="breadcrumb"><a href="${pageContext.request.contextPath}/home.do">Home</a> &gt; <a href="${pageContext.request.contextPath}/lapseWorklist.do">Lapse Worklist</a> &gt; Lapse Details</div>
<h1 class="pageTitle">Lapse Particulars: <c:out value="${policy.policyNo}"/> (<span class="badgeStatus"><c:out value="${policy.status}"/></span>)</h1>

<fieldset>
    <legend>Policy &amp; Lapse Information</legend>
    <table class="formTable">
        <tr>
            <td class="labelCell">Policyholder:</td><td class="fieldCell"><c:out value="${policy.customerName}"/></td>
            <td class="labelCell">Lapse Date:</td><td class="fieldCell"><c:out value="${policy.formattedLapseDate}"/></td>
        </tr>
        <tr>
            <td class="labelCell">Lapse Reason:</td><td colspan="3"><c:out value="${policy.lapseReason}"/></td>
        </tr>
    </table>
    <div class="buttonBar">
        <c:if test="${policy.status == 'LAPSED'}">
            <input type="button" value="Calculate Revival Quotation" onclick="window.location='${pageContext.request.contextPath}/revivalCalculation.do?policyNo=${policy.policyNo}';">
        </c:if>
        <input type="button" value="Back to Worklist" class="btnSecondary" onclick="window.location='${pageContext.request.contextPath}/lapseWorklist.do';">
    </div>
</fieldset>

<fieldset>
    <legend>Unpaid / Overdue Schedule Installments</legend>
    <table class="dataTable">
        <tr><th>Inst #</th><th>Due Date</th><th>Total Due</th><th>Balance Due</th><th>Status</th></tr>
        <c:forEach items="${schedule}" var="s">
            <c:if test="${s.status != 'PAID'}">
                <tr>
                    <td><c:out value="${s.installmentNo}"/></td>
                    <td><c:out value="${s.formattedDueDate}"/></td>
                    <td class="num"><c:out value="${s.formattedTotalDue}"/></td>
                    <td class="num"><c:out value="${s.formattedBalanceDue}"/></td>
                    <td><span class="badgeStatus"><c:out value="${s.status}"/></span></td>
                </tr>
            </c:if>
        </c:forEach>
    </table>
</fieldset>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
