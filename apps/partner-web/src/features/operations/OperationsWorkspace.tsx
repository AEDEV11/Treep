import { useEffect, useState, type FormEvent, type ReactNode } from "react";
import { RefreshCw, Save } from "lucide-react";
import type { PartnerRepository } from "../../core/application/PartnerRepository";

type View = "overview" | "trips" | "vehicles" | "drivers" | "assignments" | "routes" | "bookings" | "manifest";
type Props = {
  view: View;
  operatorId: string;
  repository: PartnerRepository;
  canManage: boolean;
  publishAllowed?: boolean;
};

function record(value: unknown): Record<string, unknown> {
  return typeof value === "object" && value !== null && !Array.isArray(value)
    ? value as Record<string, unknown>
    : {};
}

function rows(value: unknown, key: string): Record<string, unknown>[] {
  const data = record(value);
  return Array.isArray(data[key]) ? data[key].filter((item): item is Record<string, unknown> => typeof item === "object" && item !== null) : [];
}

export function OperationsWorkspace({ view, operatorId, repository, canManage, publishAllowed = false }: Props) {
  const [data, setData] = useState<Record<string, unknown>>({});
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [message, setMessage] = useState<string | null>(null);
  const [selectedTrip, setSelectedTrip] = useState("");

  async function load() {
    setLoading(true);
    setError(null);
    try {
      let result: unknown;
      if (view === "overview") result = await repository.call("getOperatorOperationsDashboard", { operatorId });
      if (view === "vehicles") result = await repository.call("listOperatorVehicles", { operatorId });
      if (view === "drivers") result = await repository.call("listOperatorDrivers", { operatorId });
      if (view === "assignments") result = await repository.call("listOperatorDriverAssignments", { operatorId });
      if (view === "routes") result = await repository.call("listOperatorRoutes", { operatorId });
      if (view === "trips") result = await repository.call("listOperatorTrips", { operatorId });
      if (view === "bookings" && selectedTrip) result = await repository.call("listOperatorManualBookings", { operatorId, tripId: selectedTrip });
          if (view === "manifest" && selectedTrip) result = await repository.call("getOperatorTripManifest", { operatorId, tripId: selectedTrip });
      if (result) setData(record(result));
    } catch (failure) {
      setError(failure instanceof Error ? failure.message : "This operation could not be loaded.");
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    if ((view !== "bookings" && view !== "manifest") || selectedTrip) void load();
  }, [view, operatorId, selectedTrip]);

  if (loading && Object.keys(data).length === 0) return <div className="content-card" role="status">Loading…</div>;

  if (view === "overview") {
    const metrics = [
      ["Registered vehicles", data.registeredVehicles],
      ["Active drivers", data.activeDrivers],
      ["Active routes", data.activeRoutes],
      ["Scheduled trips", data.scheduledTrips],
      ["Published trips", data.publishedTrips],
      ["Passenger bookings", data.passengerBookings],
      ["Available seats", data.availableSeats],
    ];
    return (
      <section>
        {error && <div className="alert alert--error" role="alert">{error}</div>}
        <div className="overview-grid" aria-label="Operations overview">
          {metrics.map(([label, value]) => (
            <article className="metric-card" key={String(label)}>
              <span>{String(label)}</span><strong>{typeof value === "number" ? value : "—"}</strong>
            </article>
          ))}
        </div>
        {data.hasTurnaround === false && <div className="setup-banner"><strong>Finish setup</strong><span>Create a route and assignment to publish your first trip.</span></div>}
      </section>
    );
  }

  async function mutate(name: string, payload: Record<string, unknown>) {
    setLoading(true);
    setError(null);
    setMessage(null);
    try {
      await repository.call(name, payload);
      setMessage("Saved successfully.");
      await load();
    } catch (failure) {
      setError(failure instanceof Error ? failure.message : "This change could not be saved.");
    } finally {
      setLoading(false);
    }
  }

  return (
    <section className="operations-workspace">
      <div className="section-toolbar">
        <button className="button button--secondary" type="button" onClick={() => void load()} disabled={loading}><RefreshCw aria-hidden="true" /> Refresh</button>
      </div>
      {error && <div className="alert alert--error" role="alert">{error}</div>}
      {message && <div className="alert alert--success" role="status">{message}</div>}

      {view === "vehicles" && (
        <>
          <VehicleEditor onSave={(payload) => mutate("saveOperatorVehicle", { operatorId, ...payload })} disabled={!canManage || loading} />
          <DataTable
            title="Vehicles"
            columns={[
              ["label", "Vehicle"],
              ["plate", "Plate"],
              ["seatCapacity", "Seats"],
              ["status", "Status"],
              ["revision", "Revision"],
            ]}
            rows={rows(data, "vehicles")}
          />
        </>
      )}

      {view === "drivers" && (
        <DataTable
          title="Drivers"
          columns={[["displayName", "Driver"], ["uid", "User"], ["status", "Status"], ["eligible", "Eligible"], ["revision", "Revision"]]}
          rows={rows(data, "drivers")}
          action={canManage ? (row) => (
            <button className="table-action" type="button" disabled={loading} onClick={() => void mutate("setOperatorDriverStatus", {
              operatorId, driverUid: String(row.uid), status: row.status === "ACTIVE" ? "INACTIVE" : "ACTIVE", expectedRevision: Number(row.revision),
            })}>{row.status === "ACTIVE" ? "Deactivate" : "Activate"}</button>
          ) : undefined}
        />
      )}

      {view === "assignments" && (
        <>
          {canManage && <AssignmentEditor onSave={(payload) => mutate("createOperatorDriverAssignment", { operatorId, requestId: crypto.randomUUID(), ...payload })} disabled={loading} />}
          <DataTable title="Assignments" columns={[["driverName", "Driver"], ["plate", "Vehicle"], ["status", "Status"], ["revision", "Revision"]]} rows={rows(data, "assignments")} />
        </>
      )}

      {view === "routes" && (
        <>
          {canManage && <RouteEditor repository={repository} operatorId={operatorId} onSave={(payload) => mutate("saveOperatorRoute", { operatorId, routeId: crypto.randomUUID(), expectedRevision: 0, ...payload })} disabled={loading} />}
          <DataTable title="Routes" columns={[["name", "Route"], ["status", "Status"], ["revision", "Revision"]]} rows={rows(data, "routes")} />
        </>
      )}

      {view === "trips" && (
        <>
          {canManage && <TripEditor repository={repository} operatorId={operatorId} onSave={(payload) => mutate("saveOperatorTripDraft", { operatorId, tripId: crypto.randomUUID(), expectedRevision: 0, routeRevision: 1, ...payload })} disabled={loading} />}
          <DataTable
            title="Trips"
            columns={[["routeName", "Route"], ["driverName", "Driver"], ["plate", "Vehicle"], ["departureAt", "Departure"], ["status", "Status"], ["revision", "Revision"]]}
            rows={rows(data, "trips")}
            action={canManage ? (row) => row.status === "DRAFT" ? (
              <button
                className="table-action"
                type="button"
                disabled={loading || !publishAllowed}
                title={publishAllowed ? "Publish this trip" : "Live trip publication requires separate owner approval"}
                onClick={() => void mutate("publishOperatorTrip", { operatorId, tripId: String(row.id), expectedRevision: Number(row.revision) })}
              >Publish</button>
            ) : null : undefined}
          />
        </>
      )}

      {view === "bookings" && (
        <>
          <TripPicker repository={repository} operatorId={operatorId} value={selectedTrip} onChange={setSelectedTrip} />
          {selectedTrip && <BookingEditor operatorId={operatorId} tripId={selectedTrip} onSave={(payload) => mutate("saveOperatorManualBooking", { operatorId, tripId: selectedTrip, bookingId: crypto.randomUUID(), expectedRevision: 0, ...payload })} disabled={loading} />}
          <DataTable title="Manual bookings" columns={[["passengerName", "Passenger"], ["pickup", "Pickup"], ["dropoff", "Drop-off"], ["seats", "Seats"], ["totalFareCentavos", "Fare"], ["status", "Status"]]} rows={rows(data, "bookings")} />
        </>
      )}

      {view === "manifest" && (
        <>
          <TripPicker repository={repository} operatorId={operatorId} value={selectedTrip} onChange={setSelectedTrip} />
          {record(data.trip).name && (
            <div className="manifest-summary">
              <div><span>Trip</span><strong>{String(record(data.trip).name)}</strong></div>
              <div><span>Booked seats</span><strong>{String(record(data.trip).bookedSeats ?? "0")}</strong></div>
              <div><span>Available seats</span><strong>{String(record(data.trip).availableSeats ?? "0")}</strong></div>
            </div>
          )}
          <DataTable title="Passenger manifest" columns={[["passengerName", "Passenger"], ["pickup", "Pickup"], ["dropoff", "Drop-off"], ["seats", "Seats"], ["status", "Status"]]} rows={rows(data, "passengers")} />
        </>
      )}
    </section>
  );
}

