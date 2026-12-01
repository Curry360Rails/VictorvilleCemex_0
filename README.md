# Train loading / dumping block

Open `TrainLoadUnloadTests.alp` first in AnyLogic 8.9.10 or newer. Run **RunLoadingDumpingTests**. It needs only the standard Rail and Process Modeling libraries and no 3D files. It calls the cargo/planning unit tests, runs 11 native scenarios, reports each result in the console, and finishes after all scenarios pass. A 3,000-second simulation-time watchdog fails a stalled test.

**Validation here:** 186 Java cargo/planning assertions passed. Java bodies for the block and test harness compiled against minimal API stubs. XML consistency checks passed. **AnyLogic compilation and native execution have not been performed:** this environment has no AnyLogic installation. The test model is provided for that remaining verification, not as evidence that the native scenarios passed.

## Files

- `trainloadingunloading_modified.alp`: your original model reassembled as one `.alp`, with the rewritten `TrainLoadUnload` block and a connected source → loading/dumping example → disposal demonstration on a separate straight track in Main. The original routing demonstration is retained. Restore your omitted `3d` folder beside this file, and retain your existing `easyTrainCouple` and `easy_train_routing` libraries to run the original model.
- `TrainLoadUnloadTests.alp`: separate, self-contained AnyLogic regression model using exactly the same block and cargo logic.
- `java/RailCargo.java`, `java/RailCargoTests.java`: the cargo/planning implementation and executable unit tests, also embedded in the AnyLogic models. No external Java files need to be added in AnyLogic.
- `VALIDATION.md`: performed checks, native scenario matrix, and remaining checks.
- `documentation/rail-routing.md`: proposed update to the existing repository document `docs/projects/rail-routing.md`. No repository commit was made.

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

**Snapshot limitation:** cargo uses a runtime weak-key registry. AnyLogic save/load snapshots and transfers between separate model processes are not supported by that registry. Persist/restore cargo explicitly before using those workflows.

## Statistics

The block exposes `trainsCompleted`, `carsCompleted`, `tonnesTransferred`, `lastTrainCars`, `lastTrainTonnes`, `lastTrainSeconds`, and `lastCrawlSpeed`. It also exposes runtime inspection methods used by the native tests: `isTransferring()`, `isRolling()`, `getActiveTrain()`, `getActiveQuantity()`, `getConfiguredCrawlSpeed()`, and `getCurrentCarIndex()`.

The new connected example in the original Main initializes four cars, excludes the first as a locomotive, and dumps the remaining three cars. Expected completed quantity is **354 tonnes**. The original model's existing routing behavior and its external library code are separate from this new example.
# VictorvilleCemex_0
