# Change log - Version 2 (project) against assignment-v1

Baseline: tag `assignment-v1` (the assignment code with the Part D fixes). The files in the repository root are not changed. Version 2 is in `project-v2/`.

## Components
| Component | Status | What changed and why |
|---|---|---|
| Item | Reused | No change. |
| ItemManager | Reused | No change. |
| ProcessResult | Reused | No change. |
| Request | Changed | Added a priority (1 HIGH, 2 NORMAL, 3 LOW). The old 4-argument constructor still works and gives priority 2, so assignment requests keep their arrival numbers and statuses. Added a constructor that takes a status, for loading. |
| Validator | Changed | Added priority limits and a priority check. Names with tab or line-break characters are refused, because the snapshot file uses tabs. The snapshot loader reuses these checks. |
| RequestManager | Changed | New 4-argument registerRequest with a priority. The old 3-argument call still works. Requests are added to the history only (no separate queue). |
| Storage | Changed | The pending queue is removed. Pending requests are the history entries with status PENDING, in arrival order. Added next-arrival get/set and replaceWith for loading. |
| Processor | Changed | Takes a mode for the whole batch. PRIORITY sorts the pending requests with MergeSorter. The stock decision is the same in both modes. Counts stock checks and sort comparisons. |
| Reporter | Changed | History shows the priority. New request summary. |
| Main | Changed | Options 1 to 8 keep their numbers. Added options 9 to 12, the priority prompt, the mode prompt and the stock-before display. |
| MergeSorter | New | Recursive merge sort with a comparison counter. No library sorting for the pending requests. |
| SnapshotManager | New | Saves and loads the tab-separated snapshot. All-or-nothing load. |
| NonFunctionalChecks | New | Measures sorting and save/load on 1000 requests. |

## Baseline faults and how they were handled
| Baseline fault or risk | Handling in Version 2 |
|---|---|
| F1: a failed sample data load left half the data in memory (found in assignment Part D) | Fixed in assignment-v1. Version 2 uses the same check-first approach for both sample datasets, and the snapshot loader follows the same rule: check everything first, then replace. |
| F2: misleading message for oversized numbers (assignment Part D) | Fixed in assignment-v1. Version 2 keeps the wording. |
| F3: README showed JDK 21 but the program was run on JDK 25 (assignment Part D) | Fixed in assignment-v1. Version 2 README states JDK 25. |
| Risk noted in assignment Part E: Processor took a request off the queue before deciding it | Removed. Pending requests are read from the history, and a status changes only after the stock decision. An error in the middle can no longer leave a request off the queue but still PENDING. |
| Menu: sample data option sat below Exit | Kept as it is, so the old regression test inputs still work. New options are added after it. |

## Faults found while integrating Version 2
(Add here any defect you actually meet while building and testing, with the fix and the test that now covers it. Leave this line out if there were none and rely on the tested risks in the report.)
