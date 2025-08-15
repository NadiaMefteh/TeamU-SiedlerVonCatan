package de.uniks.stp25.controller.util;

import io.reactivex.rxjava3.annotations.NonNull;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.subjects.PublishSubject;
import javafx.beans.InvalidationListener;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnRender;

import javax.inject.Inject;

@Component(view = "customSpinnerLR.fxml")
public class CustomSpinnerLRController extends HBox {
    @FXML
    public HBox customSpinnerRootHBox;
    @FXML
    public ImageView leftImageView;
    @FXML
    public Label label;
    @FXML
    public ImageView rightImageView;
    static final String LEFT_IMAGE_CLICKED = "leftImageClicked";
    static final String RIGHT_IMAGE_CLICKED = "rightImageClicked";
    public final IntegerProperty amountProperty = new SimpleIntegerProperty(0); // should be used by other classes
    private final PublishSubject<String> onRightImageClicked = PublishSubject.create();
    private final PublishSubject<String> onLeftImageClicked = PublishSubject.create();
    private final InvalidationListener amountPropertyListener = observable -> label.setText(Integer.toString(amountProperty.get()));

    @Inject
    public CustomSpinnerLRController() {
    }

    @OnRender
    public void onRender() {
        label.setText("0");
        amountProperty.addListener(amountPropertyListener);
        leftImageView.setOnMouseClicked(event -> onLeftImageClicked.onNext(LEFT_IMAGE_CLICKED));
        rightImageView.setOnMouseClicked(event -> onRightImageClicked.onNext(RIGHT_IMAGE_CLICKED));
    }

    public @NonNull Observable<String> onLeftImageClicked() {
        return onLeftImageClicked.hide();
    }

    public @NonNull Observable<String> onRightImageClicked() {
        return onRightImageClicked.hide();
    }

    @OnDestroy
    public void onDestroy() {
        amountProperty.removeListener(amountPropertyListener);
    }
}
