<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<div class="breadcrumb"><a href="${pageContext.request.contextPath}/home.do">Home</a> &gt; Benefits &gt; Maturity Settlement</div>
<h1 class="pageTitle">Maturity Payout Settlement</h1>

<c:if test="${not empty maturityCase}">
    <fieldset>
        <legend>Approved Maturity Case: <c:out value="${maturityCase.maturityRefNo}"/></legend>
        <table class="formTable">
            <tr>
                <td class="labelCell">Policy No:</td><td class="fieldCell"><c:out value="${maturityCase.policyNo}"/></td>
                <td class="labelCell">Net Payable:</td><td class="fieldCell"><strong><c:out value="${maturityCase.formattedNetBenefit}"/></strong></td>
            </tr>
        </table>
        <c:if test="${maturityCase.status == 'APPROVED'}">
            <html:form action="/maturitySettlement" method="post">
                <html:hidden property="maturityId"/>
                <div class="buttonBar">
                    <html:submit value="Post Maturity Settlement &amp; Mark MATURED" onclick="return confirmAction('Settle maturity and mark policy MATURED?');"/>
                </div>
            </html:form>
        </c:if>
    </fieldset>
</c:if>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
