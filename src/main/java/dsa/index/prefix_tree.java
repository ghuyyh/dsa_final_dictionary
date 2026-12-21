package dsa.index;

import java.util.ArrayList;
import java.util.List;

import dsa.loader.dict_loader;
import dsa.model.entry;

public class prefix_tree implements dict_index {
    private Node root;
    private int word_count = 0;

    @Override
    public void build() {
        clear();
        for (entry e : dict_loader.load()) {
            add(e);
        }
    }

    @Override
    public List<entry> search(String prefix, int k) {
        List<entry> result = new ArrayList<>();
        if (prefix == null || prefix.isEmpty() || k <= 0 || root == null) {
            return result;
        }

        Node cur = root;
        for (int i = 0; i < prefix.length(); i++) {
            char c = prefix.charAt(i);
            if (c >= cur.child.length || cur.child[c] == null) {
                return result;
            }
            cur = cur.child[c];
        }

        dfs(cur, prefix, result);

        entry[] matches = result.toArray(entry[]::new);
        merge_sort(matches, 0, matches.length);

        result.clear();
        for (int i = 0; i < matches.length && i < k; i++) {
            result.add(matches[i]);
        }
        return result;
    }

    private void dfs(Node node, String word, List<entry> result) {
        if (node.is_word) {
            result.add(new entry(word, node.zipf));
        }

        for (int i = 0; i < node.dr_child_count; i++) {
            char c = (char) node.dr_child[i];
            dfs(node.child[c], word + c, result);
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
    public void add(entry item) {
        if (item == null || item.word == null || item.word.isEmpty()) {
            return;
        }
        Node cur = root;
        for (int i = 0; i < item.word.length(); i++) {
            char c = item.word.charAt(i);
            if (cur.child[c] == null) {
                cur.child[c] = new Node();
                if (cur.dr_child_count == cur.dr_child.length) { // x2 arr
                    int[] bigger = new int[cur.dr_child_count * 2];
                    System.arraycopy(cur.dr_child, 0, bigger, 0, cur.dr_child_count);
                    cur.dr_child = bigger;
                }
                cur.dr_child[cur.dr_child_count] = c;
                cur.dr_child_count++;
            }
            cur = cur.child[c];
        }
        if (!cur.is_word) {
            cur.is_word = true;

            word_count++;
        }
        cur.zipf = item.zipf;
    }

    @Override
    public int size() {
        return word_count;
    }

    @Override
    public void clear() {
        root = new Node();
        word_count = 0;
    }

    @Override
    public void delete(String word) {
        if (word == null || word.isEmpty() || root == null) {
            return;
        }

        int length = word.length();
        Node[] path = new Node[length + 1];
        path[0] = root;

        Node cur = root;
        for (int i = 0; i < length; i++) {
            char c = word.charAt(i);
            if (c >= cur.child.length || cur.child[c] == null) {
                return;
            }
            cur = cur.child[c];
            path[i + 1] = cur;
        }

        if (!cur.is_word) {
            return;
        }

        cur.is_word = false;
        word_count--;

        for (int i = length; i > 0; i--) {
            Node node = path[i];
            if (node.is_word || node.dr_child_count > 0) {
                break;
            }
            Node parent = path[i - 1];
            char c = word.charAt(i - 1);
            parent.child[c] = null;

            for (int j = 0; j < parent.dr_child_count; j++) {
                if (parent.dr_child[j] == c) { // swap then decreae size
                    parent.dr_child[j] = parent.dr_child[parent.dr_child_count - 1];
                    parent.dr_child_count--;
                    break;
                }
            }
        }
    }

    private class Node {
        Node[] child = new Node[128]; // 128: acsii a-z,- space...
        int[] dr_child = new int[2]; // direct child: list of index of not null child
        int dr_child_count = 0;
        boolean is_word = false;
        double zipf = 0.0;
    }

    // public static void main() {
    // prefix_tree index = new prefix_tree();
    // index.build();
    // System.out.println(index.size());
    // index.add(new entry("cat", 0.1));
    // System.out.println(index.size());
    // for (int i = 0; i < 5; i++) {
    // System.out.println(index.search("car", 5).get(i).toString());
    // }
    // index.delete("cat");
    // System.out.println(index.size());
    // for (int i = 0; i < 10; i++) {
    // System.out.println(index.search("cat", 10).get(i).toString());
    // }
    // }
}
