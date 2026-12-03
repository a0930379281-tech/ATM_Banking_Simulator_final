# ATM Banking Simulator — Eclipse Java Project (NO FXML / NO Maven)

## Requirements
- JDK 25+ (Java 21 only with instructor approval)
- Compatible JavaFX SDK, MySQL 8+, MySQL Connector/J JAR

## Eclipse setup
1. Create a standard Java Project `ATM_Banking_Simulator` (do not create module-info.java). Import/copy the provided `src` packages.
2. Project Properties > Java Build Path > Libraries: JavaFX SDK `lib` JARs on Modulepath; MySQL Connector/J JAR on Classpath.
3. Run Configurations > Java Application > Main class: `ca.campusbank.atm.MainApp`.
4. VM arguments: `--module-path "C:\path\to\javafx-sdk\lib" --add-modules javafx.controls` (replace with your actual SDK path).
5. Start MySQL. Execute `database/campus_atm_db.sql` on a NEW database, followed by `database/optional_test_accounts.sql` for fictional test users. Do not rerun CREATE DATABASE if the database already exists.
6. Run Configurations > Environment: `ATM_DB_USER`, `ATM_DB_PASSWORD`, optionally `ATM_DB_URL`. Default URL: `jdbc:mysql://localhost:3306/campus_atm_db?useSSL=false&serverTimezone=UTC`.
7. Run MainApp as Java Application. JavaFX and Connector/J JARs are not bundled.

## Fictional sample accounts
- Account 10000001 / PIN 1234 / initial $5000.00
- Account 10000002 / PIN 5678 / initial $3000.00

## Concurrency test
Run `ca.campusbank.atm.ConcurrencyDemo` as Java Application, with Program argument `1` (sample account 1). It starts two threads trying to withdraw 75% of the same starting balance. Their combined withdrawal exceeds available funds. Expect only one success and a nonnegative final balance. Capture ACTUAL console and SQL results as evidence. Run on fictional data only; test withdrawals change balances.

## Submission
See `SUBMISSION_CHECKLIST.md` and `TECHNICAL_EXPLANATION.md`. Screenshots and a live demonstration must be captured/performed locally, not fabricated.

## Verification
Non-JavaFX source compiled successfully using javac 21. Full JavaFX and MySQL integration requires your local SDK, Connector/J and running MySQL database. No FXML, Maven, pom.xml or module-info.java is used.