function DataTable({ title, columns, rows, action }: {
  title: string;
  columns: Array<[string, string]>;
  rows: Record<string, unknown>[];
  action?: (row: Record<string, unknown>) => ReactNode;
}) {
  return (
    <div className="data-panel">
      <h2>{title}</h2>
      {rows.length === 0 ? <p className="empty-copy">No records yet. Complete the setup action above or refresh.</p> : (
        <div className="table-scroll">
          <table>
            <thead><tr>{columns.map(([, label]) => <th scope="col" key={label}>{label}</th>)}{action && <th scope="col">Action</th>}</tr></thead>
            <tbody>{rows.map((row, index) => (
              <tr key={String(row.id ?? index)}>
                {columns.map(([key, label]) => <td data-label={label} key={key}>{String(row[key] ?? "—")}</td>)}
                {action && <td data-label="Action">{action(row)}</td>}
              </tr>
            ))}</tbody>
          </table>
        </div>
      )}
    </div>
  );
}

function VehicleEditor({ onSave, disabled }: { onSave: (payload: Record<string, unknown>) => void; disabled: boolean }) {
  const [plate, setPlate] = useState("");
  const [label, setLabel] = useState("");
  const [seats, setSeats] = useState("12");
  function submit(event: FormEvent) {
    event.preventDefault();
    onSave({ plate, label, seatCapacity: Number(seats), status: "ACTIVE", expectedRevision: 0 });
  }
  return <form className="guided-form" onSubmit={submit}><h2>Register a vehicle</h2><div className="form-grid">
    <label>Plate<input required value={plate} onChange={(event) => setPlate(event.target.value)} /></label>
    <label>Vehicle name<input required value={label} onChange={(event) => setLabel(event.target.value)} /></label>
    <label>Passenger seats<input required type="number" min="1" value={seats} onChange={(event) => setSeats(event.target.value)} /></label>
  </div><button className="button button--primary" type="submit" disabled={disabled}><Save aria-hidden="true" />Register vehicle</button></form>;
}

