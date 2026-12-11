<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<div class="breadcrumb"><a href="${pageContext.request.contextPath}/home.do">Home</a> &gt; Administration &gt; Batch Operations</div>
<h1 class="pageTitle">Batch Operations &amp; Reconciliation Console</h1>
<p class="instructionText">All 6 end-of-day / scheduled batch jobs are restartable and idempotent. They can also be invoked via CLI (<code>com.blac.lipas.batch.BatchRunnerCli</code>).</p>

<html:form action="/batchConsole" method="post">
    <fieldset>
        <legend>Execute Batch Job</legend>
        <table class="formTable">
            <tr>
                <td class="labelCell"><span class="reqMark">*</span> Batch Job:</td>
                <td class="fieldCell">
                    <html:select property="jobName">
                        <html:option value="PREMIUM_DUE_BATCH">1. Premium Due Identification (PREMIUM_DUE_BATCH)</html:option>
                        <html:option value="LAPSE_BATCH">2. Grace-Period &amp; Lapse Batch (LAPSE_BATCH)</html:option>
                        <html:option value="MATURITY_DUE_BATCH">3. Maturity Due Identification (MATURITY_DUE_BATCH)</html:option>
                        <html:option value="BONUS_ALLOCATION_BATCH">4. Bonus Allocation Batch (BONUS_ALLOCATION_BATCH)</html:option>
                        <html:option value="DAILY_COLLECTION_BATCH">5. Daily Collection Summary (DAILY_COLLECTION_BATCH)</html:option>
                        <html:option value="RECONCILIATION_BATCH">6. Reconciliation &amp; Error Report (RECONCILIATION_BATCH)</html:option>
                    </html:select>
                </td>
                <td class="labelCell">Business Date:</td>
                <td class="fieldCell"><html:text property="batchDate" value="${defaultBatchDate}"/> (dd-MMM-yyyy)</td>
            </tr>
        </table>
        <div class="buttonBar">
            <html:submit value="Run Selected Batch Job" onclick="return confirmAction('Execute selected batch job now?');"/>
        </div>
    </fieldset>
</html:form>

<c:if test="${not empty batchErrors}">
    <fieldset>
        <legend>Batch Errors for Run #<c:out value="${selectedBatchRunId}"/></legend>
        <table class="dataTable">
            <tr><th>Record Ref</th><th>Error Code</th><th>Error Message</th><th>Logged At</th></tr>
            <c:forEach items="${batchErrors}" var="be">
                <tr>
                    <td><c:out value="${be.recordRef}"/></td>
                    <td><c:out value="${be.errorCode}"/></td>
                    <td><c:out value="${be.errorMessage}"/></td>
                    <td><c:out value="${be.loggedAt}"/></td>
                </tr>
            </c:forEach>
        </table>
    </fieldset>
</c:if>

<fieldset>
    <legend>Recent Batch Run History</legend>
    <table class="dataTable">
        <tr><th>Run ID</th><th>Job Name</th><th>Bus Date</th><th>Initiated By</th><th>Read</th><th>Proc</th><th>Skip</th><th>Fail</th><th>Status</th><th>Summary</th><th>Errors</th></tr>
        <c:forEach items="${batchRuns}" var="br">
            <tr>
                <td><strong><c:out value="${br.batchRunId}"/></strong></td>
                <td><c:out value="${br.jobName}"/></td>
                <td><c:out value="${br.formattedBusinessDate}"/></td>
                <td><c:out value="${br.initiatedBy}"/></td>
                <td class="num"><c:out value="${br.recordsRead}"/></td>
                <td class="num"><c:out value="${br.recordsProcessed}"/></td>
                <td class="num"><c:out value="${br.recordsSkipped}"/></td>
                <td class="num"><c:out value="${br.recordsFailed}"/></td>
                <td><span class="badgeStatus"><c:out value="${br.status}"/></span></td>
                <td><c:out value="${br.summaryMessage}"/></td>
                <td><a href="${pageContext.request.contextPath}/batchConsole.do?batchRunId=${br.batchRunId}">View Errors</a></td>
            </tr>
        </c:forEach>
    </table>
</fieldset>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
