package de.uniks.stp25.service;

import de.uniks.stp25.model.Sprite;
import de.uniks.stp25.model.dto.tx.CreateMoveDTO;
import de.uniks.stp25.network.REST.PioneersApiService;
import de.uniks.stp25.util.ImageCache;
import jakarta.inject.Inject;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.util.Duration;
import org.fulib.fx.controller.Subscriber;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static de.uniks.stp25.util.Constants.ACTION_FOUNDING_ROLL;
import static de.uniks.stp25.util.Constants.ACTION_ROLL;

public class DiceService {

    private final InGameService inGameService;
    private final PioneersApiService pioneersApiService;
    private final Random random = new Random(4235);
    @Inject
    public DiceService(InGameService inGameService, PioneersApiService pioneersApiService) {
        this.inGameService = inGameService;
        this.pioneersApiService = pioneersApiService;

    }

    public void handleDiceClick( ImageView diceButton1, ImageView diceButton2, Subscriber subscriber) {
        String action = inGameService.currentActionProperty().get();
        if (inGameService.isNotCurrentPlayer() || inGameService.isInvalidAction(action, List.of(ACTION_FOUNDING_ROLL, ACTION_ROLL))) {
            return;
        }

        animateDiceRoll(diceButton1, diceButton2, action.equals(ACTION_ROLL)).setOnFinished(e -> {
            CreateMoveDTO move = new CreateMoveDTO(action, null, null, null, null, null);
            subscriber.subscribe(
                    pioneersApiService.createMove(inGameService.getGameID(), move),
                    m -> {
                        showDices(m.roll(), action.equals(ACTION_ROLL), diceButton1, diceButton2);
                        if (action.equals(ACTION_FOUNDING_ROLL)) inGameService.setFoundingRollFinished();
                    },
                    error -> System.err.println("Dice roll error: " + error.getMessage())
            );
        });
    }

    public void showDices(int roll, boolean rollBothDices, ImageView diceButton1, ImageView diceButton2) {
        if (rollBothDices) {
            List<int[]> possibleRolls = new ArrayList<>();
            for (int i = 1; i <= 6; i++) {
                int j = roll - i;
                if (j >= 1 && j <= 6) {
                    possibleRolls.add(new int[]{i, j});
                }
            }
            int[] dice = possibleRolls.get(random.nextInt(possibleRolls.size()));
            diceButton1.setImage(getDiceImage(dice[0]));
            diceButton2.setImage(getDiceImage(dice[1]));
        } else {
            diceButton1.setImage(getDiceImage(roll));
            diceButton2.setImage(null);
        }
        diceButton1.setStyle(" ");
        diceButton2.setStyle(" ");
    }

    public Animation animateDiceRoll(ImageView diceButton1, ImageView diceButton2, boolean rollBothDices) {
        shakeDice(diceButton1);
        if (rollBothDices) shakeDice(diceButton2);

        Timeline animation = new Timeline();
        Random r = new Random();
        animation.getKeyFrames().add(new KeyFrame(Duration.millis(100), event -> {
            diceButton1.setImage(getDiceImage(r.nextInt(6) + 1));
            if (rollBothDices) diceButton2.setImage(getDiceImage(r.nextInt(6) + 1));
        }));
        animation.setCycleCount(6);
        animation.play();
        return animation;
    }

    private Image getDiceImage(int i) {
        return switch (i) {
            case 1 -> ImageCache.get(Sprite.dice_one);
            case 2 -> ImageCache.get(Sprite.dice_two);
            case 3 -> ImageCache.get(Sprite.dice_three);
            case 4 -> ImageCache.get(Sprite.dice_four);
            case 5 -> ImageCache.get(Sprite.dice_five);
            case 6 -> ImageCache.get(Sprite.dice_six);
            default -> ImageCache.get(Sprite.dice_one);
        };
    }

    private void shakeDice(ImageView dice) {
        TranslateTransition shake = new TranslateTransition(Duration.millis(100), dice);
        shake.setFromX(-5);
        shake.setByX(10);
        shake.setFromY(-5);
        shake.setByY(10);
        shake.setCycleCount(6);
        shake.setAutoReverse(true);
        shake.play();
    }
}