function AssignmentEditor({ onSave, disabled }: { onSave: (payload: Record<string, unknown>) => void; disabled: boolean }) {
  const [driverUid, setDriverUid] = useState("");
  const [plate, setPlate] = useState("");
  function submit(event: FormEvent) { event.preventDefault(); onSave({ driverUid, plate: plate.toUpperCase().replace(/[ -]/g, "") }); }
  return <form className="guided-form" onSubmit={submit}><h2>Create an assignment</h2><div className="form-grid">
    <label>Driver UID<input required value={driverUid} onChange={(event) => setDriverUid(event.target.value)} /></label>
    <label>Vehicle plate<input required value={plate} onChange={(event) => setPlate(event.target.value)} /></label>
  </div><button className="button button--primary" type="submit" disabled={disabled}><Save aria-hidden="true" />Create assignment</button></form>;
}

function RouteEditor({ repository, operatorId, onSave, disabled }: { repository: PartnerRepository; operatorId: string; onSave: (payload: Record<string, unknown>) => void; disabled: boolean }) {
  const [name, setName] = useState("");
  const [localities, setLocalities] = useState<Record<string, unknown>[]>([]);
  const [origin, setOrigin] = useState("");
  const [destination, setDestination] = useState("");
  const [fare, setFare] = useState("");
  useEffect(() => {
    void repository.call<Record<string, unknown>>("listRouteLocalities", { operatorId }).then((value) => setLocalities(rows(value, "localities"))).catch(() => setLocalities([]));
  }, [operatorId, repository]);
  function submit(event: FormEvent) {
    event.preventDefault();
    const centavos = Math.round(Number(fare) * 100);
    if (!Number.isSafeInteger(centavos) || centavos < 0) return;
    const originName = localities.find((item) => item.id === origin)?.name ?? "";
    const destinationName = localities.find((item) => item.id === destination)?.name ?? "";
    onSave({
      name,
      status: "ACTIVE",
      stops: [{ localityId: origin, label: originName }, { localityId: destination, label: destinationName }],
      fares: [{ from: 0, to: 1, centavos }],
    });
  }
  return <form className="guided-form" onSubmit={submit}><h2>Create a route</h2><div className="form-grid">
    <label>Route name<input required value={name} onChange={(event) => setName(event.target.value)} /></label>
    <label>Origin<select required value={origin} onChange={(event) => setOrigin(event.target.value)}><option value="">Choose locality</option>{localities.map((item) => <option value={String(item.id)} key={String(item.id)}>{String(item.name)}</option>)}</select></label>
    <label>Destination<select required value={destination} onChange={(event) => setDestination(event.target.value)}><option value="">Choose locality</option>{localities.map((item) => <option value={String(item.id)} key={String(item.id)}>{String(item.name)}</option>)}</select></label>
    <label>Fare in PHP<input required type="number" min="0" step="0.01" value={fare} onChange={(event) => setFare(event.target.value)} /></label>
  </div><button className="button button--primary" type="submit" disabled={disabled}><Save aria-hidden="true" />Save route</button></form>;
}

