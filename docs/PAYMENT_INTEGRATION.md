# Payment integration

## Collection model

Treep collects only its booking fee online. The advertised fare is split in the customer-facing disclosure: full fare, booking fee paid to reserve, and remaining fare paid directly to the operator/driver. The gateway does not collect the remaining fare or create operator payouts. Treep absorbs transaction fees as a cost against gross commission; do not enable a provider pass-on fee or invent a payment-method surcharge. The legal merchant/agency characterization and provider permission for this model are launch gates for AeDev and counsel.

## Provider decision

**Provisional primary: PayMongo Hosted Checkout API v2.** As of 2 December 2026, its official documentation recommends v2 for new hosted checkouts, documents GCash/Maya and signed checkout webhooks, and supports API full/partial refunds. Its published GCash and Maya rates are 2.23% and 1.79%. This matches Treep’s single merchant-fee collection without adding split/payout machinery. GCash in a native mobile flow requires correct app/deep-link handling; account method enablement and channel expiry behavior must be implemented and tested.

**Alternative reviewed: Xendit.** Xendit’s XenPlatform supports platform/subaccount marketplace routing and split fees, but Treep does not send operator payouts in the MVP. Its current published policy describes an additional PHP 11 processing fee and PHP 3,000 monthly minimum from 1 October 2026, making it less attractive for small booking-fee transactions. Re-evaluate if PayMongo declines the business model or account eligibility, and obtain written confirmation of fees and refund behavior before switching.

This is a design recommendation, not a statement that either provider has approved AeDev or Treep. Merchant account legal type, marketplace terms, enabled GCash/Maya/QR Ph methods, settlement account, refund balances/fees, chargeback exposure, and onboarding documents must be confirmed before live credentials.

Sources: [PayMongo hosted checkout](https://docs.paymongo.com/docs/payment-channels-hosted-checkout), [PayMongo e-wallets](https://docs.paymongo.com/docs/payment-acceptance-e-wallets), [PayMongo refund limits and timelines](https://docs.paymongo.com/docs/payment-acceptance-refunds), [PayMongo pricing](https://www.paymongo.com/en/pricing), [PayMongo webhook signatures](https://docs.paymongo.com/docs/developer-tools-webhooks-key-concepts), [Xendit marketplace platform](https://docs.xendit.co/docs/xenplatform-overview), [Xendit current pricing policy](https://help.xendit.co/hc/en-us/articles/59516240127129-Xendit-Pricing-Policy).

## Provider adapter boundary

Define one internal interface with operations: createCheckout(bookingFee, currency, idempotencyKey, reference, return URLs), retrieveCheckout(providerSessionId), expireCheckout(providerSessionId), verifyAndParseWebhook(rawBody, headers), retrievePayment(providerPaymentId), requestRefund(paymentId, amountMinor, reason, idempotencyKey), retrieveRefund(providerRefundId). Adapter output is normalized into Treep’s payment attempt, provider event, and refund states. Provider-specific IDs, method, fee/net amounts, expiry limitations, and raw response digests remain in restricted records.

## Payment lifecycle and reconciliation

Create a durable checkout attempt before the external call; use Treep’s booking reference and internal attempt ID as provider metadata/reference. Never trust a redirect as success. Webhook handler verifies signature over raw bytes, event mode, merchant account, amount/currency/reference/session, then deduplicates by provider event ID and atomically updates payment/booking/inventory. Use provider API retrieval to resolve out-of-order or ambiguous events. Return 2xx after valid event is durably queued; invalid signature is rejected.

Do not create another payable session until the current one is confirmed terminal/expired. At hold timeout, expire if safely possible; if payment is processing, preserve inventory and reconcile. Duplicate webhook is a no-op after durable record. Payment after the trip has no available capacity triggers the approved refund path and manual support alert, never overbooking.

## Refunds and financial records

Policy engine calculates eligibility/refund amount from the booking’s snapshotted policy. Admin override requires reason and audit. Write refund request before calling the gateway, call outside transaction, persist provider ID/status, and reconcile until confirmed. Do not promise immediate refund timing; timelines vary by payment method. The provider may retain original processing fees and charge a refund fee. Ledger records gross booking fee, provider processing expense, completed-booking revenue, refunds, and net platform revenue as distinct centavo lines. Use compensating entries, never edit/delete financial history.

## Required provider-specific tests

Test GCash and Maya redirect/deep-link handling, amount limits, expiry, checkout retry, duplicate/out-of-order webhooks, bad signatures, wrong currency/amount/reference, successful and failed refunds, refund event reconciliation, merchant/environment mismatch, late events, and checkout expiration rejected while payment is processing. Use provider test mode only until explicit live approval.
