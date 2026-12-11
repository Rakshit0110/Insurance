<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<div class="breadcrumb"><a href="${pageContext.request.contextPath}/home.do">Home</a> &gt; Benefits &gt; Maturity Due List</div>
<h1 class="pageTitle">Maturity Due Cases</h1>
<p class="instructionText">Policies approaching or past maturity date are identified by the Maturity Due Batch (<code>MATURITY_DUE_BATCH</code>).</p>

<table class="dataTable">
    <tr><th>Maturity Ref</th><th>Policy No</th><th>Policyholder</th><th>Maturity Date</th><th>Net Benefit</th><th>Discharge?</th><th>ID Verified?</th><th>Status</th><th>Action</th></tr>
    <c:choose>
        <c:when test="${empty maturityCases}"><tr><td colspan="9">No maturity cases registered yet. Run MATURITY_DUE_BATCH in Administration &rarr; Batch Operations.</td></tr></c:when>
        <c:otherwise>
            <c:forEach items="${maturityCases}" var="m">
                <tr>
                    <td><strong><c:out value="${m.maturityRefNo}"/></strong></td>
                    <td><c:out value="${m.policyNo}"/></td>
                    <td><c:out value="${m.customerName}"/></td>
                    <td><c:out value="${m.formattedMaturityDate}"/></td>
                    <td class="num"><c:out value="${m.formattedNetBenefit}"/></td>
                    <td><c:out value="${m.dischargeDocReceived ? 'YES' : 'NO'}"/></td>
                    <td><c:out value="${m.identityVerified ? 'YES' : 'NO'}"/></td>
                    <td><span class="badgeStatus"><c:out value="${m.status}"/></span></td>
                    <td>
                        <a href="${pageContext.request.contextPath}/maturityCalculation.do?maturityId=${m.maturityId}">Calculate/Verify</a>
                        <c:if test="${m.status == 'CALCULATED'}"> | <a href="${pageContext.request.contextPath}/maturityApproval.do?maturityId=${m.maturityId}">Approve</a></c:if>
                        <c:if test="${m.status == 'APPROVED'}"> | <a href="${pageContext.request.contextPath}/maturitySettlement.do?maturityId=${m.maturityId}">Settle</a></c:if>
                        <c:if test="${m.status == 'SETTLED'}"> | <a href="${pageContext.request.contextPath}/maturityDischarge.do?maturityId=${m.maturityId}">Discharge</a></c:if>
                    </td>
                </tr>
            </c:forEach>
        </c:otherwise>
    </c:choose>
</table>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
