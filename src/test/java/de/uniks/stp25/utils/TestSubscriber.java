package de.uniks.stp25.utils;

import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.functions.Consumer;
import org.fulib.fx.controller.Subscriber;
import org.jetbrains.annotations.NotNull;

/**
 * A subscriber for tests that bypasses the default scheduler and disposable logic of the fulib.fx Subscriber.
 * This class provides two main features for robust testing:
 * 1.  It manages its own subscriptions via a {@link CompositeDisposable}, allowing for explicit cleanup
 * in test teardown methods (e.g., @AfterEach) by calling {@link #dispose()}. This prevents
 * subscriptions from leaking between tests. The tests were constantly interacting.
 * 2.  It wraps exceptions from {@code onNext} and {@code onError} handlers in a {@link RuntimeException}.
 * This ensures that test failures are immediate and clear, which is helpful for test coverage tools
 * and debugging.
 */
public class TestSubscriber extends Subscriber {

    private final CompositeDisposable disposables = new CompositeDisposable();

    @Override
    public <T> void subscribe(@NotNull Observable<@NotNull T> observable,
                              @NotNull Consumer<@NotNull T> onNext,
                              @NotNull Consumer<? super @NotNull Throwable> onError) {

        if (this.isDisposed()) {
            return;
        }

        this.disposables.add(observable.subscribe(
                item -> {
                    try {
                        onNext.accept(item);
                    } catch (Exception e) {
                        throw new RuntimeException("Exception in TestSubscriber onNext handler", e);
                    }
                },
                error -> {
                    try {
                        onError.accept(error);
                    } catch (Exception e) {
                        throw new RuntimeException("Exception in TestSubscriber onError handler", e);
                    }
                }
        ));
    }

    @Override
    public <T> void subscribe(@NotNull Observable<@NotNull T> observable, @NotNull Consumer<@NotNull T> onNext) {
        this.subscribe(observable, onNext, error -> {
            throw new RuntimeException("Unhandled error in TestSubscriber", error);
        });
    }


    @Override
    public void dispose() {
        this.disposables.dispose();
    }


    @Override
    public boolean isDisposed() {
        return this.disposables.isDisposed();
    }

}