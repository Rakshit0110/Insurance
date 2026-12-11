<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<div class="breadcrumb"><a href="${pageContext.request.contextPath}/home.do">Home</a> &gt; Proposal &gt; New Proposal</div>
<h1 class="pageTitle">New Insurance Proposal Registration (DRAFT)</h1>
<div class="legendNote"><span class="reqMark">*</span> Indicates mandatory field. After creating the DRAFT proposal, complete Life Assured, Health, Nominee, and Document Checklist before submitting.</div>

<html:form action="/proposalEntry" method="post">
    <fieldset>
        <legend>Proposer &amp; Channel Details</legend>
        <table class="formTable">
            <tr>
                <td class="labelCell"><span class="reqMark">*</span> Proposer Customer:</td>
                <td class="fieldCell">
                    <html:select property="proposerCustomerId">
                        <html:option value="0">-- Select Customer --</html:option>
                        <c:forEach items="${customers}" var="cust">
                            <html:option value="${cust.customerId}">${cust.customerNo} - ${cust.fullName}</html:option>
                        </c:forEach>
                    </html:select>
                </td>
                <td class="labelCell">Or Customer No:</td>
                <td class="fieldCell"><html:text property="customerNo"/></td>
            </tr>
            <tr>
                <td class="labelCell">Agent Code:</td>
                <td class="fieldCell">
                    <html:select property="agentId">
                        <html:option value="0">-- Direct / Branch --</html:option>
                        <c:forEach items="${agents}" var="ag">
                            <html:option value="${ag.agentId}">${ag.agentCode} - ${ag.agentName}</html:option>
                        </c:forEach>
                    </html:select>
                </td>
                <td class="labelCell">Occupation Declared:</td>
                <td class="fieldCell"><html:text property="occupationDecl"/></td>
            </tr>
            <tr>
                <td class="labelCell">Declared Annual Income:</td>
                <td class="fieldCell"><html:text property="declaredIncome"/></td>
                <td class="labelCell">Existing Insurance:</td>
                <td class="fieldCell"><html:text property="existingInsurance"/></td>
            </tr>
        </table>
    </fieldset>

    <fieldset>
        <legend>Requested Plan Terms</legend>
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
                <td class="labelCell"><span class="reqMark">*</span> Sum Assured (INR):</td>
                <td class="fieldCell"><html:text property="sumAssured"/></td>
            </tr>
            <tr>
                <td class="labelCell"><span class="reqMark">*</span> Policy Term (Years):</td>
                <td class="fieldCell"><html:text property="policyTermYears"/></td>
                <td class="labelCell"><span class="reqMark">*</span> PPT (Years):</td>
                <td class="fieldCell"><html:text property="pptYears"/></td>
            </tr>
            <tr>
                <td class="labelCell"><span class="reqMark">*</span> Premium Frequency:</td>
                <td class="fieldCell">
                    <html:select property="premiumFrequency">
                        <html:option value="ANNUAL">ANNUAL</html:option>
                        <html:option value="HALF_YEARLY">HALF_YEARLY</html:option>
                        <html:option value="QUARTERLY">QUARTERLY</html:option>
                        <html:option value="MONTHLY">MONTHLY</html:option>
                    </html:select>
                </td>
                <td></td><td></td>
            </tr>
        </table>
    </fieldset>

    <div class="buttonBar">
        <html:submit value="Create DRAFT Proposal"/>
        <input type="button" value="Back" class="btnSecondary" onclick="window.location='${pageContext.request.contextPath}/proposalSearch.do';">
    </div>
</html:form>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
