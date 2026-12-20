package dsa.index;

import java.util.ArrayList;
import java.util.List;

import dsa.loader.dict_loader;
import dsa.model.entry;

public class sorted_array implements dict_index {
   private entry[] data = new entry[0];

   @Override
   public void build() {
      clear();
      data = dict_loader.load().toArray(entry[]::new);
      merge_sort(data, 0, data.length, false);
   }

   @Override
   public List<entry> search(String prefix, int k) {
      if (prefix == null || k <= 0 || data.length == 0) {
         return List.of();
      }

      int low = lower_bound(prefix);

      List<entry> result = new ArrayList<>();
      for (int i = low; i < data.length && data[i].word.startsWith(prefix); i++) {
         result.add(data[i]);
      }

      entry[] matches = result.toArray(entry[]::new);
      merge_sort(matches, 0, matches.length, true);

      result.clear();
      for (int i = 0; i < matches.length && i < k; i++) {
         result.add(matches[i]);
      }
      return result;
   }

   public List<entry> search_lex(String prefix, int k) {
      List<entry> list = new ArrayList<>();
      if (prefix == null || k <= 0 || data.length == 0) {
         return list;
      }
      int low = lower_bound(prefix);
      while (low < data.length && list.size() < k && data[low].word.startsWith(prefix)) {
         list.add(data[low]);
         low++;
      }
      return list;
   }

   @Override
   public void add(entry item) {
      if (item == null || item.word == null || item.word.isEmpty()) {
         return;
      }
      int low = lower_bound(item.word);
      if (low < data.length && data[low].word.equals(item.word)) {
         data[low] = item;
         return;
      }
      entry[] updated = new entry[data.length + 1];
      System.arraycopy(data, 0, updated, 0, low);
      updated[low] = item;
      System.arraycopy(data, low, updated, low + 1, data.length - low);
      data = updated;
      System.out.println(item.word);
   }

   private int lower_bound(String word) {// first match position of prefix
      int low = 0;
      int high = data.length;
      while (low < high) {
         int mid = (low + high) >>> 1;
         if (data[mid].word.compareTo(word) < 0) {
            low = mid + 1;
         } else {
            high = mid;
         }
      }
      return low;
   }

   @Override
   public int size() {
      return data.length;
   }

   @Override
   public void clear() {
      data = new entry[0];

   }

   private void merge_sort(entry[] arr, int start, int end, boolean use_freq) {
      if (end - start < 2) {
         return;
      }
      int middle = start + (end - start) / 2;
      merge_sort(arr, start, middle, use_freq);
      merge_sort(arr, middle, end, use_freq);
      merge(arr, start, middle, end, use_freq);
   }

   private void merge(entry[] arr, int start, int middle, int end, boolean use_freq) {
      entry[] merged = new entry[end - start];
      int left = start;
      int right = middle;
      int index = 0;

      while (left < middle && right < end) {
         
         if (use_freq) {
            if (arr[left].zipf > arr[right].zipf 
               || (arr[left].zipf == arr[right].zipf
               && arr[left].word.compareTo(arr[right].word) <= 0)) {
               merged[index++] = arr[left++];
            } else {
               merged[index++] = arr[right++];
            }
         } else {
            if (arr[left].word.compareTo(arr[right].word) <= 0) {
               merged[index++] = arr[left++];
            } else {
               merged[index++] = arr[right++];
            }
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
      if (word == null || data.length == 0) {
         return;
      }
      int index = lower_bound(word);
      if (index == data.length || !data[index].word.equals(word)) {
         return;
      }

      entry[] updated = new entry[data.length - 1];
      System.arraycopy(data, 0, updated, 0, index);
      System.arraycopy(data, index + 1, updated, index, data.length - index - 1);
      data = updated;
   }

   // public static void main(String[] args) {
   // sorted_array index = new sorted_array();
   // index.build();
   // System.out.println(index.data.length);
   // for (int i = 0; i < 5; i++) {
   // System.out.println(index.search("car", 5).get(i).toString());
   // }
   // entry e = new entry("", 0.8);
   // index.add(e);
   // System.out.println(index.data.length);

   // index.delete("important");
   // System.out.println(index.data.length);
   // index.build();
   // System.out.println(index.data.length);

   // e = new entry("fackoiw", 0.8);
   // index.add(e);
   // for (int i = 0; i < index.search("fackoiw", 5).size(); i++) {
   // System.out.println(index.search("fackoiw", 5).get(i).toString());
   // }
   // // bug exception out of bound chua fix -> dung .size()
   // //neu tim exact word thi check = .equal
   // }

}
