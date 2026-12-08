import { useEffect, useRef, useState, type FormEvent } from "react";
import { CalendarPlus, CarFront, RefreshCw, Route as RouteIcon, Save, WalletCards } from "lucide-react";
import type { PartnerMembership, PartnerRepository } from "../../core/application/PartnerRepository";
import {
  DataTable,
  EmptyState,
  formatDateTime,
  TripSchedule,
  VehicleCards,
  type OperationsRow,
} from "./OperationsPresentation";

type View = "overview" | "trips" | "vehicles" | "drivers" | "assignments" | "routes" | "bookings" | "manifest";
type ScheduleFieldId =
  | "trip-departure"
  | "trip-arrival"
  | "trip-cutoff"
  | "trip-capacity";
type TripFieldId = ScheduleFieldId | "trip-route" | "trip-assignment";
type ScheduleResult =
  | { error: string; field: ScheduleFieldId }
  | { departureAt: number; arrivalAt: number; cutoffAt: number };
type Props = {
  view: View;
  operatorId: string;
  repository: PartnerRepository;
  role: PartnerMembership["role"];
  canManage: boolean;
  publishAllowed?: boolean;
  onNavigate?: (view: "overview" | "trips" | "vehicles" | "drivers" | "assignments" | "routes" | "bookings" | "manifest") => void;
};

function record(value: unknown): OperationsRow {
  return typeof value === "object" && value !== null && !Array.isArray(value)
    ? value as OperationsRow
    : {};
}

function rows(value: unknown, key: string): OperationsRow[] {
  const data = record(value);
  return Array.isArray(data[key])
    ? data[key].filter((item): item is OperationsRow => typeof item === "object" && item !== null && !Array.isArray(item))
    : [];
}

