<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<div class="breadcrumb"><a href="${pageContext.request.contextPath}/home.do">Home</a> &gt; Benefits &gt; Maturity Approval</div>
<h1 class="pageTitle">Maturity Benefit Approval (Branch Manager)</h1>

<c:if test="${not empty maturityCase}">
    <fieldset>
        <legend>Case Summary: <c:out value="${maturityCase.maturityRefNo}"/> (<span class="badgeStatus"><c:out value="${maturityCase.status}"/></span>)</legend>
        <table class="formTable">
            <tr>
                <td class="labelCell">Policy / Holder:</td><td class="fieldCell"><c:out value="${maturityCase.policyNo}"/> - <c:out value="${maturityCase.customerName}"/></td>
                <td class="labelCell">Net Maturity Benefit:</td><td class="fieldCell"><strong><c:out value="${maturityCase.formattedNetBenefit}"/></strong></td>
            </tr>
            <tr>
                <td class="labelCell">Discharge Received:</td><td class="fieldCell"><c:out value="${maturityCase.dischargeDocReceived ? 'YES' : 'NO'}"/></td>
                <td class="labelCell">Identity Verified:</td><td class="fieldCell"><c:out value="${maturityCase.identityVerified ? 'YES' : 'NO'}"/></td>
            </tr>
        </table>
        <c:if test="${maturityCase.status == 'CALCULATED'}">
            <html:form action="/maturityApproval" method="post">
                <html:hidden property="maturityId"/>
                <div class="buttonBar">
                    <html:submit value="Approve Maturity Benefit" onclick="return confirmAction('Approve maturity benefit of ${maturityCase.formattedNetBenefit}?');"/>
                </div>
            </html:form>
        </c:if>
    </fieldset>
</c:if>
<div class="buttonBar">
    <input type="button" value="Back to Maturity List" class="btnSecondary" onclick="window.location='${pageContext.request.contextPath}/maturityDueList.do';">
</div>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
