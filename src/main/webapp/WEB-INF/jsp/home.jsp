<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<div class="breadcrumb">Home</div>
<h1 class="pageTitle">Branch Operations Home</h1>
<p class="instructionText">
    Welcome, <strong><c:out value="${sessionScope.LIPAS_USER_SESSION.fullName}"/></strong>
    (<c:out value="${sessionScope.LIPAS_USER_SESSION.roleName}"/> &mdash; <c:out value="${sessionScope.LIPAS_USER_SESSION.branchName}"/>).
    Current Business Date: <strong><c:out value="${businessDateDisplay}"/></strong>.
</p>

<table class="summaryStrip">
    <tr>
        <td>
            <div class="metricLabel">Pending Proposals</div>
            <div class="metricVal"><c:out value="${summary.pendingProposals}"/></div>
        </td>
        <td>
            <div class="metricLabel">Awaiting Policy Issue</div>
            <div class="metricVal"><c:out value="${summary.policiesAwaitingIssue}"/></div>
        </td>
        <td>
            <div class="metricLabel">Collected Today (<c:out value="${summary.receiptsIssuedToday}"/> rcpts)</div>
            <div class="metricVal"><c:out value="${summary.formattedPremiumsCollectedToday}"/></div>
        </td>
        <td>
            <div class="metricLabel">Claims Awaiting Action</div>
            <div class="metricVal"><c:out value="${summary.claimsAwaitingAction}"/></div>
        </td>
    </tr>
</table>

<fieldset>
    <legend>Role Quick Links</legend>
    <table class="formTable">
        <tr>
            <td>
                <a href="${pageContext.request.contextPath}/customerSearch.do">Customer Search</a> |
                <a href="${pageContext.request.contextPath}/proposalSearch.do">Proposal Search</a> |
                <a href="${pageContext.request.contextPath}/policySearch.do">Policy Search</a> |
                <a href="${pageContext.request.contextPath}/premiumQuote.do">Premium Quote</a> |
                <a href="${pageContext.request.contextPath}/lapseWorklist.do">Lapse Worklist</a> (<c:out value="${summary.lapsedPoliciesCount}"/>) |
                <a href="${pageContext.request.contextPath}/maturityDueList.do">Maturity Due</a> (<c:out value="${summary.maturityDueCount}"/>)
            </td>
        </tr>
    </table>
</fieldset>

<fieldset>
    <legend>Assigned Work Queue (<c:out value="${sessionScope.LIPAS_USER_SESSION.roleName}"/>)</legend>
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
                <tr><td colspan="6">No pending items in your work queue.</td></tr>
            </c:when>
            <c:otherwise>
                <c:forEach items="${workQueueItems}" var="item">
                    <tr>
                        <td><c:out value="${item.module}"/></td>
                        <td><strong><c:out value="${item.referenceNo}"/></strong></td>
                        <td><c:out value="${item.title}"/></td>
                        <td><span class="badgeStatus"><c:out value="${item.status}"/></span></td>
                        <td><c:out value="${item.dueOrDate}"/></td>
                        <td><a href="${pageContext.request.contextPath}${item.actionUrl}">Open</a></td>
                    </tr>
                </c:forEach>
            </c:otherwise>
        </c:choose>
    </table>
</fieldset>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
