<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<div class="breadcrumb"><a href="${pageContext.request.contextPath}/home.do">Home</a> &gt; Policy &gt; Status History</div>
<h1 class="pageTitle">Policy Status Audit History: <c:out value="${policy.policyNo}"/></h1>

<div class="tabBar">
    <a href="${pageContext.request.contextPath}/policyDetails.do?policyId=${policy.policyId}">Summary</a>
    <a href="${pageContext.request.contextPath}/policySchedule.do?policyId=${policy.policyId}">Premium Schedule</a>
    <a class="activeTab" href="${pageContext.request.contextPath}/policyStatusHistory.do?policyId=${policy.policyId}">Status History</a>
    <a href="${pageContext.request.contextPath}/policyDocumentPrint.do?policyId=${policy.policyId}">Printable Policy Particulars</a>
</div>

<table class="dataTable">
    <tr><th>Old Status</th><th>New Status</th><th>Reason</th><th>Txn / Batch Ref</th><th>Changed By</th><th>Changed At</th></tr>
    <c:choose>
        <c:when test="${empty statusHistory}"><tr><td colspan="6">No status history rows found.</td></tr></c:when>
        <c:otherwise>
            <c:forEach items="${statusHistory}" var="sh">
                <tr>
                    <td><c:out value="${sh.oldStatus}"/></td>
                    <td><strong><c:out value="${sh.newStatus}"/></strong></td>
                    <td><c:out value="${sh.changeReason}"/></td>
                    <td><c:out value="${sh.refTxnNo}"/></td>
                    <td><c:out value="${sh.changedBy}"/></td>
                    <td><c:out value="${sh.changedAt}"/></td>
                </tr>
            </c:forEach>
        </c:otherwise>
    </c:choose>
</table>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
