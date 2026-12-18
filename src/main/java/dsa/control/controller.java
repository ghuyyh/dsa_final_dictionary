package dsa.control;

import java.util.List;

import dsa.benchmark.benchmark;
import dsa.index.prefix_tree;
import dsa.index.radix_tree;
import dsa.index.sorted_array;
import dsa.model.entry;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;

public class controller {
    @FXML
    private ListView<entry> list_view;
    @FXML
    private Label label_word_count;
    @FXML
    private Label label_suggest_count;

    @FXML
    private ToggleGroup action_choice = new ToggleGroup();
    @FXML
    private RadioButton choice_add;
    @FXML
    private RadioButton choice_search;
    @FXML
    private RadioButton choice_delete;

    @FXML
    private ChoiceBox<String> struct_choice;

    @FXML
    private TextField search_field;
    @FXML
    private TextField topk_field;

    @FXML
    private TextField add_field;
    @FXML
    private TextField freq_field;
    @FXML
    private TextField del_field;
    @FXML
    private Label overall_p95;
    @FXML
    private Label search_p95;
    @FXML
    private Label index_mem;

    sorted_array sorted_array_index = new sorted_array();
    prefix_tree prefix_tree_index = new prefix_tree();
    radix_tree radix_tree_index = new radix_tree();
    benchmark bm = new benchmark();

    public void initialize() {
        choice_add.setToggleGroup(action_choice);
        choice_search.setToggleGroup(action_choice);
        choice_delete.setToggleGroup(action_choice);
        action_choice.selectToggle(choice_search);

        struct_choice.getItems().addAll("Sorted Array", "Prefix Tree", "Radix Tree");
        struct_choice.setValue("Sorted Array");
        struct_choice.setOnAction(this::struct_change);

        list_view.setFixedCellSize(50);
        list_view.setStyle("-fx-font-size: 18px;");
        search_field.textProperty().addListener((observable, oldValue, newValue) -> {
            list_view.setItems(search()); // auto complete on every keystroke
        });

        rebuild();

    }

    private void struct_change(ActionEvent e) {
        rebuild();
    }

    @FXML
    private void execute() {
        RadioButton choice = (RadioButton) action_choice.getSelectedToggle();
        System.out.println(choice);
        switch (choice.getId()) {
            case "choice_add" -> {
                add();

            }

            case "choice_search" -> {
                list_view.setItems(search());
            }

            case "choice_delete" -> {
                if (!del_field.getText().isEmpty()) {
                    delete(del_field.getText());
                }

            }

        }

    }

    @FXML
    private void reset() {
        // clean text fields, listview
        // clean p95, memory

        add_field.setText("");
        freq_field.setText("");
        del_field.setText("");
        search_field.setText("");
        topk_field.setText("");
        label_suggest_count.setText("0 Shown");
        ObservableList<entry> empty = FXCollections.observableArrayList();
        list_view.setItems(empty);
        bm.reset(index_mem, search_p95, overall_p95);
    }

    @FXML
    private void rebuild() {
        String type = struct_choice.getValue();

         sorted_array_index.clear();
        prefix_tree_index.clear();
        radix_tree_index.clear();
        bm.reset(index_mem, search_p95, overall_p95);

        bm.measureIndexMemory(() -> {
            switch (type) {
                case "Sorted Array" -> sorted_array_index.build();
                case "Prefix Tree" -> prefix_tree_index.build();
                case "Radix Tree" -> radix_tree_index.build();
            }
        }, index_mem);

        word_label_update();
    }

    private ObservableList<entry> search() {
        ObservableList<entry> result = FXCollections.observableArrayList();
        String type = struct_choice.getValue();

        if (search_field.getText().isEmpty()) {
            label_suggest_count.setText("0 Shown");
            return result;
        }
        String input = search_field.getText().toLowerCase();
        int topk = 10;
        if (!topk_field.getText().isEmpty()) {
            try {
                topk = Integer.parseInt(topk_field.getText().trim());
            } catch (NumberFormatException ignored) {
            }
        }

        List<entry> raw = List.of();
        long start = System.nanoTime();
        switch (type) {
            case "Sorted Array" -> raw = sorted_array_index.search(input, topk);
            case "Prefix Tree" -> raw = prefix_tree_index.search(input, topk);
            case "Radix Tree" -> raw = radix_tree_index.search(input, topk);
        }
        bm.recordSearch(System.nanoTime() - start, search_p95);

        result = FXCollections.observableArrayList(raw);
        label_suggest_count.setText(result.size() + " Shown");
        return result;
    }

    private void add() {
        if (add_field.getText().isEmpty()) {
            return;
        }
        String input = add_field.getText();
        double freq = 0.0;
        if (!freq_field.getText().isEmpty()) {
            freq = Math.min(9, Double.parseDouble(freq_field.getText()));
        }
        String type = struct_choice.getValue();

        switch (type) {
            case "Sorted Array" -> {
                sorted_array_index.add(new entry(input, freq));

            }

            case "Prefix Tree" -> {
                prefix_tree_index.add(new entry(input, freq));
            }

            case "Radix Tree" -> {
                radix_tree_index.add(new entry(input, freq));
            }
        }
        word_label_update();

    }

    private void delete(String input) {

        String type = struct_choice.getValue();
        switch (type) {
            case "Sorted Array" -> {
                sorted_array_index.delete(input);
                System.out.println("delete " + input);
            }

            case "Prefix Tree" -> {
                prefix_tree_index.delete(input);
                System.out.println("delete " + input);
            }

            case "Radix Tree" -> {
                radix_tree_index.delete(input);
                System.out.println("delete " + input);
            }
        }
        word_label_update();
    }

    private void word_label_update() {
        String type = struct_choice.getValue();
        switch (type) {
            case "Sorted Array" -> {
                label_word_count.setText("Dictionary: " + sorted_array_index.size() + " words");
            }

            case "Prefix Tree" -> {
                label_word_count.setText("Dictionary: " + prefix_tree_index.size() + " words");

            }

            case "Radix Tree" -> {
                label_word_count.setText("Dictionary: " + radix_tree_index.size() + " words");
            }
        }
    }

    @FXML
    private void benchmark() {
        String type = struct_choice.getValue();
        int topk = 10;
        if (!topk_field.getText().isEmpty()) {
            try {
                topk = Integer.parseInt(topk_field.getText().trim());
            } catch (NumberFormatException ignored) {
            }
        }
        final int finalTopk = topk;

        bm.runOverall(prefix -> {
            if ("Sorted Array".equals(type)) return sorted_array_index.search(prefix, finalTopk);
            if ("Prefix Tree".equals(type)) return prefix_tree_index.search(prefix, finalTopk);
            if ("Radix Tree".equals(type)) return radix_tree_index.search(prefix, finalTopk);
            return List.of();
        }, overall_p95);
    }
}