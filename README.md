# Train loading / dumping block

Open `TrainLoadUnloadTests.alp` first in AnyLogic 8.9.10 or newer. Run **RunLoadingDumpingTests**. It needs only the standard Rail and Process Modeling libraries and no 3D files. It calls the cargo/planning unit tests, runs 11 native scenarios, reports each result in the console, and finishes after all scenarios pass. A 3,000-second simulation-time watchdog fails a stalled test.

**Validation of this revision:** 198 standalone Java assertions passed; native XML parses and embedded Java matches the standalone sources. AnyLogic is not installed here, so native compilation and the 11-scenario run remain unverified.

## Files

- `TrainLoadUnloadTests.alp`: updated self-contained native regression model from model (3).zip.
- `java/RailCargo.java`, `java/RailCargoTests.java`: commented implementation and standalone regression tests, also embedded in the model.
- `VALIDATION.md`: current checks and expected outcomes.
- `documentation/rail-routing.md`: proposed repository documentation update; no commit made.

## December 1 revision

- Native alignment expectations use actual vehicle lengths in fixture order, independently of the service plan. Rolling mode traverses the entire consist; stopped mode ends at the last eligible car center.
- Completion routing uses `lastServiceStep`, captured at the start of each transfer, so advancing the index on exit cannot change the SelectOutput decision. A guard rejects premature station exit.
- Approach and spotting use `approachSpeedMps`; rolling service uses the computed crawl speed. The 3,000-second watchdog and diagnostics are retained.
- Comments explain the test harness, station lifecycle, cargo ledger, and planning code.

## Use the block

`TrainAutoMove` in the supplied project is an external routing-library component. Its current implementation is not contained in that project. This package implements the loading/dumping station as the local **TrainLoadUnload** custom flowchart block, replacing its copied, unresolved Oakland-specific implementation.

Drag TrainLoadUnload into a rail flowchart and connect its left `port` and right `port1`. The original port names are retained. Configure these six operational settings:

| Setting | Meaning |
| --- | --- |
| `track` | Track containing the loading/dumping point. |
| `offset` | Physical station location, in metres from the beginning of that track. |
| `forward` | `true`: first car leads; `false`: last car leads. This is train direction, not increasing/decreasing track offset. |
| `commodity` | Exact commodity string, e.g. `"coal"`; matching is case-sensitive. |
| `isLoading` | `true`: fill matching/empty cars to capacity; `false`: empty matching cars. |
| `constantSpeed` | `true`: process while each car passes the station; `false`: position each eligible car's centre at the station and stop for its transfer. |

Optional defaults: transfer rate **4,000 tonnes/hour**; approach/spotting speed **1 m/s**; crawl speed **0 = automatic**. These are example defaults, not calibrated CEMEX operating data. Automatic crawl speed is the slowest speed needed to finish any eligible car over its full physical length, capped at the approach speed. A positive crawl speed override is rejected if transfer capacity cannot finish a car in time. Required units are explicit in parameter labels; convert feet or mph when supplying numeric values.

The station queues trains and admits one at a time. It approaches the station using native TrainMoveTo automatic routing in the selected direction. Use your routing block upstream for routes requiring direction changes or special switch maneuvers. The station does not choose reversals or solve yard conflicts. Its service track must have a full train length beyond the point in the actual travel direction. A station behind the leading train end on the same track is rejected. No-work trains pass through without moving.

In stop mode, incompatible and already-completed cars do not receive dwell time. In constant-speed mode, every car physically passes the point; only eligible cars transfer material. Cargo changes are visible during service through a 0.1-second update event, with an exact final amount applied at each car's completion. Block-to-block rolling transitions retain the selected speed.

## Initialize actual cargo once

Cargo belongs to the railcar identity, not its position in a train. Use the shared `RailCargo` helper from TrainSource's **On exit** or your own car initialization logic. For example:

```java
for (int i = 0; i < train.size(); i++) {
    RailCargo.setCargo(train.getCar(i), "coal", 118, 118);
}
RailCargo.setCargo(train.getCar(0), "", 0, 118);
RailCargo.setLocomotive(train.getCar(0));
```

`setCargo(car, commodity, amountTonnes, capacityTonnes)` initializes a car. Call it at creation, not on every station entry. Cars with no explicit cargo record default to empty, serviceable cars with 118-tonne capacity. The Rail Library does not distinguish locomotives automatically; mark them explicitly. Cargo of another commodity is preserved; mixed-commodity filling is skipped. Reading `RailCargo.state(car)` exposes `commodity`, `amount`, `capacity`, `serviceable`, `loads`, and `dumps`.

The ledger follows the same car objects through coupling/decoupling and between station blocks. It models cargo amounts, not Fluid Library tanks, stockpiles, finite inventory, or belt flows. External train/car agent types are supported through their public generated Rail Library API; their existing custom cargo fields are not automatically synchronized with this ledger.

**Cargo ownership:** each TestRailCar owns a serializable RailCargo.State, exposed through getCargoState(). No static registry remains. Native AnyLogic snapshot restoration has not been tested.

## Statistics

The block exposes `trainsCompleted`, `carsCompleted`, `tonnesTransferred`, `lastTrainCars`, `lastTrainTonnes`, `lastTrainSeconds`, and `lastCrawlSpeed`. It also exposes runtime inspection methods used by the native tests: `isTransferring()`, `isRolling()`, `getActiveTrain()`, `getActiveQuantity()`, `getConfiguredCrawlSpeed()`, and `getCurrentCarIndex()`.

The original routing demonstration is not included in this uploaded test-only package.
# VictorvilleCemex_0


### Car-owned cargo state
TestRailCar owns `public final RailCargo.State cargo`, initialized empty with capacity 118 tonnes. `getCargoState()` exposes this record to RailCargo; other car types must provide the same public accessor. `setCargo` updates the existing record. The station planning and movement logic are unchanged. Native AnyLogic compilation and execution remain to be verified.
