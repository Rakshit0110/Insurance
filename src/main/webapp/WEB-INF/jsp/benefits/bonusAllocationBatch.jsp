<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<div class="breadcrumb"><a href="${pageContext.request.contextPath}/home.do">Home</a> &gt; Benefits &gt; Bonus Allocation Batch</div>
<h1 class="pageTitle">Bonus Allocation Batch Execution</h1>
<p class="instructionText">Allocates declared bonus (<code>(SumAssured / 1000) &times; DeclaredRate</code>) to eligible in-force policies. Existing allocations for the same policy and FY are safely skipped.</p>

<form action="${pageContext.request.contextPath}/bonusAllocationBatch.do" method="post">
    <fieldset>
        <legend>Run Batch</legend>
        <input type="submit" value="Execute Bonus Allocation Batch Now" onclick="return confirmAction('Run BONUS_ALLOCATION_BATCH for all DECLARED bonus declarations?');">
    </fieldset>
</form>

<fieldset>
    <legend>Declarations Status</legend>
    <table class="dataTable">
        <tr><th>Decl Ref</th><th>Product</th><th>FY</th><th>Rate / 1,000</th><th>Status</th></tr>
        <c:forEach items="${declarations}" var="bd">
            <tr>
                <td><c:out value="${bd.declarationRef}"/></td>
                <td><c:out value="${bd.productCode}"/></td>
                <td><c:out value="${bd.financialYear}"/></td>
                <td class="num"><c:out value="${bd.ratePerThousand}"/></td>
                <td><span class="badgeStatus"><c:out value="${bd.status}"/></span></td>
            </tr>
        </c:forEach>
    </table>
</fieldset>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
