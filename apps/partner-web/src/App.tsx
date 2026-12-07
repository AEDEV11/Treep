import { useMemo, useState } from "react";
import {
  CalendarDays,
  CarFront,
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
import { OnboardingWorkspace } from "./features/onboarding/OnboardingWorkspace";
import { FixturePartnerRepository, type FixtureRole } from "./core/infrastructure/FixturePartnerRepository";
import "@treep/branding/tokens.css";
import "./partner.css";

type Props = {
  firebase: TreepWebFirebaseServices | null;
  configError: string | null;
  fixtureRole?: FixtureRole;
};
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

export default function App({ firebase, configError, fixtureRole }: Props) {
  const repository = useMemo(
    () => import.meta.env.DEV && fixtureRole
      ? new FixturePartnerRepository(fixtureRole)
      : firebase ? new FirebasePartnerRepository(firebase) : null,
    [firebase, fixtureRole],
  );
  const session = usePartnerSession(firebase, repository, configError, fixtureRole);
  const [view, setView] = useState<View>("overview");
  const [language, setLanguage] = useState<"en" | "fil">("en");
  const [phone, setPhone] = useState("");
  const [phoneCode, setPhoneCode] = useState("");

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
  const suspendedMembership = session.access?.memberships.find((item) => item.verificationStatus === "SUSPENDED");
  const revokedMembership = session.access?.memberships.find((item) => item.status === "REVOKED");
  const needsVerification = !membership
    && (!application || application.status !== "APPROVED");

  if (suspendedMembership || revokedMembership) {
    return (
      <main className="state-screen">
        <img className="state-logo" src={logoUrl} alt="" />
        <section className="state-card" role="alert">
          <h1>{revokedMembership ? "Account revoked" : "Account suspended"}</h1>
          <p>{revokedMembership
            ? "This Partner account is revoked. Contact Treep support to review the decision."
            : "This Partner account is suspended. Protected operations are unavailable until review is complete."}</p>
          <button className="button button--secondary" type="button" onClick={() => void session.signOutPartner()}>Sign out</button>
        </section>
      </main>
    );
  }

  if (needsVerification) {
    return (
      <main className="setup-shell">
        <header className="setup-header">
          <img src={logoUrl} alt="Treep" />
          <button className="icon-button" type="button" onClick={() => void session.signOutPartner()} aria-label="Sign out">
            <Settings aria-hidden="true" />
          </button>
        </header>
        <section className="setup-card" aria-label="Partner setup">
          {repository && (
            <OnboardingWorkspace
              uid={session.user.uid}
              displayName={session.user.displayName ?? ""}
              phoneNumber={session.user.phoneNumber}
              email={session.user.email}
              application={application ?? null}
              policy={session.policy}
              repository={repository}
              onRefresh={session.refreshAccess}
            />
          )}
        </section>
      </main>
    );
  }

  const title = navItems.find((item) => item.id === view)?.label ?? "Overview";
  const visibleNavItems = membership?.role === "ASSIGNED_DRIVER"
    ? navItems.filter((item) => item.id === "overview" || item.id === "trips" || item.id === "manifest")
    : navItems;
  return (
    <div className="partner-shell">
      <aside className="sidebar" aria-label="Partner navigation">
        <div className="sidebar-brand"><img src={logoUrl} alt="Treep" /><span>Partner</span></div>
        <nav>
          {visibleNavItems.map((item) => {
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
                  bookingUpdates: true,
                  partnerUpdates: true,
                  productNews: false,
                })}>Enable essential notifications</button>
                <button className="button button--danger" type="button" onClick={() => void repository?.call("requestAccountDeletion", { confirmed: true })}>Request account deletion</button>
              </div>
              <button className="button button--secondary" type="button" onClick={() => void session.signOutPartner()}>Sign out</button>
            </section>
          )}
        </main>
      </div>

      <nav className="bottom-nav" aria-label="Mobile Partner navigation">
        {visibleNavItems.slice(0, 5).map((item) => {
          const Icon = item.icon;
          return <button className={view === item.id ? "bottom-nav-item bottom-nav-item--active" : "bottom-nav-item"} type="button" onClick={() => setView(item.id)} key={item.id} aria-current={view === item.id ? "page" : undefined}><Icon aria-hidden="true" /><span>{item.label}</span></button>;
        })}
      </nav>
    </div>
  );
}
