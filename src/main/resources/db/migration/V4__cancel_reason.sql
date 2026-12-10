-- NOOK-18: reason given by staff when cancelling someone else's booking. Expand-only (ADR-005).
ALTER TABLE reservation ADD COLUMN closed_reason VARCHAR(200);
