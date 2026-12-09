# Usability session

Use this workflow to prepare or summarize a moderated MotherCare usability
session with a staff member or a mother.

## Inputs

- The question the session should answer and the intended participant role.
- The relevant domain context, current app, and earlier usability findings.
- The candidate commit, device or viewport, and synthetic starting state.

Use `ui-prototype/shared/usability/taskDefinitions.ts` and the cognitive
walkthrough as references. Check each scenario against the build being
tested before reusing it.

## Prepare the session

1. **Choose an observable task.** Define what success looks like, where the
   participant starts, and when the facilitator should stop or intervene.

2. **Write a neutral prompt.** Tell the participant the situation and
   outcome. Leave button names and navigation steps out of the prompt so
   you can see what they find on their own.

3. **Prepare a repeatable setup.** Use synthetic accounts and records.
   Document how to reset the starting state. Note whether the task relies
   on mocks or on the backend so the observations have the right context.

4. **Record what happened.** Capture where the participant hesitated,
   what they expected, whether they completed the task, and any help they
   needed. Record proposed fixes separately from observations. Follow
   the agreed consent and storage process if recording the session.

5. **Summarize the findings.** Describe the friction, cite the observation,
   and suggest the next change or follow-up test. Record durable design
   decisions in `DECISIONS.md` after confirmation.

## Output

Prepare a facilitator packet with the task prompts, starting states,
success criteria, and observer notes. After the session, add a short
findings summary that the team can review without the raw recording.
