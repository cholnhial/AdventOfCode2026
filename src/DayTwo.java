
void main() {
    try(var reader = new BufferedReader(new FileReader(Path.of("./src/day2.txt").toFile()));
        var programReader = new BufferedReader(new FileReader(Path.of("./src/day2.program.txt").toFile()))) {
        List<Character> wayPoints =  reader.readAllAsString().chars().mapToObj(c -> (char) c).toList();
        List<Character> program =  programReader.readAllAsString().chars().mapToObj(c -> (char) c).toList();
        ListIterator<Character> programHead = wayPoints.listIterator();
        int totalDistance = 0;
        int processed = 0;
        Character currentWayPoint = programHead.next();
        for (var indicatedWayPoint : program) {
            boolean shouldSkip = indicatedWayPoint == 'r' && currentWayPoint == 'r';
            if (shouldSkip) {
                totalDistance += 6;
                // skip to next 'r'
                do {
                    currentWayPoint = programHead.next();
                } while (programHead.hasNext() && currentWayPoint != 'r');
                // finally skip to next segment
                programHead.next();
            }
            while(programHead.hasNext()) {
                if (currentWayPoint == indicatedWayPoint) {
                    currentWayPoint = programHead.next(); // advance next
                    totalDistance++;
                    break;
                }
                if (currentWayPoint != indicatedWayPoint) {
                    totalDistance++;
                    currentWayPoint = programHead.next();
                }

            }

        }
        IO.println("TOTAL DISTANCE: " + totalDistance);
    } catch (IOException e) {
        throw new RuntimeException(e);
    }
}
