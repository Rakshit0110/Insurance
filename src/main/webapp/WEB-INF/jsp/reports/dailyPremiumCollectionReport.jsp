<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<div class="breadcrumb noPrint"><a href="${pageContext.request.contextPath}/home.do">Home</a> &gt; Reports &gt; Daily Premium Collection</div>
<h1 class="pageTitle">Daily Premium Collection Control Report</h1>

<html:form action="/dailyPremiumCollectionReport" method="get" styleClass="noPrint">
    <fieldset>
        <legend>Report Filters</legend>
        <table class="formTable">
            <tr>
                <td class="labelCell">From Date:</td><td class="fieldCell"><html:text property="fromDate"/></td>
                <td class="labelCell">To Date:</td><td class="fieldCell"><html:text property="toDate"/></td>
            </tr>
            <tr>
                <td class="labelCell">Branch:</td>
                <td class="fieldCell">
                    <html:select property="branchId">
                        <html:option value="0">-- All Branches --</html:option>
                        <c:forEach items="${branches}" var="b"><html:option value="${b.branchId}">${b.branchCode} - ${b.branchName}</html:option></c:forEach>
                    </html:select>
                </td>
                <td colspan="2">
                    <html:submit value="Run Report"/>
                    <input type="button" value="Print View" class="btnSecondary" onclick="printCurrentPage();">
                    <input type="button" value="Export CSV" class="btnSecondary" onclick="window.location='${pageContext.request.contextPath}/dailyPremiumCollectionReport.do?fromDate=${reportForm.fromDate}&toDate=${reportForm.toDate}&branchId=${reportForm.branchId}&csv=1';">
                </td>
            </tr>
        </table>
    </fieldset>
</html:form>

<table class="dataTable">
    <tr><th>Receipt No</th><th>Policy No</th><th>Policyholder</th><th>Branch / Mode</th><th>Collection Date</th><th>Status</th><th class="num">Amount (INR)</th></tr>
    <c:choose>
        <c:when test="${empty reportRows}"><tr><td colspan="7">No records found.</td></tr></c:when>
        <c:otherwise>
            <c:forEach items="${reportRows}" var="r">
                <tr>
                    <td><strong><c:out value="${r.col1}"/></strong></td>
                    <td><c:out value="${r.col2}"/></td>
                    <td><c:out value="${r.col3}"/></td>
                    <td><c:out value="${r.col4}"/></td>
                    <td><c:out value="${r.col5}"/></td>
                    <td><span class="badgeStatus"><c:out value="${r.col6}"/></span></td>
                    <td class="num"><c:out value="${r.formattedAmount1}"/></td>
                </tr>
            </c:forEach>
        </c:otherwise>
    </c:choose>
</table>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
