package com.example.music;

/** メロディー作成APIの入り口。 */
public final class Melody extends Melody0 {

    public Melody() {
        super(new MelodyActionImpl());
    }
}
