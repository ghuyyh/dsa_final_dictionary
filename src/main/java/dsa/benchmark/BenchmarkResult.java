package dsa.benchmark;

public class BenchmarkResult {
    public final String scenario;
    public final String implementationName;
    public final int dictionarySize;
    public final int queryCount;
    public final double p50Ms;
    public final double p95Ms;
    public final double avgMs;
    public final double throughputOpsPerSec;
    public final double avgWorkUnits;
    public final double memoryMB;
    public final boolean correctnessPassed;

    public BenchmarkResult(
            String scenario,
            String implementationName,
            int dictionarySize,
            int queryCount,
            double p50Ms,
            double p95Ms,
            double avgMs,
            double throughputOpsPerSec,
            double avgWorkUnits,
            double memoryMB,
            boolean correctnessPassed) {
        this.scenario = scenario;
        this.implementationName = implementationName;
        this.dictionarySize = dictionarySize;
        this.queryCount = queryCount;
        this.p50Ms = p50Ms;
        this.p95Ms = p95Ms;
        this.avgMs = avgMs;
        this.throughputOpsPerSec = throughputOpsPerSec;
        this.avgWorkUnits = avgWorkUnits;
        this.memoryMB = memoryMB;
        this.correctnessPassed = correctnessPassed;
    }
}