export function OperationsWorkspace({
  view,
  operatorId,
  repository,
  role,
  canManage,
  publishAllowed = false,
  onNavigate,
}: Props) {
  const [data, setData] = useState<OperationsRow>({});
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [message, setMessage] = useState<string | null>(null);
  const [selectedTrip, setSelectedTrip] = useState("");

  async function load() {
    setLoading(true);
    setError(null);
    setData({});
    try {
      if (role === "ASSIGNED_DRIVER" && !["overview", "trips", "manifest"].includes(view)) {
        setError("This page is not available for your assigned-driver account.");
        return;
      }
      if (view === "overview" && role === "ASSIGNED_DRIVER") {
        setData(record(await repository.call("listOperatorTrips", { operatorId })));
        return;
      }
      if (view === "overview") {
        const [dashboard, tripData] = await Promise.all([
          repository.call("getOperatorOperationsDashboard", { operatorId }),
          repository.call("listOperatorTrips", { operatorId }),
        ]);
        setData({ ...record(dashboard), trips: rows(tripData, "trips") });
        return;
      }
      let result: unknown;
      if (view === "vehicles") result = await repository.call("listOperatorVehicles", { operatorId });
      if (view === "drivers") result = await repository.call("listOperatorDrivers", { operatorId });
      if (view === "assignments") result = await repository.call("listOperatorDriverAssignments", { operatorId });
      if (view === "routes") result = await repository.call("listOperatorRoutes", { operatorId });
      if (view === "trips") result = await repository.call("listOperatorTrips", { operatorId });
      if (view === "bookings" && selectedTrip) {
        result = await repository.call("listOperatorManualBookings", { operatorId, tripId: selectedTrip });
      }
      if (view === "manifest" && selectedTrip) {
        result = await repository.call("getOperatorTripManifest", { operatorId, tripId: selectedTrip });
      }
      if (result !== undefined) setData(record(result));
      else setData({});
    } catch (failure) {
      setError(failure instanceof Error ? failure.message : "This operation could not be loaded. Refresh and try again.");
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    if ((view !== "bookings" && view !== "manifest") || selectedTrip) void load();
  }, [view, operatorId, selectedTrip, role, repository]);

  async function mutate(name: string, payload: OperationsRow) {
    setLoading(true);
    setError(null);
    setMessage(null);
    try {
      await repository.call(name, payload);
      setMessage("Saved successfully.");
      await load();
    } catch (failure) {
      setError(failure instanceof Error ? failure.message : "This change could not be saved. Check the details and try again.");
    } finally {
      setLoading(false);
    }
  }

  if (loading && Object.keys(data).length === 0) {
    return <div className="workspace-loading" role="status" aria-live="polite">Loading your authorized operations…</div>;
  }

  if (view === "overview") {
    if (role === "ASSIGNED_DRIVER") {
      return (
        <section className="operations-dashboard">
          {error && <div className="alert alert--error" role="alert">{error}</div>}
          <div className="dashboard-intro">
            <p>Your current assigned service information, shared by your operator.</p>
            <button className="button button--secondary" type="button" onClick={() => void load()} disabled={loading}>
              <RefreshCw aria-hidden="true" />Refresh trips
            </button>
          </div>
          <TripSchedule
            rows={rows(data, "trips")}
            title="Your assigned trips"
            emptyTitle="No assigned trips"
            emptyMessage="Trips will appear here when an active assignment is available."
          />
        </section>
      );
    }

    const operationalMetrics: Array<[string, unknown]> = [
      ["Scheduled trips", data.scheduledTrips],
      ["Published trips", data.publishedTrips],
      ["Passenger bookings", data.passengerBookings],
      ["Available seats", data.availableSeats],
    ];
    const metrics = operationalMetrics
      .filter((metric): metric is [string, number] => typeof metric[1] === "number");
    const fleetMetrics: Array<[string, unknown]> = [
      ["Vehicles", data.registeredVehicles],
      ["Active drivers", data.activeDrivers],
      ["Active routes", data.activeRoutes],
    ];
    const fleetSummary = role === "OPERATOR_OWNER"
      ? fleetMetrics.filter((metric): metric is [string, number] => typeof metric[1] === "number")
      : [];

    return (
      <section className="operations-dashboard">
        {error && <div className="alert alert--error" role="alert">{error}</div>}
        <div className="dashboard-intro">
          <p>{role === "OPERATOR_OWNER"
            ? "A live view of your fleet and upcoming operations."
            : "Your service activity and upcoming departures."}</p>
          <button className="button button--secondary" type="button" onClick={() => void load()} disabled={loading}>
            <RefreshCw aria-hidden="true" />Refresh overview
          </button>
        </div>
        <TripSchedule
          rows={rows(data, "trips")}
          title="Upcoming departures"
          highlightNext
          emptyTitle="No upcoming departures"
          emptyMessage="Published or scheduled trips will appear here when available."
        />
        {metrics.length > 0 && (
          <div className="overview-metrics" aria-label="Authorized operations metrics">
            {metrics.map(([label, value]) => (
              <article className="metric-card" key={label}>
                <span>{label}</span><strong>{new Intl.NumberFormat("en-PH").format(value)}</strong>
              </article>
            ))}
          </div>
        )}
        {fleetSummary.length > 0 && (
          <section className="fleet-summary" aria-labelledby="fleet-summary-title">
            <div className="fleet-summary-heading">
              <p className="eyebrow">FLEET</p>
              <h2 id="fleet-summary-title">Fleet summary</h2>
            </div>
            <dl>
              {fleetSummary.map(([label, value]) => (
                <div key={label}><dt>{label}</dt><dd>{new Intl.NumberFormat("en-PH").format(value)}</dd></div>
              ))}
            </dl>
          </section>
        )}
        {canManage && onNavigate && (
          <section className="quick-actions" aria-labelledby="quick-actions-title">
            <div><p className="eyebrow">QUICK ACTIONS</p><h2 id="quick-actions-title">Prepare operations</h2></div>
            <div className="quick-action-list">
              <button className="button button--secondary" type="button" onClick={() => onNavigate("trips")}><CalendarPlus aria-hidden="true" />Create trip</button>
              <button className="button button--secondary" type="button" onClick={() => onNavigate("bookings")}><WalletCards aria-hidden="true" />Manual booking</button>
              {role === "OPERATOR_OWNER" && (
                <button className="button button--secondary" type="button" onClick={() => onNavigate("vehicles")}><CarFront aria-hidden="true" />Manage fleet</button>
              )}
              <button className="button button--secondary" type="button" onClick={() => onNavigate("routes")}><RouteIcon aria-hidden="true" />Routes and fares</button>
            </div>
          </section>
        )}
        {data.hasTurnaround === false && (
          <div className="setup-banner">
            <strong>Complete your setup</strong>
            <span>Create a route and assignment before preparing your first trip.</span>
          </div>
        )}
      </section>
    );
  }

  return (
    <section className="operations-workspace">
      <div className="section-toolbar">
        <button className="button button--secondary" type="button" onClick={() => void load()} disabled={loading}>
          <RefreshCw aria-hidden="true" />Refresh
        </button>
      </div>
      {error && <div className="alert alert--error" role="alert">{error}</div>}
      {message && <div className="alert alert--success" role="status">{message}</div>}

      {view === "vehicles" && (
        <>
          {canManage && <VehicleEditor onSave={(payload) => void mutate("saveOperatorVehicle", { operatorId, ...payload })} disabled={loading} />}
          <div className="vehicle-desktop-table">
            <DataTable
              key="vehicles"
              title="Vehicles"
              columns={[
                ["label", "Vehicle"],
                ["plate", "Plate"],
                ["seatCapacity", "Passenger seats"],
                ["status", "Status"],
                ["revision", "Revision"],
              ]}
              rows={rows(data, "vehicles")}
              emptyMessage="Register an approved vehicle to see its plate, passenger capacity, and current status."
            />
          </div>
          <VehicleCards rows={rows(data, "vehicles")} />
        </>
      )}

      {view === "drivers" && (
        <DataTable
          key="drivers"
          title="Drivers"
          columns={[["displayName", "Driver"], ["uid", "User ID"], ["status", "Status"], ["eligible", "Eligible"], ["revision", "Revision"]]}
          rows={rows(data, "drivers")}
          emptyMessage="Drivers with access to this operator workspace will appear here."
          action={canManage ? (row) => {
            const name = String(row.displayName ?? "driver");
            const action = row.status === "ACTIVE" ? "Deactivate" : "Activate";
            return (
              <button
                className="table-action"
                type="button"
                disabled={loading}
                aria-label={`${action} ${name}`}
                onClick={() => void mutate("setOperatorDriverStatus", {
                  operatorId,
                  driverUid: String(row.uid),
                  status: row.status === "ACTIVE" ? "INACTIVE" : "ACTIVE",
                  expectedRevision: Number(row.revision),
                })}
              >{action}</button>
            );
          } : undefined}
        />
      )}

      {view === "assignments" && (
        <>
          {canManage && <AssignmentEditor onSave={(payload) => void mutate("createOperatorDriverAssignment", { operatorId, requestId: crypto.randomUUID(), ...payload })} disabled={loading} />}
          <DataTable
            key="assignments"
            title="Assignments"
            columns={[["driverName", "Driver"], ["plate", "Vehicle plate"], ["status", "Status"], ["revision", "Revision"]]}
            rows={rows(data, "assignments")}
            emptyMessage="Driver and vehicle assignments will appear here when available."
          />
        </>
      )}

      {view === "routes" && (
        <>
          {canManage && <RouteEditor repository={repository} operatorId={operatorId} onSave={(payload) => void mutate("saveOperatorRoute", { operatorId, routeId: crypto.randomUUID(), expectedRevision: 0, ...payload })} disabled={loading} />}
          <DataTable
            key="routes"
            title="Routes and fares"
            columns={[["name", "Route"], ["origin", "Origin"], ["destination", "Destination"], ["fare", "Fare"], ["status", "Status"], ["revision", "Revision"]]}
            rows={rows(data, "routes")}
            emptyMessage="Approved service localities and saved route details will appear here."
          />
        </>
      )}

      {view === "trips" && (
        <>
          {canManage && (
            <TripEditor
              repository={repository}
              operatorId={operatorId}
              onSave={(payload) => void mutate("saveOperatorTripDraft", {
                operatorId,
                tripId: crypto.randomUUID(),
                expectedRevision: 0,
                routeRevision: 1,
                ...payload,
              })}
              disabled={loading}
            />
          )}
          <TripSchedule
            rows={rows(data, "trips")}
            title={role === "ASSIGNED_DRIVER" ? "Your assigned trips" : "Trip schedule"}
            emptyTitle={role === "ASSIGNED_DRIVER" ? "No assigned trips" : "No trips scheduled"}
            emptyMessage={role === "ASSIGNED_DRIVER"
              ? "Trips will appear here when an active assignment is available."
              : "Saved trips will appear here with their route, vehicle, departure time, and current status."}
            action={canManage ? (row) => {
              if (row.status !== "DRAFT") return null;
              const route = String(row.routeName ?? "trip");
              const departure = formatDateTime(row.departureAt);
              return (
                <button
                  className="table-action"
                  type="button"
                  disabled={loading || !publishAllowed}
                  aria-label={`Publish ${route} departing ${departure}`}
                  title={publishAllowed ? undefined : "Live trip publication requires separate owner approval"}
                  onClick={() => void mutate("publishOperatorTrip", {
                    operatorId,
                    tripId: String(row.id),
                    expectedRevision: Number(row.revision),
                  })}
                >Publish</button>
              );
            } : undefined}
          />
        </>
      )}

      {view === "bookings" && (
        <>
          <TripPicker repository={repository} operatorId={operatorId} value={selectedTrip} onChange={setSelectedTrip} />
          {selectedTrip ? (
            <>
              {canManage && (
                <BookingEditor
                  operatorId={operatorId}
                  tripId={selectedTrip}
                  onSave={(payload) => void mutate("saveOperatorManualBooking", {
                    operatorId,
                    tripId: selectedTrip,
                    bookingId: crypto.randomUUID(),
                    expectedRevision: 0,
                    ...payload,
                  })}
                  disabled={loading}
                />
              )}
              <DataTable
                key={`bookings-${selectedTrip}`}
                title="Manual bookings"
                columns={[["passengerName", "Passenger"], ["pickup", "Pickup"], ["dropoff", "Drop-off"], ["seats", "Seats"], ["totalFareCentavos", "Fare"], ["status", "Status"]]}
                rows={rows(data, "bookings")}
                emptyMessage="No manual bookings are recorded for this trip."
              />
            </>
          ) : (
            <EmptyState title="Choose a trip to view bookings" message="Select a trip above to review its manual bookings." />
          )}
        </>
      )}

      {view === "manifest" && (
        <>
          <TripPicker repository={repository} operatorId={operatorId} value={selectedTrip} onChange={setSelectedTrip} />
          {selectedTrip ? (
            <>
              {record(data.trip).name && (
                <div className="manifest-summary">
                  <div><span>Trip</span><strong>{String(record(data.trip).name)}</strong></div>
                  <div><span>Booked seats</span><strong>{String(record(data.trip).bookedSeats ?? "0")}</strong></div>
                  <div><span>Available seats</span><strong>{String(record(data.trip).availableSeats ?? "0")}</strong></div>
                </div>
              )}
              <DataTable
                key={`manifest-${selectedTrip}`}
                title="Passenger manifest"
                columns={[["passengerName", "Passenger"], ["pickup", "Pickup"], ["dropoff", "Drop-off"], ["seats", "Seats"], ["status", "Status"]]}
                rows={rows(data, "passengers")}
                emptyMessage="No passengers are listed for this trip."
              />
            </>
          ) : (
            <EmptyState title="Choose a trip to view the manifest" message="Select a trip above to open its authorized passenger manifest." />
          )}
        </>
      )}
    </section>
  );
}

