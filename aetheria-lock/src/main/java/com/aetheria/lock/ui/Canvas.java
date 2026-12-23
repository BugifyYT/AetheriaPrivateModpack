package com.aetheria.lock.ui;

/** The few drawing operations the menu needs, in design units (1919x1032 reference layout). */
public interface Canvas {
    void fill(int x0, int y0, int x1, int y1, int argb);

    void image(Art art, int x, int y, int width, int height, int argb);

    void text(String text, Font font, int x, int baseline, int argb);

    int textWidth(String text, Font font);

    enum Art {
        BACKGROUND("background", 2048, 976), WORDMARK("wordmark", 636, 153), MARK("mark", 88, 80);

        public final String file;
        public final int width, height;

        Art(String file, int width, int height) {
            this.file = file;
            this.width = width;
            this.height = height;
        }
    }

    enum Font {
        SMALL("small", 12), BODY("body", 15), BUTTON("button", 18);

        public final String file;
        public final int size;

        Font(String file, int size) {
            this.file = file;
            this.size = size;
        }

        /** Baseline that optically centres this font on {@code centerY}. */
        public int baseline(int centerY) {
            return centerY + Math.round(size * 0.35f);
        }
    }
}
