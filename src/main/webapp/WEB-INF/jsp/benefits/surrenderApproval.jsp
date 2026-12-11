<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<div class="breadcrumb"><a href="${pageContext.request.contextPath}/home.do">Home</a> &gt; Benefits &gt; Surrender Approval</div>
<h1 class="pageTitle">Surrender Authorization (Branch Manager)</h1>

<fieldset>
    <legend>Surrenders Pending Approval</legend>
    <table class="dataTable">
        <tr><th>Ref No</th><th>Policy No</th><th>Customer</th><th>Net Surrender Value</th><th>Action</th></tr>
        <c:choose>
            <c:when test="${empty pendingSurrenders}"><tr><td colspan="5">No pending surrender approvals.</td></tr></c:when>
            <c:otherwise>
                <c:forEach items="${pendingSurrenders}" var="s">
                    <tr>
                        <td><strong><c:out value="${s.surrenderRefNo}"/></strong></td>
                        <td><c:out value="${s.policyNo}"/></td>
                        <td><c:out value="${s.customerName}"/></td>
                        <td class="num"><c:out value="${s.calculation.formattedNetSurrenderValue}"/></td>
                        <td><a href="${pageContext.request.contextPath}/surrenderApproval.do?surrenderId=${s.surrenderId}">Review</a></td>
                    </tr>
                </c:forEach>
            </c:otherwise>
        </c:choose>
    </table>
</fieldset>

<c:if test="${not empty surrender}">
    <fieldset>
        <legend>Authorize Surrender: <c:out value="${surrender.surrenderRefNo}"/></legend>
        <table class="formTable">
            <tr>
                <td class="labelCell">Policy / Customer:</td><td class="fieldCell"><c:out value="${surrender.policyNo}"/> - <c:out value="${surrender.customerName}"/></td>
                <td class="labelCell">Net Surrender Value:</td><td class="fieldCell"><strong><c:out value="${surrender.calculation.formattedNetSurrenderValue}"/></strong></td>
            </tr>
            <tr>
                <td class="labelCell">GSV / BSV / Deductions:</td>
                <td colspan="3"><c:out value="${surrender.calculation.formattedGuaranteedSurrVal}"/> + <c:out value="${surrender.calculation.formattedBonusSurrVal}"/> - <c:out value="${surrender.calculation.formattedDeductions}"/></td>
            </tr>
        </table>
        <c:if test="${surrender.status == 'PENDING_APPROVAL'}">
            <form action="${pageContext.request.contextPath}/surrenderApproval.do" method="post">
                <input type="hidden" name="surrenderId" value="${surrender.surrenderId}">
                <div class="buttonBar">
                    <button type="submit" name="decision" value="APPROVE" onclick="return confirmAction('Approve surrender ${surrender.surrenderRefNo}?');">Approve Surrender</button>
                    <button type="submit" name="decision" value="REJECT" class="btnDanger" onclick="return confirmAction('Reject surrender ${surrender.surrenderRefNo}?');">Reject</button>
                </div>
            </form>
        </c:if>
    </fieldset>
</c:if>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
