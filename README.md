# Advent Of Code 2026

My solutions to [Advent of Code 2026](https://adventofcode.com/2026).

I wanted to try out Advent of Code 2026 to see whether I've still got it when
it comes to writing sloppy code. Claude will also be playing along with me.
I'll attempt each puzzle on my own first, without AI, and then get AI to have a
go. The point is to find gaps in my own knowledge and maybe do some further
research, in the hope of becoming a better programmer... I mean, promptgrammer.

My goal is to use the latest language features in Java to solve this Advent of Code.

Each puzzle part has two files: mine (`src/Day<N>Part<M>.java`) and Claude's
(`src/Day<N>Part<M>SmartVersion.java`). In the journal, the **Reflection** in
each entry is mine. Everything after it (the core idea and the "Mine vs AI"
comparisons) is written by AI.

## Requirements

- Java 25 or later

## Running

Run a day's solution from the project root, e.g.:

```sh
java src/DayOnePartOne.java
```

## Journal

### Day 1

#### Part 1: Product of the three most frequent IDs

**Date:** 2026-12-03
**Answer:** 289762200 (both versions agree)
**Files:** `src/DayOnePartOne.java` (mine), `src/DayOnePartOneSmartVersion.java` (AI)

##### Reflection

For Day 1, I understood the problem procedurally and quickly chose to solve it
with Java streams. I'm sure there are many smarter ways to do this.

##### The core idea

The IDs are 3-digit numbers, so they can index an `int[1000]` directly. One pass
counts them, and one pass over the array keeps the best three.

##### Mine vs AI

**1. Nested counting vs. a frequency table**

```java
// Mine
.map(n -> new Count(n, numbers.stream().filter(n::equals).count()))
// AI
counts[id]++;
```

Mine re-scans the whole list for every distinct number (O(n²)). A counting
array does it in one pass (O(n)). With streams, use
`groupingBy(identity(), counting())`.
More: [Counting sort](https://en.wikipedia.org/wiki/Counting_sort),
[Time complexity](https://en.wikipedia.org/wiki/Time_complexity),
[`Collectors`](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/stream/Collectors.html)

**2. Sorting everything vs. top-k selection**

```java
// Mine
.sorted(Comparator.comparingLong(Count::count).reversed())
.limit(3)
// AI
if (top[slot] < 0 || counts[candidate] > counts[top[slot]]) {
```

Only the best three are needed, so keep three slots as you go instead of
sorting everything. For a larger k, use a `PriorityQueue` of size k.
More: [Partial sorting](https://en.wikipedia.org/wiki/Partial_sorting)

**3. Silent tie-breaking vs. failing fast**

```java
// AI
if (idsAtOrAboveCutoff > 3) {
    throw new IllegalStateException("Tie for third place at count " + cutoff);
}
```

If third and fourth place tied, mine would quietly pick whichever came first in
the input. My input has no tie (top counts are 7, 6, 6, then 5).
More: [Fail-fast](https://en.wikipedia.org/wiki/Fail-fast_system)

**4. `int` product vs. `long` product**

```java
// Mine
.reduce(1, (subtotal, n) -> subtotal*n);
// AI
long product = (long) top[0] * top[1] * top[2];
```

999³ just fits in an `int`, but 4-digit IDs would overflow silently.
More: [Integer overflow](https://en.wikipedia.org/wiki/Integer_overflow)

**5. Boxed record vs. primitives**

```java
// Mine
record Count(Integer number, Long count) {}
```

The array index already pairs each ID with its count, so no record is needed.
Prefer `int`/`long` over `Integer`/`Long`.
More: [Autoboxing](https://docs.oracle.com/javase/tutorial/java/data/autoboxing.html),
[Records (JEP 395)](https://openjdk.org/jeps/395)

### Day 2

#### Part 1: Walking the `roygbv` colour cycle

**Date:** 2026-12-03
**Answer:** 3337 (both versions agree)
**Files:** `src/DayTwoPartOne.java` (mine), `src/DayTwoPartOneSmartVersion.java` (AI)

##### Reflection

I struggled with this algorithm for a while, mostly because I didn't understand
the question. I was a bit distracted, but a day later I got the idea. I didn't
realise I was supposed to generalise what was being described, so I wrote
several naive implementations that failed. Once I had some clarity, I realised
what I was supposed to do. This has been a good exercise in knowing when to
change gears when a method or strategy isn't working. Looking forward to
solving Day 3.

##### The core idea

Number the colours `r=0 … v=5`. The head only moves forward, so the total
distance is its final position: `last colour + 6 × laps`. A new lap starts
whenever the next colour is not later in the cycle than the current one.

##### Mine vs AI

**1. Simulating vs. calculating**

```java
// Mine
String program = "roygbv".repeat(inputAsString.length());
// ...
while(programHead.hasNext()) {
// AI
if (current <= previous) {
    laps++;
}
// ...
IO.println(previous + 6 * laps);
```

The tape repeats every 6, so position `i` holds colour `i mod 6`. Counting laps
is enough. Adding up each move's difference cancels out to `last − first`,
which is where the formula comes from.
More: [Modular arithmetic](https://en.wikipedia.org/wiki/Modular_arithmetic),
[Telescoping series](https://en.wikipedia.org/wiki/Telescoping_series)

**2. Off-by-one at the end of the tape**

```java
// Mine
programHead.next(); // skip start (this was crucial)
```

The tape's last index is `6·len − 1`, but an all-`r` input needs `6·len`.
`rrr` should give 18, but mine prints 17. The formula has no tape to run off.
More: [Off-by-one error](https://en.wikipedia.org/wiki/Off-by-one_error)

**3. `Character` objects vs. `char` and `int`**

```java
// Mine
List<Character> inputWaypoints = inputAsString.chars().mapToObj(c -> (char) c).toList();
// AI
int current = colours.indexOf(c);
```

`==` on `Character` compares references. It only works because Java caches
characters below 128. Convert to an `int` early so you can do arithmetic.
More: [Autoboxing](https://docs.oracle.com/javase/tutorial/java/data/autoboxing.html),
[JLS 5.1.7 Boxing conversion](https://docs.oracle.com/javase/specs/jls/se25/html/jls-5.html#jls-5.1.7)

**4. Silent wrong answer vs. failing fast**

```java
// AI
if (current < 0) {
    throw new IllegalArgumentException("Unexpected character: " + c);
}
```

An unexpected character makes mine run to the end of the tape and print a
wrong number.
More: [Fail-fast](https://en.wikipedia.org/wiki/Fail-fast_system)

**5. Reader and try/catch vs. `Files.readString`**

```java
// Mine
try(var inputReader = new BufferedReader(new FileReader(Path.of("./src/day2.input.txt").toFile()))) {
// AI
void main() throws IOException {
    String input = Files.readString(Path.of("./src/day2.input.txt")).strip();
```

One call opens, reads and closes the file, and `main` can declare
`throws IOException`.
More: [`Files.readString`](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/nio/file/Files.html#readString(java.nio.file.Path))
