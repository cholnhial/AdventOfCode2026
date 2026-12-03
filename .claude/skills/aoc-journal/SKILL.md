---
name: aoc-journal
description: Use when the user asks to write, add or update an Advent of Code journal entry in the README for a given day, or to compare their solution with an AI version to find gaps in their programming knowledge.
---

# Advent of Code Journal

The user keeps a journal in `README.md` with one entry per day. The goal is to
**find gaps in the user's programming knowledge** by putting their solution
next to an AI-written version (for example `DayTwo.java` and
`DayTwoSmartVersion.java`). Write the entry so the user learns something from it,
not to praise or criticise their solution.

## Inputs to gather first

1. **Today's date:** run `date +%Y-%m-%d`. Do not guess it.
2. **The user's solution:** `src/Day<N>.java`.
3. **The AI solution:** `src/Day<N>*Version.java`. If it doesn't exist, ask
   whether to write one first, and don't change the user's file.
4. **Both outputs:** run both with `java src/<File>.java` and record whether
   the answers match. If they don't match, tell the user. Don't hide it.
5. **The user's reflection:** what they struggled with and what they learned,
   in their own words. If they didn't give one, ask for it. Don't make one up.

## Where it goes

Under a `## Journal` heading in `README.md`, ordered by day ascending
(Day One before Day Two, even if Day One is written later). Create the heading
if it is missing. Never overwrite another day's entry.

## Entry shape (fill in every part, in this order)

````markdown
### Day <N>: <short puzzle summary>

**Date:** <YYYY-MM-DD from `date`>
**Answer:** <answer> (both versions agree | versions differ: <how>)
**Files:** `src/Day<N>.java` (mine), `src/Day<N>...Version.java` (AI)

#### Reflection

<The user's own reflection, in their voice and first person. Fix only grammar,
spelling and punctuation, using standard technical English. Keep their meaning,
order and tone. Don't add feelings or lessons they didn't state.>

#### The core idea

<2–4 sentences: the key insight of the AI version, explained plainly.>

#### Mine vs AI

<One subsection per difference. Usually 3–5 in total, the biggest knowledge gap first.>

##### <N>. <Name of the concept, e.g. "Simulating vs. calculating">

Mine:
```java
<the smallest real excerpt from the user's file that shows the difference>
```

AI:
```java
<the matching smallest real excerpt from the AI file>
```

<Why it matters: what the concept is called, what goes wrong or gets better,
and when to reach for it next time.>

#### Takeaways

- <One bullet per gap: a named concept or API the user can look up.>
````

## Rules for the comparison

- Copy snippets **exactly from the files**. Trim them with `// ...`, but don't
  rewrite them.
- Name each concept so it can be searched (e.g. "modular arithmetic",
  "autoboxing", "fail fast", "off-by-one", "telescoping sum").
- Include any bug or edge case found in the user's version, with the input
  that triggers it.
- Write in plain, direct technical English. Short sentences. No filler.
