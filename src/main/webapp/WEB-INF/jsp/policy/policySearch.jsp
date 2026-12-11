<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<div class="breadcrumb"><a href="${pageContext.request.contextPath}/home.do">Home</a> &gt; Policy &gt; Search Policy</div>
<h1 class="pageTitle">Policy Search</h1>

<html:form action="/policySearch" method="get">
    <fieldset>
        <legend>Search Criteria</legend>
        <table class="formTable">
            <tr>
                <td class="labelCell">Policy No:</td>
                <td class="fieldCell"><html:text property="policyNo"/></td>
                <td class="labelCell">Policyholder Name:</td>
                <td class="fieldCell"><html:text property="customerName"/></td>
            </tr>
            <tr>
                <td class="labelCell">Policy Status:</td>
                <td class="fieldCell">
                    <html:select property="status">
                        <html:option value="">-- All --</html:option>
                        <html:option value="IN_FORCE">IN_FORCE</html:option>
                        <html:option value="PREMIUM_DUE">PREMIUM_DUE</html:option>
                        <html:option value="GRACE_PERIOD">GRACE_PERIOD</html:option>
                        <html:option value="LAPSED">LAPSED</html:option>
                        <html:option value="REVIVAL_PENDING">REVIVAL_PENDING</html:option>
                        <html:option value="PAID_UP">PAID_UP</html:option>
                        <html:option value="SURRENDERED">SURRENDERED</html:option>
                        <html:option value="MATURED">MATURED</html:option>
                        <html:option value="CLAIM_PENDING">CLAIM_PENDING</html:option>
                        <html:option value="CLAIM_SETTLED">CLAIM_SETTLED</html:option>
                    </html:select>
                </td>
                <td></td><td></td>
            </tr>
        </table>
        <div class="buttonBar">
            <html:submit value="Search"/>
            <input type="button" value="Clear" class="btnSecondary" onclick="window.location='${pageContext.request.contextPath}/policySearch.do';">
        </div>
    </fieldset>
</html:form>

<table class="dataTable">
    <tr>
        <th>Policy No</th>
        <th>Policyholder</th>
        <th>Product</th>
        <th>Sum Assured</th>
        <th>Modal Prem</th>
        <th>Commencement</th>
        <th>Maturity</th>
        <th>Status</th>
        <th>Actions</th>
    </tr>
    <c:choose>
        <c:when test="${empty resultPage.items}"><tr><td colspan="9">No records found.</td></tr></c:when>
        <c:otherwise>
            <c:forEach items="${resultPage.items}" var="p">
                <tr>
                    <td><strong><c:out value="${p.policyNo}"/></strong></td>
                    <td><c:out value="${p.customerName}"/></td>
                    <td><c:out value="${p.productCode}"/></td>
                    <td class="num"><c:out value="${p.formattedSumAssured}"/></td>
                    <td class="num"><c:out value="${p.formattedModalPremium}"/></td>
                    <td><c:out value="${p.formattedCommencementDate}"/></td>
                    <td><c:out value="${p.formattedMaturityDate}"/></td>
                    <td><span class="badgeStatus"><c:out value="${p.status}"/></span></td>
                    <td>
                        <a href="${pageContext.request.contextPath}/policyDetails.do?policyId=${p.policyId}">Details</a> |
                        <a href="${pageContext.request.contextPath}/policySchedule.do?policyId=${p.policyId}">Schedule</a>
                    </td>
                </tr>
            </c:forEach>
        </c:otherwise>
    </c:choose>
</table>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
