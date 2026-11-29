package com.sinux.tvhome.looks;

/** The looks, by number. The picker steps through 1 to {@link #count()}. */
public final class Looks {

    private Looks() {
    }

    /** The look a fresh install opens on. */
    public static final int DEFAULT = 3;

    public static int count() {
        return 5;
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
            case 3:
            default:
                return new L03GiantType();
        }
    }
}
