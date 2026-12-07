import { useMemo, useState } from "react";
import {
  CalendarDays,
  CarFront,
  ChevronRight,
  LayoutDashboard,
  MapPinned,
  Route,
  Settings,
  ShieldCheck,
  UserRound,
  UsersRound,
  WalletCards,
} from "lucide-react";
import logoUrl from "@treep/branding/treep_logo.webp";
import type { TreepWebFirebaseServices } from "@treep/firebase-web";
import { FirebasePartnerRepository } from "./core/infrastructure/firebasePartnerRepository";
import { usePartnerSession } from "./app/usePartnerSession";
import { OperationsWorkspace } from "./features/operations/OperationsWorkspace";
import "@treep/branding/tokens.css";
import "./partner.css";

type Props = { firebase: TreepWebFirebaseServices | null; configError: string | null };
type View = "overview" | "trips" | "vehicles" | "drivers" | "assignments" | "routes" | "bookings" | "manifest" | "profile";

const navItems: Array<{ id: View; label: string; icon: typeof LayoutDashboard }> = [
  { id: "overview", label: "Overview", icon: LayoutDashboard },
  { id: "trips", label: "Trips", icon: CalendarDays },
  { id: "vehicles", label: "Vehicles", icon: CarFront },
  { id: "drivers", label: "Drivers", icon: UsersRound },
  { id: "assignments", label: "Assignments", icon: ShieldCheck },
  { id: "routes", label: "Routes", icon: Route },
  { id: "bookings", label: "Bookings", icon: WalletCards },
  { id: "manifest", label: "Manifest", icon: UserRound },
];

function LoadingPartner() {
  return (
    <main className="state-screen" role="status" aria-live="polite">
      <img className="state-logo" src={logoUrl} alt="" />
      <div className="loading-line" />
      <p>Preparing your workspace…</p>
    </main>
  );
}

