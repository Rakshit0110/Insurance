<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<div class="breadcrumb"><a href="${pageContext.request.contextPath}/home.do">Home</a> &gt; Underwriting &gt; Queue</div>
<h1 class="pageTitle">Underwriting Work Queue</h1>
<p class="instructionText">Select a submitted or pending proposal to inspect medical/financial declarations and record an underwriting decision.</p>

<fieldset>
    <legend>Submitted Proposals Awaiting Review</legend>
    <table class="dataTable">
        <tr><th>Proposal No</th><th>Proposer</th><th>Product</th><th>Sum Assured</th><th>Entry Age</th><th>Date</th><th>Status</th><th>Action</th></tr>
        <c:choose>
            <c:when test="${empty pendingQueue}"><tr><td colspan="8">No newly submitted proposals.</td></tr></c:when>
            <c:otherwise>
                <c:forEach items="${pendingQueue}" var="p">
                    <tr>
                        <td><strong><c:out value="${p.proposalNo}"/></strong></td>
                        <td><c:out value="${p.customerName}"/></td>
                        <td><c:out value="${p.productCode}"/></td>
                        <td class="num"><c:out value="${p.formattedSumAssured}"/></td>
                        <td><c:out value="${p.entryAge}"/></td>
                        <td><c:out value="${p.formattedProposalDate}"/></td>
                        <td><span class="badgeStatus"><c:out value="${p.status}"/></span></td>
                        <td><a href="${pageContext.request.contextPath}/underwritingReview.do?proposalId=${p.proposalId}">Review</a></td>
                    </tr>
                </c:forEach>
            </c:otherwise>
        </c:choose>
    </table>
</fieldset>

<fieldset>
    <legend>In-Progress / Additional Info Required</legend>
    <table class="dataTable">
        <tr><th>Proposal No</th><th>Proposer</th><th>Sum Assured</th><th>Status</th><th>Remarks</th><th>Action</th></tr>
        <c:forEach items="${underReviewQueue}" var="p">
            <tr>
                <td><strong><c:out value="${p.proposalNo}"/></strong></td>
                <td><c:out value="${p.customerName}"/></td>
                <td class="num"><c:out value="${p.formattedSumAssured}"/></td>
                <td><span class="badgeStatus"><c:out value="${p.status}"/></span></td>
                <td><c:out value="${p.decisionRemarks}"/></td>
                <td><a href="${pageContext.request.contextPath}/underwritingReview.do?proposalId=${p.proposalId}">Review</a></td>
            </tr>
        </c:forEach>
        <c:forEach items="${infoReqQueue}" var="p">
            <tr>
                <td><strong><c:out value="${p.proposalNo}"/></strong></td>
                <td><c:out value="${p.customerName}"/></td>
                <td class="num"><c:out value="${p.formattedSumAssured}"/></td>
                <td><span class="badgeStatus"><c:out value="${p.status}"/></span></td>
                <td><c:out value="${p.decisionRemarks}"/></td>
                <td><a href="${pageContext.request.contextPath}/underwritingReview.do?proposalId=${p.proposalId}">Review</a></td>
            </tr>
        </c:forEach>
    </table>
</fieldset>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
