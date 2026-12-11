# Support Ticket Management Portal with Selenium Automation

A full-stack support ticket tracking web application built with Python, Flask, and SQLite, paired with an automated browser test suite built with Java, Selenium WebDriver, TestNG, and Maven.

This repository is structured for clarity and readability, uses only sample/placeholder data, and keeps local database and build artifacts out of Git.

---

## Project layout

```text
support-ticket-portal-selenium/
├── .gitignore
├── requirements.txt
├── app/
│   ├── app.py                 # Flask routes, request handling, and flash messages
│   ├── db.py                  # SQLite connection helper and table initialization
│   ├── validators.py          # Server-side input validation
│   └── templates/
│       ├── base.html
│       ├── index.html
│       ├── create.html
│       └── detail.html
├── selenium-tests/
│   ├── pom.xml                # Maven, Selenium, and TestNG configuration
│   ├── testng.xml             # TestNG suite configuration
│   └── src/test/java/
│           ├── pages/
│           │   ├── TicketListPage.java
│           │   ├── CreateTicketPage.java
│           │   └── TicketDetailPage.java
│           └── tests/
│               └── TicketWorkflowTest.java
└── README.md
```

The runtime SQLite database is stored at `tickets.db` locally and is ignored by Git. All sample requester names and email addresses are fictional.

## Start the Flask portal

### 1. Create a Python environment

Python 3.10 or newer is recommended:

```bash
python -m venv .venv
source .venv/bin/activate
```

On Windows PowerShell, activate it with:

```powershell
.venv\Scripts\Activate.ps1
```

### 2. Install dependencies and run Flask

```bash
pip install -r requirements.txt
python -m app.app
```

Open `http://127.0.0.1:5000` in a browser.

The database and three fictional sample tickets are created automatically on startup. You can override local settings:

- `APP_HOST`: Flask bind address (default `127.0.0.1`)
- `APP_PORT`: Flask port (default `5000`)
- `TICKETS_DB_PATH`: SQLite database path
- `SECRET_KEY`: local Flask session secret

Do not store real personal details or secrets in this repository.

## Run the Selenium tests

### 1. Requirements

Install:

- Java 17 or newer
- Maven 3.8 or newer
- Google Chrome or Chromium

Start the Flask portal first.

### 2. Run the TestNG suite

From the repository root:

```bash
cd selenium-tests
mvn test
```

The suite uses Chrome in headless mode by default. It creates uniquely named dummy tickets and deletes them during cleanup.

### 3. Configure the browser tests

Use environment variables:

```bash
APP_URL=http://127.0.0.1:5000 HEADLESS=true mvn test
```

Or Maven system properties:

```bash
mvn test -Dapp.url=http://127.0.0.1:5000 -Dheadless=false
```

The system property takes precedence over the corresponding environment variable:

- `app.url` or `APP_URL`
- `headless` or `HEADLESS`

The default base URL is `http://127.0.0.1:5000`, and the default headless value is `true`.

## Git hygiene

Before committing:

```bash
git status
git diff
```

The `.gitignore` excludes Python caches and virtual environments, SQLite databases, Maven build output, Java class files, TestNG reports, environment files, and editor settings.