function VehicleEditor({ onSave, disabled }: { onSave: (payload: OperationsRow) => void; disabled: boolean }) {
  const [plate, setPlate] = useState("");
  const [label, setLabel] = useState("");
  const [seats, setSeats] = useState("12");
  function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    onSave({ plate, label, seatCapacity: Number(seats), status: "ACTIVE", expectedRevision: 0 });
  }
  return (
    <form className="guided-form" onSubmit={submit} aria-labelledby="vehicle-editor-title">
      <h2 id="vehicle-editor-title">Register a vehicle</h2>
      <p className="form-intro">Add the vehicle details used when preparing a trip.</p>
      <div className="form-grid">
        <label htmlFor="vehicle-plate">Plate number
          <input id="vehicle-plate" name="plate" autoComplete="off" required value={plate} onChange={(event) => setPlate(event.target.value)} />
        </label>
        <label htmlFor="vehicle-label">Vehicle name
          <input id="vehicle-label" name="label" required value={label} onChange={(event) => setLabel(event.target.value)} />
        </label>
        <label htmlFor="vehicle-seats">Passenger seats
          <input id="vehicle-seats" name="seatCapacity" required type="number" min="1" step="1" value={seats} onChange={(event) => setSeats(event.target.value)} />
        </label>
      </div>
      <button className="button button--primary" type="submit" disabled={disabled}><Save aria-hidden="true" />Register vehicle</button>
    </form>
  );
}

