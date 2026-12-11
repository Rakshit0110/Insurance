<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<div class="breadcrumb"><a href="${pageContext.request.contextPath}/home.do">Home</a> &gt; Administration &gt; Premium Rates</div>
<h1 class="pageTitle">Effective-Dated Premium Tariff Table</h1>
<p class="instructionText">New tariff entries are effective-dated; existing issued policies retain their snapshotted rate assumptions.</p>

<html:form action="/premiumRateMaintenance" method="post">
    <fieldset>
        <legend>Add Tariff Rate Band</legend>
        <table class="formTable">
            <tr>
                <td class="labelCell">Product:</td>
                <td class="fieldCell">
                    <html:select property="productId">
                        <c:forEach items="${products}" var="p"><html:option value="${p.productId}">${p.productCode}</html:option></c:forEach>
                    </html:select>
                </td>
                <td class="labelCell">Rate Version:</td><td class="fieldCell"><html:text property="rateVersion"/></td>
            </tr>
            <tr>
                <td class="labelCell">Age Band (Min/Max):</td><td class="fieldCell"><html:text property="minAge" style="width:80px;"/> - <html:text property="maxAge" style="width:80px;"/></td>
                <td class="labelCell">Term Band (Min/Max):</td><td class="fieldCell"><html:text property="minTerm" style="width:80px;"/> - <html:text property="maxTerm" style="width:80px;"/></td>
            </tr>
            <tr>
                <td class="labelCell">SA Band (Min/Max):</td><td class="fieldCell"><html:text property="minSa" style="width:88px;"/> - <html:text property="maxSa" style="width:88px;"/></td>
                <td class="labelCell">Rate / 1,000 SA:</td><td class="fieldCell"><html:text property="ratePerThousand"/></td>
            </tr>
            <tr>
                <td class="labelCell">HY / Q / M Factors:</td>
                <td class="fieldCell">
                    <html:text property="halfYearlyFactor" style="width:55px;"/>
                    <html:text property="quarterlyFactor" style="width:55px;"/>
                    <html:text property="monthlyFactor" style="width:55px;"/>
                </td>
                <td class="labelCell">Effective From:</td><td class="fieldCell"><html:text property="effectiveFrom"/> (dd-MMM-yyyy)</td>
            </tr>
        </table>
        <div class="buttonBar"><html:submit value="Add Tariff Rate"/></div>
    </fieldset>
</html:form>

<table class="dataTable">
    <tr><th>Product</th><th>Version</th><th>Age</th><th>Term</th><th>SA Band</th><th>Rate/1000</th><th>HY / Q / M</th><th>Effective</th></tr>
    <c:forEach items="${rates}" var="r">
        <tr>
            <td><c:out value="${r.productCode}"/></td>
            <td><strong><c:out value="${r.rateVersion}"/></strong></td>
            <td><c:out value="${r.minAge}"/>-<c:out value="${r.maxAge}"/></td>
            <td><c:out value="${r.minTerm}"/>-<c:out value="${r.maxTerm}"/></td>
            <td><c:out value="${r.minSa}"/> - <c:out value="${r.maxSa}"/></td>
            <td class="num"><strong><c:out value="${r.ratePerThousand}"/></strong></td>
            <td><c:out value="${r.halfYearlyFactor}"/> / <c:out value="${r.quarterlyFactor}"/> / <c:out value="${r.monthlyFactor}"/></td>
            <td><c:out value="${r.formattedEffectiveFrom}"/></td>
        </tr>
    </c:forEach>
</table>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
