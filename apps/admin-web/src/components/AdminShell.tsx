import { useEffect, useMemo, useRef, useState, type ReactNode } from "react";
import type { User } from "firebase/auth";
import {
  ChevronDown,
  ChevronRight,
  ClipboardCheck,
  LayoutDashboard,
  LogOut,
  Menu,
  PanelLeftClose,
  PanelLeftOpen,
  ShieldCheck,
  Truck,
  X,
  type LucideIcon,
} from "lucide-react";
import logoUrl from "@treep/branding/treep_logo.webp";

export type AdminView = "overview" | "verifications" | "operations";

type AdminShellProps = {
  user: User;
  role: string;
  view: AdminView;
  onNavigate: (view: AdminView) => void;
  onSignOut: () => void;
  children: ReactNode;
  inert?: boolean;
};

const navigation = [
  {
    label: "Overview",
    items: [{ id: "overview", label: "Dashboard", icon: LayoutDashboard }],
  },
  {
    label: "Operations",
    items: [
      { id: "verifications", label: "Verification requests", icon: ClipboardCheck },
      { id: "operations", label: "Operations oversight", icon: Truck },
    ],
  },
] satisfies Array<{ label: string; items: Array<{ id: AdminView; label: string; icon: LucideIcon }> }>;

export function AdminShell({ user, role, view, onNavigate, onSignOut, children, inert = false }: AdminShellProps) {
  const [collapsed, setCollapsed] = useState(() => {
    try {
      return window.localStorage.getItem("treep-admin-sidebar-collapsed") === "true";
    } catch {
      return false;
    }
  });
  const [mobileOpen, setMobileOpen] = useState(false);
  const sidebarRef = useRef<HTMLElement>(null);
  const mobileToggleRef = useRef<HTMLButtonElement>(null);
  const currentPage = view === "overview" ? "Dashboard" : view === "operations" ? "Operations oversight" : "Verification requests";
  const accountName = user.displayName || user.email || "Administrator";
  const initials = useMemo(() => {
    const parts = accountName.split(/[\s@._-]+/).filter(Boolean);
    return (parts.length > 1 ? `${parts[0][0]}${parts[1][0]}` : parts[0]?.slice(0, 2) || "AD").toUpperCase();
  }, [accountName]);

  useEffect(() => {
    try {
      window.localStorage.setItem("treep-admin-sidebar-collapsed", String(collapsed));
    } catch {
      // Keep the layout usable when storage is unavailable.
    }
  }, [collapsed]);

  useEffect(() => {
    if (!mobileOpen) return;
    const firstControl = sidebarRef.current?.querySelector<HTMLElement>(
      ".sidebar-close, a[href], button:not([disabled])",
    );
    firstControl?.focus();

    const handleKeyDown = (event: KeyboardEvent) => {
      if (event.key === "Escape") {
        event.preventDefault();
        setMobileOpen(false);
        return;
      }
      if (event.key !== "Tab" || !sidebarRef.current) return;
      const focusable = Array.from(sidebarRef.current.querySelectorAll<HTMLElement>(
        "a[href], button:not([disabled]), summary, input:not([disabled])",
      )).filter((element) => element.offsetParent !== null);
      if (!focusable.length) return;
      const first = focusable[0];
      const last = focusable[focusable.length - 1];
      if (event.shiftKey && document.activeElement === first) {
        event.preventDefault();
        last.focus();
      } else if (!event.shiftKey && document.activeElement === last) {
        event.preventDefault();
        first.focus();
      }
    };

    document.addEventListener("keydown", handleKeyDown);
    return () => {
      document.removeEventListener("keydown", handleKeyDown);
      mobileToggleRef.current?.focus();
    };
  }, [mobileOpen]);

  const selectView = (nextView: AdminView) => {
    onNavigate(nextView);
    setMobileOpen(false);
  };

  return (
    <div className={`application-frame ${collapsed ? "sidebar-is-collapsed" : ""}`} inert={inert}>
      <a className="skip-link" href="#admin-main">Skip to main content</a>
      {mobileOpen && <button className="sidebar-backdrop" type="button" aria-label="Close navigation" onClick={() => setMobileOpen(false)} />}
      <aside
        ref={sidebarRef}
        className={`admin-sidebar ${collapsed ? "is-collapsed" : ""} ${mobileOpen ? "is-mobile-open" : ""}`}
        role={mobileOpen ? "dialog" : undefined}
        aria-label="Primary navigation"
        aria-modal={mobileOpen ? true : undefined}
      >
        <div className="sidebar-brand">
          <div className="sidebar-brand__logo" aria-label="Treep"><img src={logoUrl} alt="" /><span>treep</span></div>
          <div className="sidebar-brand__copy">
            <span>SUPER ADMIN</span>
            <strong>Operations</strong>
          </div>
          <button className="icon-button sidebar-close" type="button" aria-label="Close navigation" onClick={() => setMobileOpen(false)}>
            <X aria-hidden="true" />
          </button>
        </div>

        <div className="sidebar-identity">
          <span className="sidebar-identity__icon"><ShieldCheck aria-hidden="true" /></span>
          <div className="sidebar-brand__copy"><strong>Super Admin</strong><small>Authorized workspace</small></div>
        </div>

        <nav className="sidebar-navigation" aria-label="Admin sections">
          {navigation.map((group) => (
            <div className="navigation-group" key={group.label}>
              <p className="navigation-group__label">{group.label}</p>
              {group.items.filter(({ id }) => id !== "operations" || role === "SUPER_ADMIN").map(({ id, label, icon: Icon }) => (
                <button
                  className={`navigation-link ${view === id ? "is-active" : ""}`}
                  type="button"
                  key={id}
                  aria-current={view === id ? "page" : undefined}
                  title={collapsed ? label : undefined}
                  onClick={() => selectView(id)}
                >
                  <Icon aria-hidden="true" />
                  <span>{label}</span>
                </button>
              ))}
            </div>
          ))}
        </nav>

        <div className="sidebar-bottom">
          <div className="sidebar-user" title={collapsed ? accountName : undefined}>
            <span className="avatar avatar--sidebar" aria-hidden="true">{initials}</span>
            <div className="sidebar-brand__copy sidebar-user__copy">
              <strong>{user.displayName || "Administrator"}</strong>
              <small>{role.replaceAll("_", " ")}</small>
            </div>
          </div>
          <button
            className="sidebar-collapse"
            type="button"
            aria-label={collapsed ? "Expand sidebar" : "Collapse sidebar"}
            title={collapsed ? "Expand sidebar" : "Collapse sidebar"}
            onClick={() => setCollapsed((current) => !current)}
          >
            {collapsed ? <PanelLeftOpen aria-hidden="true" /> : <><PanelLeftClose aria-hidden="true" /><span>Collapse sidebar</span></>}
          </button>
        </div>
      </aside>

      <div className="admin-main-column" inert={mobileOpen ? true : undefined}>
        <header className="topbar">
          <div className="topbar__page">
            <button
              ref={mobileToggleRef}
              className="icon-button mobile-menu-button"
              type="button"
              aria-label="Open navigation"
              aria-expanded={mobileOpen}
              onClick={() => setMobileOpen(true)}
            ><Menu aria-hidden="true" /></button>
            <div>
              <p className="breadcrumbs"><span>Treep</span><ChevronRight aria-hidden="true" /><span>Admin</span><ChevronRight aria-hidden="true" /><span aria-current="page">{currentPage}</span></p>
              <h1>{currentPage}</h1>
            </div>
          </div>

          <details className="account-menu">
            <summary>
              <span className="avatar" aria-hidden="true">{initials}</span>
              <span className="account-menu__name">{user.displayName || user.email}</span>
              <span className="visually-hidden">Account menu</span>
              <ChevronDown className="account-menu__chevron" aria-hidden="true" />
            </summary>
            <div className="account-menu__panel">
              <span className="account-menu__eyebrow">Signed in as</span>
              <strong>{user.email || accountName}</strong>
              <span className="account-role"><ShieldCheck aria-hidden="true" />{role.replaceAll("_", " ")}</span>
              <button type="button" onClick={onSignOut}><LogOut aria-hidden="true" />Sign out securely</button>
            </div>
          </details>
        </header>

        <main className="page-content" id="admin-main">
          {children}
          <footer className="admin-footer"><span>Treep Super Admin</span><span>Secure operations workspace · AeDev Software Development Services</span></footer>
        </main>
      </div>
    </div>
  );
}
