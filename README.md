# LIPAS — Legacy Insurance Policy Administration System

**Company:** Bharat Life Assurance Company (BLAC) — fictional Indian life insurer  
**Historical Setting:** Early-2000s (2002–2005) internal branch & back-office enterprise application reconstructed on Java 8 + Apache Struts 1.3.10 + JSP 2.x + JDBC + Oracle 19c + Apache Tomcat 9.

> **Important Security & Educational Notice**  
> Apache Struts 1.3.x and Log4j 1.2.x are **End-of-Life (EOL)** technologies with known historical vulnerabilities. This project is strictly a **legacy reconstruction for training, architectural study, and isolated local development**. Never deploy it on the public internet or with real customer/PII data. All seeded records and identity references are synthetic.

---

## 1. Technology Stack

- **Language:** Java 8 (`maven.compiler.source=1.8`, `target=1.8`)
- **Web MVC:** Apache Struts 1.3.10 (`ActionServlet`, `Action`, `ActionForm`, `struts-config.xml`, Struts HTML/Bean/Logic taglibs)
- **Presentation:** JSP 2.x + JSTL 1.2 + HTML 4.01-style tables/fieldsets + plain CSS (`css/legacy.css`, fixed 1024px desktop layout, `#243B5A` / `#456A91` / `#E7E9EC`) + minimal vanilla JS (`js/legacy.js`)
- **Persistence:** Direct JDBC (`PreparedStatement`, explicit `setAutoCommit(false)` / `commit()` / `rollback()` transactions)
- **Database:** Oracle 19c (36 normalized `BL_*` tables, sequences, constraints, indexes)
- **App Server:** Apache Tomcat 9 (`javax.servlet` APIs; **not** Tomcat 10+)
- **Logging:** Log4j 1.2.17
- **Testing:** JUnit 4.13.2

---

## 2. Oracle 19c Database Setup

1. Create an Oracle 19c schema/user (e.g., `LIPAS_APP`) with `CREATE SESSION`, `CREATE TABLE`, `CREATE SEQUENCE`, `CREATE VIEW`, and tablespace quota.
2. Execute the scripts in `database/` in exact order using SQL*Plus or SQLcl:
   ```sql
   @database/schema.sql
   @database/constraints_indexes.sql
   @database/sequences.sql
   @database/reference_data.sql
   @database/sample_data.sql
   ```
3. To reset transactional demo data later while keeping reference tables, run `@database/cleanup_demo_data.sql`.

---

## 3. Configure Database Connection & Build WAR

1. **Oracle JDBC Driver (`ojdbc8.jar`):**  
   Proprietary Oracle driver binaries are not bundled in the repository. Place `ojdbc8.jar` (19c compatible) into `$CATALINA_HOME/lib/`, **or** uncomment the `ojdbc8` dependency in `pom.xml`.
2. **Database Properties:**  
   Copy `src/main/resources/database.properties.example` to `src/main/resources/database.properties` (or pass `-Dlipas.db.config=/path/to/database.properties` to Tomcat `CATALINA_OPTS`), and fill in `db.url`, `db.username`, and `db.password`. Alternatively configure a Tomcat JNDI DataSource and set `db.jndi.name=java:comp/env/jdbc/LipasDS`.
3. **Build & Run Unit Tests:**
   ```bash
   mvn clean test package
   ```
4. **Deploy to Apache Tomcat 9:**  
   Copy `target/lipas.war` to `$CATALINA_HOME/webapps/lipas.war` and start Tomcat 9.  
   Open `http://localhost:8080/lipas/`.

---

## 4. Development Demo Credentials

- **Direct Admin Login (no forced reset):** Username `admin` / Password `Adept@1234` (`SYS_ADMIN`)
- **Role-specific accounts** use development-only password **`Lipas@2004`** (stored as salted PBKDF2-HMAC-SHA256 hashes; `FORCE_PWD_CHANGE = 'Y'` requires changing the password on first login).

