# Support Ticket Management Portal with Selenium Automation

A full-stack support ticket tracking web application built with Python, Flask, and SQLite, paired with an automated browser test suite built with Java, Selenium WebDriver, TestNG, and Maven.

This repository is structured for clarity and readability, uses only sample/placeholder data, and keeps local database and build artifacts out of Git.

---

## Project Structure

```text
support-ticket-portal-selenium/
├── app/
│   ├── app.py                 # Flask routes, request handling, and flash messages
│   ├── db.py                    # SQLite connection helper and automatic table initialization
│   ├── validators.py          # Server-side input validation rules
│   └── templates/             # Jinja2 HTML templates (ticket list, create, detail)
├── selenium-tests/
│   ├── pom.xml                # Maven dependencies (Selenium WebDriver, TestNG)
│   └── src/test/java/
│       ├── pages/             # Page Object Model classes (list, create, detail pages)
│       └── tests/             # TestNG end-to-end UI and validation test classes
├── .gitignore                 # Ignores Python caches, SQLite DBs, Maven build files, and .env
└── README.md                  # Setup and usage documentation
