<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<div class="breadcrumb"><a href="${pageContext.request.contextPath}/home.do">Home</a> &gt; Administration &gt; Product Maintenance</div>
<h1 class="pageTitle">Insurance Product Master &amp; Rules</h1>

<html:form action="/productMaintenance" method="post">
    <fieldset>
        <legend>Create Product Plan</legend>
        <table class="formTable">
            <tr>
                <td class="labelCell"><span class="reqMark">*</span> Product Code:</td><td class="fieldCell"><html:text property="productCode"/></td>
                <td class="labelCell"><span class="reqMark">*</span> Product Name:</td><td class="fieldCell"><html:text property="productName"/></td>
            </tr>
            <tr>
                <td class="labelCell">Entry Age (Min/Max):</td>
                <td class="fieldCell"><html:text property="minEntryAge" style="width:80px;"/> - <html:text property="maxEntryAge" style="width:80px;"/></td>
                <td class="labelCell">Term Yrs (Min/Max):</td>
                <td class="fieldCell"><html:text property="minTermYears" style="width:80px;"/> - <html:text property="maxTermYears" style="width:80px;"/></td>
            </tr>
            <tr>
                <td class="labelCell">Sum Assured (Min/Max):</td>
                <td class="fieldCell"><html:text property="minSumAssured" style="width:88px;"/> - <html:text property="maxSumAssured" style="width:88px;"/></td>
                <td class="labelCell"><span class="reqMark">*</span> Effective From:</td>
                <td class="fieldCell"><html:text property="effectiveFrom"/> (dd-MMM-yyyy)</td>
            </tr>
            <tr>
                <td class="labelCell">Tax Levy %:</td><td class="fieldCell"><html:text property="taxLevyPct"/></td>
                <td class="labelCell">Partial Payment:</td><td class="fieldCell"><html:checkbox property="partialPaymentAllowed"/> Allowed</td>
            </tr>
        </table>
        <div class="buttonBar"><html:submit value="Create Product"/></div>
    </fieldset>
</html:form>

<fieldset>
    <legend>Configured Insurance Products</legend>
    <table class="dataTable">
        <tr><th>Code</th><th>Product Name</th><th>Age Band</th><th>Term Band</th><th>Sum Assured Band</th><th>Partial?</th><th>Effective</th></tr>
        <c:forEach items="${products}" var="p">
            <tr>
                <td><strong><c:out value="${p.productCode}"/></strong></td>
                <td><c:out value="${p.productName}"/></td>
                <td><c:out value="${p.minEntryAge}"/> - <c:out value="${p.maxEntryAge}"/></td>
                <td><c:out value="${p.minTermYears}"/> - <c:out value="${p.maxTermYears}"/></td>
                <td><c:out value="${p.formattedMinSa}"/> - <c:out value="${p.formattedMaxSa}"/></td>
                <td><c:out value="${p.partialPaymentAllowed ? 'YES' : 'NO'}"/></td>
                <td><c:out value="${p.formattedEffectiveFrom}"/></td>
            </tr>
        </c:forEach>
    </table>
</fieldset>

<fieldset>
    <legend>Product Rules (Default Plan)</legend>
    <table class="dataTable">
        <tr><th>Rule Code</th><th>Configured Value</th><th>Description</th></tr>
        <c:forEach items="${selectedRules}" var="r">
            <tr><td><strong><c:out value="${r.ruleCode}"/></strong></td><td><c:out value="${r.ruleValue}"/></td><td><c:out value="${r.description}"/></td></tr>
        </c:forEach>
    </table>
</fieldset>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
