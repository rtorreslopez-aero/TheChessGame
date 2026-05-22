import java.util.ArrayList;
public class Board
{
    private Piece[][] board;
    private Chess parent;
    private Piece promotedPawn;
    private Piece whiteKing;
    private Piece blackKing;
    private Piece kingInCheck;
    private boolean isCheckmate;
    private boolean isDraw;
    private int movesForDraw;
    private ArrayList<String> previousBoards;

    public Board()
    {
        board = new Piece[8][8];

        setPiece(0,0, new Piece(0,0,"Rook", false));
        setPiece(0,1, new Piece(0,1,"Knight", false));
        setPiece(0,2, new Piece(0,2,"Bishop", false));
        setPiece(0,3, new Piece(0,3,"Queen", false));
        setPiece(0,4, new Piece(0,4,"King", false));
        setPiece(0,5, new Piece(0,5,"Bishop", false));
        setPiece(0,6, new Piece(0,6,"Knight", false));
        setPiece(0,7, new Piece(0,7,"Rook", false));
        setPiece(1,0, new Piece(1,0,"Pawn", false));
        setPiece(1,1, new Piece(1,1,"Pawn", false));
        setPiece(1,2, new Piece(1,2,"Pawn", false));
        setPiece(1,3, new Piece(1,3,"Pawn", false));
        setPiece(1,4, new Piece(1,4,"Pawn", false));
        setPiece(1,5, new Piece(1,5,"Pawn", false));
        setPiece(1,6, new Piece(1,6,"Pawn", false));
        setPiece(1,7, new Piece(1,7,"Pawn", false));

        setPiece(6,0, new Piece(6,0,"Pawn", true));
        setPiece(6,1, new Piece(6,1,"Pawn", true));
        setPiece(6,2, new Piece(6,2,"Pawn", true));
        setPiece(6,3, new Piece(6,3,"Pawn", true));
        setPiece(6,4, new Piece(6,4,"Pawn", true));
        setPiece(6,5, new Piece(6,5,"Pawn", true));
        setPiece(6,6, new Piece(6,6,"Pawn", true));
        setPiece(6,7, new Piece(6,7,"Pawn", true));
        setPiece(7,0, new Piece(7,0,"Rook", true));
        setPiece(7,1, new Piece(7,1,"Knight", true));
        setPiece(7,2, new Piece(7,2,"Bishop", true));
        setPiece(7,3, new Piece(7,3,"Queen", true));
        setPiece(7,4, new Piece(7,4,"King", true));
        setPiece(7,5, new Piece(7,5,"Bishop", true));
        setPiece(7,6, new Piece(7,6,"Knight", true));
        setPiece(7,7, new Piece(7,7,"Rook", true));

        promotedPawn = null;
        whiteKing = board[7][4];
        blackKing = board[0][4];
        kingInCheck = null;
        isCheckmate = false;
        isDraw = false;
        movesForDraw = 0;
        previousBoards = new ArrayList<>();
    }