function TripEditor({ repository, operatorId, onSave, disabled }: { repository: PartnerRepository; operatorId: string; onSave: (payload: Record<string, unknown>) => void; disabled: boolean }) {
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
  const [routes, setRoutes] = useState<Record<string, unknown>[]>([]);
  const [assignments, setAssignments] = useState<Record<string, unknown>[]>([]);
  const [routeId, setRouteId] = useState(initial.routeId ?? "");
  const [assignmentId, setAssignmentId] = useState(initial.assignmentId ?? "");
  const [departure, setDeparture] = useState(initial.departure ?? "");
  const [arrival, setArrival] = useState(initial.arrival ?? "");
  const [cutoff, setCutoff] = useState(initial.cutoff ?? "");
  const [capacity, setCapacity] = useState(initial.capacity ?? "12");
  useEffect(() => {
    sessionStorage.setItem(draftKey, JSON.stringify({ routeId, assignmentId, departure, arrival, cutoff, capacity }));
  }, [draftKey, routeId, assignmentId, departure, arrival, cutoff, capacity]);
  useEffect(() => {
    void Promise.all([
      repository.call<Record<string, unknown>>("listOperatorRoutes", { operatorId }),
      repository.call<Record<string, unknown>>("listOperatorDriverAssignments", { operatorId }),
    ]).then(([routeData, assignmentData]) => {
      setRoutes(rows(routeData, "routes"));
      setAssignments(rows(assignmentData, "assignments"));
    }).catch(() => undefined);
  }, [operatorId, repository]);
  function submit(event: FormEvent) {
    event.preventDefault();
    const minute = 60_000;
    const departureAt = Math.floor(new Date(departure).getTime() / minute) * minute;
    const arrivalAt = Math.floor(new Date(arrival).getTime() / minute) * minute;
    const cutoffAt = Math.floor(new Date(cutoff || departure).getTime() / minute) * minute;
    if (![departureAt, arrivalAt, cutoffAt].every(Number.isSafeInteger) ||
        arrivalAt <= departureAt || cutoffAt >= departureAt) return;
    const routeRevision = Number(routes.find((item) => item.id === routeId)?.revision);
    if (!Number.isSafeInteger(routeRevision) || routeRevision < 0) return;
    onSave({
      routeId,
      routeRevision,
      assignmentId,
      departureAt,
      arrivalAt,
      cutoffAt,
      capacity: Number(capacity),
    });
  }
  return <form className="guided-form" onSubmit={submit}><h2>Create a trip draft</h2><div className="form-grid">
    <label>1. Route<select required value={routeId} onChange={(event) => setRouteId(event.target.value)}><option value="">Choose route</option>{routes.map((item) => <option value={String(item.id)} key={String(item.id)}>{String(item.name)}</option>)}</select></label>
    <label>2. Assignment<select required value={assignmentId} onChange={(event) => setAssignmentId(event.target.value)}><option value="">Choose assignment</option>{assignments.map((item) => <option value={String(item.id)} key={String(item.id)}>{String(item.driverName)} — {String(item.plate)}</option>)}</select></label>
    <label>3. Departure<input required type="datetime-local" value={departure} onChange={(event) => setDeparture(event.target.value)} /></label>
    <label>Arrival<input required type="datetime-local" value={arrival} onChange={(event) => setArrival(event.target.value)} /></label>
    <label>Booking cutoff<input required type="datetime-local" value={cutoff} onChange={(event) => setCutoff(event.target.value)} /></label>
    <label>Capacity<input required type="number" min="1" value={capacity} onChange={(event) => setCapacity(event.target.value)} /></label>
  </div>
  {routeId && assignmentId && departure && arrival && (
    <div className="trip-review" aria-label="Trip draft review">
      <strong>Review</strong>
      <span>{String(routes.find((item) => item.id === routeId)?.name ?? "Selected route")} · {String(assignments.find((item) => item.id === assignmentId)?.plate ?? "Selected assignment")} · {capacity} seats</span>
    </div>
  )}
  <button className="button button--primary" type="submit" disabled={disabled || !routeId || !assignmentId || !departure || !arrival}><Save aria-hidden="true" />Save draft</button></form>;
}

