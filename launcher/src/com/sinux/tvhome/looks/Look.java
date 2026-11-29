package com.sinux.tvhome.looks;

import android.graphics.Canvas;

/**
 * One home screen look. It draws the whole screen in a 1280 x 720 design space (the view scales
 * it to the TV), says how the remote moves through it, and how often it needs a new frame.
 *
 * <p>Looks keep their own caches (pre-drawn backgrounds, glows) and drop them in {@link #release}
 * when another look is picked, so only one look's memory is ever held.
 */
public abstract class Look {

    public final int num;
    public final String name, tags;

    protected Look(int num, String name, String tags) {
        this.num = num;
        this.name = name;
        this.tags = tags;
    }

    /**
     * The focus cells, as rows of targets: an app index, or {@link Home#SPOTIFY}, {@link Home#PREV},
     * {@link Home#PLAY}, {@link Home#NEXT}. Up from the top row opens the quick panel, down from the
     * bottom row opens All apps. The default is one row of the dock apps.
     */
    public int[][] cells(Home h) {
        int[] row = new int[h.apps.size()];
        for (int i = 0; i < row.length; i++) row[i] = i;
        return new int[][]{row};
    }

    /** One app per row (lists you move through with up and down). */
    protected static int[][] column(Home h) {
        int[][] rows = new int[h.apps.size()][];
        for (int i = 0; i < rows.length; i++) rows[i] = new int[]{i};
        return rows;
    }

    /** Apps in rows of a fixed width (grids). */
    protected static int[][] grid(Home h, int perRow) {
        int n = h.apps.size(), r = (n + perRow - 1) / perRow;
        int[][] rows = new int[Math.max(1, r)][];
        for (int i = 0; i < rows.length; i++) {
            int w = Math.min(perRow, n - i * perRow);
            rows[i] = new int[Math.max(0, w)];
            for (int j = 0; j < rows[i].length; j++) rows[i][j] = i * perRow + j;
        }
        return rows;
    }

    /** True when left and right go round from the last app to the first (rings, reels, dials). */
    public boolean wraps() {
        return false;
    }

    /** Frames a second while idle for ambient motion; 0 means redraw only when something changes. */
    public int fps(Home h) {
        return 0;
    }

    /** Build caches; called when the look goes on screen and when the apps change. */
    public void prepare(Home h) {
    }

    public abstract void draw(Canvas c, Home h);

    /** Drop caches when another look is picked. */
    public void release() {
    }
}
