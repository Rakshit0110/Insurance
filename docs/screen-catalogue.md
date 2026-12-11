# LIPAS Screen Catalogue

| Module | Struts Path (`*.do`) | JSP View (`/WEB-INF/jsp/...`) | Primary Purpose |
| :--- | :--- | :--- | :--- |
| Auth | `/login.do` | `/login.jsp` | Employee authentication |
| Auth | `/home.do` | `home.jsp` | Role dashboard, business date, KPIs |
| Auth | `/workQueue.do` | `workQueue.jsp` | Assigned tasks for logged-in role |
| Auth | `/changePassword.do` | `changePassword.jsp` | Mandatory/voluntary password change |
| Customer | `/customerSearch.do` | `customer/customerSearch.jsp` | Paginated customer lookup |
| Customer | `/customerRegistration.do` | `customer/customerRegistration.jsp` | Registration + duplicate detection |
| Customer | `/customerDetails.do` | `customer/customerDetails.jsp` | Master profile, addresses, policies |
| Customer | `/customerEdit.do` | `customer/customerEdit.jsp` | Audited customer edit |
| Customer | `/customerAddress.do` | `customer/customerAddress.jsp` | Residential/correspondence addresses |
| Proposal | `/proposalSearch.do` | `proposal/proposalSearch.jsp` | Search proposals by status/number |
| Proposal | `/proposalEntry.do` | `proposal/proposalEntry.jsp` | Create DRAFT proposal |
| Proposal | `/proposalPersonalDetails.do` | `proposal/proposalPersonalDetails.jsp` | Income & channel declarations |
| Proposal | `/proposalLifeAssured.do` | `proposal/proposalLifeAssured.jsp` | Life assured details |
| Proposal | `/proposalPlanDetails.do` | `proposal/proposalPlanDetails.jsp` | Sum assured, term, PPT, frequency |
| Proposal | `/proposalHealthDetails.do` | `proposal/proposalHealthDetails.jsp` | Health declaration |
| Proposal | `/proposalNominee.do` | `proposal/proposalNominee.jsp` | Nominee & appointee |
| Proposal | `/proposalDocumentChecklist.do` | `proposal/proposalDocumentChecklist.jsp` | Document receipt & verification |
| Proposal | `/proposalSummary.do` | `proposal/proposalSummary.jsp` | Full summary & Submit action |
| Underwriting | `/underwritingQueue.do` | `proposal/underwritingQueue.jsp` | Submitted proposals queue |
| Underwriting | `/underwritingReview.do` | `proposal/underwritingReview.jsp` | Risk & document review |
| Underwriting | `/underwritingDecision.do` | `proposal/underwritingDecision.jsp` | Accept/load/return/decline decision |
| Policy | `/policyIssue.do` | `policy/policyIssue.jsp` | Issue policy & generate schedule |
| Policy | `/policySearch.do` | `policy/policySearch.jsp` | Paginated policy search |
| Policy | `/policyDetails.do` | `policy/policyDetails.jsp` | Policy master particulars |
| Policy | `/policySchedule.do` | `policy/policySchedule.jsp` | Installment due schedule |
| Policy | `/policyStatusHistory.do` | `policy/policyStatusHistory.jsp` | Policy status audit trail |
| Policy | `/policyDocumentPrint.do` | `policy/policyDocumentPrint.jsp` | Printable policy schedule document |
| Premium | `/premiumQuote.do` | `premium/premiumQuote.jsp` | Server-side quote calculator |
| Premium | `/premiumDueSearch.do` | `premium/premiumDueSearch.jsp` | Open due installments search |
| Premium | `/premiumCollection.do` | `premium/premiumCollection.jsp` | Cashier collection + idempotency |
| Premium | `/premiumReceipt.do` | `premium/premiumReceipt.jsp` | Printable official receipt |
| Premium | `/premiumHistory.do` | `premium/premiumHistory.jsp` | Receipt ledger & reversal entry |
| Premium | `/premiumReversal.do` | `premium/premiumReversal.jsp` | Manager receipt reversal |
| Servicing | `/lapseWorklist.do` | `servicing/lapseWorklist.jsp` | Due/grace/lapsed worklist |
| Servicing | `/lapseDetails.do` | `servicing/lapseDetails.jsp` | Lapse reason & overdue installments |
| Servicing | `/revivalApplication.do` | `servicing/revivalApplication.jsp` | Revival quote & application |
| Servicing | `/revivalCalculation.do` | `servicing/revivalCalculation.jsp` | Revival overdue + interest quote |
| Servicing | `/revivalApproval.do` | `servicing/revivalApproval.jsp` | Manager/UW revival authorization |
| Servicing | `/revivalReceipt.do` | `servicing/revivalReceipt.jsp` | Revival collection & restoration |
| Servicing | `/addressNomineeChange.do` | `servicing/addressNomineeChange.jsp` | Nominee endorsement & address link |
| Benefits | `/bonusRateMaintenance.do` | `benefits/bonusRateMaintenance.jsp` | Effective-dated bonus rate table |
| Benefits | `/bonusDeclaration.do` | `benefits/bonusDeclaration.jsp` | Annual bonus declaration |
| Benefits | `/bonusAllocationBatch.do` | `benefits/bonusAllocationBatch.jsp` | Run bonus allocation batch |
| Benefits | `/policyBonusStatement.do` | `benefits/policyBonusStatement.jsp` | Policy vested bonus statement |
| Benefits | `/surrenderRequest.do` | `benefits/surrenderRequest.jsp` | Register surrender quote request |
| Benefits | `/surrenderEligibility.do` | `benefits/surrenderEligibility.jsp` | Surrender eligibility determination |
| Benefits | `/surrenderQuotation.do` | `benefits/surrenderQuotation.jsp` | Component-wise surrender quote |
| Benefits | `/surrenderApproval.do` | `benefits/surrenderApproval.jsp` | Manager surrender approval |
| Benefits | `/surrenderSettlement.do` | `benefits/surrenderSettlement.jsp` | Surrender payout posting |
| Benefits | `/surrenderReceipt.do` | `benefits/surrenderReceipt.jsp` | Printable surrender voucher |
| Benefits | `/maturityDueList.do` | `benefits/maturityDueList.jsp` | Identified maturity cases |
| Benefits | `/maturityCalculation.do` | `benefits/maturityCalculation.jsp` | Maturity calculation & verification |
| Benefits | `/maturityApproval.do` | `benefits/maturityApproval.jsp` | Manager maturity approval |
| Benefits | `/maturitySettlement.do` | `benefits/maturitySettlement.jsp` | Maturity payout settlement |
| Benefits | `/maturityDischarge.do` | `benefits/maturityDischarge.jsp` | Printable maturity discharge |
| Claims | `/deathClaimIntimation.do` | `claims/deathClaimIntimation.jsp` | Register death intimation |
| Claims | `/deathClaimSearch.do` | `claims/deathClaimSearch.jsp` | Death claims worklist |
| Claims | `/deathClaimDocuments.do` | `claims/deathClaimDocuments.jsp` | Claim document verification |
| Claims | `/deathClaimAssessment.do` | `claims/deathClaimAssessment.jsp` | Claims officer assessment |
| Claims | `/deathClaimApproval.do` | `claims/deathClaimApproval.jsp` | Manager claim decision |
| Claims | `/deathClaimSettlement.do` | `claims/deathClaimSettlement.jsp` | Claim disbursement |
| Claims | `/claimHistory.do` | `claims/claimHistory.jsp` | Claim decisions & settlement voucher |
| Reports | `/dailyPremiumCollectionReport.do` ... `/userAuditReport.do` | `reports/*.jsp` | 10 operational & audit reports |
| Admin | `/userMaintenance.do` ... `/batchConsole.do` | `admin/*.jsp` | Users, roles, branches, products, rates, params, audit, batch console |
