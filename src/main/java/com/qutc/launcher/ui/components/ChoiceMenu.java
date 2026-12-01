package com.qutc.launcher.ui.components;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Popup;
import javafx.util.StringConverter;

import java.util.ArrayList;
import java.util.List;

/**
 * 自绘下拉选择：用应用自己的弹层（Popup + 样式类）替代 ChoiceBox，
 * 避免 JavaFX 弹层不继承主题样式表导致「白底看不清文字」。
 */
public final class ChoiceMenu<T> extends Button {

    private final List<T> items = new ArrayList<>();
    private final ObjectProperty<T> value = new SimpleObjectProperty<>();
    private final StringConverter<T> converter;
    private Runnable onChange = () -> {
    };
    private final Popup popup = new Popup();

    public ChoiceMenu(String placeholder) {
        this.converter = new StringConverter<>() {
            @Override
            public String toString(T item) {
                return item == null ? placeholder : String.valueOf(item);
            }

            @Override
            public T fromString(String string) {
                return null;
            }
        };
        getStyleClass().add("choice-menu");
        setAlignment(Pos.CENTER_LEFT);
        setMaxWidth(Double.MAX_VALUE);
        setOnAction(event -> showPopup());
        value.addListener((observable, oldValue, newValue) -> setText(converter.toString(newValue)));
        setText(placeholder);
        popup.setAutoHide(true);
        popup.setHideOnEscape(true);
    }

    public List<T> getItems() {
        return items;
    }

    @SafeVarargs
    public final void addItems(T... values) {
        items.addAll(java.util.Arrays.asList(values));
    }

    public void setItems(java.util.Collection<T> values) {
        items.clear();
        items.addAll(values);
    }

    public T getValue() {
        return value.get();
    }

    public void setValue(T next) {
        value.set(next);
    }

    public ObjectProperty<T> valueProperty() {
        return value;
    }

    public void setOnChange(Runnable action) {
        this.onChange = action == null ? () -> {
        } : action;
    }

    public void setPrefWidthValue(double width) {
        setPrefWidth(width);
    }

    private void showPopup() {
        VBox list = new VBox(2);
        list.getStyleClass().add("choice-menu-popup");
        list.setPrefWidth(Math.max(140, getWidth()));

        for (T item : items) {
            Label text = new Label(converter.toString(item));
            text.getStyleClass().add("choice-menu-item");
            HBox row = new HBox(text);
            row.setAlignment(Pos.CENTER_LEFT);
            row.getStyleClass().add("choice-menu-row");
            if (item != null && item.equals(getValue())) {
                row.getStyleClass().add("choice-menu-row-selected");
            }
            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);
            row.getChildren().add(spacer);
            row.setPadding(new Insets(7, 12, 7, 12));
            row.setOnMouseClicked(event -> {
                setValue(item);
                popup.hide();
                onChange.run();
            });
            list.getChildren().add(row);
        }

        popup.getContent().setAll(list);
        if (getScene() != null) {
            list.getStylesheets().setAll(getScene().getStylesheets());
        }
        javafx.geometry.Bounds bounds = localToScreen(getBoundsInLocal());
        if (bounds != null) {
            popup.show(this, bounds.getMinX(), bounds.getMaxY() + 4);
        }
    }
}
