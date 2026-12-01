# Validation

## Executed for this revision

- Compiled the standalone Java sources and ran RailCargoTests: **198 assertions passed** (including mixed-length and 14.1 m endpoint regressions).
- Parsed the revised native XML and confirmed both embedded Java classes match the standalone files.
- Inspected completion selectors, approach/spotting speed expressions and rolling speed expression in XML.
- No native AnyLogic compiler or engine is available here. The revised native agent code and event ordering are not runtime-verified.

## Native AnyLogic tests created, not executed here

Open TrainLoadUnloadTests.alp and run RunLoadingDumpingTests. Each train has a locomotive, a partially filled coal car, an incompatible coke car, and another full or empty coal car. Separate tracks prevent the scenarios from obstructing each other.

| Scenario | Operation | Mode | Direction | Expected primary tonnes |
| --- | --- | --- | --- | ---: |
| 0 | Dump | Stop per car | Forward | 168 |
| 1 | Load | Stop per car | Forward | 186 |
| 2 | Dump | Constant speed | Forward | 168 |
| 3 | Load | Constant speed | Forward | 186 |
| 4 | Dump | Stop per car | Reverse | 168 |
| 5 | Load | Stop per car | Reverse | 186 |
| 6 | Dump | Constant speed | Reverse | 168 |
| 7 | Load | Constant speed | Reverse | 186 |
| 8 | Dump incompatible cargo | No work | Forward | 0 |
| 9 | Dump, then dump again | Stop per car | Forward | 168, then 0 |
| 10 | Load, then reverse and dump | Stop per car | Both | 186 added, then 236 removed |

Assertions check final cargo, transfer totals, locomotive/commodity exclusion, zero-work movement, actual speed during sampled service, final leading-end alignment, minimum service duration, repeated operation, and round-trip mass conservation. Successful execution prints `ALL 11 NATIVE SCENARIOS PASSED` and finishes the run. A native compile error or failed assertion means that native validation remains unsuccessful and must be corrected before deployment.

The pure Java tests also cover variable car lengths, partial transfer progress, idempotent completion, cargo identity after recoupling, empty trains, out-of-range service footprint, excessive crawl speed, invalid rate/capacity/amount/commodity, and reverse placement geometry.

## Expected geometry

For four 14.1 m vehicles (indices 0 locomotive, 1 coal, 2 coke, 3 coal), at station offset 500 m:

| Scenarios | Expected leading-end offset (m) |
| --- | ---: |
| 0, 1, 9 | 549.35 |
| 2, 3 | 556.40 |
| 4, 5 | 464.75 |
| 6, 7 | 443.60 |
| 8 | 200.00 |
| 10 (return station at 400) | 364.75 |

Rolling endpoints deliberately include the trailing locomotive in reverse travel, unlike the earlier observed premature exit. Assertions are calculated from actual vehicle lengths, not this table.

## Remaining checks

- Compile and run RunLoadingDumpingTests in AnyLogic; confirm all 11 scenarios complete.
- Verify that the latched routing condition remains stable across native block transmissions and that rolling speed is applied at the first service interval.
- Validate actual facility routing, occupancy and downstream backpressure separately.


### Car-owned cargo state
TestRailCar owns `public final RailCargo.State cargo`, initialized empty with capacity 118 tonnes. `getCargoState()` exposes this record to RailCargo; other car types must provide the same public accessor. `setCargo` updates the existing record. The station planning and movement logic are unchanged. Native AnyLogic compilation and execution remain to be verified.