| Username | Role | Primary Responsibilities |
| :--- | :--- | :--- |
| `admin` | System Administrator | Direct login (`Adept@1234`) — full admin, batch, and branch access |
| `clerk01` | Branch Clerk | Customer registration, proposal entry, policy issue |
| `agentdesk01` | Agent Desk Clerk | Agent-attributed proposals, view own proposals |
| `underwriter01` | Underwriter | Underwriting queue, loading, accept/decline |
| `cashier01` | Premium Cashier | Premium collection, printable receipts, revival payment |
| `servicing01` | Policy Servicing Officer | Lapse worklist, revival apps, surrender quotes, nominee change |
| `claims01` | Claims Officer | Maturity processing, death claim intimation & assessment |
| `manager01` | Branch Manager | Approvals (revival/surrender/maturity/claims), reversals, reports |
| `admin01` | System Administrator | Users, branches, products, tariff/bonus rates, batch jobs, audit log |

---

## 5. End-to-End Demo Walkthrough Scenarios

1. **Proposal → Underwriting → Policy Issuance:**  
   - Log in as `clerk01`, search/register a customer, create a proposal (`₹10,00,000` SA, `20` yr term, `15` yr PPT, `ANNUAL`), complete Life Assured, Health, Nominee, and Document Checklist, and submit.  
   - Log in as `underwriter01`, open **Underwriting Queue**, review and accept at standard terms (`READY_FOR_ISSUE`).  
   - Open **Issue Policy** (or use pre-seeded `PROP000002`), issue policy → generates policy number and full 15-installment schedule (`₹50,000` annual).
2. **Premium Collection & Reversal:**  
   - Log in as `cashier01`, open **Collect Premium** for `BLAC0000001` or `BLAC0000002`, submit payment → generates unique receipt (`RCPT...`) and allocates oldest installment first; Struts token + `IDEMPOTENCY_KEY` block duplicate submissions.  
   - Log in as `manager01` to post an authorized receipt reversal without deleting the receipt.
3. **Batch Lapse & Revival:**  
   - Log in as `admin01` → **Batch Operations** → run `LAPSE_BATCH` on `15-Mar-2005` (`BLAC0000002` with due `10-Jan-2005` moves to `LAPSED`).  
   - Log in as `servicing01` → **Revival** for `BLAC0000003`, submit revival with health declaration; approve as `manager01`; collect revival payment as `cashier01` → policy returns to `IN_FORCE`.
4. **Bonus Allocation, Surrender, Maturity & Death Claim:**  
   - Declare FY `2004-2005` bonus as `admin01`, run `BONUS_ALLOCATION_BATCH`, inspect **Policy Bonus Statement** for `BLAC0000001`.  
   - Request surrender quote on `BLAC0000001` (`4` years elapsed), inspect component breakdown (`GSV + BSV - Deductions`), approve as `manager01`, settle.  
   - Run `MATURITY_DUE_BATCH` to identify `BLAC0000004` (`10-Apr-2005`), verify discharge & identity, approve, settle, print discharge statement.  
   - Intimate death claim on `BLAC0000005` as `claims01`, verify claim documents, assess, approve as `manager01`, settle.

---

## 6. Batch Processing CLI

Batch jobs can also be executed from command line:
```bash
java -Dlipas.db.config=/path/to/database.properties -cp "target/lipas/WEB-INF/classes:target/lipas/WEB-INF/lib/*:/path/to/ojdbc8.jar" com.blac.lipas.batch.BatchRunnerCli LAPSE_BATCH 2005-03-15
```
Supported jobs: `PREMIUM_DUE_BATCH`, `LAPSE_BATCH`, `MATURITY_DUE_BATCH`, `BONUS_ALLOCATION_BATCH`, `DAILY_COLLECTION_BATCH`, `RECONCILIATION_BATCH`.

---

## 7. Known Limitations

- **Runtime Environment:** Built against Oracle 19c SQL (`ROWNUM`, `DUAL`, `NVL`, `SEQUENCE.NEXTVAL`). Requires an Oracle 19c instance for end-to-end runtime execution; pure calculation services and security utilities have standalone JUnit 4 tests.
- **Reports:** Printable HTML views and CSV export are provided for all 10 operational reports; JasperReports `.jrxml` templates are optional and omitted in favor of zero-dependency printable HTML views.
- **Illustrative Actuarial Rules:** All tariff rates, bonus rates, surrender factors, and claim multiples are sample training configurations and must never be treated as real actuarial or regulatory insurance quotations.
