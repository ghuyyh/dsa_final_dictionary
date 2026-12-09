package dsa.model;

public class entry {
    public String word;
    public float zipf; // frequency max 8.
    // def in file

    public entry(String word, double zipf) {
        this.word = word;
        this.zipf = (float) zipf;
    }

    @Override
    public String toString() {
        return "word: " + word + "      frequency: " + zipf;
    }
}
