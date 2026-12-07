import { useRef, useState, type ReactNode, type RefObject } from "react";
import {
  CalendarDays,
  CarFront,
  ChevronDown,
  Ellipsis,
  LayoutDashboard,
  LogOut,
  MapPinned,
  Route,
  Settings,
  ShieldCheck,
  UserRound,
  UsersRound,
  WalletCards,
  PanelLeftClose,
  PanelLeftOpen,
  X,
} from "lucide-react";
import logoUrl from "@treep/branding/treep_logo.webp";

export type PartnerView =
  | "overview"
  | "trips"
  | "vehicles"
  | "drivers"
  | "assignments"
  | "routes"
  | "bookings"
  | "manifest"
  | "profile";

export const partnerViewTitles: Record<PartnerView, string> = {
  overview: "Overview",
  trips: "Trips",
  vehicles: "Vehicles",
  drivers: "Drivers",
  assignments: "Assignments",
  routes: "Routes and fares",
  bookings: "Bookings",
  manifest: "Manifest",
  profile: "Profile & settings",
};

type Props = {
  view: PartnerView;
  role: "OPERATOR_OWNER" | "INDEPENDENT_DRIVER" | "ASSIGNED_DRIVER";
  operatorName: string;
  displayName: string;
  email: string | null;
  headingRef: RefObject<HTMLHeadingElement | null>;
  onNavigate: (view: PartnerView) => void;
  onSignOut: () => void;
  children: ReactNode;
  pageAction?: ReactNode;
};

const operationsItems: Array<{ id: PartnerView; label: string; icon: typeof LayoutDashboard }> = [
  { id: "trips", label: "Trips", icon: CalendarDays },
  { id: "bookings", label: "Bookings", icon: WalletCards },
  { id: "manifest", label: "Manifest", icon: UserRound },
  { id: "routes", label: "Routes and fares", icon: Route },
];

const fleetItems: Array<{ id: PartnerView; label: string; icon: typeof LayoutDashboard }> = [
  { id: "vehicles", label: "Vehicles", icon: CarFront },
  { id: "drivers", label: "Drivers", icon: UsersRound },
  { id: "assignments", label: "Assignments", icon: ShieldCheck },
];

function NavigationLink({
  view,
  currentView,
  label,
  onNavigate,
  icon: Icon,
}: {
  view: PartnerView;
  currentView: PartnerView;
  label: string;
  onNavigate: (view: PartnerView) => void;
  icon: typeof LayoutDashboard;
}) {
  return (
    <a
      className={currentView === view ? "nav-item nav-item--active" : "nav-item"}
      href={view === "overview" ? "#" : `#${view}`}
      aria-label={label}
      aria-current={currentView === view ? "page" : undefined}
      onClick={(event) => {
        event.preventDefault();
        onNavigate(view);
      }}
    >
      <Icon aria-hidden="true" />
      <span className="nav-item-label">{label}</span>
    </a>
  );
}