    public boolean movePiece(int startRow, int startCol, int endRow, int endCol)
    {
        Piece starting = board[startRow][startCol];
        Piece target = board[endRow][endCol];

        if(starting == null)
        {
            return false;
        }
        if((target != null) && (starting.getIsItWhite() == target.getIsItWhite()))
        {
            return false;
        }

        if(((starting.isLegalMove(startRow, startCol, endRow, endCol, board, this))) && willKingBeSafe(startRow,startCol,endRow,endCol))
        {
            for(int r = 0; r < board.length; r++)
            {
                for(int c = 0; c < board[0].length; c++)
                {
                    if((board[r][c] != null) && (board[r][c].getIsItWhite() == Chess.getWhiteTurn()))
                    {
                        board[r][c].setEnPassantAvailable(false);
                    }
                }
            }

            if((starting.getType().equals("Pawn")) || (target != null))
            {
                movesForDraw = 0;
                previousBoards = new ArrayList<>();
            }
            else
            {
                movesForDraw++;
            }

            if(starting.getType().equals("King") && (Math.abs(endCol-startCol) == 2)) // Prevents Rook from moving during checks
            {
                starting.castlingMove(startRow,startCol,endRow,endCol,board,this);

                starting.setHasKingMoved(true);

                if(endCol < startCol)
                {
                    board[startRow][startCol-1].setHasRookMoved(true);
                }
                else
                {
                    board[startRow][startCol+1].setHasRookMoved(true);
                }
            }
            else if(starting.getType().equals("Pawn") && (Math.abs((endRow-startRow)) == 2)) // Sets En Passant to pawns who move two squares
            {
                starting.setEnPassantAvailable(true);
            }
            else if(starting.getType().equals("Pawn") && (target == null) && (Math.abs((endCol-startCol)) == 1)) // Prevents Pawn from moving during checks
            {
                starting.setHasPawnMoved(true);

                if(starting.getIsItWhite())
                {
                    board[endRow+1][endCol] = null;
                }
                else
                {
                    board[endRow-1][endCol] = null;
                }
            }

            if(starting.getType().equals("Pawn"))
            {
                starting.setHasPawnMoved(true);
            }
            else if(starting.getType().equals("Rook"))
            {
                starting.setHasRookMoved(true);
            }
            else if(starting.getType().equals("King"))
            {
                starting.setHasKingMoved(true);
            }

            setPiece(endRow,endCol,starting);
            board[startRow][startCol] = null;
            starting.setCurrentRow(endRow);
            starting.setCurrentCol(endCol);
            pawnPromotion();

            if(promotedPawn == null)
            {
                checkmate();
                isThereDraw();
                Chess.setWhiteTurn(!Chess.getWhiteTurn());
            }

            return true;
        }

        return false;
    }

    public boolean willKingBeSafe(int sR, int sC, int eR, int eC) // Just like isKingInCheck, but instead it simulates a move
    {
        Piece savedKingInCheck = kingInCheck; // Add for En Passant and Castling
        Piece starting = board[sR][sC];
        Piece target = board[eR][eC];

        if (starting == null)
        {
            return false;
        }
        if ((target != null) && (starting.getIsItWhite() == target.getIsItWhite()))
        {
            return false;
        }

        Piece originalPiece = board[sR][sC];
        Piece targetPiece = board[eR][eC];
        boolean hasPawnMoved = originalPiece.getHasPawnMoved();
        boolean enPassant = originalPiece.getEnPassantAvailable();
        boolean kingMoved = originalPiece.getHasKingMoved();
        boolean rookMoved = originalPiece.getHasRookMoved();
        int savedRow = originalPiece.getCurrentRow();
        int savedCol = originalPiece.getCurrentCol();

        board[eR][eC] = originalPiece;
        board[sR][sC] = null;
        originalPiece.setCurrentRow(eR);
        originalPiece.setCurrentCol(eC);

        isKingInCheck(originalPiece.getIsItWhite());

        board[sR][sC] = originalPiece;
        board[eR][eC] = targetPiece;
        originalPiece.setHasPawnMoved(hasPawnMoved);
        originalPiece.setEnPassantAvailable(enPassant);
        originalPiece.setHasKingMoved(kingMoved);
        originalPiece.setHasRookMoved(rookMoved);
        originalPiece.setCurrentRow(savedRow);
        originalPiece.setCurrentCol(savedCol);

        if(kingInCheck == null)
        {
            kingInCheck = savedKingInCheck;
            return true;
        }

        kingInCheck = savedKingInCheck;
        return false;
    }

    public void pawnPromotion()
    {
        for(int c = 0; c < board[0].length; c++)
        {
            if((board[0][c] != null) && board[0][c].getIsItWhite() && board[0][c].getType().equals("Pawn"))
            {
                promotedPawn = board[0][c];
                return;
            }
            else if((board[board.length-1][c] != null) && !board[board.length-1][c].getIsItWhite() && board[board.length-1][c].getType().equals("Pawn"))
            {
                promotedPawn = board[board.length-1][c];
                return;
            }
        }
        promotedPawn = null;
    }

