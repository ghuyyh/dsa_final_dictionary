package dsa.benchmark;

import javafx.application.Platform;
import javafx.scene.control.Label;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.function.Function;

public class benchmark {
    private final List<Long> searchLatencies = new ArrayList<>();
    private volatile Object sink;

    public void measureIndexMemory(Runnable buildTask, Label targetLabel) {
        long before = usedMemoryBytes();
        buildTask.run();
        long after = usedMemoryBytes();

        double mb = Math.max(0.0, (after - before) / (1024.0 * 1024.0));
        if (targetLabel != null) {
            targetLabel.setText(String.format(Locale.US, "%.2f MB", mb));
        }
    }

    public void recordSearch(long elapsedNs, Label targetLabel) {
        searchLatencies.add(elapsedNs);
        double p95Ms = calcP95Ms(searchLatencies);
        if (targetLabel != null) {
            targetLabel.setText(String.format(Locale.US, "%.3f ms", p95Ms));
        }
    }

    public void runOverall(Function<String, ?> searchFn, Label targetLabel) {
        if (targetLabel != null) {
            targetLabel.setText("running...");
        }

        new Thread(() -> {
            List<String> prefixes = buildMixPrefixes();

             Object last = null;
            for (int r = 0; r < 5; r++) {
                for (String p : prefixes) {
                    last = searchFn.apply(p);
                }
            }

             int rounds = 20;
            long[] samples = new long[rounds * prefixes.size()];
            int k = 0;
            for (int r = 0; r < rounds; r++) {
                for (String p : prefixes) {
                    long start = System.nanoTime();
                    last = searchFn.apply(p);
                    samples[k++] = System.nanoTime() - start;
                }
            }
            sink = last;

            Arrays.sort(samples);
            int idx = Math.max(0, Math.min((int) Math.ceil(0.95 * samples.length) - 1, samples.length - 1));
            double p95Ms = samples[idx] / 1_000_000.0;

            Platform.runLater(() -> {
                if (targetLabel != null) {
                    targetLabel.setText(String.format(Locale.US, "%.3f ms", p95Ms));
                }
            });
        }).start();
    }

    public void reset(Label indexMemLabel, Label searchP95Label, Label overallP95Label) {
        searchLatencies.clear();
        if (indexMemLabel != null) {
            indexMemLabel.setText("0 MB");
        }
        if (searchP95Label != null) {
            searchP95Label.setText("0 ms");
        }
        if (overallP95Label != null) {
            overallP95Label.setText("0 ms");
        }
    }

    private List<String> buildMixPrefixes() {
        List<String> list = new ArrayList<>();
         for (char c = 'a'; c <= 'z'; c++) {
            list.add(String.valueOf(c));
        }
         list.addAll(Arrays.asList(
            "ca", "be", "you", "in", "re", "th", "co", "de",
            "pr", "st", "pro", "com", "con", "pre", "sub"
        ));
         list.addAll(Arrays.asList(
            "algo", "comp", "dict", "info", "inter", "prog", "search", "struct", "trans"
        ));
         Collections.shuffle(list, new Random(42));
        return list;
    }

    private double calcP95Ms(List<Long> samplesNs) {
        if (samplesNs.isEmpty()) return 0.0;
        long[] sorted = new long[samplesNs.size()];
        for (int i = 0; i < samplesNs.size(); i++) {
            sorted[i] = samplesNs.get(i);
        }
        Arrays.sort(sorted);
        int idx = Math.max(0, Math.min((int) Math.ceil(0.95 * sorted.length) - 1, sorted.length - 1));
        return sorted[idx] / 1_000_000.0;
    }

    private long usedMemoryBytes() {
        Runtime rt = Runtime.getRuntime();
        for (int i = 0; i < 3; i++) {
            System.gc();
            try {
                Thread.sleep(20);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
        }
        return rt.totalMemory() - rt.freeMemory();
    }
}