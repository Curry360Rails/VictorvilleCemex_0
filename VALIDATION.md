# Validation

## Executed outside AnyLogic

- Compiled the actual RailCargo and RailCargoTests Java sources with Java 21.
- Ran RailCargoTests: **186 assertions passed**.
- Compiled the block's additional Java code and the native test harness against minimal API stubs. This checks Java syntax and internal type consistency; it does not verify AnyLogic APIs or generated classes.
- Parsed both native model files and verified unique element IDs, experiment structure, connector object/port references, service offset units, identical block/cargo code, and removal of copied Oakland-specific references.
- Verified the standalone native test model contains 11 tracks, 13 station instances, and no terrain objects or external custom library requirements.
- Verified CRLF text files and excluded compiled Java/Python files from the deliverable.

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

## Remaining checks

- Compile and run both models in the user's AnyLogic 8.9.10 installation.
- Run the standalone native regression experiment to completion.
- Check the original connected example after restoring its terrain file and custom libraries.
- Validate a real facility route, train lengths, rates, capacities, queue behavior, downstream backpressure, and changing yard occupancy. The tests do not claim to validate the external TrainAutoMove library or its switch/reversal behavior.
- Snapshot restoration is intentionally outside the supported runtime cargo ledger behavior.
