<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<div class="breadcrumb"><a href="${pageContext.request.contextPath}/home.do">Home</a> &gt; Benefits &gt; Policy Bonus Statement</div>
<h1 class="pageTitle">Policy Bonus Statement</h1>

<html:form action="/policyBonusStatement" method="get">
    <fieldset>
        <legend>Lookup Policy</legend>
        <table class="formTable">
            <tr>
                <td class="labelCell">Policy No:</td>
                <td class="fieldCell"><html:text property="policyNo"/></td>
                <td colspan="2"><html:submit value="View Bonus Statement"/></td>
            </tr>
        </table>
    </fieldset>
</html:form>

<c:if test="${not empty policy}">
    <fieldset>
        <legend>Vested Reversionary Bonus History: <c:out value="${policy.policyNo}"/> (<c:out value="${policy.customerName}"/>)</legend>
        <table class="dataTable">
            <tr><th>Financial Year</th><th>Sum Assured Basis</th><th>Rate / 1,000</th><th>Bonus Allocated</th><th>Status</th><th>Allocated By</th></tr>
            <c:choose>
                <c:when test="${empty bonuses}"><tr><td colspan="6">No bonuses allocated yet for this policy.</td></tr></c:when>
                <c:otherwise>
                    <c:forEach items="${bonuses}" var="b">
                        <tr>
                            <td><strong><c:out value="${b.financialYear}"/></strong></td>
                            <td class="num"><c:out value="${b.formattedSumAssuredBasis}"/></td>
                            <td class="num"><c:out value="${b.ratePerThousand}"/></td>
                            <td class="num"><strong><c:out value="${b.formattedBonusAmount}"/></strong></td>
                            <td><span class="badgeStatus"><c:out value="${b.vestedStatus}"/></span></td>
                            <td><c:out value="${b.allocatedBy}"/></td>
                        </tr>
                    </c:forEach>
                </c:otherwise>
            </c:choose>
            <tr>
                <th colspan="3" style="text-align:right;">Total Accumulated Vested Bonus:</th>
                <th class="num"><c:out value="${vestedTotal}"/></th>
                <th colspan="2"></th>
            </tr>
        </table>
        <div class="buttonBar noPrint">
            <input type="button" value="Print Statement" onclick="printCurrentPage();">
        </div>
    </fieldset>
</c:if>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