    public void isKingInCheck(boolean isItWhite) // Looks at the current board
    {
        int row = 0;
        int col = 0;
        int tempRow = 0;
        int tempCol = 0;
        Piece selectedKing = null;

        if(isItWhite)
        {
            row = whiteKing.getCurrentRow();
            col = whiteKing.getCurrentCol();
            selectedKing = whiteKing;
        }
        else
        {
            row = blackKing.getCurrentRow();
            col = blackKing.getCurrentCol();
            selectedKing = blackKing;
        }

        // Check for Rook, Queen,and Bishop
        int[][] directionsOne = {{0,-1},{0,1},{-1,0},{1,0}, // Cardinals
                              {1,1},{-1,-1},{1,-1},{-1,1}}; // Diagonals

        for(int i = 0; i < directionsOne.length; i++)
        {
            boolean searching = true;
            tempRow = row;
            tempCol = col;

            while ((tempRow >= 0) && (tempRow < board.length) && (tempCol >= 0) && (tempCol < board[0].length) && searching)
            {
                if((board[tempRow][tempCol] != null) && (!board[tempRow][tempCol].equals(selectedKing)))
                {
                    if (board[tempRow][tempCol].getIsItWhite() == (!isItWhite))
                    {
                        String theType = board[tempRow][tempCol].getType();

                        if((i < 4) && (theType.equals("Rook") || theType.equals("Queen"))) // Cardinals
                        {
                            kingInCheck = selectedKing;
                            return;
                        }
                         else if((i >= 4) && (theType.equals("Queen") || theType.equals("Bishop"))) // Diagonals
                        {
                            kingInCheck = selectedKing;
                            return;
                        }
                    }
                    searching = false;
                }

                tempRow += directionsOne[i][0];
                tempCol += directionsOne[i][1];
            }
        }

        // Check for Knight, Pawn, and King
        int[][] directionsTwo = {{-1,-2},{-1,2},{1,-2},{1,2},{-2,-1},{-2,1},{2,-1},{2,1}, // Knight
                                    {1,-1},{1,1}, // White Pawn and King
                                    {-1,-1},{-1,1}, // Black Pawn and King
                                    {0,-1},{0,1},{-1,0},{1,0}}; // King

        for(int i = 0; i < directionsTwo.length; i++)
        {
            tempRow = row + directionsTwo[i][0];
            tempCol = col + directionsTwo[i][1];

            if((tempRow >= 0) && (tempRow < board.length) && (tempCol >= 0) && (tempCol < board[0].length) && (board[tempRow][tempCol] != null) && (!board[tempRow][tempCol].equals(selectedKing)))
            {
                if (board[tempRow][tempCol].getIsItWhite() == (!isItWhite))
                {
                    String theType = board[tempRow][tempCol].getType();

                    if((i < 8) && (theType.equals("Knight")))
                    {
                        kingInCheck = selectedKing;
                        return;
                    }
                    else if((i >= 8) && (i < 10) && theType.equals("Pawn") && board[tempRow][tempCol].getIsItWhite())
                    {
                        kingInCheck = selectedKing;
                        return;
                    }
                    else if((i >= 10) && (i < 12) && theType.equals("Pawn") && !board[tempRow][tempCol].getIsItWhite())
                    {
                        kingInCheck = selectedKing;
                        return;
                    }
                    else if((i >= 8) && theType.equals("King"))
                    {
                        kingInCheck = selectedKing;
                        return;
                    }
                }
            }
        }

        kingInCheck = null;
    }

