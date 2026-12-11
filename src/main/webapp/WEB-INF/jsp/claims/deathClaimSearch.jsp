<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<div class="breadcrumb"><a href="${pageContext.request.contextPath}/home.do">Home</a> &gt; Claims &gt; Claims Worklist</div>
<h1 class="pageTitle">Death Claims Search &amp; Worklist</h1>

<html:form action="/deathClaimSearch" method="get">
    <fieldset>
        <legend>Search Criteria</legend>
        <table class="formTable">
            <tr>
                <td class="labelCell">Claim No:</td><td class="fieldCell"><html:text property="claimNo"/></td>
                <td class="labelCell">Policy No:</td><td class="fieldCell"><html:text property="policyNo"/></td>
            </tr>
            <tr>
                <td class="labelCell">Status:</td>
                <td class="fieldCell">
                    <html:select property="statusFilter">
                        <html:option value="">-- All --</html:option>
                        <html:option value="INTIMATED">INTIMATED</html:option>
                        <html:option value="UNDER_ASSESSMENT">UNDER_ASSESSMENT</html:option>
                        <html:option value="INFO_REQUIRED">INFO_REQUIRED</html:option>
                        <html:option value="APPROVED">APPROVED</html:option>
                        <html:option value="REJECTED">REJECTED</html:option>
                        <html:option value="SETTLED">SETTLED</html:option>
                    </html:select>
                </td>
                <td colspan="2"><html:submit value="Search"/></td>
            </tr>
        </table>
    </fieldset>
</html:form>

<table class="dataTable">
    <tr><th>Claim No</th><th>Policy No</th><th>Life Assured</th><th>Claimant</th><th>Date of Death</th><th>Provisional</th><th>Status</th><th>Actions</th></tr>
    <c:choose>
        <c:when test="${empty claims}"><tr><td colspan="8">No claims found.</td></tr></c:when>
        <c:otherwise>
            <c:forEach items="${claims}" var="c">
                <tr>
                    <td><strong><c:out value="${c.claimNo}"/></strong></td>
                    <td><c:out value="${c.policyNo}"/></td>
                    <td><c:out value="${c.customerName}"/></td>
                    <td><c:out value="${c.claimantName}"/> (<c:out value="${c.claimantRelation}"/>)</td>
                    <td><c:out value="${c.formattedDateOfDeath}"/></td>
                    <td class="num"><c:out value="${c.formattedProvisionalBenefit}"/></td>
                    <td><span class="badgeStatus"><c:out value="${c.status}"/></span></td>
                    <td>
                        <a href="${pageContext.request.contextPath}/deathClaimDocuments.do?claimId=${c.claimId}">Docs</a> |
                        <a href="${pageContext.request.contextPath}/deathClaimAssessment.do?claimId=${c.claimId}">Assess</a> |
                        <a href="${pageContext.request.contextPath}/deathClaimApproval.do?claimId=${c.claimId}">Approve</a> |
                        <a href="${pageContext.request.contextPath}/claimHistory.do?claimId=${c.claimId}">History</a>
                    </td>
                </tr>
            </c:forEach>
        </c:otherwise>
    </c:choose>
</table>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
