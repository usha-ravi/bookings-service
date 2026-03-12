# Workflow Logic

## Roles

- `USER`: can log in, create tasks/bookings, and view status
- `MANAGER`: can do everything a user can do, plus approve or reject pending tasks
- `ADMIN`: same approval capability as manager in this implementation, and useful for seeded system administration

## Task Lifecycle

1. A logged-in user submits the task form.
2. The system stores the task with:
   - status `PENDING`
   - creator user
   - assigned user
   - scheduled task date/time
   - priority
3. A console notification is logged to simulate sending a notification.
4. A manager or admin reviews the pending task from the dashboard or via the REST API.
5. The manager/admin changes the status to either `APPROVED` or `REJECTED`.
6. The system records the decision timestamp and logs another notification.

## Approval Rules

- Only `MANAGER` and `ADMIN` roles can transition a task away from `PENDING`
- A task cannot be transitioned back to `PENDING` through the approval endpoint
- Non-manager users receive an error if they attempt to approve or reject

## Views

- Dashboard cards summarize pending, approved, and rejected counts
- Task list supports status filtering and sorting by date or priority
- Calendar view groups scheduled bookings/tasks by date
- CSV export uses the same filters and sorting rules as the list view
