package model;

public abstract class Piece {
    private final Color color;
    private final PieceType type;
    private boolean hasMoved; // Castling aur Pawn ke 2-step move ke liye zaroori hai

    public Piece(Color color, PieceType type) {
        this.color = color;
        this.type = type;
        this.hasMoved = false;
    }

    public Color getColor() {
        return color;
    }

    public PieceType getType() {
        return type;
    }

    public boolean hasMoved() {
        return hasMoved;
    }

    public void setMoved(boolean hasMoved) {
        this.hasMoved = hasMoved;
    }

    // Har piece (Pawn, Rook, etc.) apna movement rule khud likhega (Polymorphism)
    public abstract boolean canMove(Board board, Move move);

    // Board copy karte waqt piece ki duplicate copy banata hai
    public abstract Piece copy();

    // Har piece apna 1-letter naam batayega (maslan "P", "R", "N")
    protected abstract String getBaseSymbol();

    // WHITE ke liye Capital letter (P), BLACK ke liye small letter (p)
    public String getSymbol() {
        String symbol = getBaseSymbol();
        if (color == Color.WHITE) {
            return symbol.toUpperCase();
        } else {
            return symbol.toLowerCase();
        }
    }
}