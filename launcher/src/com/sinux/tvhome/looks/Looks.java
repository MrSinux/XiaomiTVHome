package com.sinux.tvhome.looks;

/** The looks, by number. The picker steps through 1 to {@link #count()}. */
public final class Looks {

    private Looks() {
    }

    /** The look a fresh install opens on. */
    public static final int DEFAULT = 3;

    public static int count() {
        return 10;
    }

    public static Look make(int n) {
        switch (n) {
            case 1:
                return new L01Poster();
            case 2:
                return new L02Carousel();
            case 4:
                return new L04Showroom();
            case 5:
                return new L05Aurora();
            case 6:
                return new L06Skyline();
            case 7:
                return new L07Departures();
            case 8:
                return new L08Dial();
            case 9:
                return new L09LiquidGlass();
            case 10:
                return new L10DotMatrix();
            case 3:
            default:
                return new L03GiantType();
        }
    }
}
