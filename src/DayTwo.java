
void main() {
    try(var inputReader = new BufferedReader(new FileReader(Path.of("./src/day2.input.txt").toFile()))) {
        String inputAsString =  inputReader.readAllAsString().stripTrailing();
		List<Character> inputWaypoints =  inputAsString.chars().mapToObj(c -> (char) c).toList();
		String program = "roygbv".repeat(inputAsString.length());
		List<Character> programWayPoints =  program.chars().mapToObj(c -> (char) c).toList();
        ListIterator<Character> programHead = programWayPoints.listIterator();
		Character currentWaypoint;
		programHead.next(); // skip start (this was crucial)
		int totalDistance = 0;
		for (var nextWaypoint : inputWaypoints) {
			while(programHead.hasNext()) {
				currentWaypoint = programHead.next();
				totalDistance++;
				if (currentWaypoint == nextWaypoint) {
					break;
				}
			}
		}
		IO.println(totalDistance);
    } catch (IOException e) {
        throw new RuntimeException(e);
    }
}
