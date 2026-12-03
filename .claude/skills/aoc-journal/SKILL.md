---
name: aoc-journal
description: Use when the user asks to write, add or update an Advent of Code journal entry in the README for a given day or part, or to compare their solution with an AI version to find gaps in their programming knowledge.
---

# Advent of Code Journal

The user keeps a journal in `README.md` with one entry per puzzle part. Each entry
puts the user's solution next to an AI-written one, so the user can find gaps
in their knowledge and follow links to learn more. Keep the AI explainers short.
The links do the teaching.

## Files

Spell out both the day and the part as words:

- Mine: `src/Day<Word>Part<Word>.java` (e.g. `src/DayTwoPartOne.java`)
- AI: `src/Day<Word>Part<Word>SmartVersion.java` (e.g. `src/DayTwoPartOneSmartVersion.java`)

If the AI file doesn't exist and the user hasn't asked for one, ask before
writing it. Never edit the user's solution file.

## Inputs to gather first

1. **Today's date:** run `date +%Y-%m-%d`. Do not guess it.
2. **Both outputs:** run both files with `java src/<File>.java`. Record whether
   the answers match. If they don't match, tell the user. Don't hide it.
3. **The user's reflection:** what they struggled with and what they learned,
   in their own words. If they didn't give one, ask for it. Don't make one up.

## Where it goes

Under `## Journal` in `README.md`, as `### Day <N>` then `#### Part <M>: ...`.
Order is ascending by day, then part, even if an entry is written later.
Never overwrite another entry. The README intro already says that everything
after **Reflection** is AI-written. Keep that sentence if you edit the intro.

## Entry shape (fill in every part, in this order)

````markdown
#### Part <M>: <short puzzle summary>

**Date:** <YYYY-MM-DD from `date`>
**Answer:** <answer> (both versions agree | versions differ: <how>)
**Files:** `src/Day<N>Part<M>.java` (mine), `src/Day<N>Part<M>SmartVersion.java` (AI)

##### Reflection

<The user's reflection, in their voice and first person. Fix only grammar,
spelling and punctuation, using standard technical English. Keep their meaning,
order and tone. Don't add feelings or lessons they didn't state.>

##### The core idea

<1–2 sentences: the key insight of the AI version.>

##### Mine vs AI

**<n>. <Mine's approach> vs. <AI's approach>**

```java
// Mine
<1–3 lines copied from the user's file>
// AI
<1–3 lines copied from the AI file>
```

<1–3 short sentences: what the difference is and why it matters. If it's a bug,
give the input that triggers it.>
More: [<Concept>](<link>), [<Concept>](<link>)
````

Write 3–5 numbered differences, biggest knowledge gap first. If one side has
nothing to show, leave out its comment and its lines.

## Rules

- Copy snippets **exactly from the files**, including spacing. Trim them with
  `// ...`. Don't rewrite them.
- Every difference ends with a `More:` line of 1–2 links. Prefer Wikipedia for
  concepts, Oracle Javadoc (Java 25) for APIs, and OpenJDK JEPs or the JLS for
  language features. Only use URLs you're sure exist.
- No takeaways or summary section. The `More:` links replace it.
- Plain, direct technical English. Short sentences.
