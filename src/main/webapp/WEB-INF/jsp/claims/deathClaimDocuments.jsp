<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<div class="breadcrumb"><a href="${pageContext.request.contextPath}/home.do">Home</a> &gt; Claims &gt; Claim Documents</div>
<h1 class="pageTitle">Claim Documents Verification: <c:out value="${claim.claimNo}"/> (<span class="badgeStatus"><c:out value="${claim.status}"/></span>)</h1>

<div class="tabBar">
    <a class="activeTab" href="${pageContext.request.contextPath}/deathClaimDocuments.do?claimId=${claim.claimId}">Documents</a>
    <a href="${pageContext.request.contextPath}/deathClaimAssessment.do?claimId=${claim.claimId}">Assessment</a>
    <a href="${pageContext.request.contextPath}/deathClaimApproval.do?claimId=${claim.claimId}">Approval</a>
    <a href="${pageContext.request.contextPath}/deathClaimSettlement.do?claimId=${claim.claimId}">Settlement</a>
    <a href="${pageContext.request.contextPath}/claimHistory.do?claimId=${claim.claimId}">History</a>
</div>

<form action="${pageContext.request.contextPath}/deathClaimDocuments.do" method="post">
    <input type="hidden" name="claimId" value="${claim.claimId}">
    <fieldset>
        <legend>Required Claim Documents</legend>
        <table class="dataTable">
            <tr><th>Code</th><th>Document Name</th><th>Mandatory</th><th>Received</th><th>Reference No</th><th>Verified By</th></tr>
            <c:forEach items="${documents}" var="d">
                <tr>
                    <td><c:out value="${d.docCode}"/></td>
                    <td><c:out value="${d.docName}"/></td>
                    <td><c:out value="${d.mandatory ? 'YES' : 'Optional'}"/></td>
                    <td><input type="checkbox" name="rec_${d.claimDocId}" <c:if test="${d.received}">checked="checked"</c:if> /></td>
                    <td><input type="text" name="ref_${d.claimDocId}" value="<c:out value='${d.referenceNo}'/>"></td>
                    <td><c:out value="${d.verifiedBy}"/></td>
                </tr>
            </c:forEach>
        </table>
        <div class="buttonBar">
            <input type="submit" value="Save Claim Documents">
            <input type="button" value="Proceed to Assessment" onclick="window.location='${pageContext.request.contextPath}/deathClaimAssessment.do?claimId=${claim.claimId}';">
        </div>
    </fieldset>
</form>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
