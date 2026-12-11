<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<div class="breadcrumb"><a href="${pageContext.request.contextPath}/home.do">Home</a> &gt; Benefits &gt; Surrender Request</div>
<h1 class="pageTitle">Policy Surrender Request &amp; Quotation</h1>

<html:form action="/surrenderRequest" method="post">
    <fieldset>
        <legend>Register Surrender Quotation Request</legend>
        <table class="formTable">
            <tr>
                <td class="labelCell"><span class="reqMark">*</span> Policy No:</td>
                <td class="fieldCell"><html:text property="policyNo"/></td>
                <td class="labelCell"><span class="reqMark">*</span> Reason:</td>
                <td class="fieldCell"><html:text property="surrenderReason"/></td>
            </tr>
        </table>
        <div class="buttonBar">
            <html:submit value="Check Eligibility &amp; Calculate Quotation"/>
            <input type="button" value="Approval Queue" class="btnSecondary" onclick="window.location='${pageContext.request.contextPath}/surrenderApproval.do';">
        </div>
    </fieldset>
</html:form>

<fieldset>
    <legend>Surrender Requests</legend>
    <table class="dataTable">
        <tr><th>Ref No</th><th>Policy No</th><th>Customer</th><th>Request Date</th><th>Net Surrender Value</th><th>Status</th><th>Action</th></tr>
        <c:forEach items="${surrenders}" var="s">
            <tr>
                <td><strong><c:out value="${s.surrenderRefNo}"/></strong></td>
                <td><c:out value="${s.policyNo}"/></td>
                <td><c:out value="${s.customerName}"/></td>
                <td><c:out value="${s.formattedRequestDate}"/></td>
                <td class="num"><c:out value="${s.calculation != null ? s.calculation.formattedNetSurrenderValue : 'N/A'}"/></td>
                <td><span class="badgeStatus"><c:out value="${s.status}"/></span></td>
                <td>
                    <a href="${pageContext.request.contextPath}/surrenderQuotation.do?surrenderId=${s.surrenderId}">Quote</a>
                    <c:if test="${s.status == 'PENDING_APPROVAL'}"> | <a href="${pageContext.request.contextPath}/surrenderApproval.do?surrenderId=${s.surrenderId}">Approve</a></c:if>
                    <c:if test="${s.status == 'APPROVED'}"> | <a href="${pageContext.request.contextPath}/surrenderSettlement.do?surrenderId=${s.surrenderId}">Settle</a></c:if>
                </td>
            </tr>
        </c:forEach>
    </table>
</fieldset>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
