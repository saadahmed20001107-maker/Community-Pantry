# Community Pantry Management System - Version 2 (Individual Project)

BIT1244 Software Fundamentals, Individual Project (Sep-Dec 2026)
Student: Saad Ahmed (SCSJ2600401)

Version 2 extends my assignment code (Version 1, tag `assignment-v1`, files in the repository root, not changed).

## Requirements
- JDK 17 or newer (run and checked in Eclipse with JDK 25)
- Eclipse IDE for Java Developers (console interface only)

## Main class
`Main` (default package; keep all the `.java` files together in the project's `src` folder).
A second class with a main method, `NonFunctionalChecks`, runs the two measurable checks used in Part D.

## How to run in Eclipse
1. File > New > Java Project, give it a name (for example `Community_pantry_v2`) and untick "Create module-info.java".
2. Copy all the `.java` files from this folder into the project's `src` folder (default package).
3. Right-click `Main.java` > Run As > Java Application, then type the menu number in the Console tab and press Enter.
4. Quick demo: choose 9 (load project sample data), 4 then 2 (process in PRIORITY mode), 10 (summary), 11 (save snapshot).
5. Restart, choose 12 (load snapshot), 4 then 2 again: nothing is pending and the stock does not change.

## Menu
| No. | Function |
|---|---|
| 1 | Register item |
| 2 | Find item |
| 3 | Register request (priority 1 HIGH, 2 NORMAL, 3 LOW; Enter = 2) |
| 4 | Process pending requests (asks for FIFO or PRIORITY for the whole batch) |
| 5 | Display all request statuses / history |
| 6 | List low-stock items (threshold 0 or more) |
| 7 | Exit |
| 8 | Load assignment sample data (original dataset, all requests priority 2) |
| 9 | Load project sample data (the four requests with priorities) |
| 10 | Show request summary (PENDING, FULFILLED, REJECTED) |
| 11 | Save snapshot to file |
| 12 | Load snapshot from file |

Options 1 to 8 keep their Version 1 numbers so the earlier test steps still work.

## Snapshot file format (tab-separated text)
```
PANTRY_SNAPSHOT <TAB> 2
ITEM    <TAB> itemId    <TAB> name       <TAB> stock
REQUEST <TAB> requestId <TAB> itemId     <TAB> quantity <TAB> arrival <TAB> priority <TAB> status
```
- Items are written first, then requests in arrival order. Stock is the current stock. Loading never deducts stock again.
- On load every line is checked with the same rules as the keyboard input (ID formats, name 1-40 characters, stock 0-1000, quantity 1-1000, priority 1-3, status PENDING/FULFILLED/REJECTED, positive arrival number).
- A file is refused if a line is malformed, an ID or arrival number is repeated, or a request points at an item that is not in the file. The whole file is checked before anything is replaced, so a failed load leaves the current data unchanged.
- After a load the next arrival number is the largest stored arrival number plus one.

## Files
| File | Role |
|---|---|
| Main.java | Menu / user interface |
| Validator.java | Input / validation (also used by the snapshot loader) |
| ItemManager.java | Item management |
| RequestManager.java | Request management |
| Storage.java | Storage (HashMap for items, ArrayList history; pending requests are read from the history) |
| MergeSorter.java | My own recursive merge sort (priority, then arrival) |
| Processor.java | Processing (FIFO or PRIORITY, same stock decision) |
| SnapshotManager.java | Save and load snapshots |
| Reporter.java | Reporting (history, summary, stock, low stock) |
| Item.java, Request.java, ProcessResult.java | Data classes |
| NonFunctionalChecks.java | Two measurable checks on 1000 requests |
| CHANGELOG.md | Reused, changed and new components, baseline faults and corrections |
| TestData.md | Datasets, test inputs and expected results (regression set marked) |
| sample_snapshot_priority_processed.tsv | Snapshot of the processed PRIORITY run |

## Notes
- All data is invented pantry data.
- AI assistance: the Version 2 code was drafted with Claude from my Version 1 code and the project brief. I read it, traced the FIFO and PRIORITY runs by hand, ran every test myself and checked the results against my hand traces.