function AssignmentEditor({ onSave, disabled }: { onSave: (payload: OperationsRow) => void; disabled: boolean }) {
  const [driverUid, setDriverUid] = useState("");
  const [plate, setPlate] = useState("");
  function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    onSave({ driverUid, plate: plate.toUpperCase().replace(/[ -]/g, "") });
  }
  return (
    <form className="guided-form" onSubmit={submit} aria-labelledby="assignment-editor-title">
      <h2 id="assignment-editor-title">Create an assignment</h2>
      <p className="form-intro">Connect an eligible driver with an active vehicle.</p>
      <div className="form-grid">
        <label htmlFor="assignment-driver">Driver UID
          <input id="assignment-driver" name="driverUid" autoComplete="off" required value={driverUid} onChange={(event) => setDriverUid(event.target.value)} />
        </label>
        <label htmlFor="assignment-plate">Vehicle plate
          <input id="assignment-plate" name="plate" autoComplete="off" required value={plate} onChange={(event) => setPlate(event.target.value)} />
        </label>
      </div>
      <button className="button button--primary" type="submit" disabled={disabled}><Save aria-hidden="true" />Create assignment</button>
    </form>
  );
}

function RouteEditor({
  repository,
  operatorId,
  onSave,
  disabled,
}: {
  repository: PartnerRepository;
  operatorId: string;
  onSave: (payload: OperationsRow) => void;
  disabled: boolean;
}) {
  const [name, setName] = useState("");
  const [localities, setLocalities] = useState<OperationsRow[]>([]);
  const [origin, setOrigin] = useState("");
  const [destination, setDestination] = useState("");
  const [fare, setFare] = useState("");
  const [loadingLocalities, setLoadingLocalities] = useState(false);
  const [localityError, setLocalityError] = useState<string | null>(null);
  const [fareError, setFareError] = useState<string | null>(null);
  const fareInputRef = useRef<HTMLInputElement>(null);

  async function loadLocalities() {
    setLoadingLocalities(true);
    setLocalityError(null);
    try {
      setLocalities(rows(await repository.call("listRouteLocalities", { operatorId }), "localities"));
    } catch (failure) {
      setLocalityError(failure instanceof Error ? failure.message : "Approved localities could not be loaded.");
    } finally {
      setLoadingLocalities(false);
    }
  }

  useEffect(() => {
    void loadLocalities();
  }, [operatorId, repository]);

  function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const centavos = Math.round(Number(fare) * 100);
    if (!Number.isSafeInteger(centavos) || centavos < 0) {
      setFareError("Enter a fare amount of zero or more, using up to two decimal places.");
      fareInputRef.current?.focus();
      return;
    }
    const originName = localities.find((item) => item.id === origin)?.name ?? "";
    const destinationName = localities.find((item) => item.id === destination)?.name ?? "";
    setFareError(null);
    onSave({
      name,
      status: "ACTIVE",
      stops: [{ localityId: origin, label: String(originName) }, { localityId: destination, label: String(destinationName) }],
      fares: [{ from: 0, to: 1, centavos }],
    });
  }

  return (
    <form className="guided-form" onSubmit={submit} aria-labelledby="route-editor-title">
      <h2 id="route-editor-title">Create a route</h2>
      <p className="form-intro">Routes can use only approved service localities.</p>
      {localityError && (
        <div className="alert alert--error" role="alert">
          <span>{localityError}</span>
          <button className="text-button" type="button" onClick={() => void loadLocalities()} disabled={loadingLocalities}>Retry localities</button>
        </div>
      )}
      {loadingLocalities && <p className="inline-loading" role="status">Loading approved localities…</p>}
      <div className="form-grid">
        <label htmlFor="route-name">Route name
          <input id="route-name" name="name" required value={name} onChange={(event) => setName(event.target.value)} />
        </label>
        <label htmlFor="route-origin">Origin
          <select id="route-origin" name="origin" required value={origin} onChange={(event) => setOrigin(event.target.value)} disabled={loadingLocalities || localities.length === 0}>
            <option value="">Choose locality</option>
            {localities.map((item) => <option value={String(item.id)} key={String(item.id)}>{String(item.name)}</option>)}
          </select>
        </label>
        <label htmlFor="route-destination">Destination
          <select id="route-destination" name="destination" required value={destination} onChange={(event) => setDestination(event.target.value)} disabled={loadingLocalities || localities.length === 0}>
            <option value="">Choose locality</option>
            {localities.map((item) => <option value={String(item.id)} key={String(item.id)}>{String(item.name)}</option>)}
          </select>
        </label>
        <label htmlFor="route-fare">Fare in PHP
          <input
            ref={fareInputRef}
            id="route-fare"
            name="fare"
            required
            type="number"
            min="0"
            step="0.01"
            value={fare}
            aria-invalid={Boolean(fareError)}
            aria-describedby={fareError ? "route-fare-error" : undefined}
            onChange={(event) => {
              setFare(event.target.value);
              if (fareError) setFareError(null);
            }}
          />
          {fareError && <span className="field-error" id="route-fare-error">{fareError}</span>}
        </label>
      </div>
      <button className="button button--primary" type="submit" disabled={disabled || loadingLocalities || localities.length === 0}><Save aria-hidden="true" />Save route</button>
    </form>
  );
}

