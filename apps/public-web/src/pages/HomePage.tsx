import { HomeHero, JourneySection } from "./home/HomeHero";
import { PassengerSection, DoorToDoorSection } from "./home/PassengerExperience";
import { PartnerSection, PartnerModelSection } from "./home/PartnerExperience";
import { AppsShowcaseSection, TrustSection } from "./home/TrustAndAppsSections";
import { ClosingSection, FAQSection } from "./home/FaqAndClosingSections";

export function HomePage() {
  return (
    <main id="main-content" className="home-page">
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
