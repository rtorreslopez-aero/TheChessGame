public class Piece
{
    private boolean isItWhite;
    private String type;
    private boolean hasPawnMoved;
    private boolean enPassantAvailable;
    private boolean hasKingMoved;
    private boolean hasRookMoved;
    private boolean isSelected;

    private int currentRow;
    private int currentCol;
    private float x;
    private float y;
    private float width;
    private float height;
    private Chess theGame;

    public Piece(int row, int col, String name, boolean isItWhite)
    {
        currentRow = row;
        currentCol = col;
        this.type = name;
        this.isItWhite = isItWhite;
        hasPawnMoved = false;
        enPassantAvailable = false;
        hasKingMoved = false;
        hasRookMoved = false;
        isSelected = false;

        width = (float)Chess.getWindowWidth()/Chess.getNumOfCols();
        height = (float)Chess.getWindowHeight()/Chess.getNumOfRows();
        x = (float)(currentCol*width);
        y = (float)(currentRow*height);
    }

    public boolean isLegalMove(int sR, int sC, int eR, int eC, Piece[][] board, Board theMainBoard)
    {
        if((sR < 0) || (sC < 0) || (eR < 0) || (eC < 0))
        {
            return false;
        }
        else if((sR >= board.length) || (sC >= board[0].length) || (eR >= board.length) || (eC >= board[0].length))
        {
            return false;
        }

        if(type.equals("Rook"))
        {
            return checkRook(sR, sC, eR, eC, board, theMainBoard);
        }
        else if(type.equals("Bishop"))
        {
            return checkBishop(sR, sC, eR, eC, board);
        }
        else if(type.equals("Queen"))
        {
            return checkQueen(sR, sC, eR, eC, board, theMainBoard);
        }
        else if(type.equals("Knight"))
        {
            return checkKnight(sR, sC, eR, eC);
        }
        else if(type.equals("Pawn"))
        {
            return checkPawn(sR, sC, eR, eC, board, theMainBoard);
        }
        else
        {
            return checkKing(sR, sC, eR, eC, board, theMainBoard);
        }
    }

    public boolean checkRook(int sR, int sC, int eR, int eC, Piece[][] board, Board theMainBoard)
    {
        if(((sR == eR) || (sC == eC)) && (rookPath(sR,sC,eR,eC,board)))
        {
            return true;
        }

        return false;
    }

    public boolean checkBishop(int sR, int sC, int eR, int eC, Piece[][] board)
    {
        if(((Math.abs(eR-sR)) == Math.abs((eC-sC))) && (bishopPath(sR,sC,eR,eC,board)))
        {
            return true;
        }
       return false;
    }

    public boolean checkQueen(int sR, int sC, int eR, int eC, Piece[][] board, Board theMainBoard)
    {
        if(checkRook(sR,sC,eR,eC,board,theMainBoard) || checkBishop(sR,sC,eR,eC,board))
        {
            return true;
        }

        return false;
    }

    public boolean checkKnight(int sR, int sC, int eR, int eC)
    { // Horizontal L
        if(((sR-1) == eR) && ((sC-2) == eC))
        {
            return true;
        }
        else if(((sR-1) == eR) && ((sC+2) == eC))
        {
            return true;
        }
        else if(((sR+1) == eR) && ((sC-2) == eC))
        {
            return true;
        }
        else if(((sR+1) == eR) && ((sC+2) == eC))
        {
            return true;
        } // Vertical L
        else if(((sR-2) == eR) && ((sC-1) == eC))
        {
            return true;
        }
        else if(((sR-2) == eR) && ((sC+1) == eC))
        {
            return true;
        }
        else if(((sR+2) == eR) && ((sC-1) == eC))
        {
            return true;
        }
        else if(((sR+2) == eR) && ((sC+1) == eC))
        {
            return true;
        }

        return false;
    }

    public boolean checkPawn(int sR, int sC, int eR, int eC, Piece[][] board, Board theMainBoard)
    {
        Piece p = board[sR][sC];

        if((!p.hasPawnMoved) && !p.getIsItWhite() && (eR == (sR+2)) && (sC == eC) && (board[sR+1][sC] == null) && (board[eR][eC] == null))
        {
            return true;
        }
        else if((!p.hasPawnMoved) && p.getIsItWhite() && (eR == (sR-2)) && (sC == eC) && (board[sR-1][sC] == null) && (board[eR][eC] == null))
        {
            return true;
        }
        else if(!p.getIsItWhite() && (eR == (sR+1)) && (sC == eC) && (board[eR][eC] == null))
        {
            return true;
        }
        else if(p.getIsItWhite() && (eR == (sR-1)) && (sC == eC) && (board[eR][eC] == null))
        {
            return true;
        }
        else if((!board[sR][sC].getIsItWhite()) && (sR == (eR-1)) && (Math.abs(sC-eC) == 1) && (board[eR][eC] != null))
        {
            return true;
        }
        else if((board[sR][sC].getIsItWhite()) && (sR == (eR+1)) && (Math.abs(sC-eC) == 1) && (board[eR][eC] != null))
        {
            return true;
        }
        else if(enPassant(sR,sC,eR,eC,board,theMainBoard))
        {
            return true;
        }

        return false;
    }

    public boolean checkKing(int sR, int sC, int eR, int eC, Piece[][] board, Board theMainBoard)
    { // Castling
        if(canCastle(sR,sC,eR,eC,board,theMainBoard)) // Prevents Rook from Moving during checks
        {
            return true;
        } // Cardinal Directions
        else if((eR == (sR-1)) && (eC == sC))
        {
            return true;
        }
        else if((eR == (sR+1)) && (eC == sC))
        {
            return true;
        }
        else if((eC == (sC-1)) && (eR == sR))
        {
            return true;
        }
        else if((eC == (sC+1)) && (eR == sR))
        {
            return true;
        } // Diagonal Directions
        if((Math.abs(eR-sR) == 1) && (Math.abs(eC-sC) == 1))
        {
            return true;
        }

        return false;
    }

    public boolean rookPath(int sR, int sC, int eR, int eC, Piece[][] board)
    {
        if((sR == eR) && (sC < eC))
        {
            for(int c = sC+1; c < eC; c++)
            {
                if(board[sR][c] != null)
                {
                    return false;
                }
            }
        }
        else if(sR == eR)
        {
            for(int c = sC-1; c > eC; c--)
            {
                if(board[sR][c] != null)
                {
                    return false;
                }
            }
        }
        else if((sC == eC) && (sR < eR))
        {
            for(int r = sR+1; r < eR; r++)
            {
                if(board[r][sC] != null)
                {
                    return false;
                }
            }
        }
        else
        {
            for(int r = sR-1; r > eR; r--)
            {
                if(board[r][sC] != null)
                {
                    return false;
                }
            }
        }
        return true;
    }
    public boolean bishopPath(int sR, int sC, int eR, int eC, Piece[][] board)
    {
        for(int i = 1; i < Math.abs(sR-eR); i++)
        {
            if(((sR-eR) > 0) && ((sC-eC) > 0)) // Up-left
            {
                sR--;
                sC--;
            }
            else if(((sR-eR) > 0) && ((sC-eC) < 0)) // Up-right
            {
                sR--;
                sC++;
            }
            else if(((sR-eR) < 0) && ((sC-eC) > 0)) // Down-left
            {
                sR++;
                sC--;
            }
            else // Down-right
            {
                sR++;
                sC++;
            }

            if(board[sR][sC] != null)
            {
                return false;
            }
        }

        return true;
    }

    private boolean enPassant(int sR, int sC, int eR, int eC, Piece[][] board, Board theMainBoard)
    {
        Piece p = board[sR][sC];

        if(!p.getIsItWhite() && (sR == (eR-1)) && ((sC-eC) == 1) && (board[eR][eC] == null) && isLeftNeighborPawn(sR,sC,eR,eC,board,theMainBoard))
        {
            return true;
        }
        else if(!p.getIsItWhite() && (sR == (eR-1)) && ((sC-eC) == -1) && (board[eR][eC] == null) && isRightNeighborPawn(sR,sC,eR,eC,board,theMainBoard))
        {
            return true;
        }
        else if(p.getIsItWhite() && (sR == (eR+1)) && ((sC-eC) == 1) && (board[eR][eC] == null) && isLeftNeighborPawn(sR,sC,eR,eC,board,theMainBoard))
        {
            return true;
        }
        else if(p.getIsItWhite() && (sR == (eR+1)) && ((sC-eC) == -1) && (board[eR][eC] == null) && isRightNeighborPawn(sR,sC,eR,eC,board,theMainBoard))
        {
            return true;
        }
        return false;
    }
    private boolean isLeftNeighborPawn(int sR, int sC, int eR, int eC, Piece[][] board, Board theMainBoard) // En Passant movement is in movePiece method
    {
        if (sC > 0)
        {
            Piece leftP = board[sR][sC - 1];

            if ((leftP != null) && leftP.getType().equals("Pawn") && leftP.enPassantAvailable)
            {
                return true;
            }
        }
        return false;
    }
    private boolean isRightNeighborPawn(int sR, int sC, int eR, int eC, Piece[][] board, Board theMainBoard) // En Passant movement is in movePiece method
    {
        if (sC < (board[0].length - 1))
        {
            Piece rightP = board[sR][sC + 1];

            if ((rightP != null) && rightP.getType().equals("Pawn") && rightP.enPassantAvailable)
            {
                return true;
            }
        }
        return false;
    }

    public boolean castlingMove(int sR, int sC, int eR, int eC, Piece[][] board, Board theMainBoard)
    {
        Piece theRook = null;
        int rookCol = -1;
        int rookEndCol = -1;

        if(eC == 2)
        {
            rookCol = 0;
            rookEndCol = 3;
            theRook = board[eR][rookCol];
        }
        else if(eC == (board[0].length-2))
        {
            rookCol = board[0].length - 1;
            rookEndCol = sC + 1;
            theRook = board[eR][rookCol];
        }

        if(canCastle(sR,sC,eR,eC,board,theMainBoard))
        {
            board[eR][rookEndCol] = theRook;
            board[eR][rookCol] = null;
            theRook.setCurrentCol(rookEndCol);

        }
        else
        {
            return false;
        }

        return true;
    }

    public boolean canCastle(int sR, int sC, int eR, int eC, Piece[][] board, Board theMainBoard)
    {
        if(!((eC == 2) || (eC == (board[0].length-2))))
        {
            return false;
        }

        Piece theKing = board[sR][sC];
        Piece theRook = null;
        int rookCol = -1;
        int rookEndCol = -1;

        if(eC == 2)
        {
            rookCol = 0;
            rookEndCol = 3;
            theRook = board[eR][rookCol];
        }
        else if(eC == (board[0].length-2))
        {
            rookCol = board.length-1;
            rookEndCol = sC + 1;
            theRook = board[eR][rookCol];
        }

        if((theRook == null) || (!theRook.type.equals("Rook")))
        {
            return false;
        }

        if((sR == eR) && (!theKing.hasKingMoved) && (!theRook.hasRookMoved) && rookPath(sR,sC,eR,rookCol,board))
        {
            if((theMainBoard.getKingInCheck() == null) && theMainBoard.willKingBeSafe(sR,sC,eR,rookEndCol) && theMainBoard.willKingBeSafe(sR,sC,eR,eC))
            {
                return true;
            }
        }
        return false;
    }

    public int[][] rookMoves(Piece[][] board, Board theMainBoard)
    {
        int counter = 0;
        int[][] moves = negativeArray();

        for(int r = 0; r < board.length; r++)
        {
            for(int c = 0; c < board[0].length; c++)
            {
                Piece p1 = board[currentRow][currentCol];
                Piece p2 = board[r][c];

                if(((p2 == null) || ((p2 != null) && (p1.getIsItWhite() != p2.getIsItWhite()))) && checkRook(currentRow,currentCol,r,c,board,theMainBoard))
                {
                    moves[counter][0] = r;
                    moves[counter][1] = c;
                    counter++;
                }
            }
        }
        return moves;
    }

    public int[][] bishopMoves(Piece[][] board)
    {
        int counter = 0;
        int[][] moves = negativeArray();

        for(int r = 0; r < board.length; r++)
        {
            for(int c = 0; c < board[0].length; c++)
            {
                Piece p1 = board[currentRow][currentCol];
                Piece p2 = board[r][c];

                if(((p2 == null) || ((p2 != null) && (p1.getIsItWhite() != p2.getIsItWhite()))) && checkBishop(currentRow,currentCol,r,c,board))
                {
                    moves[counter][0] = r;
                    moves[counter][1] = c;
                    counter++;
                }
            }
        }
        return moves;
    }

    public int[][] queenMoves(Piece[][] board, Board theMainBoard)
    {
        int counter = 0;
        int[][] moves = negativeArray();

        for(int r = 0; r < board.length; r++)
        {
            for(int c = 0; c < board[0].length; c++)
            {
                Piece p1 = board[currentRow][currentCol];
                Piece p2 = board[r][c];

                if(((p2 == null) || ((p2 != null) && (p1.getIsItWhite() != p2.getIsItWhite()))) && checkQueen(currentRow,currentCol,r,c,board,theMainBoard))
                {
                    moves[counter][0] = r;
                    moves[counter][1] = c;
                    counter++;
                }
            }
        }
        return moves;
    }

    public int[][] knightMoves(Piece[][] board)
    {
        int counter = 0;
        int[][] moves = negativeArray();

        for(int r = 0; r < board.length; r++)
        {
            for(int c = 0; c < board[0].length; c++)
            {
                Piece p1 = board[currentRow][currentCol];
                Piece p2 = board[r][c];

                if(((p2 == null) || ((p2 != null) && (p1.getIsItWhite() != p2.getIsItWhite()))) && checkKnight(currentRow,currentCol,r,c))
                {
                    moves[counter][0] = r;
                    moves[counter][1] = c;
                    counter++;
                }
            }
        }
        return moves;
    }

    public int[][] pawnMoves(Piece[][] board, Board theMainBoard)
    {
        int counter = 0;
        int[][] moves = negativeArray();

        for(int r = 0; r < board.length; r++)
        {
            for(int c = 0; c < board[0].length; c++)
            {
                Piece p1 = board[currentRow][currentCol];
                Piece p2 = board[r][c];

                if(((p2 == null) || ((p2 != null) && (p1.getIsItWhite() != p2.getIsItWhite()))) && checkPawn(currentRow,currentCol,r,c,board,theMainBoard))
                {
                    moves[counter][0] = r;
                    moves[counter][1] = c;
                    counter++;
                }
            }
        }
        return moves;
    }

    public int[][] kingMoves(Piece[][] board, Board theMainBoard)
    {
        int counter = 0;
        int[][] moves = negativeArray();

        for(int r = 0; r < board.length; r++)
        {
            for(int c = 0; c < board[0].length; c++)
            {
                Piece p1 = board[currentRow][currentCol];
                Piece p2 = board[r][c];

                if(((p2 == null) || ((p2 != null) && (p1.getIsItWhite() != p2.getIsItWhite()))) && checkKing(currentRow,currentCol,r,c,board, theMainBoard))
                {
                    moves[counter][0] = r;
                    moves[counter][1] = c;
                    counter++;
                }
            }
        }
        return moves;
    }

    public int[][] negativeArray()
    {
        int[][] grid = new int[27][2]; // 27 is the max possible moves for any piece

        for(int r = 0; r < grid.length; r++)
        {
            for(int c = 0; c < grid[0].length; c++)
            {
                grid[r][c] = -1;
            }
        }
        return grid;
    }

    public boolean getIsItWhite()
    {
        return isItWhite;
    }
    public String getType()
    {
        return type;
    }
    public int getCurrentRow()
    {
        return currentRow;
    }
    public int getCurrentCol()
    {
        return currentCol;
    }
    public void setCurrentRow(int newCurrentRow)
    {
        currentRow = newCurrentRow;
    }
    public void setCurrentCol(int newCurrentCol)
    {
        currentCol = newCurrentCol;
    }
    public float getX()
    {
        return x;
    }
    public float getY()
    {
        return y;
    }
    public void setX(float newX)
    {
        x = newX;
    }
    public void setY(float newY)
    {
        y = newY;
    }
    public float getWidth()
    {
        return width;
    }
    public float getHeight()
    {
        return height;
    }
    public boolean getIsSelected()
    {
        return isSelected;
    }
    public void setIsSelected(boolean newIsSelected)
    {
        isSelected = newIsSelected;
    }
    public boolean getHasPawnMoved()
    {
        return hasPawnMoved;
    }
    public void setHasPawnMoved(boolean newHasPawnMoved)
    {
        hasPawnMoved = newHasPawnMoved;
    }
    public boolean getEnPassantAvailable()
    {
        return enPassantAvailable;
    }
    public void setEnPassantAvailable(boolean newEnPassantAvailable)
    {
        enPassantAvailable = newEnPassantAvailable;
    }
    public boolean getHasKingMoved()
    {
        return hasKingMoved;
    }
    public void setHasKingMoved(boolean newHasKingMoved)
    {
        hasKingMoved = newHasKingMoved;
    }
    public boolean getHasRookMoved()
    {
        return hasRookMoved;
    }
    public void setHasRookMoved(boolean newHasRookMoved)
    {
        hasRookMoved = newHasRookMoved;
    }

    public String toString()
    {
        if(isItWhite)
        {
            return "White " + type;
        }

        return "Black " + type;
    }
}
