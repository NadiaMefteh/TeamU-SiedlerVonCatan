
package de.uniks.stp25.controller;

import de.uniks.stp25.App;
import javafx.scene.layout.StackPane;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.controller.Subscriber;

import javax.inject.Inject;

public class  BaseController extends StackPane {

    @Inject
    protected App app;
    @Inject
    protected Subscriber subscriber;

    @Inject
    public BaseController(App app, Subscriber subscriber) {
        this.app = app;
        this.subscriber = subscriber;
    }

    @OnDestroy
    public void destroy() {
        if (this.subscriber != null) {
            this.subscriber.dispose();
        }
    }
}
