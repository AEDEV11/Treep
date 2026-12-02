import { englishPublicCopy, type PublicCopy } from "./english";
import { filipinoPublicCopy, filipinoTranslationStatus } from "./filipino";
import type { PublicLocale } from "./types";

export type { PublicLocale } from "./types";
export const defaultPublicLocale: PublicLocale = "en";
export const publicLocaleStatus = {
  en: "available",
  fil: filipinoTranslationStatus,
} as const;

export function getPublicCopy(locale: PublicLocale = defaultPublicLocale): PublicCopy {
  if (locale === "fil") {
    return {
      ...englishPublicCopy,
      ...filipinoPublicCopy,
      accessibility: { ...englishPublicCopy.accessibility, ...filipinoPublicCopy.accessibility },
      navigation: { ...englishPublicCopy.navigation, ...filipinoPublicCopy.navigation },
      footer: { ...englishPublicCopy.footer, ...filipinoPublicCopy.footer },
      legal: { ...englishPublicCopy.legal, ...filipinoPublicCopy.legal },
      faq: { ...englishPublicCopy.faq, ...filipinoPublicCopy.faq },
      notFound: { ...englishPublicCopy.notFound, ...filipinoPublicCopy.notFound },
    } as PublicCopy;
  }
  return englishPublicCopy;
}