export default function App({ firebase, configError }: Props) {
  const repository = useMemo(
    () => firebase ? new FirebasePartnerRepository(firebase) : null,
    [firebase],
  );
  const session = usePartnerSession(firebase, repository, configError);
  const [view, setView] = useState<View>("overview");
  const [language, setLanguage] = useState<"en" | "fil">("en");
  const [phone, setPhone] = useState("");
  const [phoneCode, setPhoneCode] = useState("");
  const [invitation, setInvitation] = useState("");

  if (!session.authReady) return <LoadingPartner />;

  if (!session.user) {
    return (
      <main className="welcome-screen">
        <section className="welcome-brand" aria-label="Treep Partner">
          <img src={logoUrl} alt="Treep" />
          <p>Partner workspace</p>
        </section>
        <section className="welcome-card" aria-labelledby="welcome-title">
          <div className="welcome-icon"><MapPinned aria-hidden="true" /></div>
          <p className="eyebrow">RUN YOUR TRANSPORT BUSINESS</p>
          <h1 id="welcome-title">Welcome to Treep Partner</h1>
          <p className="welcome-copy">
            Manage verification, vehicles, routes, trips and bookings in one secure workspace.
          </p>
          {session.error && <div className="alert alert--error" role="alert">{session.error}</div>}
          <button className="button button--primary button--wide" type="button" onClick={() => void session.signInWithGoogle()} disabled={session.busy || !firebase}>
            {session.busy ? "Connecting…" : "Continue with Google"}
          </button>
          {session.confirmation ? (
            <div className="phone-flow">
              <label htmlFor="phone-code">6-digit verification code</label>
              <input id="phone-code" inputMode="numeric" autoComplete="one-time-code" maxLength={6} value={phoneCode} onChange={(event) => setPhoneCode(event.target.value.replace(/\D/g, ""))} />
              <button className="button button--secondary button--wide" type="button" onClick={() => void session.confirmPhoneCode(phoneCode)} disabled={session.busy || phoneCode.length !== 6}>Verify code</button>
            </div>
          ) : (
            <div className="phone-flow">
              <label htmlFor="phone-number">Philippine mobile number</label>
              <input id="phone-number" type="tel" inputMode="tel" autoComplete="tel" placeholder="0917 123 4567" value={phone} onChange={(event) => setPhone(event.target.value)} />
              <button className="button button--secondary button--wide" type="button" onClick={() => void session.sendPhoneCode(phone)} disabled={session.busy || phone.replace(/\D/g, "").length < 10}>Send code</button>
            </div>
          )}
          <div id="partner-recaptcha" />
        </section>
      </main>
    );
  }

  const membership = session.access?.memberships.find((item) => item.status === "ACTIVE");
  const application = session.access?.application;
  const needsVerification = !membership
    && (!application || application.status !== "APPROVED");

  if (needsVerification) {
    return (
      <main className="setup-shell">
        <header className="setup-header">
          <img src={logoUrl} alt="Treep" />
          <button className="icon-button" type="button" onClick={() => void session.signOutPartner()} aria-label="Sign out">
            <Settings aria-hidden="true" />
          </button>
        </header>
        <section className="setup-card" aria-labelledby="setup-title">
          <p className="eyebrow">PARTNER SETUP</p>
          <h1 id="setup-title">
            {application?.status === "SUBMITTED" || application?.status === "UNDER_REVIEW"
              ? "Your verification is in review"
              : application?.status === "ADDITIONAL_INFORMATION_REQUIRED"
                ? "A little more information is needed"
                : "Choose how you operate"}
          </h1>
          <p className="setup-copy">
            {application?.reviewMessage
              ?? "We will guide you through each step and save your progress."}
          </p>
          {!application && (
            <>
            <div className="role-grid" role="list">
              <button className="role-card" type="button" role="listitem" onClick={() => void (async () => {
                await repository?.call("createVerificationDraft", { partnerType: "INDEPENDENT_DRIVER", idempotencyKey: crypto.randomUUID() });
                await session.refreshAccess();
              })()}>
                <UserRound aria-hidden="true" />
                <strong>Independent driver</strong>
                <span>I operate my own vehicle</span>
                <ChevronRight aria-hidden="true" />
              </button>
              <button className="role-card" type="button" role="listitem" onClick={() => void (async () => {
                await repository?.call("createVerificationDraft", { partnerType: "FLEET_OPERATOR", idempotencyKey: crypto.randomUUID() });
                await session.refreshAccess();
              })()}>
                <MapPinned aria-hidden="true" />
                <strong>Fleet or operator</strong>
                <span>I manage vehicles and drivers</span>
                <ChevronRight aria-hidden="true" />
              </button>
            </div>
            <div className="invitation-card">
              <label htmlFor="invitation-token">Have an assigned-driver invitation?</label>
              <div className="invitation-row">
                <input id="invitation-token" value={invitation} onChange={(event) => setInvitation(event.target.value)} placeholder="Paste the invitation token" />
                <button className="button button--secondary" type="button" disabled={!invitation.trim()} onClick={() => void (async () => {
                  await repository?.call("acceptOperatorInvitation", { token: invitation.trim() });
                  await session.refreshAccess();
                  setInvitation("");
                })()}>Accept invitation</button>
              </div>
            </div>
            </>
          )}
          {application && (
            <div className="progress-card">
              <span className="status-dot" />
              <div>
                <strong>{application.status.replaceAll("_", " ")}</strong>
                <p>Returning to this screen will restore your latest status.</p>
              </div>
            </div>
          )}
        </section>
      </main>
    );
  }

  const title = navItems.find((item) => item.id === view)?.label ?? "Overview";
  return (
    <div className="partner-shell">
      <aside className="sidebar" aria-label="Partner navigation">
        <div className="sidebar-brand"><img src={logoUrl} alt="Treep" /><span>Partner</span></div>
        <nav>
          {navItems.map((item) => {
            const Icon = item.icon;
            return (
              <button className={view === item.id ? "nav-item nav-item--active" : "nav-item"} type="button" onClick={() => setView(item.id)} key={item.id} aria-current={view === item.id ? "page" : undefined}>
                <Icon aria-hidden="true" /><span>{item.label}</span>
              </button>
            );
          })}
        </nav>
        <button className={view === "profile" ? "nav-item nav-item--active" : "nav-item"} type="button" onClick={() => setView("profile")} aria-current={view === "profile" ? "page" : undefined}>
          <Settings aria-hidden="true" /><span>Profile & settings</span>
        </button>
      </aside>

      <div className="workspace">
        <header className="topbar">
          <div className="mobile-brand"><img src={logoUrl} alt="Treep" /><span>Partner</span></div>
          <div className="topbar-status"><span className="status-dot" />Workspace ready</div>
          <button className="avatar-button" type="button" onClick={() => setView("profile")} aria-label="Open profile">
            {session.user.displayName?.charAt(0).toUpperCase() ?? "P"}
          </button>
        </header>
        <main className="workspace-main">
          <div className="page-heading">
            <div><p className="eyebrow">{membership?.operatorName ?? "PARTNER WORKSPACE"}</p><h1>{title}</h1></div>
            {view === "overview" && <button className="button button--primary" type="button" onClick={() => setView("trips")}>Create a trip</button>}
          </div>
          {view === "overview" && (
            membership && <OperationsWorkspace view="overview" operatorId={membership.operatorId} repository={repository!} canManage={membership.role !== "ASSIGNED_DRIVER"} publishAllowed={false} />
          )}
          {view !== "overview" && view !== "profile" && (
            membership && <OperationsWorkspace view={view} operatorId={membership.operatorId} repository={repository!} canManage={membership.role !== "ASSIGNED_DRIVER"} publishAllowed={import.meta.env.MODE === "development"} />
          )}
          {view === "profile" && (
            <section className="content-card profile-card">
              <h2>Profile & settings</h2>
              <dl>
                <div><dt>Name</dt><dd>{session.user.displayName ?? "Not set"}</dd></div>
                <div><dt>Email</dt><dd>{session.user.email ?? "Not set"}</dd></div>
                <div><dt>Workspace language</dt><dd>
                  <select value={language} onChange={(event) => {
                    const nextLanguage = event.target.value as "en" | "fil";
                    setLanguage(nextLanguage);
                    if (session.user?.displayName) {
                      void repository?.call("updateUserProfile", { preferredLanguage: nextLanguage, displayName: session.user.displayName });
                    }
                  }} aria-label="Workspace language">
                    <option value="en">English</option>
                    <option value="fil">Filipino</option>
                  </select>
                </dd></div>
              </dl>
              <div className="profile-actions">
                <button className="button button--secondary" type="button" onClick={() => void repository?.call("updateNotificationPreferences", {
                  tripUpdates: true,
                  bookingUpdates: true,
                  marketing: false,
                })}>Enable essential notifications</button>
                <button className="button button--danger" type="button" onClick={() => void repository?.call("requestAccountDeletion", { confirmation: "DELETE_ACCOUNT" })}>Request account deletion</button>
              </div>
              <button className="button button--secondary" type="button" onClick={() => void session.signOutPartner()}>Sign out</button>
            </section>
          )}
        </main>
      </div>

      <nav className="bottom-nav" aria-label="Mobile Partner navigation">
        {navItems.slice(0, 5).map((item) => {
          const Icon = item.icon;
          return <button className={view === item.id ? "bottom-nav-item bottom-nav-item--active" : "bottom-nav-item"} type="button" onClick={() => setView(item.id)} key={item.id} aria-current={view === item.id ? "page" : undefined}><Icon aria-hidden="true" /><span>{item.label}</span></button>;
        })}
      </nav>
    </div>
  );
}
