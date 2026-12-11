<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<div class="breadcrumb"><a href="${pageContext.request.contextPath}/home.do">Home</a> &gt; Premium &gt; Premium Quote</div>
<h1 class="pageTitle">Illustrative Premium Quotation Calculator</h1>
<p class="instructionText">All calculations are performed server-side using the configured BL_PRODUCT_RATE tariff table. Sample figures are illustrative only.</p>

<html:form action="/premiumQuote" method="post">
    <fieldset>
        <legend>Quote Inputs</legend>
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
                <td class="labelCell"><span class="reqMark">*</span> Entry Age (Years):</td>
                <td class="fieldCell"><html:text property="entryAge"/></td>
            </tr>
            <tr>
                <td class="labelCell"><span class="reqMark">*</span> Sum Assured (INR):</td>
                <td class="fieldCell"><html:text property="sumAssured"/></td>
                <td class="labelCell"><span class="reqMark">*</span> Policy Term (Years):</td>
                <td class="fieldCell"><html:text property="policyTermYears"/></td>
            </tr>
            <tr>
                <td class="labelCell"><span class="reqMark">*</span> PPT (Years):</td>
                <td class="fieldCell"><html:text property="pptYears"/></td>
                <td class="labelCell"><span class="reqMark">*</span> Frequency:</td>
                <td class="fieldCell">
                    <html:select property="premiumFrequency">
                        <html:option value="ANNUAL">ANNUAL</html:option>
                        <html:option value="HALF_YEARLY">HALF_YEARLY</html:option>
                        <html:option value="QUARTERLY">QUARTERLY</html:option>
                        <html:option value="MONTHLY">MONTHLY</html:option>
                    </html:select>
                </td>
            </tr>
            <tr>
                <td class="labelCell">Underwriting Loading %:</td>
                <td class="fieldCell"><html:text property="loadingPct"/></td>
                <td></td><td></td>
            </tr>
        </table>
        <div class="buttonBar">
            <html:submit value="Calculate"/>
            <input type="button" value="Reset" class="btnSecondary" onclick="window.location='${pageContext.request.contextPath}/premiumQuote.do';">
        </div>
    </fieldset>
</html:form>

<c:if test="${not empty quoteResult}">
    <fieldset>
        <legend>Server-Side Quotation Breakdown (Rate Table: <c:out value="${quoteResult.rateVersion}"/>)</legend>
        <table class="dataTable">
            <tr><th>Component</th><th>Value / Assumption</th></tr>
            <tr><td>Product</td><td><c:out value="${quoteResult.productCode}"/> - <c:out value="${quoteResult.productName}"/></td></tr>
            <tr><td>Calculation Date / Tariff Rate</td><td><c:out value="${quoteResult.formattedCalculationDate}"/> | <c:out value="${quoteResult.ratePerThousand}"/> per 1,000 SA (Modal Factor: <c:out value="${quoteResult.modalFactor}"/>)</td></tr>
            <tr><td>Sum Assured / Term / PPT</td><td><c:out value="${quoteResult.formattedSumAssured}"/> | <c:out value="${quoteResult.policyTermYears}"/> yrs / <c:out value="${quoteResult.pptYears}"/> yrs</td></tr>
            <tr><td>Base Annual Premium</td><td class="num"><c:out value="${quoteResult.formattedAnnualBasePremium}"/></td></tr>
            <tr><td>Modal Base Premium (<c:out value="${quoteResult.premiumFrequency}"/>)</td><td class="num"><c:out value="${quoteResult.formattedModalBasePremium}"/></td></tr>
            <tr><td>Underwriting Loading (<c:out value="${quoteResult.loadingPct}"/>%)</td><td class="num"><c:out value="${quoteResult.formattedLoadingAmount}"/></td></tr>
            <tr><td>Configured Tax / Levy (<c:out value="${quoteResult.taxPct}"/>%)</td><td class="num"><c:out value="${quoteResult.formattedTaxAmount}"/></td></tr>
            <tr><th>Total Installment Premium Payable</th><th class="num"><c:out value="${quoteResult.formattedTotalModalPremium}"/></th></tr>
        </table>
        <div class="buttonBar noPrint">
            <input type="button" value="Print View" onclick="printCurrentPage();">
        </div>
    </fieldset>
</c:if>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
