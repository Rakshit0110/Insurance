<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<div class="breadcrumb"><a href="${pageContext.request.contextPath}/home.do">Home</a> &gt; Policy Servicing &gt; Lapse Worklist</div>
<h1 class="pageTitle">Grace Period &amp; Lapsed Policies Worklist</h1>

<html:form action="/lapseWorklist" method="get">
    <fieldset>
        <legend>Filter by Status</legend>
        <table class="formTable">
            <tr>
                <td class="labelCell">Policy Status:</td>
                <td class="fieldCell">
                    <html:select property="statusFilter">
                        <html:option value="">-- All (PREMIUM_DUE / GRACE_PERIOD / LAPSED / REVIVAL_PENDING) --</html:option>
                        <html:option value="PREMIUM_DUE">PREMIUM_DUE</html:option>
                        <html:option value="GRACE_PERIOD">GRACE_PERIOD</html:option>
                        <html:option value="LAPSED">LAPSED</html:option>
                        <html:option value="REVIVAL_PENDING">REVIVAL_PENDING</html:option>
                    </html:select>
                </td>
                <td colspan="2"><html:submit value="Filter"/></td>
            </tr>
        </table>
    </fieldset>
</html:form>

<table class="dataTable">
    <tr><th>Policy No</th><th>Policyholder</th><th>Mode</th><th>Next Due Date</th><th>Lapse Date</th><th>Status</th><th>Reason</th><th>Actions</th></tr>
    <c:choose>
        <c:when test="${empty policies}"><tr><td colspan="8">No policies in grace or lapsed state.</td></tr></c:when>
        <c:otherwise>
            <c:forEach items="${policies}" var="p">
                <tr>
                    <td><strong><c:out value="${p.policyNo}"/></strong></td>
                    <td><c:out value="${p.customerName}"/></td>
                    <td><c:out value="${p.premiumFrequency}"/></td>
                    <td><c:out value="${p.formattedNextDueDate}"/></td>
                    <td><c:out value="${p.formattedLapseDate}"/></td>
                    <td><span class="badgeStatus"><c:out value="${p.status}"/></span></td>
                    <td><c:out value="${p.lapseReason}"/></td>
                    <td>
                        <a href="${pageContext.request.contextPath}/lapseDetails.do?policyId=${p.policyId}">Details</a>
                        <c:if test="${p.status == 'LAPSED'}">
                            | <a href="${pageContext.request.contextPath}/revivalApplication.do?policyNo=${p.policyNo}">Revive</a>
                        </c:if>
                    </td>
                </tr>
            </c:forEach>
        </c:otherwise>
    </c:choose>
</table>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
