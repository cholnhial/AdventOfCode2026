
void main() {
    try(var inputReader = new BufferedReader(new FileReader(Path.of("./src/day3.input.txt").toFile()))) {
        String inputAsString =  inputReader.readAllAsString().stripTrailing();
    } catch (IOException e) {
        throw new RuntimeException(e);
    }
}