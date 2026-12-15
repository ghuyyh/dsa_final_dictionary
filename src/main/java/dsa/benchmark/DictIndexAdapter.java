package dsa.benchmark;

import dsa.benchmark.DictionaryBenchmarkRunner.BenchmarkableDictionary;
import dsa.index.dict_index;
import dsa.model.entry;
import java.util.ArrayList;
import java.util.List;

public class DictIndexAdapter implements BenchmarkableDictionary {
    private final String structureName;
    private final dict_index index;

    public DictIndexAdapter(String structureName, dict_index index) {
        this.structureName = structureName;
        this.index = index;
    }

    @Override
    public String getName() {
        return structureName;
    }

    @Override
    public void clear() {
        index.clear();
    }

    @Override
    public void insert(String word, String meaning, SearchMetrics metrics) {
        double freq = 0.0;
        try {
            freq = Double.parseDouble(meaning);
        } catch (NumberFormatException ignored) {
        }
        index.add(new entry(word, freq));
    }

    @Override
    public String searchExact(String word, SearchMetrics metrics) {
        List<entry> matches = index.search(word, 10);
        for (entry item : matches) {
            if (metrics != null) metrics.comparisons++;
            if (extractWord(item).equals(word)) {
                return item.toString();
            }
        }
        return null;
    }

    @Override
    public List<String> autocomplete(String prefix, int limit, SearchMetrics metrics) {
        List<entry> matches = index.search(prefix, limit);
        List<String> words = new ArrayList<>(matches.size());
        for (entry item : matches) {
            if (metrics != null) metrics.candidatesChecked++;
            words.add(extractWord(item));
        }
        return words;
    }

    @Override
    public boolean delete(String word, SearchMetrics metrics) {
        int before = index.size();
        index.delete(word);
        return index.size() < before;
    }

    private String extractWord(entry item) {
        String s = item.toString();
        if (s.startsWith("word: ")) {
            int end = s.indexOf("   frequency:");
            return end > 6 ? s.substring(6, end).trim() : s.substring(6).trim();
        }
        return s;
    }
}