function TripEditor({
  repository,
  operatorId,
  onSave,
  disabled,
}: {
  repository: PartnerRepository;
  operatorId: string;
  onSave: (payload: OperationsRow) => void;
  disabled: boolean;
}) {
  const draftKey = `treep.partner.tripDraft.${operatorId}`;
  const readDraft = () => {
    try {
      const value = sessionStorage.getItem(draftKey);
      return value ? JSON.parse(value) as Record<string, string> : {};
    } catch {
      return {};
    }
  };
  const initial = readDraft();
  const [routes, setRoutes] = useState<OperationsRow[]>([]);
  const [assignments, setAssignments] = useState<OperationsRow[]>([]);
  const [referencesLoading, setReferencesLoading] = useState(false);
  const [referencesError, setReferencesError] = useState<string | null>(null);
  const [routeId, setRouteId] = useState(initial.routeId ?? "");
  const [assignmentId, setAssignmentId] = useState(initial.assignmentId ?? "");
  const [departure, setDeparture] = useState(initial.departure ?? "");
  const [arrival, setArrival] = useState(initial.arrival ?? "");
  const [cutoff, setCutoff] = useState(initial.cutoff ?? "");
  const [capacity, setCapacity] = useState(initial.capacity ?? "12");
  const [step, setStep] = useState(1);
  const [validationError, setValidationError] = useState<string | null>(null);
  const [invalidField, setInvalidField] = useState<TripFieldId | null>(null);
  const stepHeadingRef = useRef<HTMLHeadingElement>(null);
  const routeSelectRef = useRef<HTMLSelectElement>(null);
  const assignmentSelectRef = useRef<HTMLSelectElement>(null);
  const departureRef = useRef<HTMLInputElement>(null);
  const arrivalRef = useRef<HTMLInputElement>(null);
  const cutoffRef = useRef<HTMLInputElement>(null);
  const capacityRef = useRef<HTMLInputElement>(null);

  useEffect(() => {
    sessionStorage.setItem(draftKey, JSON.stringify({ routeId, assignmentId, departure, arrival, cutoff, capacity }));
  }, [draftKey, routeId, assignmentId, departure, arrival, cutoff, capacity]);

  useEffect(() => {
    const frame = window.requestAnimationFrame(() => {
      const fieldRefs = {
        "trip-route": routeSelectRef,
        "trip-assignment": assignmentSelectRef,
        "trip-departure": departureRef,
        "trip-arrival": arrivalRef,
        "trip-cutoff": cutoffRef,
        "trip-capacity": capacityRef,
      };
      if (invalidField) fieldRefs[invalidField].current?.focus();
      else stepHeadingRef.current?.focus();
    });
    return () => window.cancelAnimationFrame(frame);
  }, [step, invalidField]);

  async function loadReferences() {
    setReferencesLoading(true);
    setReferencesError(null);
    try {
      const [routeData, assignmentData] = await Promise.all([
        repository.call("listOperatorRoutes", { operatorId }),
        repository.call("listOperatorDriverAssignments", { operatorId }),
      ]);
      setRoutes(rows(routeData, "routes"));
      setAssignments(rows(assignmentData, "assignments"));
    } catch (failure) {
      setReferencesError(failure instanceof Error ? failure.message : "Routes and assignments could not be loaded.");
    } finally {
      setReferencesLoading(false);
    }
  }

  useEffect(() => {
    void loadReferences();
  }, [operatorId, repository]);

  function continueToSchedule() {
    if (!routeId) {
      setValidationError("Choose a route before continuing.");
      setInvalidField("trip-route");
      routeSelectRef.current?.focus();
      return;
    }
    if (!assignmentId) {
      setValidationError("Choose a driver and vehicle assignment before continuing.");
      setInvalidField("trip-assignment");
      assignmentSelectRef.current?.focus();
      return;
    }
    setValidationError(null);
    setInvalidField(null);
    setStep(2);
  }

  function validSchedule(): ScheduleResult {
    const minute = 60_000;
    const departureAt = Math.floor(new Date(departure).getTime() / minute) * minute;
    const arrivalAt = Math.floor(new Date(arrival).getTime() / minute) * minute;
    const cutoffAt = Math.floor(new Date(cutoff).getTime() / minute) * minute;
    if (!departure) return { error: "Choose a departure date and time.", field: "trip-departure" };
    if (!arrival) return { error: "Choose an arrival date and time.", field: "trip-arrival" };
    if (!cutoff) return { error: "Choose a booking cutoff date and time.", field: "trip-cutoff" };
    if (![departureAt, arrivalAt, cutoffAt].every(Number.isSafeInteger)) {
      return { error: "Check the departure, arrival, and cutoff date and time.", field: "trip-departure" };
    }
    if (arrivalAt <= departureAt) return { error: "Arrival must be after departure.", field: "trip-arrival" };
    if (cutoffAt >= departureAt) return { error: "Booking cutoff must be before departure.", field: "trip-cutoff" };
    if (!Number.isSafeInteger(Number(capacity)) || Number(capacity) < 1) {
      return { error: "Passenger capacity must be a whole number greater than zero.", field: "trip-capacity" };
    }
    return { departureAt, arrivalAt, cutoffAt };
  }

  function continueToReview() {
    const result = validSchedule();
    if ("error" in result) {
      setValidationError(result.error);
      setInvalidField(result.field);
      const refs = {
        "trip-departure": departureRef,
        "trip-arrival": arrivalRef,
        "trip-cutoff": cutoffRef,
        "trip-capacity": capacityRef,
      };
      refs[result.field].current?.focus();
      return;
    }
    setValidationError(null);
    setInvalidField(null);
    setStep(3);
  }

  function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (!routeId || !assignmentId) {
      setStep(1);
      setValidationError(!routeId ? "Choose a route before saving this draft." : "Choose a driver and vehicle assignment before saving this draft.");
      setInvalidField(!routeId ? "trip-route" : "trip-assignment");
      return;
    }
    const schedule = validSchedule();
    if ("error" in schedule) {
      setStep(2);
      setValidationError(schedule.error);
      setInvalidField(schedule.field);
      return;
    }
    const routeRevision = Number(routes.find((item) => item.id === routeId)?.revision);
    if (!Number.isSafeInteger(routeRevision) || routeRevision < 0) {
      setStep(1);
      setValidationError("The selected route revision is unavailable. Refresh routes and try again.");
      setInvalidField("trip-route");
      return;
    }
    onSave({
      routeId,
      routeRevision,
      assignmentId,
      departureAt: schedule.departureAt,
      arrivalAt: schedule.arrivalAt,
      cutoffAt: schedule.cutoffAt,
      capacity: Number(capacity),
    });
  }

  const selectedRoute = routes.find((item) => item.id === routeId);
  const selectedAssignment = assignments.find((item) => item.id === assignmentId);

  return (
    <form className="guided-form trip-wizard" onSubmit={submit} aria-labelledby="trip-editor-title">
      <div className="form-section-heading">
        <p className="eyebrow">TRIP SETUP · STEP {step} OF 3</p>
        <h2 id="trip-editor-title" ref={stepHeadingRef} tabIndex={-1}>Create a trip</h2>
        <p>Prepare a draft using your current approved route, active assignment, and schedule.</p>
      </div>
      <ol className="trip-step-indicator" aria-label="Trip setup progress">
        {["Route and assignment", "Schedule and capacity", "Review"].map((label, index) => (
          <li aria-current={index + 1 === step ? "step" : undefined} key={label}>
            <span>{index + 1 < step ? <span aria-hidden="true">✓</span> : index + 1}</span>{label}
          </li>
        ))}
      </ol>
      {referencesError && (
        <div className="alert alert--error" role="alert">
          <span>{referencesError}</span>
          <button className="text-button" type="button" onClick={() => void loadReferences()} disabled={referencesLoading}>Retry routes and assignments</button>
        </div>
      )}
      {referencesLoading && <p className="inline-loading" role="status">Loading approved routes and assignments…</p>}
      {validationError && <p className="field-error" role="alert" id="trip-validation-error">{validationError}</p>}

      {step === 1 && (
        <>
          <div className="form-grid">
            <label htmlFor="trip-route">1. Route
              <select
                ref={routeSelectRef}
                id="trip-route"
                name="routeId"
                required
                value={routeId}
                aria-invalid={invalidField === "trip-route"}
                aria-describedby={invalidField === "trip-route" ? "trip-validation-error" : undefined}
                onChange={(event) => {
                  setRouteId(event.target.value);
                  setValidationError(null);
                  setInvalidField(null);
                }}
              >
                <option value="">Choose route</option>
                {routes.map((item) => <option value={String(item.id)} key={String(item.id)}>{String(item.name)}</option>)}
              </select>
            </label>
            <label htmlFor="trip-assignment">2. Driver and vehicle
              <select
                ref={assignmentSelectRef}
                id="trip-assignment"
                name="assignmentId"
                required
                value={assignmentId}
                aria-invalid={invalidField === "trip-assignment"}
                aria-describedby={invalidField === "trip-assignment" ? "trip-validation-error" : undefined}
                onChange={(event) => {
                  setAssignmentId(event.target.value);
                  setValidationError(null);
                  setInvalidField(null);
                }}
              >
                <option value="">Choose assignment</option>
                {assignments.map((item) => <option value={String(item.id)} key={String(item.id)}>{String(item.driverName)} — {String(item.plate)}</option>)}
              </select>
            </label>
          </div>
          {!referencesLoading && !referencesError && (routes.length === 0 || assignments.length === 0) && (
            <p className="empty-copy">
              {routes.length === 0 && assignments.length === 0
                ? "Create an active route and driver assignment before preparing a trip."
                : routes.length === 0
                  ? "Create an active route before preparing a trip."
                  : "Create an active driver assignment before preparing a trip."}
            </p>
          )}
          <div className="wizard-actions">
            <button className="button button--primary" type="button" onClick={continueToSchedule} disabled={disabled || referencesLoading}>
              Continue to schedule<ChevronRightIcon />
            </button>
          </div>
        </>
      )}

      {step === 2 && (
        <>
          <div className="form-grid">
            <label htmlFor="trip-departure">Departure date and time
              <input
                ref={departureRef}
                id="trip-departure"
                name="departureAt"
                required
                type="datetime-local"
                value={departure}
                aria-invalid={invalidField === "trip-departure"}
                aria-describedby={invalidField === "trip-departure" ? "trip-validation-error" : undefined}
                onChange={(event) => {
                  setDeparture(event.target.value);
                  setValidationError(null);
                  setInvalidField(null);
                }}
              />
            </label>
            <label htmlFor="trip-arrival">Arrival date and time
              <input
                ref={arrivalRef}
                id="trip-arrival"
                name="arrivalAt"
                required
                type="datetime-local"
                value={arrival}
                aria-invalid={invalidField === "trip-arrival"}
                aria-describedby={invalidField === "trip-arrival" ? "trip-validation-error" : undefined}
                onChange={(event) => {
                  setArrival(event.target.value);
                  setValidationError(null);
                  setInvalidField(null);
                }}
              />
            </label>
            <label htmlFor="trip-cutoff">Booking cutoff
              <input
                ref={cutoffRef}
                id="trip-cutoff"
                name="cutoffAt"
                required
                type="datetime-local"
                value={cutoff}
                aria-invalid={invalidField === "trip-cutoff"}
                aria-describedby={invalidField === "trip-cutoff" ? "trip-validation-error" : undefined}
                onChange={(event) => {
                  setCutoff(event.target.value);
                  setValidationError(null);
                  setInvalidField(null);
                }}
              />
            </label>
            <label htmlFor="trip-capacity">Passenger capacity
              <input
                ref={capacityRef}
                id="trip-capacity"
                name="capacity"
                required
                type="number"
                min="1"
                step="1"
                value={capacity}
                aria-invalid={invalidField === "trip-capacity"}
                aria-describedby={invalidField === "trip-capacity" ? "trip-validation-error" : undefined}
                onChange={(event) => {
                  setCapacity(event.target.value);
                  setValidationError(null);
                  setInvalidField(null);
                }}
              />
            </label>
          </div>
          <div className="wizard-actions wizard-actions--split">
            <button className="button button--secondary" type="button" onClick={() => { setValidationError(null); setStep(1); }}>
              Back
            </button>
            <button className="button button--primary" type="button" onClick={continueToReview} disabled={disabled}>
              Review trip<ChevronRightIcon />
            </button>
          </div>
        </>
      )}

      {step === 3 && (
        <>
          <div className="trip-review" aria-labelledby="trip-review-title">
            <h3 id="trip-review-title">Review your trip draft</h3>
            <dl className="trip-review-list">
              <div><dt>Route</dt><dd>{String(selectedRoute?.name ?? "Selected route")}</dd></div>
              <div><dt>Driver</dt><dd>{String(selectedAssignment?.driverName ?? "Selected assignment")}</dd></div>
              <div><dt>Vehicle</dt><dd>{String(selectedAssignment?.plate ?? "Not available")}</dd></div>
              <div><dt>Departure</dt><dd>{formatDateTime(new Date(departure).getTime())}</dd></div>
              <div><dt>Arrival</dt><dd>{formatDateTime(new Date(arrival).getTime())}</dd></div>
              <div><dt>Booking cutoff</dt><dd>{formatDateTime(new Date(cutoff).getTime())}</dd></div>
              <div><dt>Passenger capacity</dt><dd>{capacity}</dd></div>
            </dl>
            <p>Saving creates a draft only. Existing server rules remain authoritative when you save or publish a trip.</p>
          </div>
          <div className="wizard-actions wizard-actions--split">
            <button className="button button--secondary" type="button" onClick={() => setStep(2)}>Back to schedule</button>
            <button className="button button--primary" type="submit" disabled={disabled || !routeId || !assignmentId || !departure || !arrival || !cutoff}>
              {disabled ? "Saving draft…" : "Save trip draft"}
            </button>
          </div>
        </>
      )}
    </form>
  );
}

