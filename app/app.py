"""Flask routes for the support ticket portal."""

import os
import secrets

from flask import Flask, flash, redirect, render_template, request, url_for

from app import db
from app.validators import (
    ASSIGNEES,
    CATEGORIES,
    PRIORITIES,
    STATUSES,
    validate_ticket,
    validate_update,
)


def create_app():
    """Create the Flask application and initialize SQLite."""
    application = Flask(__name__)
    application.config["SECRET_KEY"] = os.environ.get(
        "SECRET_KEY", secrets.token_hex(32)
    )
    application.config["DATABASE_PATH"] = db.get_database_path()
    db.init_db(application.config["DATABASE_PATH"])

    @application.get("/")
    def index():
        filters = {
            field: request.args.get(field, "").strip()
            for field in ("status", "priority", "category", "assignee")
        }
        tickets = db.list_tickets(application.config["DATABASE_PATH"], filters)
        return render_template(
            "index.html",
            tickets=tickets,
            filters=filters,
            statuses=STATUSES,
            priorities=PRIORITIES,
            categories=CATEGORIES,
            assignees=ASSIGNEES,
        )

    @application.route("/tickets/new", methods=["GET", "POST"])
    def create():
        ticket = {}
        errors = {}

        if request.method == "POST":
            ticket, errors = validate_ticket(request.form)
            if not errors:
                ticket_id = db.create_ticket(
                    application.config["DATABASE_PATH"], ticket
                )
                flash("Ticket created successfully.", "success")
                return redirect(url_for("detail", ticket_id=ticket_id))
            flash("Please correct the highlighted fields.", "error")

        return render_template(
            "create.html",
            ticket=ticket,
            errors=errors,
            categories=CATEGORIES,
            assignees=ASSIGNEES,
            priorities=PRIORITIES,
        )

    @application.get("/tickets/<int:ticket_id>")
    def detail(ticket_id):
        ticket = db.get_ticket(application.config["DATABASE_PATH"], ticket_id)
        if ticket is None:
            flash("Ticket not found.", "error")
            return redirect(url_for("index"))
        return render_template(
            "detail.html",
            ticket=ticket,
            statuses=STATUSES,
            assignees=ASSIGNEES,
        )

    @application.post("/tickets/<int:ticket_id>/update")
    def update(ticket_id):
        if db.get_ticket(application.config["DATABASE_PATH"], ticket_id) is None:
            flash("Ticket not found.", "error")
            return redirect(url_for("index"))

        status, assignee, errors = validate_update(request.form)
        if errors:
            flash("Please choose a valid status and assignee.", "error")
        else:
            db.update_ticket(
                application.config["DATABASE_PATH"],
                ticket_id,
                status,
                assignee,
            )
            flash("Ticket updated successfully.", "success")
        return redirect(url_for("detail", ticket_id=ticket_id))

    @application.post("/tickets/<int:ticket_id>/delete")
    def delete(ticket_id):
        if db.delete_ticket(application.config["DATABASE_PATH"], ticket_id):
            flash("Ticket deleted.", "success")
        else:
            flash("Ticket not found.", "error")
        return redirect(url_for("index"))

    return application


app = create_app()


if __name__ == "__main__":
    app.run(
        host=os.environ.get("APP_HOST", "127.0.0.1"),
        port=int(os.environ.get("APP_PORT", "5000")),
    )
