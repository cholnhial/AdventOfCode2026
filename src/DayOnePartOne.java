
record Count(Integer number, Long count) {}

void main() {
	try(Scanner sc = new Scanner(new BufferedReader(new FileReader(Path.of("./src/day1.txt").toFile())))) {
		List<Integer> numbers = new ArrayList<>();
		while(sc.hasNext()) {
			numbers.add(sc.nextInt());
		}
		var top = numbers.stream()
			.distinct()
			.map(n -> new Count(n, numbers.stream().filter(n::equals).count()))
			.sorted(Comparator.comparingLong(Count::count).reversed())
			.limit(3).toList().stream().map(Count::number)
			.reduce(1, (subtotal, n) -> subtotal*n);

		IO.println("IDS together: " + top);
	} catch (IOException e) {
		throw new RuntimeException(e);
	}
}
