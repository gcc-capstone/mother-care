# Code documentation

Use this workflow to explain a MotherCare module, endpoint, code path, or
source-level contract. A short Javadoc, JSDoc, or inline comment can use the
same workflow without a standalone document.

## Inputs

- The code or behavior in scope, the intended reader, and the requested
  destination or stopping point.
- The relevant domain context, [repository map](../../REPO-MAP.md), and
  [confirmed decisions](../../DECISIONS.md).
- The revision or working-tree changes that the documentation should describe.

## Document the code

1. **Trace the entry point and callers.** Start with the active app or backend.
   For a shared flow, follow both frontend callers through the API boundary
   to the controller, service, and persistence where applicable. Identify
   which steps use mocks or external services such as Keycloak.
2. **Check the behavior that matters to the reader.** Describe inputs, outputs,
   side effects, and failure behavior that affect callers. For a protected
   record or endpoint, trace role and record checks on the server and describe
   any frontend guard. Include retries, transactions, or existing records
   when they affect the contract.
3. **Choose the destination.** Put caller obligations, invariants, and
   non-obvious implementation choices near the source. Put setup or
   operational instructions in the relevant app README. Put durable domain
   details in the relevant domain guide and confirmed decisions in the
   project decision record. Link existing explanations when readers need
   them from more than one place.
4. **Write against the evidence.** Cite the relevant paths, tests, and
   revision. Identify expected behavior from confirmed decisions, and
   label proposals, mock behavior, and runtime paths you could only trace
   from source. Use synthetic records and omit credentials and participant
   data. Follow the root [project instructions](../../../../AGENTS.md) for
   checkout choice and any protected action needed for verification.
5. **Check the draft.** Resolve links and file paths from the intended
   destination. Confirm names, routes, examples, and commands against the
   source at the target revision. Say which checks ran and which would
   require runtime verification.

## Output

Use the [code walkthrough](../../templates/code-walkthrough.md) for a module or
flow and the [API contract](../../templates/api-contract.md) for an endpoint.
For inline documentation, deliver the requested comments in the relevant
files. Report the revision, source evidence, and open verification gaps.
