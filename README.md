# Advent Of Code 2026

My solutions to [Advent of Code 2026](https://adventofcode.com/2026).

I wanted to try out Advent of Code 2026 to see whether I've still got it when
it comes to writing sloppy code. Claude will also be playing along with me.
I'll attempt each puzzle on my own first, without AI, and then get AI to have a
go. The point is to find gaps in my own knowledge and maybe do some further
research, in the hope of becoming a better programmer... I mean, promptgrammer.

My goal is to use the latest language features in Java to solve this Advent of Code.

Each day's journal entry below compares my solution (`src/Day<N>.java`) with
Claude's (`src/Day<N>SmartVersion.java`).

## Requirements

- Java 25 or later

## Running

Run a day's solution from the project root, e.g.:

```sh
java src/DayOne.java
```

## Journal

### Day 1: Product of the three most frequent IDs

**Date:** 2026-12-03
**Answer:** 289762200 (both versions agree)
**Files:** `src/DayOne.java` (mine), `src/DayOneSmartVersion.java` (AI)

#### Reflection

For Day 1, I understood the problem procedurally and quickly chose to solve it
with Java streams. I'm sure there are many smarter ways to do this.

#### The core idea

Every ID is a 3-digit number (100–995 in my input), so the IDs can be used
directly as indexes into an `int[1000]`. Counting is then one pass over the
input (`counts[id]++`). Finding the top three is one more pass over the array,
keeping only the best three seen so far. Nothing gets sorted, and no number is
counted more than once.

#### Mine vs AI

##### 1. Counting the whole list again for every number (O(n²) vs. O(n))

Mine:
```java
.distinct()
.map(n -> new Count(n, numbers.stream().filter(n::equals).count()))
```

AI:
```java
int id = Integer.parseInt(line.strip());
// ...
counts[id]++;
```

For each distinct number, my version streams over the **entire** list again
to count it. With 2011 numbers and around 900 distinct values, that's roughly
1.8 million comparisons to do work that one pass can do. The AI version looks
at each number exactly once. This is called a **frequency table** (or
counting array). When the keys are small integers, an array index *is* the
hash. Even staying with streams, the idiomatic way to count in one pass is
`Collectors.groupingBy(Function.identity(), Collectors.counting())`. When you
see "count how often each X appears", reach for a frequency table and not a
nested scan.

##### 2. Sorting everything to get the top three (top-k selection)

Mine:
```java
.sorted(Comparator.comparingLong(Count::count).reversed())
.limit(3).toList().stream().map(Count::number)
```

AI:
```java
int[] top = {-1, -1, -1};
for (int id = 0; id < counts.length; id++) {
    int candidate = id;
    for (int slot = 0; slot < top.length && candidate >= 0 && counts[candidate] > 0; slot++) {
        if (top[slot] < 0 || counts[candidate] > counts[top[slot]]) {
            int pushedDown = top[slot];
            top[slot] = candidate;
            candidate = pushedDown;
        }
    }
}
```

Sorting puts *every* number in order (O(d log d)) when you only need three of
them. The AI version keeps a tiny sorted list of three and pushes a weaker ID
down a slot when a stronger one arrives. That is one pass, O(d). This is
**top-k selection**. For larger k, the standard tool is a `PriorityQueue`
used as a min-heap of size k. Also, `.limit(3).toList().stream()` builds a list
only to stream it again. `.limit(3).map(Count::number)` does the same thing.

##### 3. Ties are broken silently

Mine: if the 3rd and 4th most frequent IDs had the same count, the stable sort
would keep whichever appeared first in the input. The program would still print
an answer without saying the top three were ambiguous. (My input has no such
tie: 793 ×7, 725 ×6, 504 ×6, then 5 for the next IDs.)

AI:
```java
int cutoff = counts[top[2]];
long idsAtOrAboveCutoff = Arrays.stream(counts).filter(c -> c >= cutoff).count();
if (idsAtOrAboveCutoff > 3) {
    throw new IllegalStateException("Tie for third place at count " + cutoff);
}
```

When a problem says "the top three", ask what happens at the boundary. Here
that means checking whether there's a tie for third place. **Fail fast** with a
clear error instead of picking one by accident.

##### 4. Multiplying in `int` can overflow

Mine:
```java
.reduce(1, (subtotal, n) -> subtotal*n);
```

AI:
```java
long product = (long) top[0] * top[1] * top[2];
```

`reduce(1, ...)` works in `int`. With 3-digit IDs the maximum is
999³ ≈ 1.0 × 10⁹, which just fits under `Integer.MAX_VALUE` (≈ 2.1 × 10⁹).
With 4-digit IDs, 9999³ ≈ 10¹² would **overflow silently** and give a wrong,
possibly negative, number. Use `long` for products. Cast the *first* operand,
so every multiplication is done in `long`.

##### 5. Wrapper types and a `record` for a temporary pair

Mine:
```java
record Count(Integer number, Long count) {}
```

AI: no pair type. The array index is the ID and the array value is its count.

A `record` is a good tool for naming a pair, but here the array already pairs
each ID with its count. `Integer` and `Long` are boxed objects. Use `int`
and `long` in records unless the value really can be `null`.

#### Takeaways

- **Frequency table / counting array:** one pass, `counts[x]++`, when keys are small integers.
- **`Collectors.groupingBy(..., Collectors.counting())`:** the one-pass way to count with streams.
- **Time complexity (O(n²) vs. O(n)):** watch for a stream or loop *inside* a `map` over the same data.
- **Top-k selection:** keep the best k as you go (or use a `PriorityQueue` of size k) instead of sorting everything.
- **Boundary cases:** ties at the cut-off and integer overflow. Ask "what's the largest/most awkward input?"
- **Primitives vs. wrappers:** prefer `int`/`long` over `Integer`/`Long`.

### Day 2: Walking the `roygbv` colour cycle

**Date:** 2026-12-03
**Answer:** 3337 (both versions agree)
**Files:** `src/DayTwo.java` (mine), `src/DayTwoSmartVersion.java` (AI)

#### Reflection

I struggled with this algorithm for a while, mostly because I didn't understand
the question. I was a bit distracted, but a day later I got the idea. I didn't
realise I was supposed to generalise what was being described, so I wrote
several naive implementations that failed. Once I had some clarity, I realised
what I was supposed to do. This has been a good exercise in knowing when to
change gears when a method or strategy isn't working. Looking forward to
solving Day 3.

#### The core idea

Number the colours `r=0, o=1, y=2, g=3, b=4, v=5`. The head only moves forward,
so the total distance is just the head's final position on an endless
`roygbv` tape. That position is `6 × laps + last colour`, and a new lap starts
whenever the next colour is not later in the cycle than the current one
(`c_i <= c_{i-1}`). So the answer is `c_n + 6 × (number of wraps)`, and you
don't need to build the tape at all.

#### Mine vs AI

##### 1. Simulating vs. calculating (modular arithmetic)

Mine:
```java
String program = "roygbv".repeat(inputAsString.length());
List<Character> programWayPoints = program.chars().mapToObj(c -> (char) c).toList();
ListIterator<Character> programHead = programWayPoints.listIterator();
// ...
while (programHead.hasNext()) {
    currentWaypoint = programHead.next();
    totalDistance++;
    if (currentWaypoint == nextWaypoint) {
        break;
    }
}
```

AI:
```java
int current = colours.indexOf(c);
// ...
if (current <= previous) {
    laps++;
}
previous = current;
// ...
IO.println(previous + 6 * laps);
```

My version builds the whole tape and walks it one step at a time. The AI
version notices that the tape repeats every 6, so position `i` always holds
colour `i mod 6`. That means it only needs to count laps. When a problem
repeats or cycles, try to describe it with `mod` before simulating it. The
simulation does about 6× more work and uses memory in proportion to the input.

##### 2. A fixed-size tape hides an off-by-one bug

Mine:
```java
String program = "roygbv".repeat(inputAsString.length());
// ...
programHead.next(); // skip start (this was crucial)
```

The tape has `6 × len` cells (indices `0` to `6·len − 1`). Every move takes at
most 6 steps, so the worst case ends at index `6·len`, one cell past the end.
That happens when the input is only `r`s (e.g. `rrr`, which should be 18). The
iterator runs out, the `while` loop exits without a match, and the program
prints 17. The formula has no tape, so it can't run off the end. Whenever you
size a buffer from a worst case, check the boundary with the most extreme
input. "This was crucial" comments are often a sign of an off-by-one nearby.

##### 3. Boxing characters vs. working with `char` and `int`

Mine:
```java
List<Character> inputWaypoints = inputAsString.chars().mapToObj(c -> (char) c).toList();
```

AI:
```java
for (char c : input.toCharArray()) {
    int current = colours.indexOf(c);
```

`List<Character>` stores every character as an object (**autoboxing**). Also,
comparing `Character` objects with `==` compares references, not values. It
only works here because Java caches `Character` objects for values below 128.
Use primitive `char`/`int` and convert to a number early (`indexOf`), so you
can do arithmetic on it.

##### 4. Failing silently vs. failing fast

Mine: if the input contained a character outside `roygbv`, the `while` loop
would run to the end of the tape and quietly produce a wrong answer.

AI:
```java
if (current < 0) {
    throw new IllegalArgumentException("Unexpected character: " + c);
}
```

**Fail fast:** check your assumptions about the input and stop with an
explanatory error, instead of producing a wrong number you can't explain.

##### 5. Reading the file

Mine:
```java
try (var inputReader = new BufferedReader(new FileReader(Path.of("./src/day2.input.txt").toFile()))) {
    String inputAsString = inputReader.readAllAsString().stripTrailing();
    // ...
} catch (IOException e) {
    throw new RuntimeException(e);
}
```

AI:
```java
void main() throws IOException {
    String input = Files.readString(Path.of("./src/day2.input.txt")).strip();
```

`Files.readString` does the open, read and close in one call. A `main` method
can declare `throws IOException`, so you don't need the try/catch that just
wraps the exception and rethrows it.

#### Takeaways

- **Modular arithmetic:** when something cycles, map it to numbers and use `mod` instead of simulating it.
- **Telescoping sums:** adding up `(c_i − c_{i−1})` cancels down to `c_n − c_0`. That's how the formula falls out.
- **Off-by-one / boundary testing:** test the most extreme input against any fixed-size buffer.
- **Autoboxing and `==` on wrapper types:** prefer primitives, and use `.equals` for objects.
- **Fail fast:** validate input instead of letting a loop run out silently.
- **Changing strategy:** if several naive attempts fail, re-read the problem and look for what's being generalised before writing more code.
