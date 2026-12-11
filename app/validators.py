"""Validation rules for support ticket forms."""

import re

CATEGORIES = (
    "Bug",
    "Account Access",
    "Billing",
    "Feature Request",
    "General Support",
)

ASSIGNEES = (
    "Unassigned",
    "Rohan Verma",
    "Ananya Rao",
    "Vikram Nair",
)

PRIORITIES = ("Low", "Medium", "High")
STATUSES = ("Open", "In Progress", "Resolved", "Closed")

EMAIL_PATTERN = re.compile(r"^[^@\s]+@[^@\s]+\.[^@\s]+$")


def validate_ticket(form):
    """Validate create-ticket fields and return ticket data and errors."""
    ticket = {
        "title": form.get("title", "").strip(),
        "description": form.get("description", "").strip(),
        "requester_name": form.get("requester_name", "").strip(),
        "requester_email": form.get("requester_email", "").strip(),
        "category": form.get("category", "").strip(),
        "assignee": form.get("assignee", "Unassigned").strip(),
        "priority": form.get("priority", "").strip(),
        "status": "Open",
    }
    errors = {}

    for field, label in (
        ("title", "Title"),
        ("description", "Description"),
        ("requester_name", "Requester name"),
        ("requester_email", "Requester email"),
    ):
        if not ticket[field]:
            errors[field] = f"{label} is required."

    if ticket["requester_email"] and not EMAIL_PATTERN.fullmatch(
        ticket["requester_email"]
    ):
        errors["requester_email"] = "Enter a valid email address."

    if ticket["category"] not in CATEGORIES:
        errors["category"] = "Choose a valid category."
    if ticket["assignee"] not in ASSIGNEES:
        errors["assignee"] = "Choose a valid assignee."
    if ticket["priority"] not in PRIORITIES:
        errors["priority"] = "Choose a valid priority."

    return ticket, errors


def validate_update(form):
    """Validate status and assignee values from the detail form."""
    status = form.get("status", "").strip()
    assignee = form.get("assignee", "").strip()
    errors = {}

    if status not in STATUSES:
        errors["status"] = "Choose a valid status."
    if assignee not in ASSIGNEES:
        errors["assignee"] = "Choose a valid assignee."

    return status, assignee, errors