export function PartnerShell({
  view,
  role,
  operatorName,
  displayName,
  email,
  headingRef,
  onNavigate,
  onSignOut,
  children,
  pageAction,
}: Props) {
  const [sidebarCollapsed, setSidebarCollapsed] = useState(false);
  const moreDialogRef = useRef<HTMLDialogElement>(null);
  const isAssignedDriver = role === "ASSIGNED_DRIVER";
  const roleLabel = role === "OPERATOR_OWNER"
    ? "Operator owner"
    : role === "INDEPENDENT_DRIVER"
      ? "Independent driver"
      : "Assigned driver";
  const mobileItems = isAssignedDriver
    ? operationsItems.filter((item) => item.id === "trips" || item.id === "manifest")
    : [
        { id: "overview" as const, label: "Home", icon: LayoutDashboard },
        { id: "trips" as const, label: "Trips", icon: CalendarDays },
        { id: "bookings" as const, label: "Bookings", icon: WalletCards },
        { id: "vehicles" as const, label: "Fleet", icon: CarFront },
      ];

  function navigateFromMore(nextView: PartnerView) {
    onNavigate(nextView);
    moreDialogRef.current?.close();
  }

  return (
    <div className={`partner-shell${sidebarCollapsed ? " partner-shell--collapsed" : ""}`}>
      <a className="skip-link" href="#main-content">Skip to main content</a>
      <aside className="sidebar">
        <a
          className="sidebar-brand"
          href={isAssignedDriver ? "#trips" : "#"}
          onClick={(event) => {
            event.preventDefault();
            onNavigate(isAssignedDriver ? "trips" : "overview");
          }}
          aria-label="Treep Partner home"
        >
          <img src={logoUrl} alt="" />
          <span className="sidebar-brand-copy"><strong>Treep Partner</strong><small>Operations workspace</small></span>
        </a>

        <div className="workspace-identity">
          <span className="workspace-identity-icon"><MapPinned aria-hidden="true" /></span>
          <span className="workspace-identity-copy"><strong>{operatorName}</strong><small>{roleLabel}</small></span>
        </div>

        <nav className="sidebar-navigation" aria-label="Primary navigation">
          {!isAssignedDriver && (
            <div className="nav-group">
              <span className="nav-group-label">Workspace</span>
              <NavigationLink
                view="overview"
                currentView={view}
                label="Overview"
                icon={LayoutDashboard}
                onNavigate={onNavigate}
              />
            </div>
          )}
          <div className="nav-group">
            <span className="nav-group-label">{isAssignedDriver ? "Your work" : "Operations"}</span>
            {(isAssignedDriver
              ? operationsItems.filter((item) => item.id === "trips" || item.id === "manifest")
              : operationsItems
            ).map((item) => (
              <NavigationLink
                key={item.id}
                view={item.id}
                currentView={view}
                label={item.label}
                icon={item.icon}
                onNavigate={onNavigate}
              />
            ))}
          </div>
          {!isAssignedDriver && (
            <div className="nav-group">
              <span className="nav-group-label">Fleet management</span>
              {fleetItems.map((item) => (
                <NavigationLink
                  key={item.id}
                  view={item.id}
                  currentView={view}
                  label={item.label}
                  icon={item.icon}
                  onNavigate={onNavigate}
                />
              ))}
            </div>
          )}
        </nav>

        <div className="sidebar-footer">
          <div className="nav-group nav-group--account">
            <span className="nav-group-label">Account</span>
            <NavigationLink
              view="profile"
              currentView={view}
              label="Profile & settings"
              icon={Settings}
              onNavigate={onNavigate}
            />
          </div>
          <button
            className="sidebar-collapse-button"
            type="button"
            aria-label={sidebarCollapsed ? "Expand navigation" : "Collapse navigation"}
            aria-pressed={sidebarCollapsed}
            onClick={() => setSidebarCollapsed((current) => !current)}
          >
            {sidebarCollapsed
              ? <PanelLeftOpen aria-hidden="true" />
              : <PanelLeftClose aria-hidden="true" />}
            <span className="nav-item-label">{sidebarCollapsed ? "Expand" : "Collapse"}</span>
          </button>
        </div>
      </aside>

      <div className="workspace">
        <header className="topbar">
          <a
            className="mobile-brand"
            href={isAssignedDriver ? "#trips" : "#"}
            onClick={(event) => {
              event.preventDefault();
              onNavigate(isAssignedDriver ? "trips" : "overview");
            }}
            aria-label="Treep Partner home"
          >
            <img src={logoUrl} alt="" />
            <span>Treep Partner</span>
          </a>

          <nav className="breadcrumbs" aria-label="Breadcrumb">
            {view !== "overview" && (
              <ol>
                <li><span>{operatorName}</span></li>
                <li aria-current="page">{partnerViewTitles[view]}</li>
              </ol>
            )}
          </nav>

          <div className="topbar-status"><span className="status-dot" />Workspace ready</div>
          <details className="profile-menu">
            <summary className="avatar-button" aria-label="Open profile menu">
              <span aria-hidden="true">{displayName.trim().charAt(0).toUpperCase() || "P"}</span>
              <ChevronDown aria-hidden="true" />
            </summary>
            <div className="profile-menu-panel">
              <div className="profile-menu-identity">
                <strong>{displayName || "Partner"}</strong>
                {email && <span>{email}</span>}
                <small>{roleLabel}</small>
              </div>
              <button type="button" onClick={(event) => {
                onNavigate("profile");
                event.currentTarget.closest("details")?.removeAttribute("open");
              }}>
                <Settings aria-hidden="true" />Profile & settings
              </button>
              <button type="button" onClick={onSignOut}>
                <LogOut aria-hidden="true" />Sign out
              </button>
            </div>
          </details>
        </header>

        <main className="workspace-main" id="main-content">
          <div className="page-heading">
            <div className="page-heading-copy">
              {view === "overview" && <p className="eyebrow">{operatorName}</p>}
              <h1 ref={headingRef} tabIndex={-1}>{partnerViewTitles[view]}</h1>
              {role === "ASSIGNED_DRIVER" && view === "trips" && (
                <p className="page-description">Your assigned departures and service details.</p>
              )}
            </div>
            {pageAction}
          </div>
          {children}
        </main>
      </div>

      <nav className={`bottom-nav${isAssignedDriver ? " bottom-nav--driver" : ""}`} aria-label="Mobile Partner navigation">
        {mobileItems.map((item) => (
          <NavigationLink
            key={item.id}
            view={item.id}
            currentView={view}
            label={item.label}
            icon={item.icon}
            onNavigate={onNavigate}
          />
        ))}
        {!isAssignedDriver && (
          <button
            className="bottom-nav-more"
            type="button"
            aria-haspopup="dialog"
            aria-controls="partner-more-dialog"
            onClick={() => moreDialogRef.current?.showModal()}
          >
            <Ellipsis aria-hidden="true" />
            <span>More</span>
          </button>
        )}
      </nav>

      {!isAssignedDriver && (
        <dialog
          className="mobile-more-dialog"
          id="partner-more-dialog"
          ref={moreDialogRef}
          aria-labelledby="more-title"
        >
          <div className="mobile-more-header">
            <h2 id="more-title">More</h2>
            <form method="dialog"><button className="icon-button" aria-label="Close more navigation"><X aria-hidden="true" /></button></form>
          </div>
          <nav aria-label="More Partner pages">
            {operationsItems
              .filter((item) => !mobileItems.some((mobileItem) => mobileItem.id === item.id))
              .map((item) => (
                <NavigationLink
                  key={item.id}
                  view={item.id}
                  currentView={view}
                  label={item.label}
                  icon={item.icon}
                  onNavigate={navigateFromMore}
                />
              ))}
            {fleetItems.map((item) => (
              <NavigationLink
                key={item.id}
                view={item.id}
                currentView={view}
                label={item.label}
                icon={item.icon}
                onNavigate={navigateFromMore}
              />
            ))}
            <NavigationLink
              view="profile"
              currentView={view}
              label="Profile & settings"
              icon={Settings}
              onNavigate={navigateFromMore}
            />
          </nav>
        </dialog>
      )}
    </div>
  );
}
