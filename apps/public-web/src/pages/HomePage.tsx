import { useEffect } from "react";
import { JourneyRoad } from "../components/journey/JourneyRoad";
import { JourneyTracker } from "../components/journey/JourneyTracker";
import { enhanceJourney } from "../journey/enhanceJourney";
import { HomeHero, JourneySection } from "./home/HomeHero";
import { PassengerSection, DoorToDoorSection } from "./home/PassengerExperience";
import { PartnerSection, PartnerModelSection } from "./home/PartnerExperience";
import { AppsShowcaseSection, TrustSection } from "./home/TrustAndAppsSections";
import { ClosingSection, FAQSection } from "./home/FaqAndClosingSections";

export function HomePage() {
  useEffect(() => {
    if (document.getElementById("root")?.dataset.prerendered !== "true") return enhanceJourney();
  }, []);
  return (
    <main id="main-content" className="home-page">
      <JourneyRoad />
      <JourneyTracker />
      <HomeHero />
      <JourneySection />
      <PassengerSection />
      <DoorToDoorSection />
      <PartnerSection />
      <PartnerModelSection />
      <TrustSection />
      <AppsShowcaseSection />
      <FAQSection />
      <ClosingSection />
    </main>
  );
}
