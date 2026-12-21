# Automatic incoming-payment monitoring

## Current status

This repository currently supports only user-selected CSV import in Money Insights. It does not connect to a bank, retrieve new transactions, or monitor UPI payments. Do not label the feature as live until a real data provider is connected and verified.

## Required production dependency

BiteLedger needs an authorized financial-data integration. For India, the Account Aggregator (AA) framework is consent-based. A Financial Information User (FIU) must meet the applicable regulatory registration/eligibility requirements. The app must not collect bank passwords, UPI PINs, OTPs, or internet-banking credentials.

Before implementation can be activated, the project owner must arrange:
- A contracted, authorized AA/FIU integration provider and confirmation that BiteLedger is eligible to use it.
- Provider documentation, sandbox access, production access, and the provider's consent journey.
- A secure backend service. Provider secrets and signing credentials must never be embedded in the Android APK.
- A privacy notice, explicit consent flow, retention/deletion policy, and account-disconnection/revocation handling.

## Target architecture

1. Android app starts a provider consent journey and receives only a server-side connection/session reference.
2. Backend requests and refreshes consented transaction data through the provider. It validates provider signatures and stores only the minimum data permitted by the provider agreement and consent.
3. Backend normalizes transactions into stable IDs, timestamps, direction, amount, and the counterparty identifiers actually supplied by the bank.
4. Android fetches newly available normalized transactions from the BiteLedger backend over authenticated HTTPS.
5. A local matcher compares incoming credits with a user-selected person using exact identifiers first (for example, a UPI ID when present). Fuzzy narration/name matching must be shown as a possible match, not treated as proof of identity.
6. The app deduplicates by stable transaction ID and posts a notification only once per matching credit.
7. On app launch/resume, the app performs an immediate foreground sync in addition to scheduled background work.

## Android background behavior

Use WorkManager for deferrable periodic synchronization, with a minimum repeat interval of 15 minutes. Android may delay work because of Doze mode, battery restrictions, network availability, or OEM background limits. Do not promise real-time alerts. The app should display the last successful sync time and a clear stale/disconnected/error state.

## Acceptance criteria

- No bank credentials, UPI PINs, or OTPs are requested or stored by BiteLedger.
- Consent can be reviewed and revoked; disconnecting stops further fetches.
- New credits appear after a foreground sync and after a successful background sync.
- Matching uses bank-provided identifiers where available; ambiguous narration matches require user confirmation.
- Duplicate transactions never produce duplicate totals or notifications.
- Notifications are permission-aware and contain minimal sensitive financial information.
- Tests cover pagination, delayed refreshes, revoked consent, provider errors, duplicate IDs, ambiguous counterparties, and device reboot.
- Release APK signer remains identical to the production signer.

## Activation checklist

This feature is not user-activatable until the authorized provider and backend are configured, integration tests pass, and a release APK is published. The eventual in-app flow should be: Money Insights -> Connect bank data -> complete provider consent -> choose a person to monitor -> enable notifications.