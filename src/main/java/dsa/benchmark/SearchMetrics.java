package dsa.benchmark;

public class SearchMetrics {
    public long visitedNodes;
    public long comparisons;
    public long candidatesChecked;

    public void reset() {
        visitedNodes = 0;
        comparisons = 0;
        candidatesChecked = 0;
    }

    public long totalWorkUnits() {
        return visitedNodes + comparisons + candidatesChecked;
    }
}