    public void checkmate()
    {
        isKingInCheck(!Chess.getWhiteTurn());

        if(kingInCheck == null)
        {
            isCheckmate = false;
            return;
        }

        for(int r = 0; r < board.length; r++)
        {
            for(int c = 0; c < board[0].length; c++)
            {
                if((board[r][c] != null) && (board[r][c].getIsItWhite() != Chess.getWhiteTurn()))
                {
                    Piece originalPiece = board[r][c];
                    boolean hasPawnMoved = originalPiece.getHasPawnMoved();
                    boolean enPassant = originalPiece.getEnPassantAvailable();
                    boolean kingMoved = originalPiece.getHasKingMoved();
                    boolean rookMoved = originalPiece.getHasRookMoved();
                    int savedRow = originalPiece.getCurrentRow();
                    int savedCol = originalPiece.getCurrentCol();

                    int[][] availableMoves = getMoves(board[r][c]); // Contains, -1, if no moves are seen

                    originalPiece.setHasPawnMoved(hasPawnMoved);
                    originalPiece.setEnPassantAvailable(enPassant);
                    originalPiece.setHasKingMoved(kingMoved);
                    originalPiece.setHasRookMoved(rookMoved);
                    originalPiece.setCurrentRow(savedRow);
                    originalPiece.setCurrentCol(savedCol);

                    for (int i = 0; i < availableMoves.length; i++)
                    {
                        int testRow = availableMoves[i][0];
                        int testCol = availableMoves[i][1];

                        if ((testRow >= 0) && (testRow < board.length) && (testCol >= 0) && (testCol < board[0].length))
                        {
                            if(originalPiece.isLegalMove(r,c,testRow,testCol,board,this))
                            {
                                originalPiece.setHasPawnMoved(hasPawnMoved);
                                originalPiece.setEnPassantAvailable(enPassant);
                                originalPiece.setHasKingMoved(kingMoved);
                                originalPiece.setHasRookMoved(rookMoved);
                                originalPiece.setCurrentRow(savedRow);
                                originalPiece.setCurrentCol(savedCol);

                                if(willKingBeSafe(r,c,testRow,testCol))
                                {
                                    isCheckmate = false;
                                    return;
                                }
                            }
                        }
                    }
                }
            }
        }

        isCheckmate = true;
    }

    public void isThereDraw()
    {
        stalemate();
        insufficientMaterial();
        threefoldRepetition();

        if(movesForDraw == 100)
        {
            isDraw = true;
        }
    }
    private void stalemate()
    {
        if(kingInCheck != null)
        {
            return;
        }

        for(int r = 0; r < board.length; r++)
        {
            for(int c = 0; c < board[0].length; c++)
            {
                if((board[r][c] != null) && (board[r][c].getIsItWhite() != Chess.getWhiteTurn()))
                {
                    Piece originalPiece = board[r][c];
                    boolean hasPawnMoved = originalPiece.getHasPawnMoved();
                    boolean enPassant = originalPiece.getEnPassantAvailable();
                    boolean kingMoved = originalPiece.getHasKingMoved();
                    boolean rookMoved = originalPiece.getHasRookMoved();
                    int savedRow = originalPiece.getCurrentRow();
                    int savedCol = originalPiece.getCurrentCol();

                    int[][] theMoves = getMoves(board[r][c]);

                    originalPiece.setHasPawnMoved(hasPawnMoved);
                    originalPiece.setEnPassantAvailable(enPassant);
                    originalPiece.setHasKingMoved(kingMoved);
                    originalPiece.setHasRookMoved(rookMoved);
                    originalPiece.setCurrentRow(savedRow);
                    originalPiece.setCurrentCol(savedCol);

                    for(int i = 0; i < theMoves.length; i++)
                    {
                        int targetRow = theMoves[i][0];
                        int targetCol = theMoves[i][1];

                        if ((targetRow != -1) && willKingBeSafe(r,c,targetRow,targetCol))
                        {
                            return;
                        }
                    }
                }
            }
        }

        isDraw = true;
    }

    private void insufficientMaterial()
    {
        int countOfKnight = 0;
        int countOfBishop = 0;

        for(int r = 0; r < board.length; r++)
        {
            for(int c = 0; c < board[0].length; c++)
            {
                if(board[r][c] != null)
                {
                    String theType = board[r][c].getType();

                    if(theType.equals("Pawn") || theType.equals("Queen") || theType.equals("Rook"))
                    {
                        return;
                    }
                    else if(theType.equals("Knight"))
                    {
                        countOfKnight++;
                    }
                    else if(theType.equals("Bishop"))
                    {
                        countOfBishop++;
                    }
                }
            }
        }

        if((countOfKnight == 0) && (countOfBishop == 0))
        {
            isDraw = true;
        }
        else if((countOfKnight == 1) && (countOfBishop == 0))
        {
            isDraw = true;
        }
        else if((countOfKnight == 0) && (countOfBishop == 1))
        {
            isDraw = true;
        }
    }

