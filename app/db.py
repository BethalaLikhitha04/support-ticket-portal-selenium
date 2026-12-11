"""SQLite database setup and ticket data access."""

import os
import sqlite3
from pathlib import Path


def get_database_path():
    """Return the configured database path or the local project default."""
    project_root = Path(__file__).resolve().parent.parent
    return os.environ.get("TICKETS_DB_PATH", str(project_root / "tickets.db"))


def get_connection(database_path):
    """Open a SQLite connection with named row access."""
    connection = sqlite3.connect(database_path)
    connection.row_factory = sqlite3.Row
    return connection


def init_db(database_path):
    """Create the tickets table and seed fictional sample records once."""
    Path(database_path).parent.mkdir(parents=True, exist_ok=True)

    with get_connection(database_path) as connection:
        connection.execute(
            """
            CREATE TABLE IF NOT EXISTS tickets (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                title TEXT NOT NULL,
                description TEXT NOT NULL,
                requester_name TEXT NOT NULL,
                requester_email TEXT NOT NULL,
                category TEXT NOT NULL,
                assignee TEXT NOT NULL,
                priority TEXT NOT NULL,
                status TEXT NOT NULL,
                created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP
            )
            """
        )

        count = connection.execute("SELECT COUNT(*) FROM tickets").fetchone()[0]
        if count == 0:
            sample_tickets = [
                (
                    "Unable to sign in",
                    "The sample account displays a sign-in error in the demo.",
                    "Demo Requester",
                    "demo.requester@example.com",
                    "Account Access",
                    "Rohan Verma",
                    "High",
                    "Open",
                ),
                (
                    "Invoice data looks incorrect",
                    "Please review the fictional invoice total in the test workspace.",
                    "Demo Customer",
                    "demo.customer@example.com",
                    "Billing",
                    "Ananya Rao",
                    "Medium",
                    "In Progress",
                ),
                (
                    "Feature suggestion",
                    "A fictional request to add an export button to reports.",
                    "Demo Product User",
                    "demo.product@example.com",
                    "Feature Request",
                    "Vikram Nair",
                    "Low",
                    "Resolved",
                ),
            ]
            connection.executemany(
                """
                INSERT INTO tickets (
                    title, description, requester_name, requester_email,
                    category, assignee, priority, status
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """,
                sample_tickets,
            )


def list_tickets(database_path, filters=None):
    """Return tickets, optionally filtered by workflow fields."""
    filters = filters or {}
    conditions = []
    values = []

    for field in ("status", "priority", "category", "assignee"):
        value = filters.get(field)
        if value:
            conditions.append(f"{field} = ?")
            values.append(value)

    query = "SELECT * FROM tickets"
    if conditions:
        query += " WHERE " + " AND ".join(conditions)
    query += " ORDER BY created_at DESC, id DESC"

    with get_connection(database_path) as connection:
        return connection.execute(query, values).fetchall()


def get_ticket(database_path, ticket_id):
    """Return one ticket or None when the ID does not exist."""
    with get_connection(database_path) as connection:
        return connection.execute(
            "SELECT * FROM tickets WHERE id = ?", (ticket_id,)
        ).fetchone()


def create_ticket(database_path, ticket):
    """Insert a ticket and return its new ID."""
    fields = (
        "title",
        "description",
        "requester_name",
        "requester_email",
        "category",
        "assignee",
        "priority",
        "status",
    )
    with get_connection(database_path) as connection:
        cursor = connection.execute(
            """
            INSERT INTO tickets (
                title, description, requester_name, requester_email,
                category, assignee, priority, status
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """,
            tuple(ticket[field] for field in fields),
        )
        return cursor.lastrowid


def update_ticket(database_path, ticket_id, status, assignee):
    """Update status and assignee for a ticket."""
    with get_connection(database_path) as connection:
        cursor = connection.execute(
            "UPDATE tickets SET status = ?, assignee = ? WHERE id = ?",
            (status, assignee, ticket_id),
        )
        return cursor.rowcount > 0


def delete_ticket(database_path, ticket_id):
    """Delete a ticket and report whether it existed."""
    with get_connection(database_path) as connection:
        cursor = connection.execute(
            "DELETE FROM tickets WHERE id = ?", (ticket_id,)
        )
        return cursor.rowcount > 0
