<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<div class="breadcrumb"><a href="${pageContext.request.contextPath}/home.do">Home</a> &gt; Policy &gt; Premium Schedule</div>
<h1 class="pageTitle">Premium Schedule: <c:out value="${policy.policyNo}"/> (<c:out value="${policy.customerName}"/>)</h1>

<div class="tabBar">
    <a href="${pageContext.request.contextPath}/policyDetails.do?policyId=${policy.policyId}">Summary</a>
    <a class="activeTab" href="${pageContext.request.contextPath}/policySchedule.do?policyId=${policy.policyId}">Premium Schedule</a>
    <a href="${pageContext.request.contextPath}/policyStatusHistory.do?policyId=${policy.policyId}">Status History</a>
    <a href="${pageContext.request.contextPath}/policyDocumentPrint.do?policyId=${policy.policyId}">Printable Policy Particulars</a>
</div>

<table class="dataTable">
    <tr>
        <th>Inst #</th>
        <th>Due Date</th>
        <th>Total Due</th>
        <th>Amount Paid</th>
        <th>Balance Due</th>
        <th>Status</th>
        <th>Paid Date</th>
    </tr>
    <c:forEach items="${schedule}" var="s">
        <tr>
            <td><c:out value="${s.installmentNo}"/></td>
            <td><c:out value="${s.formattedDueDate}"/></td>
            <td class="num"><c:out value="${s.formattedTotalDue}"/></td>
            <td class="num"><c:out value="${s.formattedAmountPaid}"/></td>
            <td class="num"><c:out value="${s.formattedBalanceDue}"/></td>
            <td><span class="badgeStatus"><c:out value="${s.status}"/></span></td>
            <td><c:out value="${s.formattedPaidDate}"/></td>
        </tr>
    </c:forEach>
</table>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
