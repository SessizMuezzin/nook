-- CR-02: who approved or rejected a pending computer-lab booking, and when.
-- Expand-only migration (nullable columns, nothing dropped or renamed) so release 0.1.0
-- can still run on this schema after a rollback (ADR-005).
ALTER TABLE reservation ADD COLUMN decided_by VARCHAR(40);
ALTER TABLE reservation ADD COLUMN decided_at TIMESTAMP;
