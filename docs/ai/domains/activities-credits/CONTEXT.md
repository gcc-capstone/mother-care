# MotherCare activities and credits

## Credits were removed from implementation. We are not doing them as of now.

Use this file for learning activities, events, attendance, credits, and any
proposed reward functionality. Confirm the current scope before implementing
a feature from the prototype.

## Current implementation and scope

The active app routes reviewed at commit `00f1960` did not expose the
prototype's Earn or Store screens. The historical reference is
`ui-prototype/mother-pwa/src/screens/Earn.tsx` and `Store.tsx`.

The client meeting notes explicitly remove the Store from UI Version 2.0.
Treat the prototype Store and the November reward and redemption schema as
historical or proposed material. Confirm whether learning, event attendance,
or credits are still in scope before planning those features.

## If credits or attendance are approved

- Define which action earns credit, who verifies it, and how duplicate
  events are handled. Confirm whether registration and attendance are
  separate states before awarding credit.
- The November database proposal uses a ledger, unique award identifiers,
  and reversal entries. Use it as a design reference and verify what
  persistence mechanism the team actually adopts.
- For a credit change, check the expected balance after the original event,
  after a retry, and after a cancellation if supported.
- Treat manual adjustments as a separately authorized staff action and
  verify that the actor and reason are recorded.

Record a confirmed scope decision in `DECISIONS.md` before reintroducing Store
or reward redemption into the active app.
