<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<div class="breadcrumb"><a href="${pageContext.request.contextPath}/home.do">Home</a> &gt; Administration &gt; Bonus Rate Maintenance</div>
<h1 class="pageTitle">Reversionary Bonus Rate Maintenance</h1>
<p class="instructionText">Configure illustrative simple reversionary bonus rates per 1,000 Sum Assured per Financial Year.</p>

<html:form action="/bonusRateMaintenance" method="post">
    <fieldset>
        <legend>Add Effective-Dated Bonus Rate</legend>
        <table class="formTable">
            <tr>
                <td class="labelCell"><span class="reqMark">*</span> Product:</td>
                <td class="fieldCell">
                    <html:select property="productId">
                        <c:forEach items="${products}" var="pr">
                            <html:option value="${pr.productId}">${pr.productCode} - ${pr.productName}</html:option>
                        </c:forEach>
                    </html:select>
                </td>
                <td class="labelCell"><span class="reqMark">*</span> Financial Year:</td>
                <td class="fieldCell"><html:text property="financialYear"/> (e.g. 2004-2005)</td>
            </tr>
            <tr>
                <td class="labelCell"><span class="reqMark">*</span> Rate / 1,000 SA:</td>
                <td class="fieldCell"><html:text property="ratePerThousand"/></td>
                <td class="labelCell"><span class="reqMark">*</span> Effective From:</td>
                <td class="fieldCell"><html:text property="effectiveFrom"/> (dd-MMM-yyyy)</td>
            </tr>
        </table>
        <div class="buttonBar"><html:submit value="Save Bonus Rate"/></div>
    </fieldset>
</html:form>

<fieldset>
    <legend>Configured Bonus Rates</legend>
    <table class="dataTable">
        <tr><th>Product</th><th>Financial Year</th><th>Rate / 1,000 SA</th><th>Terminal %</th><th>Effective From</th><th>Active</th></tr>
        <c:forEach items="${bonusRates}" var="br">
            <tr>
                <td><c:out value="${br.productCode}"/></td>
                <td><strong><c:out value="${br.financialYear}"/></strong></td>
                <td class="num"><c:out value="${br.ratePerThousand}"/></td>
                <td class="num"><c:out value="${br.terminalBonusPct}"/>%</td>
                <td><c:out value="${br.formattedEffectiveFrom}"/></td>
                <td><c:out value="${br.active ? 'YES' : 'NO'}"/></td>
            </tr>
        </c:forEach>
    </table>
</fieldset>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