function ChevronRightIcon() {
  return <span aria-hidden="true">›</span>;
}

function TripPicker({
  repository,
  operatorId,
  value,
  onChange,
}: {
  repository: PartnerRepository;
  operatorId: string;
  value: string;
  onChange: (value: string) => void;
}) {
  const [trips, setTrips] = useState<OperationsRow[]>();
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);

  async function loadTrips() {
    setLoading(true);
    setError(null);
    try {
      setTrips(rows(await repository.call("listOperatorTrips", { operatorId }), "trips"));
    } catch (failure) {
      setError(failure instanceof Error ? failure.message : "Trips could not be loaded. Try again.");
      setTrips(undefined);
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    void loadTrips();
  }, [operatorId, repository]);

  return (
    <div className="guided-form trip-picker">
      <label htmlFor="selected-trip">Choose trip
        <select id="selected-trip" value={value} onChange={(event) => onChange(event.target.value)} disabled={loading || trips?.length === 0}>
          <option value="">Choose a scheduled trip</option>
          {trips?.map((item) => (
            <option value={String(item.id)} key={String(item.id)}>
              {String(item.routeName ?? "Route")} — {formatDateTime(item.departureAt)} — {String(item.status ?? "Status")}
            </option>
          ))}
        </select>
      </label>
      {loading && <p className="inline-loading" role="status">Loading scheduled trips…</p>}
      {trips?.length === 0 && <p className="empty-copy">No trips are available for this workspace.</p>}
      {error && <div className="alert alert--error" role="alert"><span>{error}</span><button className="text-button" type="button" onClick={() => void loadTrips()} disabled={loading}>Retry trips</button></div>}
    </div>
  );
}

