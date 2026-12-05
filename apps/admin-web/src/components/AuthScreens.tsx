import type { FormEvent } from "react";
import { ArrowRight, LockKeyhole, RefreshCw, ShieldCheck } from "lucide-react";
import logoUrl from "@treep/branding/treep_logo.webp";
import { InlineAlert } from "./AdminUI";

export function LoadingScreen() {
  return <main className="loading-screen" aria-label="Loading Treep Admin"><span className="loading-screen__mark"><RefreshCw className="icon-spin" aria-hidden="true" /></span><p>Restoring your secure session…</p></main>;
}

export function SignInScreen({
  authError,
  configError,
  liveDevelopment,
  busy,
  firebaseReady,
  email,
  password,
  onEmailChange,
  onPasswordChange,
  onSubmit,
}: {
  authError: string | null;
  configError: string | null;
  liveDevelopment: boolean;
  busy: boolean;
  firebaseReady: boolean;
  email: string;
  password: string;
  onEmailChange: (value: string) => void;
  onPasswordChange: (value: string) => void;
  onSubmit: (event?: FormEvent<HTMLFormElement>) => Promise<void>;
}) {
  return (
    <main className="auth-screen">
      <section className="auth-panel" aria-labelledby="admin-title">
        <div className="auth-brand">
          <a className="auth-brand__logo" href="https://treep.aesprt.com/" aria-label="Treep public website">
            <img src={logoUrl} alt="" /><span>treep</span>
          </a>
          <div className="auth-brand__content">
            <p className="eyebrow"><span className="eyebrow__line" />TREEP OPERATIONS</p>
            <h1>Verification, reviewed with care.</h1>
            <p>A secure workspace for authorized Treep administrators and verification staff.</p>
          </div>
          <div className="auth-brand__security"><span><ShieldCheck aria-hidden="true" /></span><div><strong>Protected access</strong><small>Administrator access is granted by Treep.</small></div></div>
          <span className="auth-brand__footer">Designed around the journeys people make every day.</span>
        </div>

        <div className="auth-form-panel">
          <div className="auth-form-panel__heading">
            <span className="auth-icon"><LockKeyhole aria-hidden="true" /></span>
            <div><p className="eyebrow">SUPER ADMIN</p><h2 id="admin-title">Sign in to Treep</h2></div>
          </div>
          <p className="auth-description">Continue with an account that has been authorized for this workspace.</p>

          {(authError || (!firebaseReady && configError)) && <InlineAlert tone="error">{authError || configError}</InlineAlert>}

          {liveDevelopment ? (
            <button className="button button--primary button--wide google-button" type="button" onClick={() => void onSubmit()} disabled={busy || !firebaseReady}>
              <GoogleMark />{busy ? "Signing in securely…" : "Continue with Google"}
            </button>
          ) : (
            <form onSubmit={(event) => void onSubmit(event)} className="auth-form">
              <label htmlFor="admin-email">Work email</label>
              <input id="admin-email" name="email" autoComplete="username" type="email" value={email} onChange={(event) => onEmailChange(event.target.value)} required />
              <label htmlFor="admin-password">Password</label>
              <input id="admin-password" name="password" autoComplete="current-password" type="password" value={password} onChange={(event) => onPasswordChange(event.target.value)} required />
              <button className="button button--primary button--wide" type="submit" disabled={busy || !firebaseReady}>{busy ? "Signing in securely…" : "Sign in"}<ArrowRight aria-hidden="true" /></button>
            </form>
          )}

          <div className="auth-notice"><LockKeyhole aria-hidden="true" /><p>For authorized personnel only. Your access and review actions are protected.</p></div>
          <p className="auth-attribution">AeDev Software Development Services</p>
        </div>
      </section>
    </main>
  );
}

function GoogleMark() {
  return <svg className="google-mark" viewBox="0 0 48 48" aria-hidden="true"><path fill="#4285F4" d="M43.6 24.5c0-1.4-.1-2.8-.4-4.1H24v7.8h11a9.4 9.4 0 0 1-4.1 6.2v5.1h6.6c3.9-3.6 6.1-8.9 6.1-15Z"/><path fill="#34A853" d="M24 44c5.5 0 10.2-1.8 13.5-4.8l-6.6-5.1c-1.8 1.2-4.1 1.9-6.9 1.9-5.3 0-9.8-3.6-11.4-8.4H5.8v5.3A20 20 0 0 0 24 44Z"/><path fill="#FBBC05" d="M12.6 27.6a12 12 0 0 1 0-7.2v-5.3H5.8a20 20 0 0 0 0 17.8l6.8-5.3Z"/><path fill="#EA4335" d="M24 12c3 0 5.7 1 7.8 3.1l5.9-5.9C34.2 6 29.5 4 24 4A20 20 0 0 0 5.8 15.1l6.8 5.3C14.2 15.6 18.7 12 24 12Z"/></svg>;
}
