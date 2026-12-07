import { useEffect, useState } from "react";
import {
  GoogleAuthProvider,
  RecaptchaVerifier,
  onAuthStateChanged,
  signInWithPhoneNumber,
  signInWithPopup,
  signOut,
  type ConfirmationResult,
  type User,
} from "firebase/auth";
import type { TreepWebFirebaseServices } from "@treep/firebase-web";
import type { PartnerAccess, PartnerPolicy, PartnerRepository } from "../core/application/PartnerRepository";
import { normalizePhilippineMobile } from "../core/domain/partnerRules";

export function usePartnerSession(
  firebase: TreepWebFirebaseServices | null,
  repository: PartnerRepository | null,
  configError: string | null,
  fixtureRole?: string,
) {
  const [user, setUser] = useState<User | null>(null);
  const [authReady, setAuthReady] = useState(false);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState<string | null>(configError);
  const [access, setAccess] = useState<PartnerAccess | null>(null);
  const [confirmation, setConfirmation] = useState<ConfirmationResult | null>(null);
  const [policy, setPolicy] = useState<PartnerPolicy | null>(null);

  useEffect(() => {
    if (import.meta.env.DEV && fixtureRole) {
      const fixtureUser = {
        uid: "fixture-partner-user",
        displayName: "Fixture Partner",
        email: "fixture.partner@example.invalid",
        phoneNumber: "+639171234567",
      };
      void repository?.getPolicy().then(setPolicy).catch(() => undefined);
      void repository?.getAccess().then(setAccess).catch(() => undefined);
      setUser(fixtureUser as User);
      setAuthReady(true);
      setError(null);
      return;
    }
    if (!firebase || !repository) {
      setAuthReady(true);
      return;
    }
    let active = true;
    const unsubscribe = onAuthStateChanged(firebase.auth, (nextUser) => {
      setUser(nextUser);
      setAccess(null);
      if (!nextUser) {
        setAuthReady(true);
        setError(null);
        return;
      }
      setAuthReady(false);
      void (async () => {
        try {
          await repository.ensureProfile();
          const nextPolicy = await repository.getPolicy();
          if (active) setPolicy(nextPolicy);
          const nextAccess = await repository.getAccess();
          if (active) setAccess(nextAccess);
        } catch (failure) {
          if (active) setError(failure instanceof Error ? failure.message : "We could not load your Partner workspace.");
        } finally {
          if (active) setAuthReady(true);
        }
      })();
    });
    return () => {
      active = false;
      unsubscribe();
    };
  }, [firebase, repository]);

  async function signInWithGoogle() {
    if (!firebase || busy) return;
    setBusy(true);
    setError(null);
    try {
      const provider = new GoogleAuthProvider();
      provider.setCustomParameters({ prompt: "select_account" });
      await signInWithPopup(firebase.auth, provider);
    } catch (failure) {
      setError(failure instanceof Error ? failure.message : "Google sign-in could not be completed.");
    } finally {
      setBusy(false);
    }
  }

  async function signOutPartner() {
    if (import.meta.env.DEV && fixtureRole) {
      setUser(null);
      setAccess(null);
      setPolicy(null);
      setAuthReady(true);
      return;
    }
    if (firebase) await signOut(firebase.auth);
  }

  async function sendPhoneCode(phoneNumber: string) {
    if (!firebase || busy) return;
    setBusy(true);
    setError(null);
    try {
      const normalized = normalizePhilippineMobile(phoneNumber);
      const verifier = new RecaptchaVerifier(firebase.auth, "partner-recaptcha", {
        size: "normal",
        callback: () => undefined,
        "expired-callback": () => setError("Phone verification expired. Please request a new code."),
      });
      const nextConfirmation = await signInWithPhoneNumber(firebase.auth, normalized, verifier);
      setConfirmation(nextConfirmation);
    } catch (failure) {
      setError(failure instanceof Error ? failure.message : "The verification code could not be sent.");
    } finally {
      setBusy(false);
    }
  }

  async function confirmPhoneCode(code: string) {
    if (!confirmation || busy) return;
    setBusy(true);
    setError(null);
    try {
      await confirmation.confirm(code);
    } catch (failure) {
      setError(failure instanceof Error ? failure.message : "The verification code was not accepted.");
    } finally {
      setBusy(false);
    }
  }

  async function refreshAccess() {
    if (!repository) return;
    try {
      setAccess(await repository.getAccess());
    } catch (failure) {
      setError(failure instanceof Error ? failure.message : "The Partner status could not be refreshed.");
    }
  }

  return {
    user, access, authReady, busy, error, setError,
    signInWithGoogle, sendPhoneCode, confirmPhoneCode, confirmation,
    signOutPartner, refreshAccess, policy,
  };
}
