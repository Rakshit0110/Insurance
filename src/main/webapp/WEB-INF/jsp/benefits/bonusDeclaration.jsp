<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<div class="breadcrumb"><a href="${pageContext.request.contextPath}/home.do">Home</a> &gt; Benefits &gt; Bonus Declaration</div>
<h1 class="pageTitle">Annual Reversionary Bonus Declaration</h1>

<html:form action="/bonusDeclaration" method="post">
    <fieldset>
        <legend>Declare Bonus for Financial Year</legend>
        <table class="formTable">
            <tr>
                <td class="labelCell"><span class="reqMark">*</span> Configured Bonus Rate:</td>
                <td colspan="3">
                    <html:select property="bonusRateId" style="width:420px;">
                        <c:forEach items="${bonusRates}" var="br">
                            <html:option value="${br.bonusRateId}">${br.productCode} | FY ${br.financialYear} | Rs. ${br.ratePerThousand} per 1,000 SA</html:option>
                        </c:forEach>
                    </html:select>
                </td>
            </tr>
        </table>
        <div class="buttonBar">
            <html:submit value="Declare Bonus" onclick="return confirmAction('Create bonus declaration?');" />
            <input type="button" value="Go to Allocation Batch" class="btnSecondary" onclick="window.location='${pageContext.request.contextPath}/bonusAllocationBatch.do';">
        </div>
    </fieldset>
</html:form>

<fieldset>
    <legend>Bonus Declarations</legend>
    <table class="dataTable">
        <tr><th>Decl Ref</th><th>Product</th><th>Financial Year</th><th>Rate / 1,000 SA</th><th>Date</th><th>Status</th><th>Declared By</th></tr>
        <c:forEach items="${declarations}" var="bd">
            <tr>
                <td><strong><c:out value="${bd.declarationRef}"/></strong></td>
                <td><c:out value="${bd.productCode}"/></td>
                <td><c:out value="${bd.financialYear}"/></td>
                <td class="num"><c:out value="${bd.ratePerThousand}"/></td>
                <td><c:out value="${bd.formattedDeclarationDate}"/></td>
                <td><span class="badgeStatus"><c:out value="${bd.status}"/></span></td>
                <td><c:out value="${bd.declaredBy}"/></td>
            </tr>
        </c:forEach>
    </table>
</fieldset>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
