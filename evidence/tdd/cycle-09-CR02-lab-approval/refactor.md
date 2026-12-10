# Cycle 09 – refactor step

No separate refactor commit. approve and reject share one private method (`decide`) from the start,
reusing `requireStatus` from cycle 07. The cancel state check was replaced by `holdsRoom()` so the
rule 'a booking that holds the room can be cancelled' is stated once.
