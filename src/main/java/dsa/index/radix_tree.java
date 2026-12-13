package dsa.index;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;
import java.util.TreeMap;

import dsa.loader.dict_loader;
import dsa.model.entry;

public class radix_tree implements dict_index {

    private static class Node {
        String label;
        entry item;
        TreeMap<Character, Node> children = new TreeMap<>();

        Node(String label) {
            this.label = label;
        }
    }

    private static final Comparator<entry> BEST_FIRST = (a, b) -> {
        int c = Float.compare(b.zipf, a.zipf);
        return c != 0 ? c : a.word.compareTo(b.word);
    };

    private Node root = new Node("");
    private int word_count = 0;

    @Override
    public void build() {
        clear();
        for (entry e : dict_loader.load()) {
            add(e);
        }
    }

    @Override
    public void add(entry item) {
        if (item == null || item.word == null || item.word.isEmpty()) {
            return;
        }
        String word = item.word;
        Node cur = root;
        int i = 0;
        while (i < word.length()) {
            Node child = cur.children.get(word.charAt(i));
            if (child == null) {
                Node leaf = new Node(word.substring(i));
                leaf.item = item;
                cur.children.put(word.charAt(i), leaf);
                word_count++;
                return;
            }
            int common = common_length(child.label, word, i);
            if (common < child.label.length()) {
                Node middle = new Node(child.label.substring(0, common));
                child.label = child.label.substring(common);
                middle.children.put(child.label.charAt(0), child);
                cur.children.put(word.charAt(i), middle);
                child = middle;
            }
            cur = child;
            i += common;
        }
        if (cur.item == null) {
            word_count++;
        }
        cur.item = item;
    }

    @Override
    public List<entry> search(String prefix, int k) {
        if (prefix == null || prefix.isEmpty() || k <= 0) {
            return new ArrayList<>();
        }
        Node cur = root;
        int i = 0;
        while (i < prefix.length()) {
            Node child = cur.children.get(prefix.charAt(i));
            if (child == null) {
                return new ArrayList<>();
            }
            int common = common_length(child.label, prefix, i);
            if (common < child.label.length() && i + common < prefix.length()) {
                return new ArrayList<>();
            }
            cur = child;
            i += common;
        }

        PriorityQueue<entry> heap = new PriorityQueue<>(BEST_FIRST.reversed());
        collect(cur, k, heap);

        List<entry> result = new ArrayList<>(heap);
        result.sort(BEST_FIRST);
        return result;
    }

    private void collect(Node node, int k, PriorityQueue<entry> heap) {
        if (node.item != null) {
            heap.add(node.item);
            if (heap.size() > k) {
                heap.poll();
            }
        }
        for (Node child : node.children.values()) {
            collect(child, k, heap);
        }
    }

    @Override
    public void delete(String word) {
        if (word == null || word.isEmpty()) {
            return;
        }
        Node parent = null;
        Node cur = root;
        int i = 0;
        while (i < word.length()) {
            Node child = cur.children.get(word.charAt(i));
            if (child == null || !word.startsWith(child.label, i)) {
                return;
            }
            parent = cur;
            cur = child;
            i += child.label.length();
        }
        if (cur.item == null) {
            return;
        }
        cur.item = null;
        word_count--;

        if (cur.children.isEmpty() && parent != null) {
            parent.children.remove(cur.label.charAt(0));
            if (parent != root && parent.item == null && parent.children.size() == 1) {
                merge_with_child(parent);
            }
        } else if (cur.children.size() == 1) {
            merge_with_child(cur);
        }
    }

    private void merge_with_child(Node node) {
        Node only = node.children.firstEntry().getValue();
        node.label += only.label;
        node.item = only.item;
        node.children = only.children;
    }

    private int common_length(String label, String word, int from) {
        int n = 0;
        while (n < label.length() && from + n < word.length()
                && label.charAt(n) == word.charAt(from + n)) {
            n++;
        }
        return n;
    }

    @Override
    public int size() {
        return word_count;
    }

    @Override
    public void clear() {
        root = new Node("");
        word_count = 0;
    }
}
