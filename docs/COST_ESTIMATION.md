# Cost estimation and controls

**Status:** planning model, not a quote. Prices reviewed 2 December 2026. Actual usage, region-specific billing, exchange rates, taxes, merchant rates, and request patterns must be measured and rechecked before production. Firebase/Google Cloud is not entirely free.

## Illustrative business scenarios

For comparison only, assume one passenger checkout for a PHP 800 fare, 5% commission, booking fee PHP 40, and one successful online payment per completed booking. The provider charges against the PHP 40 booking fee, not the full fare. Published PayMongo rates show GCash 2.23% and Maya 1.79%; simple rate arithmetic before taxes or contract adjustments gives:

| Scenario | Paid bookings/month | Gross booking-fee revenue | GCash expense at 2.23% | Revenue after this fee only |
|---|---:|---:|---:|---:|
| Pilot | 1,000 | PHP 40,000 | PHP 892 | PHP 39,108 |
| Growth | 10,000 | PHP 400,000 | PHP 8,920 | PHP 391,080 |
| Broad adoption | 100,000 | PHP 4,000,000 | PHP 89,200 | PHP 3,910,800 |

At the illustrative fare/fee, Maya at 1.79% is about PHP 0.72 per successful booking before taxes/adjustments. These figures exclude refunds, failed attempts, settlement, chargebacks, taxes, discounts, other operating costs, and any negotiated pricing. They do not claim actual average fare, booking mix, or profit.

## Infrastructure model

Maintain a calculator sheet at implementation time with monthly inputs: passenger searches and result pages, documents returned/read, writes/deletes by booking, active trips, live listeners, booking/hold/webhook/refund function invocations and duration/memory, phone OTP requests, retained document/photo GB and downloads, Hosting GB transfer, Maps SDK/map loads, Places autocomplete/details/geocodes, Routes calls, FCM volume, logs/metrics retention, backups/PITR, and payment transaction mix.

For each scenario, multiply measured request volumes by the current region/SKU price after applicable free allowances; include Firestore storage/index/egress, Functions/Cloud Run CPU-memory-requests/network, Eventarc, Cloud Build/Artifact Registry, Storage bytes/operations/egress, Hosting transfer, Maps SKUs, phone verification, and monitoring/log retention. Use actual emulator/load-test operation counts and sampled production-like payload sizes. Add a contingency separately, not hidden in per-booking estimates.

## Current cost anchors

- Firestore Standard currently shows one default database free quota of 1 GiB, 50,000 document reads/day, 20,000 writes/day, 20,000 deletes/day, and 10 GiB/month outbound; TTL, backups/PITR and several operations have no free allowance. Singapore is listed; region changes operation/storage prices. [Firestore pricing](https://cloud.google.com/firestore/pricing)
- Firebase Hosting currently shows 10 GB storage and 360 MB/day no-cost data transfer, then per-GB charges. New Firebase Storage buckets and phone verification have separate current pricing; do not assume the legacy bucket allowance applies. [Firebase pricing](https://firebase.google.com/pricing)
- Functions v2 uses Cloud Run, and its total may include CPU, memory, requests, network, build, Artifact Registry and event delivery. Singapore is a Tier 2 Cloud Run region in the current table. [Cloud Run pricing](https://cloud.google.com/run/pricing)
- Google Maps SDK, Places, Geocoding, and Routes have separate SKUs and free usage caps. Place request/session behavior matters; debounce autocomplete and use place IDs/cached route data appropriately. The current Maps list reports 10,000 free caps for several Essentials SKUs but verify each mobile/web SKU and account billing configuration. [Maps Platform pricing](https://developers.google.com/maps/billing-and-pricing/pricing)
- Phone OTP price depends on destination/current Firebase Phone Number Verification pricing and abuse levels. Merchant processing fees are separately modeled in PAYMENT_INTEGRATION.md.

## Controls

Use paginated reads, no collection scans, short listener lifetimes, capped FCM/device tokens, compressed media, limited document retention, scheduled work with bounded batches, and no polling loops. Set per-service quotas, daily/monthly budgets and alerts in every billed project before beta. Revisit after 30/60/90 days of pilot and update real operation counts and unit prices. Numeric infrastructure totals remain pending actual feature-use assumptions and the selected region’s exact SKU rates; do not publish a single total as a guarantee.
