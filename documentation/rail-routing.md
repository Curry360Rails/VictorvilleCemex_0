# Rail Routing and Multi-Agent Conflict Management

**Platform:** AnyLogic Rail Library and Java; graph algorithms.  
**State:** routing algorithms refined; conflict arbitration explored.

## Route problem
Route from a source track + offset to a destination track + offset while respecting railcars, occupancy, switches and train length. Explored A* and moved to Dijkstra-based routing. Intermediate occupied tracks should generally be excluded. Destination tracks can be partially occupied if the required interval is unobstructed. Same-track routing needs its own obstruction and no-movement semantics.

Acute-angle rules can force a train-length movement onto a third track before reversing direction. Check railcars not belonging to the routed train between critical points, rather than treating whole tracks as simple free/busy flags.

## Multi-agent coordination
Explored multiple agents with routes on an undirected graph and exclusive node occupancy. Priorities combine an agent's ranking with distance to the next conflict. Shared/overlapping zones raise reservation, deadlock and fairness questions. Conflict zones may be precomputed or evaluated on demand.

## Open
Implement and test reservations/release, deadlock avoidance and starvation/fairness; build adversarial network layouts; validate against AnyLogic Rail Library behavior.

**See also:** [terminal simulation](oakland-terminal.md), [rail terrain pipeline](gis-rail-terrain.md).

## Train loading/dumping custom block — 2026-11-30 draft update

Source: user-supplied trainloadingunloading.zip, containing test3D.alpx and split agents Main and TrainLoadUnload. TrainAutoMove is referenced from the external easy_train_routing library; the supplied project does not contain its current implementation.

Implemented a local TrainLoadUnload custom block with track, metre offset, first-car/last-car direction, commodity, load/dump operation, and continuous/stop-per-car mode. Optional defaults: 4,000 tonnes/hour, 1 m/s approach, automatic safe crawl speed. These defaults are illustrative, not client operating data. Station movement uses native TrainMoveTo automatic routing with a fixed direction. Special switch maneuvers and direction-changing approaches remain the responsibility of upstream routing.

Cargo state follows railcar identity through a shared runtime ledger, separate from movement. It tracks commodity, capacity, amount, serviceability, and completed loading/dumping counts. Locomotives must be marked explicitly; incompatible commodities and already-completed cars are skipped. Initial cargo must be initialized at car creation. Snapshot restoration and Fluid Library/inventory integration are not implemented.

Verified outside AnyLogic: 186 cargo/planning Java assertions passed; block and test Java bodies compiled against minimal stubs; native XML structure and connector references checked. Native AnyLogic compilation and execution remain unverified because the editing environment has no AnyLogic installation.

Created TrainLoadUnloadTests.alp with 11 native scenarios: all eight operation/mode/direction combinations, incompatible/no-work bypass, repeated dumping, and loading followed by reverse dumping. Assertions cover mass balance, service motion, timing bounds, and final alignment. Run the experiment in AnyLogic before treating the block as validated. The original model also has a separate connected demonstration station; its existing routing example and external libraries are retained.

Proposed replacement for docs/projects/rail-routing.md. No repository commit was made; approval is required before committing this documentation update.

## December 1 regression revision (proposed)

User-reported native failures exposed hardcoded 10 m geometry, mutable SelectOutput conditions, and slow approach movement. Revised model (3).zip uses geometry-derived independent assertions, a latched final-step decision, a premature-exit guard, and separate approach/crawl speeds. Rolling mode retains all physical vehicle intervals. Standalone Java tests: 198 assertions passed; revised native run pending. No repository changes committed.


### Car-owned cargo state
TestRailCar owns `public final RailCargo.State cargo`, initialized empty with capacity 118 tonnes. `getCargoState()` exposes this record to RailCargo; other car types must provide the same public accessor. `setCargo` updates the existing record. The station planning and movement logic are unchanged. Native AnyLogic compilation and execution remain to be verified.
