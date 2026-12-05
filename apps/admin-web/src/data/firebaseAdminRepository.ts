import { getBytes, ref as storageRef } from "firebase/storage";
import { httpsCallable } from "firebase/functions";
import type { TreepWebFirebaseServices } from "@treep/firebase-web";

export interface AdminRepository {
  call<T>(name: string, data?: Record<string, unknown>): Promise<T>;
  readPrivateDocument(storagePath: string, maxBytes: number): Promise<ArrayBuffer>;
}

export class FirebaseAdminRepository implements AdminRepository {
  constructor(
    private readonly firebase: TreepWebFirebaseServices | null,
    private readonly configError: string | null,
  ) {}

  call = async <T,>(name: string, data: Record<string, unknown> = {}): Promise<T> => {
    if (!this.firebase) throw new Error(this.configError ?? "Firebase is not configured.");
    const callable = httpsCallable<Record<string, unknown>, T>(this.firebase.functions, name);
    const result = await callable(data);
    return result.data;
  };

  readPrivateDocument = async (storagePath: string, maxBytes: number): Promise<ArrayBuffer> => {
    if (!this.firebase) throw new Error(this.configError ?? "Firebase is not configured.");
    return getBytes(storageRef(this.firebase.storage, storagePath), maxBytes);
  };
}
