# Cycle 12 (member kit M-3) – refactor step

No refactoring. The check runs first in book(), before the time rules, so a closed room is reported as
closed even when the requested interval is also invalid.
