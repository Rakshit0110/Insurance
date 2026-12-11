<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<div class="breadcrumb"><a href="${pageContext.request.contextPath}/home.do">Home</a> &gt; Work Queue</div>
<h1 class="pageTitle">Employee Work Queue</h1>
<p class="instructionText">Pending operational tasks assigned to role <strong><c:out value="${sessionScope.LIPAS_USER_SESSION.roleName}"/></strong> as of <c:out value="${businessDateDisplay}"/>.</p>

<table class="dataTable">
    <tr>
        <th>Module</th>
        <th>Reference No</th>
        <th>Particulars</th>
        <th>Status</th>
        <th>Date</th>
        <th>Action</th>
    </tr>
    <c:choose>
        <c:when test="${empty workQueueItems}">
            <tr><td colspan="6">No records found in work queue.</td></tr>
        </c:when>
        <c:otherwise>
            <c:forEach items="${workQueueItems}" var="item">
                <tr>
                    <td><c:out value="${item.module}"/></td>
                    <td><strong><c:out value="${item.referenceNo}"/></strong></td>
                    <td><c:out value="${item.title}"/></td>
                    <td><span class="badgeStatus"><c:out value="${item.status}"/></span></td>
                    <td><c:out value="${item.dueOrDate}"/></td>
                    <td><a href="${pageContext.request.contextPath}${item.actionUrl}">Process</a></td>
                </tr>
            </c:forEach>
        </c:otherwise>
    </c:choose>
</table>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
