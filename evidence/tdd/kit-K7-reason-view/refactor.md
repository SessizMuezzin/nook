No refactor needed: the change is one new record component and one getter call in ReservationView.of; nothing is duplicated.
The existing reason note in app.js (closedReason || rejectionReason) already uses the field, so no UI code changed.
