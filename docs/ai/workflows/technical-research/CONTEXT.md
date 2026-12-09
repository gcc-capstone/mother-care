# Technical research

Use this workflow to compare technical approaches, choose Spring features,
evaluate dependencies, or investigate whether MotherCare needs a new service.

## Inputs

- The problem to solve, who needs it, and any constraints already agreed.
- The relevant domain context, `docs/ai/REPO-MAP.md`, and confirmed decisions
  in `docs/ai/DECISIONS.md`.
- The current code, build files, tests, and deployment configuration relevant
  to the decision.

## Research the options

1. **Establish what exists today.** Find where the behavior would live and
   what MotherCare already provides. Verify the relevant framework versions
   and dependencies from the build. For auth research, inspect how MotherCare
   uses Keycloak, Spring Security, and AutoAuth before proposing changes.

2. **Identify what the solution must do.** Separate confirmed requirements
   from assumptions. Call out any unanswered question that could change the
   recommendation, such as whether a reminder must survive a restart or
   whether a service can receive participant data.

3. **Compare viable options.** Include reuse of existing code or Spring
   capabilities when it fits. For each option, explain:
   - Which Spring features, libraries, or external services it would use.
   - Where the new code would live and what existing code would change.
   - What it requires for persistence, permissions, testing, and deployment.
   - How it behaves when a dependency fails or a request is retried, where
     relevant.
   - What the team would have to maintain.

4. **Verify important claims.** Use official documentation for the versions
   declared in the repo. Cite repository paths for claims about MotherCare.
   Distinguish confirmed behavior, design proposals, and open questions.

5. **Recommend a choice.** Explain why it fits, what tradeoff the team would
   accept, and what would make another option preferable. If a small local
   experiment would resolve the uncertainty, describe what it would test.
   Follow the root approval rules before changing dependencies, connecting
   services, or modifying shared environments.

## Output

Return a short decision brief with:

- The question and the current MotherCare baseline.
- The viable options and their tradeoffs.
- The recommendation and the constraint that drives it.
- Any remaining question or small experiment needed.
- The next implementation step if the team chooses the recommendation.

When asked for research or options, stop after the brief and wait for the
team's choice before implementing. If requested, save the brief with the
issue or PR. After a durable decision is confirmed, record the choice,
reason, tradeoff, and source in `docs/ai/DECISIONS.md`.
