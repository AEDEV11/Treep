import { useEffect, useMemo, useRef, useState, type FormEvent } from "react";
import { ArrowRight, MapPinned, Route } from "lucide-react";
import logoUrl from "@treep/branding/treep_logo.webp";
import type { TreepWebFirebaseServices } from "@treep/firebase-web";
import { FirebasePartnerRepository } from "./core/infrastructure/firebasePartnerRepository";
import { usePartnerSession } from "./app/usePartnerSession";
import { PartnerShell, partnerViewTitles, type PartnerView } from "./app/PartnerShell";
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

function isPartnerView(value: string): value is PartnerView {
  return value in partnerViewTitles;
}

function viewFromLocation(): PartnerView {
  if (typeof window === "undefined") return "overview";
  const candidate = window.location.hash.slice(1);
  return isPartnerView(candidate) ? candidate : "overview";
}

function LoadingPartner() {
  return (
    <main className="state-screen">
      <img className="state-logo" src={logoUrl} alt="" />
      <div className="loading-line" aria-hidden="true" />
      <p role="status" aria-live="polite">Preparing your workspace…</p>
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
  const membership = session.access?.memberships.find((item) => item.status === "ACTIVE");
  const application = session.access?.application;
  const suspendedMembership = session.access?.memberships.find((item) => item.verificationStatus === "SUSPENDED");
  const revokedMembership = session.access?.memberships.find((item) => item.status === "REVOKED");
  const [view, setView] = useState<PartnerView>(viewFromLocation);
  const [language, setLanguage] = useState<"en" | "fil">("en");
  const [phone, setPhone] = useState("");
  const [phoneCode, setPhoneCode] = useState("");
  const [profileBusy, setProfileBusy] = useState(false);
  const [profileError, setProfileError] = useState<string | null>(null);
  const [profileMessage, setProfileMessage] = useState<string | null>(null);
  const headingRef = useRef<HTMLHeadingElement>(null);
  const phoneCodeRef = useRef<HTMLInputElement>(null);
  const deletionDialogRef = useRef<HTMLDialogElement>(null);

  const isAssignedDriver = membership?.role === "ASSIGNED_DRIVER";
  const activeView = isAssignedDriver
    && !["trips", "manifest", "profile"].includes(view)
    ? "trips"
    : view;
  const needsVerification = !membership;

  function navigateToView(requestedView: PartnerView) {
    const nextView = isAssignedDriver
      && !["trips", "manifest", "profile"].includes(requestedView)
      ? "trips"
      : requestedView;
    if (nextView === view && window.location.hash === (nextView === "overview" ? "" : `#${nextView}`)) return;
    const destination = `${window.location.pathname}${window.location.search}${nextView === "overview" ? "" : `#${nextView}`}`;
    window.history.pushState({ partnerView: nextView }, "", destination);
    setView(nextView);
  }

  useEffect(() => {
    const restoreView = () => {
      setView(viewFromLocation());
    };
    window.addEventListener("popstate", restoreView);
    return () => window.removeEventListener("popstate", restoreView);
  }, []);

  useEffect(() => {
    if (!isAssignedDriver || activeView === view) return;
    const destination = `${window.location.pathname}${window.location.search}#${activeView}`;
    window.history.replaceState({ partnerView: activeView }, "", destination);
    setView(activeView);
  }, [activeView, isAssignedDriver, view]);

  const screenTitle = !session.authReady
    ? "Loading"
    : !session.user
      ? "Welcome"
      : revokedMembership
        ? "Account revoked"
        : suspendedMembership
          ? "Account suspended"
          : needsVerification
            ? application?.status === "APPROVED" ? "Verification approved" : "Partner onboarding"
            : partnerViewTitles[activeView];

  useEffect(() => {
    document.title = `${screenTitle} | Treep Partner`;
  }, [screenTitle]);

  useEffect(() => {
    if (!session.authReady || !session.user || needsVerification || revokedMembership || suspendedMembership) return;
    const frame = window.requestAnimationFrame(() => headingRef.current?.focus());
    return () => window.cancelAnimationFrame(frame);
  }, [session.authReady, session.user?.uid, needsVerification, revokedMembership, suspendedMembership, activeView]);

  useEffect(() => {
    if (!session.confirmation) return;
    const frame = window.requestAnimationFrame(() => phoneCodeRef.current?.focus());
    return () => window.cancelAnimationFrame(frame);
  }, [session.confirmation]);

  async function submitPhone(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (session.confirmation) {
      await session.confirmPhoneCode(phoneCode);
    } else {
      await session.sendPhoneCode(phone);
    }
  }

  async function saveLanguage(nextLanguage: "en" | "fil") {
    const previousLanguage = language;
    setLanguage(nextLanguage);
    setProfileError(null);
    setProfileMessage(null);
    if (!repository || !session.user) {
      setProfileError("Your workspace settings could not be updated. Refresh and try again.");
      return;
    }
    setProfileBusy(true);
    try {
      await repository.call("updateUserProfile", {
        preferredLanguage: nextLanguage,
        displayName: session.user.displayName ?? "",
      });
      setProfileMessage("Workspace language updated.");
    } catch (failure) {
      setLanguage(previousLanguage);
      setProfileError(failure instanceof Error ? failure.message : "Workspace language could not be updated.");
    } finally {
      setProfileBusy(false);
    }
  }

  async function saveNotificationPreferences() {
    setProfileError(null);
    setProfileMessage(null);
    if (!repository) {
      setProfileError("Your notification preferences could not be updated. Refresh and try again.");
      return;
    }
    setProfileBusy(true);
    try {
      await repository.call("updateNotificationPreferences", {
        bookingUpdates: true,
        partnerUpdates: true,
        productNews: false,
      });
      setProfileMessage("Essential notification preferences saved.");
    } catch (failure) {
      setProfileError(failure instanceof Error ? failure.message : "Notification preferences could not be updated.");
    } finally {
      setProfileBusy(false);
    }
  }

  async function requestAccountDeletion() {
    setProfileError(null);
    setProfileMessage(null);
    if (!repository) {
      setProfileError("Your account deletion request could not be submitted. Refresh and try again.");
      return;
    }
    setProfileBusy(true);
    try {
      const result = await repository.call<{ status?: string }>("requestAccountDeletion", { confirmed: true });
      setProfileMessage(result.status === "REQUESTED"
        ? "Your account deletion request has been submitted for review."
        : "Your account deletion request was received.");
      deletionDialogRef.current?.close();
    } catch (failure) {
      setProfileError(failure instanceof Error ? failure.message : "Your account deletion request could not be submitted.");
    } finally {
      setProfileBusy(false);
    }
  }

  if (!session.authReady) return <LoadingPartner />;

  if (!session.user) {
    return (
      <main className="welcome-screen">
        <section className="welcome-story" aria-label="Treep Partner transportation operations">
          <a className="welcome-brand" href="/" aria-label="Treep Partner">
            <img src={logoUrl} alt="Treep" />
            <span>PARTNER WORKSPACE</span>
          </a>
          <div className="welcome-story-copy">
            <p className="eyebrow">BUILT FOR PHILIPPINE ROUTES</p>
            <h2>Every departure, in its place.</h2>
            <p>Bring your vehicles, routes, drivers and bookings into one dependable operations workspace.</p>
          </div>
          <div className="route-illustration" aria-hidden="true">
            <div className="route-illustration-map"><span /><span /><span /></div>
            <div className="route-illustration-path"><i /><i /><i /></div>
            <div className="route-point route-point--start"><MapPinned /></div>
            <div className="route-point route-point--end"><Route /></div>
            <div className="route-caption"><span>Naga</span><ArrowRight /><span>Legazpi</span></div>
          </div>
          <p className="welcome-story-footnote">A clearer view of the work behind every trip.</p>
        </section>

        <section className="welcome-card" aria-labelledby="welcome-title">
          <div className="welcome-card-brand"><img src={logoUrl} alt="Treep" /><span>Partner</span></div>
          <div className="welcome-icon"><MapPinned aria-hidden="true" /></div>
          <p className="eyebrow">YOUR OPERATIONS, TOGETHER</p>
          <h1 id="welcome-title">Welcome to Treep Partner</h1>
          <p className="welcome-copy">
            Sign in to manage verification, vehicles, routes, trips and bookings in your authorized workspace.
          </p>

          {session.error && <div className="alert alert--error" id="auth-error" role="alert">{session.error}</div>}

          <button
            className="button button--google button--wide"
            type="button"
            onClick={() => void session.signInWithGoogle()}
            disabled={session.busy || !firebase}
          >
            <span className="google-mark" aria-hidden="true">G</span>
            {session.busy ? "Connecting to Google…" : "Continue with Google"}
          </button>

          <div className="auth-divider"><span>or use your phone number</span></div>
          <form className="phone-flow" onSubmit={(event) => void submitPhone(event)}>
            {session.confirmation ? (
              <>
                <div className="phone-step-heading">
                  <h2>Verify your phone number</h2>
                  <p>Enter the six-digit code sent to your mobile number.</p>
                </div>
                <label htmlFor="phone-code">6-digit verification code</label>
                <input
                  ref={phoneCodeRef}
                  id="phone-code"
                  name="phoneCode"
                  type="text"
                  inputMode="numeric"
                  autoComplete="one-time-code"
                  enterKeyHint="done"
                  pattern="[0-9]{6}"
                  minLength={6}
                  maxLength={6}
                  required
                  aria-describedby={session.error ? "auth-error" : undefined}
                  aria-invalid={Boolean(session.error)}
                  value={phoneCode}
                  onChange={(event) => {
                    setPhoneCode(event.target.value.replace(/\D/g, ""));
                    if (session.error) session.setError(null);
                  }}
                />
                <button className="button button--primary button--wide" type="submit" disabled={session.busy}>
                  {session.busy ? "Verifying…" : "Verify code"}
                </button>
                <div className="auth-secondary-actions">
                  <button className="text-button" type="button" onClick={() => void session.sendPhoneCode(phone)} disabled={session.busy}>
                    {session.busy ? "Sending…" : "Resend code"}
                  </button>
                  <button className="text-button" type="button" onClick={() => {
                    session.resetPhoneVerification();
                    setPhoneCode("");
                  }} disabled={session.busy}>Change number</button>
                </div>
              </>
            ) : (
              <>
                <label htmlFor="phone-number">Philippine mobile number</label>
                <p className="field-hint" id="phone-number-hint">Use a number that can receive SMS, for example 0917 123 4567.</p>
                <input
                  id="phone-number"
                  name="phoneNumber"
                  type="tel"
                  inputMode="tel"
                  autoComplete="tel"
                  enterKeyHint="send"
                  placeholder="0917 123 4567"
                  required
                  aria-describedby={session.error ? "phone-number-hint auth-error" : "phone-number-hint"}
                  aria-invalid={Boolean(session.error)}
                  value={phone}
                  onChange={(event) => {
                    setPhone(event.target.value);
                    if (session.error) session.setError(null);
                  }}
                />
                <button className="button button--secondary button--wide" type="submit" disabled={session.busy || !firebase}>
                  {session.busy ? "Sending verification code…" : "Send verification code"}
                </button>
              </>
            )}
            <div id="partner-recaptcha" className="recaptcha-slot" />
            <p className="auth-status" role="status" aria-live="polite">
              {session.busy
                ? session.confirmation ? "Verifying your code…" : "Preparing phone verification…"
                : session.confirmation ? "A verification code has been sent." : ""}
            </p>
          </form>
          <p className="auth-legal-copy">Your sign-in is protected with secure account verification.</p>
        </section>
      </main>
    );
  }

  if (revokedMembership || suspendedMembership) {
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
          <a href="/" aria-label="Treep Partner home"><img src={logoUrl} alt="Treep" /></a>
          <button className="button button--secondary" type="button" onClick={() => void session.signOutPartner()}>
            Sign out
          </button>
        </header>
        {session.error && (
          <div className="alert alert--error setup-session-error" role="alert">
            <span>{session.error}</span>
            <button className="text-button" type="button" onClick={() => void session.refreshAccess()}>Refresh status</button>
          </div>
        )}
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

  if (!membership || !repository) return <LoadingPartner />;

  const canManage = membership.role === "OPERATOR_OWNER" || membership.role === "INDEPENDENT_DRIVER";
  const pageAction = activeView === "overview" && canManage ? (
    <button className="button button--primary" type="button" onClick={() => navigateToView("trips")}>
      Create a trip
    </button>
  ) : undefined;

  return (
    <>
      <PartnerShell
        view={activeView}
        role={membership.role}
        operatorName={membership.operatorName}
        displayName={session.user.displayName ?? ""}
        email={session.user.email}
        headingRef={headingRef}
        onNavigate={navigateToView}
        onSignOut={() => void session.signOutPartner()}
        pageAction={pageAction}
      >
        {activeView !== "profile" ? (
          <OperationsWorkspace
            view={activeView}
            operatorId={membership.operatorId}
            repository={repository}
            canManage={canManage}
            role={membership.role}
            onNavigate={navigateToView}
          />
        ) : (
          <section className="settings-layout" aria-label="Profile and settings">
            {profileError && <div className="alert alert--error" role="alert">{profileError}</div>}
            {profileMessage && <div className="alert alert--success" role="status">{profileMessage}</div>}

            <section className="settings-section" aria-labelledby="account-settings-title">
              <div className="settings-section-heading">
                <div><p className="eyebrow">ACCOUNT</p><h2 id="account-settings-title">Account information</h2></div>
                <p>Contact details from your signed-in account.</p>
              </div>
              <dl className="settings-list">
                <div><dt>Name</dt><dd>{session.user.displayName ?? "Not set"}</dd></div>
                <div><dt>Email</dt><dd>{session.user.email ?? "Not set"}</dd></div>
                <div><dt>Phone</dt><dd>{session.user.phoneNumber ?? "Not set"}</dd></div>
              </dl>
            </section>

            <section className="settings-section" aria-labelledby="workspace-settings-title">
              <div className="settings-section-heading">
                <div><p className="eyebrow">WORKSPACE</p><h2 id="workspace-settings-title">Workspace details</h2></div>
                <p>Role-based access is enforced by Treep’s existing server checks.</p>
              </div>
              <dl className="settings-list">
                <div><dt>Operator</dt><dd>{membership.operatorName}</dd></div>
                <div><dt>Role</dt><dd>{membership.role.replaceAll("_", " ")}</dd></div>
                <div><dt>Verification</dt><dd>{membership.verificationStatus.replaceAll("_", " ")}</dd></div>
              </dl>
            </section>

            <section className="settings-section" aria-labelledby="preferences-title">
              <div className="settings-section-heading">
                <div><p className="eyebrow">PREFERENCES</p><h2 id="preferences-title">Workspace preferences</h2></div>
              </div>
              <div className="settings-preference">
                <div><label htmlFor="workspace-language">Workspace language</label><p>Choose your preferred display language.</p></div>
                <select
                  id="workspace-language"
                  value={language}
                  onChange={(event) => void saveLanguage(event.target.value as "en" | "fil")}
                  disabled={profileBusy}
                >
                  <option value="en">English</option>
                  <option value="fil">Filipino</option>
                </select>
              </div>
              <div className="settings-preference">
                <div><strong>Essential notifications</strong><p>Booking and Partner service updates only.</p></div>
                <button className="button button--secondary" type="button" onClick={() => void saveNotificationPreferences()} disabled={profileBusy}>
                  {profileBusy ? "Saving…" : "Enable essential notifications"}
                </button>
              </div>
            </section>

            <section className="settings-section" aria-labelledby="legal-title">
              <div className="settings-section-heading">
                <div><p className="eyebrow">LEGAL</p><h2 id="legal-title">Policies</h2></div>
                <p>Current documents for your Partner account.</p>
              </div>
              {session.policy ? (
                <div className="policy-list">
                  <details>
                    <summary>{session.policy.termsTitle} <span>Version {session.policy.termsVersion}</span></summary>
                    <p>{session.policy.termsText}</p>
                  </details>
                  <details>
                    <summary>{session.policy.privacyTitle} <span>Version {session.policy.privacyVersion}</span></summary>
                    <p>{session.policy.privacyText}</p>
                  </details>
                </div>
              ) : <p className="empty-copy">Policy information is unavailable. Refresh your workspace to try again.</p>}
            </section>

            <section className="settings-section settings-section--security" aria-labelledby="security-title">
              <div className="settings-section-heading">
                <div><p className="eyebrow">SECURITY</p><h2 id="security-title">Account security</h2></div>
                <p>Sign out on shared devices. Account deletion requests are reviewed by Treep.</p>
              </div>
              <div className="settings-security-actions">
                <button className="button button--secondary" type="button" onClick={() => void session.signOutPartner()}>
                  Sign out
                </button>
                <button
                  className="button button--danger"
                  type="button"
                  onClick={() => deletionDialogRef.current?.showModal()}
                  disabled={profileBusy}
                >
                  Request account deletion
                </button>
              </div>
            </section>

            <dialog className="confirmation-dialog" ref={deletionDialogRef} aria-labelledby="deletion-title" aria-describedby="deletion-description">
              <h1 id="deletion-title">Request account deletion?</h1>
              <p id="deletion-description">
                This sends a deletion request to Treep for review; it does not immediately delete your account.
                You may need to sign in again if your last authentication was more than ten minutes ago.
              </p>
              <div className="dialog-actions">
                <form method="dialog"><button className="button button--secondary" autoFocus>Cancel</button></form>
                <button className="button button--danger" type="button" onClick={() => void requestAccountDeletion()} disabled={profileBusy}>
                  {profileBusy ? "Submitting…" : "Submit request"}
                </button>
              </div>
            </dialog>
          </section>
        )}
      </PartnerShell>
    </>
  );
}
