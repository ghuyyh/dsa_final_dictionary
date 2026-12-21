package dsa.index;

import java.util.ArrayList;
import java.util.List;

import dsa.loader.dict_loader;
import dsa.model.entry;

public class radix_tree implements dict_index {

    private static class Node {
        String label;
        entry item;
        Node[] children;
        Node(String label) {
            this.label = label;
        }
    }

    private Node root = new Node("");
    private int word_count = 0;

    @Override
    public void build() {
        clear();
        for (entry e : dict_loader.load()) {
            add(e);
        }
    }

    private int common_length(String label, String word, int from) {
        int i = 0;
        while (i < label.length() && from + i < word.length()
                && label.charAt(i) == word.charAt(from + i)) {
            i++;
        }
        return i;
    }

    private boolean valid(String s) {
        if (s == null || s.isEmpty()) {
            return false;
        }
        for (int i = 0; i < s.length(); i++) {
            if (s.charAt(i) >= 128) {
                return false;
            }
        }
        return true;
    }

    @Override
    public void add(entry item) {
        if (item == null || !valid(item.word)) {
            return;
        }
        String word = item.word;
        Node cur = root;
        int i = 0;

        while (i < word.length()) {
            int idx = word.charAt(i);
            Node child = (cur.children == null) ? null : cur.children[idx];

            if (child == null) {
                if (cur.children == null) {
                    cur.children = new Node[128];
                }
                Node leaf = new Node(word.substring(i));
                leaf.item = item;
                cur.children[idx] = leaf;
                word_count++;
                return;
            }

            int common = common_length(child.label, word, i);

            if (common < child.label.length()) {
                Node split = new Node(child.label.substring(0, common));
                child.label = child.label.substring(common);
                split.children = new Node[128];
                split.children[child.label.charAt(0)] = child;
                cur.children[idx] = split;
                child = split;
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
        List<entry> result = new ArrayList<>();
        if (!valid(prefix) || k <= 0) {
            return result;
        }

        Node cur = root;
        int i = 0;
        while (i < prefix.length()) {
            if (cur.children == null) {
                return result;
            }
            Node child = cur.children[prefix.charAt(i)];
            if (child == null) {
                return result;
            }
            int common = common_length(child.label, prefix, i);
            if (common < child.label.length() && i + common < prefix.length()) {
                return result;
            }
            cur = child;
            i += common;
        }

        collect(cur, result);

        entry[] matches = result.toArray(entry[]::new);
        merge_sort(matches, 0, matches.length);

        result.clear();
        for (int j = 0; j < matches.length && j < k; j++) {
            result.add(matches[j]);
        }
        return result;
    }

    private void collect(Node node, List<entry> result) {
        if (node.item != null) {
            result.add(node.item);
        }
        if (node.children == null) {
            return;
        }
        for (int c = 0; c < 128; c++) {
            if (node.children[c] != null) {
                collect(node.children[c], result);
            }
        }
    }

    private void merge_sort(entry[] arr, int start, int end) {
        if (end - start < 2) {
            return;
        }
        int middle = start + (end - start) / 2;
        merge_sort(arr, start, middle);
        merge_sort(arr, middle, end);
        merge(arr, start, middle, end);
    }

    private void merge(entry[] arr, int start, int middle, int end) {
        entry[] merged = new entry[end - start];
        int left = start;
        int right = middle;
        int index = 0;

        while (left < middle && right < end) {
            if (arr[left].zipf > arr[right].zipf
                    || (arr[left].zipf == arr[right].zipf
                            && arr[left].word.compareTo(arr[right].word) <= 0)) {
                merged[index++] = arr[left++];
            } else {
                merged[index++] = arr[right++];
            }
        }
        while (left < middle) {
            merged[index++] = arr[left++];
        }
        while (right < end) {
            merged[index++] = arr[right++];
        }

        System.arraycopy(merged, 0, arr, start, merged.length);
    }

    @Override
    public void delete(String word) {
        if (!valid(word)) {
            return;
        }
        Node parent = null;
        Node cur = root;
        int i = 0;
        while (i < word.length()) {
            if (cur.children == null) {
                return;
            }
            Node child = cur.children[word.charAt(i)];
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

        int n = count_children(cur);
        if (n == 0 && parent != null) {
            parent.children[cur.label.charAt(0)] = null;
            int parent_child = count_children(parent);
            if (parent_child == 0) {
                parent.children = null;
            } else if (parent != root && parent.item == null && parent_child == 1) {
                merge_with_child(parent);
            }
        } else if (n == 1) {
            merge_with_child(cur);
        }
    }

    private int count_children(Node node) {
        if (node.children == null) {
            return 0;
        }
        int n = 0;
        for (int c = 0; c < 128; c++) {
            if (node.children[c] != null) {
                n++;
            }
        }
        return n;
    }

    private void merge_with_child(Node node) {
        Node only = null;
        for (int c = 0; c < 128; c++) {
            if (node.children[c] != null) {
                only = node.children[c];
                break;
            }
        }
        node.label = node.label + only.label;
        node.item = only.item;
        node.children = only.children;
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
