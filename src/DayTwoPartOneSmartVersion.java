// Closed-form version of DayTwoPartOne.
//
// Number the colours r=0, o=1, y=2, g=3, b=4, v=5. The head only moves forward
// on an endless "roygbv" tape, so the total distance is its final index:
//
//     total = c_n + 6 * (number of steps where c_i <= c_{i-1}),  with c_0 = 0
//
// c_n is the last colour, and each c_i <= c_{i-1} is a wrap past 'v' into a new lap.
void main() throws IOException {
	String input = Files.readString(Path.of("./src/day2.input.txt")).strip();
	String colours = "roygbv";

	int previous = 0; // head starts on 'r'
	int laps = 0;
	for (char c : input.toCharArray()) {
		int current = colours.indexOf(c);
		if (current < 0) {
			throw new IllegalArgumentException("Unexpected character: " + c);
		}
		if (current <= previous) {
			laps++;
		}
		previous = current;
	}

	IO.println(previous + 6 * laps);
}