    private void threefoldRepetition()
    {
        String currentBoard = currentBoardString();
        previousBoards.add(currentBoard);
        int counter = 0;

        for(int i = 0; i < previousBoards.size(); i++)
        {
            if(currentBoard.equals(previousBoards.get(i)))
            {
                counter++;
            }
        }

        if(counter == 3)
        {
            isDraw = true;
        }
    }

    public String currentBoardString()
    {
        String theCurrentBoard = "";

        theCurrentBoard += "Turn: " + !Chess.getWhiteTurn() + "\n\n";
        theCurrentBoard += "Pieces: ";

        for(Piece[] innerArray : board)
        {
            for(Piece p : innerArray)
            {
                if(p != null)
                {
                    theCurrentBoard += p + ", ";
                }
                else
                {
                    theCurrentBoard += "null, ";
                }
            }
            theCurrentBoard += "\n";
        }

        theCurrentBoard += "\n";
        theCurrentBoard += "Castling: ";

        int wRow = whiteKing.getCurrentRow();
        int wCol = whiteKing.getCurrentCol();
        int bRow = blackKing.getCurrentRow();
        int bCol = blackKing.getCurrentCol();

        theCurrentBoard += "("  + whiteKing.canCastle(wRow,wCol,wRow,wCol-2,board,this) + ", ";
        theCurrentBoard += whiteKing.canCastle(wRow,wCol,wRow,wCol+2,board,this) + ", ";
        theCurrentBoard += blackKing.canCastle(bRow,bCol,bRow,bCol-2,board,this) + ", ";
        theCurrentBoard += blackKing.canCastle(bRow,bCol,bRow,bCol+2,board,this) + ")";

        theCurrentBoard += "\n\n";
        theCurrentBoard += "En Passant: ";

        for(int r = 0; r < board.length; r++)
        {
            for (int c = 0; c < board[0].length; c++)
            {
                if (board[r][c] != null)
                {
                    theCurrentBoard += board[r][c].getEnPassantAvailable() + ", ";
                }
            }
        }

        return theCurrentBoard;
    }

    public int[][] getMoves(Piece p)
    {
        String type = p.getType();

        if(type.equals("Rook"))
        {
            return p.rookMoves(board, this);
        }
        else if(type.equals("Bishop"))
        {
            return p.bishopMoves(board);
        }
        else if(type.equals("Queen"))
        {
            return p.queenMoves(board, this);
        }
        else if(type.equals("Knight"))
        {
            return p.knightMoves(board);
        }
        else if(type.equals("Pawn"))
        {
            return p.pawnMoves(board, this);
        }
        else
        {
            return p.kingMoves(board, this);
        }
    }

    public void printBoard()
    {
        for(Piece[] innerArray : board)
        {
            for(Piece p : innerArray)
            {
                System.out.print(p + ", ");
            }
            System.out.println();
        }
    }

    public Piece getPiece(int row, int col)
    {
        return board[row][col];
    }

    public void setPiece(int row, int col, Piece p)
    {
        board[row][col] = p;
    }

    public Piece[][] getBoard()
    {
        return board;
    }

    public Piece getPromotedPawn()
    {
        return promotedPawn;
    }
    public void setPromotedPawn(Piece newPromotedPawn)
    {
        promotedPawn = newPromotedPawn;
    }
    public Piece getKingInCheck()
    {
        return kingInCheck;
    }
    public void setKingInCheck(Piece newKingInCheck)
    {
        kingInCheck = newKingInCheck;
    }
    public boolean getIsCheckmate()
    {
        return isCheckmate;
    }
    public boolean getIsDraw()
    {
        return isDraw;
    }
}
