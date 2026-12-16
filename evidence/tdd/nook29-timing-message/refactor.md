No refactor needed: the two-argument checkTiming now delegates to the new three-argument one, so the rule exists once;
the only change in callers is the word "block" in AdminService.block.
