package dsa.benchmark;

import java.util.*;

public class DictionaryBenchmarkRunner {

    public interface BenchmarkableDictionary {
        String getName();
        void clear();
        void insert(String word, String meaning, SearchMetrics metrics);
        String searchExact(String word, SearchMetrics metrics);
        List<String> autocomplete(String prefix, int limit, SearchMetrics metrics);
        boolean delete(String word, SearchMetrics metrics);
    }

    public static class LinearOracleDictionary implements BenchmarkableDictionary {
        private record Entry(String word, String meaning) {}
        private final List<Entry> entries = new ArrayList<>();

        @Override
        public String getName() {
            return "Linear Scan (Oracle)";
        }

        @Override
        public void clear() {
            entries.clear();
        }

        @Override
        public void insert(String word, String meaning, SearchMetrics metrics) {
            for (int i = 0; i < entries.size(); i++) {
                if (metrics != null) metrics.comparisons++;
                if (entries.get(i).word().equals(word)) {
                    entries.set(i, new Entry(word, meaning));
                    return;
                }
            }
            entries.add(new Entry(word, meaning));
        }

        @Override
        public String searchExact(String word, SearchMetrics metrics) {
            for (Entry entry : entries) {
                if (metrics != null) metrics.comparisons++;
                if (entry.word().equals(word)) {
                    return entry.meaning();
                }
            }
            return null;
        }

        @Override
        public List<String> autocomplete(String prefix, int limit, SearchMetrics metrics) {
            List<String> matches = new ArrayList<>();
            for (Entry entry : entries) {
                if (metrics != null) metrics.candidatesChecked++;
                if (entry.word().startsWith(prefix)) {
                    matches.add(entry.word());
                }
            }
            Collections.sort(matches);
            return matches.size() > limit ? matches.subList(0, limit) : matches;
        }

        @Override
        public boolean delete(String word, SearchMetrics metrics) {
            Iterator<Entry> it = entries.iterator();
            while (it.hasNext()) {
                if (metrics != null) metrics.comparisons++;
                if (it.next().word().equals(word)) {
                    it.remove();
                    return true;
                }
            }
            return false;
        }
    }

    public static List<BenchmarkResult> runFullSuite(
            BenchmarkableDictionary targetDict,
            Map<String, String> dataset,
            int warmupQueries,
            int measuredQueries,
            long seed) {

        List<BenchmarkResult> results = new ArrayList<>();
        List<String> allWords = new ArrayList<>(dataset.keySet());
        if (allWords.isEmpty()) return results;

        Random rng = new Random(seed);
        SearchMetrics metrics = new SearchMetrics();

     
        targetDict.clear();
        long memBefore = measureUsedMemoryBytes();
        for (String word : allWords) {
            targetDict.insert(word, dataset.get(word), null);
        }
        long memAfter = measureUsedMemoryBytes();
        double targetMemoryMB = Math.max(0.0, (memAfter - memBefore) / (1024.0 * 1024.0));

        LinearOracleDictionary oracle = new LinearOracleDictionary();
        for (String word : allWords) {
            oracle.insert(word, dataset.get(word), null);
        }

        
        List<String> positiveQueries = new ArrayList<>(measuredQueries);
        List<String> negativeQueries = new ArrayList<>(measuredQueries);
        List<String> prefixQueries = new ArrayList<>(measuredQueries);

        for (int i = 0; i < measuredQueries; i++) {
            String w = allWords.get(rng.nextInt(allWords.size()));
            positiveQueries.add(w);
            negativeQueries.add(w + "_nonexistent_" + i);
            int prefixLen = Math.min(w.length(), 1 + rng.nextInt(3));
            prefixQueries.add(w.substring(0, prefixLen));
        }

         
        for (int i = 0; i < warmupQueries; i++) {
            String w = allWords.get(i % allWords.size());
            targetDict.searchExact(w, null);
            targetDict.autocomplete(w.substring(0, Math.min(2, w.length())), 10, null);
        }

        results.add(measureExactSearch(
                "1. Exact Lookup (Hit)", targetDict, oracle, positiveQueries,
                dataset.size(), targetMemoryMB, metrics));

        results.add(measureExactSearch(
                "2. Exact Lookup (Miss)", targetDict, oracle, negativeQueries,
                dataset.size(), targetMemoryMB, metrics));

        results.add(measureAutocomplete(
                "3. Autocomplete (Top-10)", targetDict, oracle, prefixQueries, 10,
                dataset.size(), targetMemoryMB, metrics));

        List<String> newWords = new ArrayList<>(measuredQueries);
        for (int i = 0; i < measuredQueries; i++) {
            newWords.add("bench_insert_word_" + i);
        }
        results.add(measureInsert(
                "4. Incremental Insert", targetDict, newWords,
                dataset.size(), targetMemoryMB, metrics));

        for (String nw : newWords) {
            targetDict.delete(nw, null);
        }

        return results;
    }

