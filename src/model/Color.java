package model;

public enum Color {
    WHITE,
    BLACK;

    // Jab aik player ki bari khatam ho, toh doosre player ka color deta hai
    public Color opposite() {
        if (this == WHITE) {
            return BLACK;
        } else {
            return WHITE;
        }
    }
}