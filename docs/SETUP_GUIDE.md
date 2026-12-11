# ShareCircle – Setup, Dependencies & Run Guide

## 1. Technology Stack & Dependencies
- **Java:** JDK 17 or newer (tested with JDK 17 bytecode target on OpenJDK 25)
- **Web Container:** Apache Tomcat 10.1.x (`Jakarta EE 10` / `jakarta.servlet.*`)
- **Database:** MySQL 8.0+
- **Included Libraries (`src/main/webapp/WEB-INF/lib/`):**
  - `mysql-connector-j-8.4.0.jar` (MySQL JDBC Driver)
  - `jakarta.servlet.jsp.jstl-api-3.0.0.jar` (Jakarta JSTL API)
  - `jakarta.servlet.jsp.jstl-3.0.1.jar` (Jakarta JSTL Implementation)

---

## 2. Database Setup (MySQL)

1. Start your MySQL Server (`3306`).
2. Run the schema and seed scripts in order:
   ```sql
   SOURCE D:/Java Project/ShareCircle/database/01_schema.sql;
   SOURCE D:/Java Project/ShareCircle/database/02_seed_data.sql;
   ```
   Or via command line:
   ```powershell
   mysql -u root -p < "D:\Java Project\ShareCircle\database\01_schema.sql"
   mysql -u root -p < "D:\Java Project\ShareCircle\database\02_seed_data.sql"
   ```
3. Configure JDBC credentials in `src/main/resources/db.properties`:
   ```properties
   db.driver=com.mysql.cj.jdbc.Driver
   db.url=jdbc:mysql://localhost:3306/sharecircle?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&useUnicode=true&characterEncoding=UTF-8
   db.user=root
   db.password=YOUR_MYSQL_PASSWORD
   ```
   *(You can also override via environment variables `SHARECIRCLE_DB_URL`, `SHARECIRCLE_DB_USER`, `SHARECIRCLE_DB_PASSWORD`.)*

---

## 3. Eclipse IDE Setup (Dynamic Web Project)

1. Open **Eclipse IDE for Enterprise Java and Web Developers** (or Eclipse with Web Tools Platform / WTP).
2. Choose **File > Import > General > Existing Projects into Workspace**.
3. Browse to `D:\Java Project\ShareCircle` and click **Finish**.
4. Configure Server Runtime:
   - Open **Window > Preferences > Server > Runtime Environments > Add**.
   - Select **Apache Tomcat v10.1** and point to your Tomcat 10.1 directory.
5. Right-click `ShareCircle` > **Properties > Targeted Runtimes** and check **Apache Tomcat v10.1**.
6. Right-click `ShareCircle` > **Run As > Run on Server**.

---

## 4. Command-Line Build & Deploy (PowerShell + Tomcat)

Run the included build script to compile Java classes, package `build/ShareCircle.war`, and deploy to Tomcat:

```powershell
cd "D:\Java Project\ShareCircle"
powershell -ExecutionPolicy Bypass -File .\scripts\build-war.ps1 -Deploy
```

Start Apache Tomcat (`<TOMCAT_HOME>\bin\startup.bat`) and open:
- **Application Home:** `http://localhost:8080/ShareCircle/`

---

## 5. Seeded Test Accounts

| Role | Email | Password |
|---|---|---|
| Administrator | `admin@sharecircle.org` | `Admin@123` |
| Member (Ananya) | `ananya@sharecircle.org` | `Share@123` |
| Member (Rohan) | `rohan@sharecircle.org` | `Share@123` |
| Member (Meera) | `meera@sharecircle.org` | `Share@123` |
| Member (Karthik) | `karthik@sharecircle.org` | `Share@123` |
| Member (Priya) | `priya@sharecircle.org` | `Share@123` |
