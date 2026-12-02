import type { DeepPartial } from "./types";

/** Filipino strings remain unavailable until a complete human-reviewed translation is approved. */
export const filipinoTranslationStatus = "translation-pending" as const;
export const filipinoPublicCopy: DeepPartial<import("./english").PublicCopy> = {};
