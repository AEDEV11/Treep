import { useEffect, useRef, useState } from "react";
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
  const recaptchaVerifier = useRef<RecaptchaVerifier | null>(null);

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
      recaptchaVerifier.current?.clear();
      recaptchaVerifier.current = null;
    };
  }, [firebase, repository]);

  function authError(failure: unknown, fallback: string) {
    const code = typeof failure === "object" && failure !== null && "code" in failure
      ? String(failure.code)
      : "";
    if (code.includes("popup-closed-by-user") || code.includes("cancelled-popup-request")) {
      return "Google sign-in was closed before it finished. Try again or use phone verification.";
    }
    if (code.includes("invalid-phone-number")) return "Enter a valid Philippine mobile number, such as 0917 123 4567.";
    if (code.includes("invalid-verification-code")) return "That code could not be verified. Check the six digits and try again.";
    if (code.includes("too-many-requests")) return "Too many attempts. Wait a little while, then try again.";
    return fallback;
  }

  async function signInWithGoogle() {
    if (!firebase || busy) return;
    setBusy(true);
    setError(null);
    try {
      const provider = new GoogleAuthProvider();
      provider.setCustomParameters({ prompt: "select_account" });
      await signInWithPopup(firebase.auth, provider);
    } catch (failure) {
      setError(authError(failure, "Google sign-in could not be completed. Try again or use phone verification."));
    } finally {
      setBusy(false);
    }
  }

  async function signOutPartner() {
    if (import.meta.env.DEV && fixtureRole) {
      setUser(null);
      setAccess(null);
      setPolicy(null);
      setConfirmation(null);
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
      recaptchaVerifier.current?.clear();
      const verifier = new RecaptchaVerifier(firebase.auth, "partner-recaptcha", {
        size: "normal",
        callback: () => undefined,
        "expired-callback": () => setError("Phone verification expired. Request a new code to continue."),
      });
      recaptchaVerifier.current = verifier;
      const nextConfirmation = await signInWithPhoneNumber(firebase.auth, normalized, verifier);
      setConfirmation(nextConfirmation);
    } catch (failure) {
      recaptchaVerifier.current?.clear();
      recaptchaVerifier.current = null;
      setError(authError(failure, "We couldn't send a verification code. Check the number and try again."));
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
      setError(authError(failure, "We couldn't verify that code. Check the six digits and try again."));
    } finally {
      setBusy(false);
    }
  }

  async function refreshAccess() {
    if (!repository) return;
    setError(null);
    try {
      setAccess(await repository.getAccess());
    } catch (failure) {
      setError(failure instanceof Error ? failure.message : "The Partner status could not be refreshed. Try again.");
    }
  }

  function resetPhoneVerification() {
    setConfirmation(null);
    setError(null);
  }

  return {
    user, access, authReady, busy, error, setError,
    signInWithGoogle, sendPhoneCode, confirmPhoneCode, confirmation,
    resetPhoneVerification, signOutPartner, refreshAccess, policy,
  };
}
