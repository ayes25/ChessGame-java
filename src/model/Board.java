package model;

public class Board {
    private final Piece[][] grid = new Piece[8][8];
    private Move lastMove; // En Passant ke liye aakhri move yaad rakhta hai

    public Board() {
        setupInitialPosition();
    }

    // Board ki bilkul nayi copy banata hai (Check aur AI ke liye zaroori)
    public Board copy() {
        Board boardCopy = new Board();
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                Piece p = this.grid[r][c];
                boardCopy.grid[r][c] = (p == null) ? null : p.copy();
            }
        }
        boardCopy.lastMove = this.lastMove;
        return boardCopy;
    }

    public Piece getPiece(int row, int col) {
        if (!isInside(row, col)) {
            return null;
        }
        return grid[row][col];
    }

    public void setPiece(int row, int col, Piece piece) {
        if (isInside(row, col)) {
            grid[row][col] = piece;
        }
    }

    public Move getLastMove() {
        return lastMove;
    }

    public void setLastMove(Move lastMove) {
        this.lastMove = lastMove;
    }

    // Check karta hai ke row aur col 0 se 7 ke andar hain
    public static boolean isInside(int row, int col) {
        return row >= 0 && row < 8 && col >= 0 && col < 8;
    }

    // Check karta hai ke start aur end square ke darmiyan rasta khali hai ya nahi
    public boolean isPathClear(int fromRow, int fromCol, int toRow, int toCol) {
        int stepRow = Integer.signum(toRow - fromRow);
        int stepCol = Integer.signum(toCol - fromCol);

        int currentRow = fromRow + stepRow;
        int currentCol = fromCol + stepCol;

        while (currentRow != toRow || currentCol != toCol) {
            if (grid[currentRow][currentCol] != null) {
                return false; // Raste mein koi mohra khada hai
            }
            currentRow += stepRow;
            currentCol += stepCol;
        }
        return true;
    }

    // Diye gaye color ke King ki [row, col] position dhoondta hai
    public int[] findKing(Color color) {
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                Piece p = grid[r][c];
                if (p != null && p.getType() == PieceType.KING && p.getColor() == color) {
                    return new int[]{r, c};
                }
            }
        }
        return null;
    }

    // Row 0 = Top (Black), Row 7 = Bottom (White)
    private void setupInitialPosition() {
        // Black pieces (top)
        grid[0][0] = new Rook(Color.BLACK);
        grid[0][1] = new Knight(Color.BLACK);
        grid[0][2] = new Bishop(Color.BLACK);
        grid[0][3] = new Queen(Color.BLACK);
        grid[0][4] = new King(Color.BLACK);
        grid[0][5] = new Bishop(Color.BLACK);
        grid[0][6] = new Knight(Color.BLACK);
        grid[0][7] = new Rook(Color.BLACK);

        for (int col = 0; col < 8; col++) {
            grid[1][col] = new Pawn(Color.BLACK);
            grid[6][col] = new Pawn(Color.WHITE);
        }

        // White pieces (bottom)
        grid[7][0] = new Rook(Color.WHITE);
        grid[7][1] = new Knight(Color.WHITE);
        grid[7][2] = new Bishop(Color.WHITE);
        grid[7][3] = new Queen(Color.WHITE);
        grid[7][4] = new King(Color.WHITE);
        grid[7][5] = new Bishop(Color.WHITE);
        grid[7][6] = new Knight(Color.WHITE);
        grid[7][7] = new Rook(Color.WHITE);
    }

    public void print() {
        for (int row = 0; row < 8; row++) {
            System.out.print((8 - row) + " ");
            for (int col = 0; col < 8; col++) {
                Piece p = grid[row][col];
                System.out.print((p == null ? "." : p.getSymbol()) + " ");
            }
            System.out.println();
        }
        System.out.println("  a b c d e f g h");
    }
}