<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<div class="breadcrumb"><a href="${pageContext.request.contextPath}/home.do">Home</a> &gt; Benefits &gt; Surrender Eligibility</div>
<h1 class="pageTitle">Surrender Eligibility Check: <c:out value="${surrender.surrenderRefNo}"/></h1>

<c:if test="${not empty surrender}">
    <fieldset>
        <legend>Eligibility Determination</legend>
        <table class="formTable">
            <tr>
                <td class="labelCell">Policy No:</td><td class="fieldCell"><c:out value="${surrender.policyNo}"/></td>
                <td class="labelCell">Eligible:</td><td class="fieldCell"><strong><c:out value="${surrender.eligible ? 'YES' : 'NO'}"/></strong></td>
            </tr>
            <tr>
                <td class="labelCell">Reason / Ineligibility:</td><td colspan="3"><c:out value="${surrender.ineligibleReason}"/></td>
            </tr>
        </table>
    </fieldset>
</c:if>
<div class="buttonBar">
    <input type="button" value="Back to Surrender Requests" class="btnSecondary" onclick="window.location='${pageContext.request.contextPath}/surrenderRequest.do';">
</div>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