function TripPicker({ repository, operatorId, value, onChange }: { repository: PartnerRepository; operatorId: string; value: string; onChange: (value: string) => void }) {
  const [trips, setTrips] = useState<Record<string, unknown>[]>();
  useEffect(() => {
    void repository.call<Record<string, unknown>>("listOperatorTrips", { operatorId }).then((data) => setTrips(rows(data, "trips"))).catch(() => setTrips([]));
  }, [operatorId, repository]);
  return <div className="guided-form"><label>Choose trip<select value={value} onChange={(event) => onChange(event.target.value)}><option value="">Choose a scheduled trip</option>{trips?.map((item) => <option value={String(item.id)} key={String(item.id)}>{String(item.routeName)} — {String(item.status)}</option>)}</select></label></div>;
}

function BookingEditor({ operatorId, tripId, onSave, disabled }: { operatorId: string; tripId: string; onSave: (payload: Record<string, unknown>) => void; disabled: boolean }) {
  const [passengerName, setPassengerName] = useState("");
  const [contact, setContact] = useState("");
  const [pickup, setPickup] = useState("");
  const [dropoff, setDropoff] = useState("");
  const [seats, setSeats] = useState("1");
  const [from, setFrom] = useState("0");
  const [to, setTo] = useState("1");
  function submit(event: FormEvent) {
    event.preventDefault();
    onSave({ operatorId, tripId, passengerName, contact, pickup, dropoff, seats: Number(seats), from: Number(from), to: Number(to) });
  }
  return <form className="guided-form" onSubmit={submit}><h2>Add a manual booking</h2><div className="form-grid">
    <label>Passenger name<input required value={passengerName} onChange={(event) => setPassengerName(event.target.value)} /></label>
    <label>Contact<input value={contact} onChange={(event) => setContact(event.target.value)} /></label>
    <label>Pickup point<input required value={pickup} onChange={(event) => setPickup(event.target.value)} /></label>
    <label>Drop-off point<input required value={dropoff} onChange={(event) => setDropoff(event.target.value)} /></label>
    <label>Seats<input required type="number" min="1" value={seats} onChange={(event) => setSeats(event.target.value)} /></label>
    <label>Pickup stop index<input required type="number" min="0" value={from} onChange={(event) => setFrom(event.target.value)} /></label>
    <label>Drop-off stop index<input required type="number" min="1" value={to} onChange={(event) => setTo(event.target.value)} /></label>
  </div><button className="button button--primary" type="submit" disabled={disabled}><Save aria-hidden="true" />Save booking</button></form>;
}
