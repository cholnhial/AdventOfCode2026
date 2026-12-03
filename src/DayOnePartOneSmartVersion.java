// Counting version of DayOnePartOne.
//
// Every ID is a 3-digit number, so an int[1000] can hold every count. Counting is
// one pass over the input, and finding the top three is one pass over the array.
// No map, no sorting, and no counting the same list again for each number.
void main() throws IOException {
	int[] counts = new int[1000];
	for (String line : Files.readAllLines(Path.of("./src/day1.txt"))) {
		if (line.isBlank()) {
			continue;
		}
		int id = Integer.parseInt(line.strip());
		if (id < 0 || id >= counts.length) {
			throw new IllegalArgumentException("ID out of range 0-999: " + id);
		}
		counts[id]++;
	}

	// Keep the three most frequent IDs, most frequent first (-1 = empty slot).
	// Each ID is inserted like in insertion sort: it pushes weaker ones down a slot.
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
	if (top[2] < 0) {
		throw new IllegalStateException("Fewer than three distinct IDs");
	}

	// If a fourth ID has the same count as third place, "top three" is ambiguous.
	int cutoff = counts[top[2]];
	long idsAtOrAboveCutoff = Arrays.stream(counts).filter(c -> c >= cutoff).count();
	if (idsAtOrAboveCutoff > 3) {
		throw new IllegalStateException("Tie for third place at count " + cutoff);
	}

	long product = (long) top[0] * top[1] * top[2];
	IO.println("IDS together: " + product);
}
