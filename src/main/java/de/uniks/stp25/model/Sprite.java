package de.uniks.stp25.model;


public enum Sprite {

    /* Füge hier beliebig viele weitere Sprites hinzu
    building(""/de.uniks/stp25/sprites/building.png"),
    */
    settlement_lined("images/InGame/Gebaeude/HausGestrichelt.png"),
    city("images/InGame/Gebaeude/villa.png"),
    gran("images/Lobby/gran.png"),
    kick_player("images/kick.png"),
    leave_game("images/InGame/Sonstiges/X.png"),
    music_options("images/InGame/Sonstiges/Musik.png"),
    resource_card_unknown("images/InGame/Handkarten/Karte.png"),
    arrow_up("images/arrow_up.png"),
    arrow_down("images/arrow_down.png"),
    user("images/InGame/Sonstiges/user.png"),
    not_ready("images/notReadyIcon.png"),
    schriftrolle_background("images/InGame/Hintergruende/schriftrolle_handel.png"),
    schriftrolle_background_gerdreht("images/InGame/Tauschen/schriftrolle_handel_gedreht.png"),
    schriftrolle_background_gedreht_schmal("images/InGame/Tauschen/schriftrolle_handel_gedreht_schm.png"),
    ready("images/readyIcon.png"),
    spectator("images/spectator.png"),
    dice_one("images/InGame/Wuerfel/1.png"),
    dice_two("images/InGame/Wuerfel/2.png"),
    dice_three("images/InGame/Wuerfel/3.png"),
    dice_four("images/InGame/Wuerfel/4.png"),
    dice_five("images/InGame/Wuerfel/5.png"),
    dice_six("images/InGame/Wuerfel/6.png"),
    devCard("images/InGame/Handkarten/backgroundDevCardInitialState.png"),
    hiddenHandCard("images/InGame/Handkarten/hiddenHandInitialState.png"),
    knightCounterIcon("images/InGame/Handkarten/knightCounterIcon.png"),
    largest_army("/de/uniks/stp25/images/InGame/Sonstiges/largest_army_playerCard.png");


    private final String path;

    Sprite(String path) {
        this.path = path;
    }

    public String getPath() {
        return path;
    }
}

