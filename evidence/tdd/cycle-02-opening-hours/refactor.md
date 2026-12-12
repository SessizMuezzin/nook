# Cycle 02 – refactor step

Deferred on purpose: after GREEN, `checkTimeRules` held two rules in one method, which was still readable.
The next cycle (03) added two more rules to the same method; at that point the method was split into one
private method per rule (refactor commit 7e50fe3, cycle 03). One refactor for both cycles avoided doing it twice.
