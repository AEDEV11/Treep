import { useCallback, useEffect, useRef, useState, type FormEvent, type MutableRefObject } from "react";
import {
  GoogleAuthProvider,
  onIdTokenChanged,
  signInWithEmailAndPassword,
  signInWithPopup,
  signOut,
  type User,
  type UserCredential,
} from "firebase/auth";
import type { TreepWebFirebaseServices } from "@treep/firebase-web";
import type { PlatformRole } from "../types";
import { hasVerificationReviewAccess, messageFor, noAdminAccessMessage, platformRoleFromClaim } from "./adminAuthorization";

export type SessionDataResetRef = MutableRefObject<() => void>;
export type CurrentAuthUidRef = MutableRefObject<string | null>;

export function useAdminSession(
  firebase: TreepWebFirebaseServices | null,
  configError: string | null,
  sessionDataReset: SessionDataResetRef,
) {
  const [user, setUser] = useState<User | null>(null);
  const [authReady, setAuthReady] = useState(false);
  const [role, setRole] = useState<PlatformRole | null>(null);
  const [authError, setAuthError] = useState<string | null>(configError);
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [busy, setBusy] = useState(false);
  const authEventSequence = useRef(0);
  const currentAuthUid = useRef<string | null>(null);
  const refreshedRoleUid = useRef<string | null>(null);
  const pendingSignOutMessage = useRef<string | null>(null);
  const liveDevelopment = import.meta.env.MODE === "live-development";

  useEffect(() => {
    if (!firebase) {
      setAuthReady(true);
      return;
    }
    let active = true;
    const unsubscribe = onIdTokenChanged(firebase.auth, (nextUser) => {
      const sequence = ++authEventSequence.current;
      const uid = nextUser?.uid ?? null;
      const userChanged = currentAuthUid.current !== uid;
      currentAuthUid.current = uid;
      if (userChanged) sessionDataReset.current();
      if (!nextUser) {
        setUser(null);
        setRole(null);
        refreshedRoleUid.current = null;
        if (pendingSignOutMessage.current) {
          setAuthError(pendingSignOutMessage.current);
          pendingSignOutMessage.current = null;
        } else {
          setAuthError(null);
        }
        setAuthReady(true);
        return;
      }

      setUser(nextUser);
      if (userChanged) {
        setRole(null);
        setAuthError(null);
        setAuthReady(false);
      }
      void (async () => {
        try {
          let token = await nextUser.getIdTokenResult();
          let candidate = platformRoleFromClaim(token.claims.platformRole);
          if (!candidate && refreshedRoleUid.current !== nextUser.uid) {
            refreshedRoleUid.current = nextUser.uid;
            token = await nextUser.getIdTokenResult(true);
            candidate = platformRoleFromClaim(token.claims.platformRole);
          }
          if (!active || sequence !== authEventSequence.current) return;
          if (!candidate) {
            setRole(null);
            pendingSignOutMessage.current = noAdminAccessMessage(nextUser.email);
            await signOut(firebase.auth);
            return;
          }
          if (!hasVerificationReviewAccess(candidate)) {
            setRole(null);
            pendingSignOutMessage.current = "Your current role does not include verification review access.";
            await signOut(firebase.auth);
            return;
          }
          setRole(candidate);
          setAuthError(null);
        } catch (error) {
          if (!active || sequence !== authEventSequence.current) return;
          const code = typeof error === "object" && error !== null && "code" in error && typeof error.code === "string"
            ? error.code
            : "";
          if (code === "auth/user-token-expired" || code === "auth/invalid-user-token" || code === "auth/user-disabled") {
            pendingSignOutMessage.current = messageFor(error);
            await signOut(firebase.auth);
            return;
          }
          setAuthError(messageFor(error));
        } finally {
          if (active && sequence === authEventSequence.current) setAuthReady(true);
        }
      })();
    }, (error) => {
      if (!active) return;
      setAuthError(messageFor(error));
      setAuthReady(true);
    });
    return () => {
      active = false;
      authEventSequence.current += 1;
      unsubscribe();
    };
  }, [firebase, sessionDataReset]);

  const signIn = useCallback(async (event?: FormEvent<HTMLFormElement>) => {
    event?.preventDefault();
    if (!firebase || busy) return;
    setBusy(true);
    setAuthError(null);
    try {
      let credential: UserCredential;
      if (liveDevelopment) {
        const provider = new GoogleAuthProvider();
        provider.setCustomParameters({ prompt: "select_account" });
        credential = await signInWithPopup(firebase.auth, provider);
      } else {
        credential = await signInWithEmailAndPassword(firebase.auth, email.trim(), password);
      }
      refreshedRoleUid.current = credential.user.uid;
      const token = await credential.user.getIdTokenResult(true);
      const candidate = platformRoleFromClaim(token.claims.platformRole);
      if (!candidate) {
        pendingSignOutMessage.current = noAdminAccessMessage(credential.user.email);
        await signOut(firebase.auth);
        throw new Error(noAdminAccessMessage(credential.user.email));
      }
      if (!hasVerificationReviewAccess(candidate)) {
        pendingSignOutMessage.current = "Your current role does not include verification review access.";
        await signOut(firebase.auth);
        throw new Error("Your current role does not include verification review access.");
      }
      setRole(candidate);
      setPassword("");
    } catch (error) {
      setAuthError(messageFor(error));
    } finally {
      setBusy(false);
    }
  }, [busy, email, firebase, liveDevelopment, password]);

  const signOutAdmin = useCallback(async () => {
    if (firebase) await signOut(firebase.auth);
    pendingSignOutMessage.current = null;
    sessionDataReset.current();
    setRole(null);
    setAuthError(null);
  }, [firebase, sessionDataReset]);

  return {
    user,
    authReady,
    role,
    authError,
    setAuthError,
    email,
    setEmail,
    password,
    setPassword,
    busy,
    liveDevelopment,
    currentAuthUid: currentAuthUid as CurrentAuthUidRef,
    signIn,
    signOutAdmin,
  };
}