    private static BenchmarkResult measureExactSearch(
            String scenario,
            BenchmarkableDictionary target,
            BenchmarkableDictionary oracle,
            List<String> queries,
            int dictSize,
            double memoryMB,
            SearchMetrics metrics) {

        int n = queries.size();
        long[] latencies = new long[n];
        long totalWork = 0;
        boolean allCorrect = true;

        for (int i = 0; i < n; i++) {
            String q = queries.get(i);
            metrics.reset();

            long t0 = System.nanoTime();
            String actual = target.searchExact(q, metrics);
            long t1 = System.nanoTime();

            latencies[i] = t1 - t0;
            totalWork += metrics.totalWorkUnits();

            if (i < 300) {
                String expected = oracle.searchExact(q, null);
                if (!Objects.equals(expected, actual)) {
                    allCorrect = false;
                }
            }
        }

        return buildResult(scenario, target.getName(), dictSize, latencies, totalWork, memoryMB, allCorrect);
    }

    private static BenchmarkResult measureAutocomplete(
            String scenario,
            BenchmarkableDictionary target,
            BenchmarkableDictionary oracle,
            List<String> prefixes,
            int limit,
            int dictSize,
            double memoryMB,
            SearchMetrics metrics) {

        int n = prefixes.size();
        long[] latencies = new long[n];
        long totalWork = 0;
        boolean allCorrect = true;

        for (int i = 0; i < n; i++) {
            String p = prefixes.get(i);
            metrics.reset();

            long t0 = System.nanoTime();
            List<String> actual = target.autocomplete(p, limit, metrics);
            long t1 = System.nanoTime();

            latencies[i] = t1 - t0;
            totalWork += metrics.totalWorkUnits();

            if (i < 200) {
                List<String> expected = oracle.autocomplete(p, limit, null);
                if (!expected.equals(actual)) {
                    allCorrect = false;
                }
            }
        }

        return buildResult(scenario, target.getName(), dictSize, latencies, totalWork, memoryMB, allCorrect);
    }

    private static BenchmarkResult measureInsert(
            String scenario,
            BenchmarkableDictionary target,
            List<String> newWords,
            int dictSize,
            double memoryMB,
            SearchMetrics metrics) {

        int n = newWords.size();
        long[] latencies = new long[n];
        long totalWork = 0;

        for (int i = 0; i < n; i++) {
            metrics.reset();
            long t0 = System.nanoTime();
            target.insert(newWords.get(i), "0.0", metrics);
            long t1 = System.nanoTime();

            latencies[i] = t1 - t0;
            totalWork += metrics.totalWorkUnits();
        }

        return buildResult(scenario, target.getName(), dictSize, latencies, totalWork, memoryMB, true);
    }

    private static BenchmarkResult buildResult(
            String scenario,
            String implName,
            int dictSize,
            long[] latenciesNanos,
            long totalWork,
            double memoryMB,
            boolean passed) {

        Arrays.sort(latenciesNanos);
        int n = latenciesNanos.length;
        long sumNanos = 0;
        for (long v : latenciesNanos) sumNanos += v;

        double p50Ms = percentile(latenciesNanos, 50.0) / 1_000_000.0;
        double p95Ms = percentile(latenciesNanos, 95.0) / 1_000_000.0;
        double avgMs = (sumNanos / (double) n) / 1_000_000.0;
        double throughput = sumNanos > 0 ? (n * 1_000_000_000.0 / sumNanos) : 0.0;
        double avgWork = totalWork / (double) n;

        return new BenchmarkResult(
                scenario, implName, dictSize, n,
                p50Ms, p95Ms, avgMs, throughput, avgWork, memoryMB, passed);
    }

    private static long percentile(long[] sorted, double p) {
        if (sorted.length == 0) return 0;
        int idx = (int) Math.ceil((p / 100.0) * sorted.length) - 1;
        idx = Math.max(0, Math.min(idx, sorted.length - 1));
        return sorted[idx];
    }

    public static long measureUsedMemoryBytes() {
        Runtime rt = Runtime.getRuntime();
        for (int i = 0; i < 3; i++) {
            System.gc();
            try {
                Thread.sleep(25);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
        }
        return rt.totalMemory() - rt.freeMemory();
    }

    public static String formatConsoleReport(List<BenchmarkResult> results, double ramBudgetMB) {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%-26s | %-18s | %8s | %9s | %9s | %11s | %9s | %9s | %6s%n",
                "Scenario", "Structure", "Words", "p50 (ms)", "p95 (ms)", "Ops/sec", "Avg Work", "Index RAM", "Oracle"));
        sb.append("-".repeat(122)).append("\n");
        for (BenchmarkResult r : results) {
            sb.append(String.format("%-26s | %-18s | %8d | %9.4f | %9.4f | %,11.0f | %9.1f | %6.2f MB | %6s%n",
                    r.scenario, r.implementationName, r.dictionarySize,
                    r.p50Ms, r.p95Ms, r.throughputOpsPerSec, r.avgWorkUnits, r.memoryMB,
                    r.correctnessPassed ? "PASS" : "FAIL"));
        }
        if (!results.isEmpty() && ramBudgetMB > 0) {
            double used = results.get(0).memoryMB;
            sb.append(String.format("%nRAM Budget Check: %.2f MB / %.2f MB -> %s%n",
                    used, ramBudgetMB, used <= ramBudgetMB ? "WITHIN BUDGET" : "EXCEEDED"));
        }
        return sb.toString();
    }
}