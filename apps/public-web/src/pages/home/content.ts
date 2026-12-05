import { Compass, MapPin, Navigation, Search, TicketCheck } from "lucide-react";

export const tripSteps = [
  {
    number: "01",
    icon: Compass,
    title: "Find your ride",
    body: "Explore available van trips by where you’re starting, where you’re going, and when you want to travel.",
    label: "Planned",
  },
  {
    number: "02",
    icon: TicketCheck,
    title: "Reserve your seat",
    body: "Review the trip, pickup details, full fare, and any applicable online booking fee before confirming.",
    label: "Planned",
  },
  {
    number: "03",
    icon: Navigation,
    title: "Enjoy the journey",
    body: "Get your booking details and coordinate your pickup with the transportation partner.",
    label: "Planned",
  },
];

export const passengerBenefits = [
  { icon: Search, title: "A clearer way to discover", body: "A future trip view is designed to bring origin, destination, date, and partner details together." },
  { icon: TicketCheck, title: "Booking details in one place", body: "The planned passenger app will keep reservations and confirmations organized." },
  { icon: MapPin, title: "Pickup that fits the trip", body: "Pickup and drop-off options will depend on each partner’s supported area and arrangements." },
];

export const partnerBenefits = [
  "Publish available trips and schedules",
  "Organize passenger reservations and seats",
  "Coordinate pickup and trip details",
  "Manage vehicles and drivers where applicable",
];

export const businessRules = [
  "No monthly subscription",
  "No registration or listing fee",
  "No driver wallet or required top-up",
  "No Treep commission on manual bookings",
];
