<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<div class="breadcrumb"><a href="${pageContext.request.contextPath}/home.do">Home</a> &gt; Benefits &gt; Surrender Settlement</div>
<h1 class="pageTitle">Surrender Payout Settlement</h1>

<c:if test="${not empty surrender}">
    <fieldset>
        <legend>Approved Surrender: <c:out value="${surrender.surrenderRefNo}"/> (<span class="badgeStatus"><c:out value="${surrender.status}"/></span>)</legend>
        <table class="formTable">
            <tr>
                <td class="labelCell">Policy No:</td><td class="fieldCell"><c:out value="${surrender.policyNo}"/></td>
                <td class="labelCell">Net Payable:</td><td class="fieldCell"><strong><c:out value="${surrender.calculation.formattedNetSurrenderValue}"/></strong></td>
            </tr>
        </table>
        <c:if test="${surrender.status == 'APPROVED'}">
            <html:form action="/surrenderSettlement" method="post">
                <html:hidden property="surrenderId"/>
                <div class="buttonBar">
                    <html:submit value="Post Surrender Settlement &amp; Close Policy" onclick="return confirmAction('Settle surrender and mark policy SURRENDERED?');"/>
                </div>
            </html:form>
        </c:if>
    </fieldset>
</c:if>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
