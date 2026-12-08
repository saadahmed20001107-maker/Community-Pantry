# Test data - Community Pantry Management System, Version 2

Invented pantry data. Each test starts from a fresh run unless it says otherwise.
Menu: 8 = assignment dataset, 9 = project dataset, 4 = process (then 1 = FIFO or 2 = PRIORITY), 5 = history, 10 = summary, 11 = save, 12 = load.
When option 3 asks for a priority, press Enter to keep the default of 2.

## Assignment dataset (baseline regression, all requests priority 2)
Items:    R001 Rice packs 10 | O001 Oil bottles 4
Requests: Q001 R001 3 | Q002 O001 5 | Q003 R001 7
Expected in BOTH modes: Q001 FULFILLED (R001 7), Q002 REJECTED (O001 4), Q003 FULFILLED (R001 0). Final stock O001 = 4, R001 = 0. Low-stock report at 2: R001 only. Processing again: nothing pending, no stock change.

## Project dataset (priorities)
Items:    R001 Rice packs 10 | O001 Oil bottles 4
Requests: arrival 1 Q001 R001 3 priority 2 | 2 Q002 O001 5 priority 1 | 3 Q003 R001 8 priority 1 | 4 Q004 R001 2 priority 3
FIFO run (fresh):     order Q001, Q002, Q003, Q004 -> FULFILLED, REJECTED, REJECTED, FULFILLED. Stock checks 4. Final R001 = 5, O001 = 4.
PRIORITY run (fresh): order Q002, Q003, Q001, Q004 -> REJECTED, FULFILLED, REJECTED, FULFILLED. Stock checks 4. Merge sort comparisons 5. Final R001 = 0, O001 = 4.

## Tests (menu inputs, one per line, in order)
T1  baseline FIFO         8, 4, 1, 4, 1, 5, 6 with 2
T2  baseline PRIORITY     8, 4, 2, 5   (all priority 2 are ties, so the order stays the arrival order; comparisons 2)
T3  project FIFO          9, 4, 1, 10
T4  project PRIORITY      9, 4, 2, 10, then 11 with sample_snapshot_priority_processed.tsv   (Q002 and Q003 tie on HIGH; Q002 arrived first)
T5  empty list            4, 2  on a fresh run -> "No pending requests. Stock unchanged."
T6  one-element list      1 R001 "Rice packs" 5 | 3 Q001 R001 2 Enter | 4, 2 -> FULFILLED, stock 3, comparisons 0
T7  invalid inputs        8 | 3 Q009 R001 1 with priority 0, 4, abc (refused) | 4 with mode 3 and with Enter (refused) | 3 Q009 R001 1 Enter (accepted as #4)
T8  repeated processing   8, 4, 1, 4, 1 -> second run: "No pending requests. Stock unchanged."
T9  file round-trip       restart, 12 with sample_snapshot_priority_processed.tsv, 5, 4 with 2 -> history identical, stock unchanged; 3 Q005 R001 1 Enter -> arrival #5; 3 Q001 O001 1 Enter -> refused
T10 round-trip pending    9, 11 with pending_snapshot.tsv | restart, 12 with pending_snapshot.tsv, 4, 2 -> same result as T4
T11 bad file: status      copy the snapshot, change one FULFILLED to DONE, 9, 12 with the bad file -> refused, data unchanged
T12 bad file: duplicate   copy a REQUEST line and paste it below itself, 9, 12 -> refused, data unchanged
T13 bad file: unknown item  change R001 to Z999 on one REQUEST line, 9, 12 -> refused, data unchanged
T14 bad file: field count delete the last field (the status) of one REQUEST line, 9, 12 -> refused, data unchanged
T15 end-to-end            1 R002 Beans 6 | 3 Q001 R002 4 priority 1 | 3 Q002 R002 3 priority 3 | 3 Q003 R002 2 Enter | 4, 2 -> order Q001, Q003, Q002: FULFILLED, FULFILLED, REJECTED, R002 = 0 | 10 | 6 with 0 | 11 | restart | 12 | 4, 2 -> unchanged | 3 Q004 R002 1 Enter -> arrival #4
T16 assignment regression of invalid cases  8, 1 R001 "Rice packs" 99 (duplicate item) | 8, 4, 1, 3 Q001 O001 1 Enter (duplicate request after processing) | 1 O001 "Oil bottles" 4, 8 (sample clash: nothing changed) | 8, 4, 1, then 6 with 2, 4 and -1 (thresholds)
NFC1 and NFC2: run the class NonFunctionalChecks (merge sort of 1000 requests; save and load of 1000 requests).

Regression set (rerun after every change): T1, T2, T3, T4, T8, T9, T16.
