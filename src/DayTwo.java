
void main() {
    try(var inputReader = new BufferedReader(new FileReader(Path.of("./src/day2.input.txt").toFile()))) {

        String inputAsString =  inputReader.readAllAsString().stripTrailing();
		List<Character> inputWaypoints =  inputAsString.chars().mapToObj(c -> (char) c).toList();
		String program = "roygbv".repeat(inputAsString.length());
		List<Character> programWayPoints =  program.chars().mapToObj(c -> (char) c).toList();
        ListIterator<Character> programHead = programWayPoints.listIterator();
		ListIterator<Character> nextWayPointIter = inputWaypoints.listIterator();
		Character nextWaypoint;
        int totalDistance = 0;
		Character currentWaypoint = programHead.next();
		boolean isStart = true;
		while(programHead.hasNext() && nextWayPointIter.hasNext()) {
			nextWaypoint = nextWayPointIter.next();
			if (nextWaypoint == 'r' && currentWaypoint == 'r') {
				totalDistance += 6;
				while (programHead.hasNext()) {
					currentWaypoint = programHead.next();
					if (currentWaypoint == 'r') {
						totalDistance++;
						break;
					}
				}
			}

			// at start r is the start so doesn't count
			int read = 1;
			if (isStart) {
				read = 0;
			}
			while(programHead.hasNext()) {
				if (Objects.equals(currentWaypoint, nextWaypoint)) {
					currentWaypoint = programHead.next();
					break;
				}
				read++;
				currentWaypoint = programHead.next();
			}
			totalDistance += read;

			if (isStart) {
				isStart = false;
			}
		}
		IO.println("TOTAL DISTANCE: " + totalDistance);
    } catch (IOException e) {
        throw new RuntimeException(e);
    }
}