function BookingEditor({
  operatorId,
  tripId,
  onSave,
  disabled,
}: {
  operatorId: string;
  tripId: string;
  onSave: (payload: OperationsRow) => void;
  disabled: boolean;
}) {
  const [passengerName, setPassengerName] = useState("");
  const [contact, setContact] = useState("");
  const [pickup, setPickup] = useState("");
  const [dropoff, setDropoff] = useState("");
  const [seats, setSeats] = useState("1");
  const [from, setFrom] = useState("0");
  const [to, setTo] = useState("1");
  function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    onSave({ operatorId, tripId, passengerName, contact, pickup, dropoff, seats: Number(seats), from: Number(from), to: Number(to) });
  }
  return (
    <form className="guided-form" onSubmit={submit} aria-labelledby="manual-booking-title">
      <h2 id="manual-booking-title">Add a manual booking</h2>
      <p className="form-intro">Booking availability, fare, and capacity are checked by the server when saved.</p>
      <div className="form-grid">
        <label htmlFor="booking-passenger-name">Passenger name
          <input id="booking-passenger-name" name="passengerName" autoComplete="name" required value={passengerName} onChange={(event) => setPassengerName(event.target.value)} />
        </label>
        <label htmlFor="booking-contact">Contact number
          <input id="booking-contact" name="contact" type="tel" autoComplete="tel" value={contact} onChange={(event) => setContact(event.target.value)} />
        </label>
        <label htmlFor="booking-pickup">Pickup point
          <input id="booking-pickup" name="pickup" required value={pickup} onChange={(event) => setPickup(event.target.value)} />
        </label>
        <label htmlFor="booking-dropoff">Drop-off point
          <input id="booking-dropoff" name="dropoff" required value={dropoff} onChange={(event) => setDropoff(event.target.value)} />
        </label>
        <label htmlFor="booking-seats">Seats
          <input id="booking-seats" name="seats" required type="number" min="1" step="1" value={seats} onChange={(event) => setSeats(event.target.value)} />
        </label>
        <label htmlFor="booking-from">Pickup stop index
          <input id="booking-from" name="from" required type="number" min="0" step="1" value={from} onChange={(event) => setFrom(event.target.value)} />
        </label>
        <label htmlFor="booking-to">Drop-off stop index
          <input id="booking-to" name="to" required type="number" min="1" step="1" value={to} onChange={(event) => setTo(event.target.value)} />
        </label>
      </div>
      <button className="button button--primary" type="submit" disabled={disabled}><Save aria-hidden="true" />Save booking</button>
    </form>
  );
}
