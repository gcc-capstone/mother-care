# MotherCare notifications and inbox

Use this file for in-app updates, read state, links to related records,
preferences, reminders, and external delivery.

## Current implementation and direction

The active app routes reviewed at commit `00f1960` did not expose an inbox
route. The prototype notification screen is
`ui-prototype/mother-pwa/src/screens/Notifications.tsx`. Its state and sample
data are design references.

The UI Version 2.0 notes call for an Inbox entry on the mother homepage.
The November PostgreSQL proposal describes notification events, recipient
records, preferences, and delivery attempts. Verify what has been approved
or implemented before planning a channel or service integration.

## Review a change

1. Identify the event, intended recipient, message, and linked action.
   Verify that the recipient still has permission to open the linked record.
2. Distinguish inbox state, such as unread or read, from delivery state,
   such as queued, delivered, or failed.
3. If the flow retries or runs on a schedule, check duplicate delivery and
   important timing boundaries, including the recipient's time zone.
4. Use synthetic inbox items or a local delivery stub for tests. Follow the
   root approval rules before sending real email, SMS, or push notifications.

Use Technical Research to compare scheduling or delivery options. Use
Service Integration if the team is evaluating an external provider.
