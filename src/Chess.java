import processing.core.PApplet;
import processing.core.PImage;
// Processing code was seen via previous Conway's Game of Life
// How to get started code was the Elevens Lab
// How to use the images was seen via the Processing full list of methods and Google on how to set up
public class Chess extends PApplet
{
    private static final int numOfRows = 8;
    private static final int numOfCols = 8;
    private static int windowHeight = 600;
    private static int windowWidth = 600;
    private int spaceWidth;
    private int spaceHeight;

    private Board chessBoard;
    private Piece[][] board;
    private int selectedRow = -1;
    private int selectedCol = -1;
    private static boolean whiteTurn;

    private PImage bRook;
    private PImage bKnight;
    private PImage bBishop;
    private PImage bQueen;
    private PImage bKing;
    private PImage bPawn;
    private PImage wRook;
    private PImage wKnight;
    private PImage wBishop;
    private PImage wQueen;
    private PImage wKing;
    private PImage wPawn;

    public static void main(String[] args)
    {
        PApplet.main("Chess");
    }

    public void settings()
    {
        size(windowWidth,windowHeight);
    }
    public void setup()
    {
        this.chessBoard = new Board();
        this.board = chessBoard.getBoard();
        spaceWidth = windowWidth/numOfCols;
        spaceHeight = windowHeight/numOfRows;
        whiteTurn = true;

        bRook = loadImage("BlackRook.png");
        bKnight = loadImage("BlackKnight.png");
        bBishop = loadImage("BlackBishop.png");
        bQueen = loadImage("BlackQueen.png");
        bKing = loadImage("BlackKing.png");
        bPawn = loadImage("BlackPawn.png");
        wRook = loadImage("WhiteRook.png");
        wKnight = loadImage("WhiteKnight.png");
        wBishop = loadImage("WhiteBishop.png");
        wQueen = loadImage("WhiteQueen.png");
        wKing = loadImage("WhiteKing.png");
        wPawn = loadImage("WhitePawn.png");
    }

    public void draw()
    { // Background of the Board
        for(int r = 0; r < board.length; r++)
        {
            for(int c = 0; c < board[0].length; c++)
            {
                int x = c*spaceWidth;
                int y = r*spaceHeight;

                stroke(50);

                fill(whatColor(r,c));
                rect(x,y,spaceWidth,spaceHeight);
            }
        }

        //When a piece is selected
        if((selectedRow != -1) && (selectedCol != -1))
        {
            Piece p = board[selectedRow][selectedCol];

            if(p.getIsSelected())
            {
                strokeWeight(2);
                stroke(255, 56, 0);
                fill(whatColor(selectedRow,selectedCol));
                rect(selectedCol * spaceWidth, selectedRow * spaceHeight, spaceWidth, spaceHeight);
                strokeWeight(1);
            }
            else
            {
                stroke(50);
                fill(whatColor(selectedRow,selectedCol));
                rect(selectedCol * spaceWidth, selectedRow * spaceHeight, spaceWidth, spaceHeight);
            }
        }

        // Check
        Piece checkedKing = chessBoard.getKingInCheck();

        if(checkedKing != null)
        {
            fill(255, 56, 0);
            rect(checkedKing.getCurrentCol() * spaceWidth, checkedKing.getCurrentRow() * spaceHeight, spaceWidth, spaceHeight);
        }

        // CheckMate
        if(chessBoard.getIsCheckmate())
        {
            fill(65, 105, 225);
            rect(checkedKing.getCurrentCol() * spaceWidth, checkedKing.getCurrentRow() * spaceHeight, spaceWidth, spaceHeight);
        }

        // Check for Draw
        if(chessBoard.getIsDraw())
        {
            strokeWeight(2);
            fill(120);
            rect(spaceWidth*3,spaceHeight*3,spaceWidth*2,spaceHeight*2);
            fill(255);
            textAlign(CENTER,CENTER);
            textSize(50);
            text("Draw",width/2,height/2);
            fill(120);
            strokeWeight(1);
        }

        // Loading the image;
        for(int r = 0; r < board.length; r++)
        {
            for(int c = 0; c < board[0].length; c++)
            {
                if(board[r][c] != null)
                {
                    Piece p = board[r][c];

                    PImage img = whatImage(p.getType(),p.getIsItWhite());
                    image(img,((p.getCurrentCol()*spaceWidth) + ((spaceWidth-img.width)/2)), ((p.getCurrentRow()*spaceHeight) + ((spaceHeight-img.height)/2)));
                }
            }
        }

        //Pawn Promotion
        Piece thePromoted = chessBoard.getPromotedPawn();

        if(thePromoted != null)
        {
            float side = (float)(spaceWidth*1.2);
            float startX = (float)(width/2)-side;
            float startY = (float)(height/2)-side;

            strokeWeight(2);
            fill(120);
            rect(startX,startY,side,side);
            rect(startX+side,startY,side,side);
            rect(startX,startY+side,side,side);
            rect(startX+side,startY+side,side,side);
            strokeWeight(1);

            if(thePromoted.getIsItWhite())
            {
                image(wQueen,(startX + ((side-wQueen.width)/2)), (startY + ((side-wQueen.height)/2)));
                image(wKnight,(startX + side + ((side-wKnight.width)/2)), (startY + ((side-wKnight.height)/2)));
                image(wRook,(startX + ((side-wRook.width)/2)), (startY + side + ((side-wRook.height)/2)));
                image(wBishop,(startX + side + ((side-wBishop.width)/2)), (startY + side + ((side-wBishop.height)/2)));
            }
            else
            {
                image(bQueen,(startX + ((side-bQueen.width)/2)), (startY + ((side-bQueen.height)/2)));
                image(bKnight,(startX + side + ((side-bKnight.width)/2)), (startY + ((side-bKnight.height)/2)));
                image(bRook,(startX + ((side-bRook.width)/2)), (startY + side + ((side-bRook.height)/2)));
                image(bBishop,(startX + side + ((side-bBishop.width)/2)), (startY + side + ((side-bBishop.height)/2)));
            }
        }
    }


    public void mousePressed()
    {
        if(chessBoard.getIsCheckmate() || chessBoard.getIsDraw())
        {
            return;
        }

        Piece thePromoted = chessBoard.getPromotedPawn();

        if(thePromoted != null)
        {
            float side = (float)(spaceWidth*1.2);
            float startX = (float)(width/2)-side;
            float startY = (float)(height/2)-side;
            int row = thePromoted.getCurrentRow();
            int col = thePromoted.getCurrentCol();
            boolean isWhite = true;

            if(!thePromoted.getIsItWhite())
            {
                isWhite = false;
            }

            if((mouseX > startX) && (mouseX < (startX + side)) && (mouseY > startY) && (mouseY < (startY + side)))
            {
                board[row][col] = new Piece(row,col,"Queen",isWhite);
            }
            else if((mouseX > (startX+side)) && (mouseX < (startX + (2*side))) && (mouseY > startY) && (mouseY < (startY + side)))
            {
                board[row][col] = new Piece(row,col,"Knight",isWhite);
            }
            else if((mouseX > startX) && (mouseX < (startX + side)) && (mouseY > (startY+side)) && (mouseY < (startY + (2*side))))
            {
                board[row][col] = new Piece(row,col,"Rook",isWhite);
            }
            else if((mouseX > (startX + side)) && (mouseX < (startX + (2*side))) && (mouseY > (startY + side)) && (mouseY < (startY + (2*side))))
            {
                board[row][col] = new Piece(row,col,"Bishop",isWhite);
            }

            if(!board[row][col].getType().equals("Pawn"))
            {
                chessBoard.setPromotedPawn(null);
                chessBoard.checkmate();
                chessBoard.isThereDraw();
                Chess.setWhiteTurn(!Chess.getWhiteTurn());
            }
            return;
        }

        int currentRow = mouseY/spaceHeight;
        int currentCol = mouseX/spaceWidth;

        if((selectedRow == -1) && (selectedCol == -1))
        {
            if((board[currentRow][currentCol] != null) && (board[currentRow][currentCol].getIsItWhite() == whiteTurn))
            {
                selectedCol = mouseX / spaceWidth;
                selectedRow = mouseY / spaceHeight;

                Piece p = board[selectedRow][selectedCol];

                p.setIsSelected(!p.getIsSelected());
            }
        }
        else
        {
            Piece p = board[selectedRow][selectedCol];

            if((selectedRow == currentRow) && (selectedCol == currentCol))
            {
                p.setIsSelected(!p.getIsSelected());
                selectedRow = -1;
                selectedCol = -1;
            }
            else if(chessBoard.movePiece(selectedRow, selectedCol, currentRow, currentCol))
            {
                p.setIsSelected(!p.getIsSelected());
                selectedRow = -1;
                selectedCol = -1;
            }
        }
    }

    private int whatColor(int row, int col)
    {
        if(((row % 2) == 0) && ((col % 2) == 0))
        {
            return color(238,238,210);
        }
        else if((row % 2) == 0)
        {
            return color(118,150,86);
        }
        else if(((row % 2) != 0) && ((col % 2) == 0))
        {
            return color(118,150,86);
        }
        else
        {
            return color(238,238,210);
        }
    }

    private PImage whatImage(String type, boolean isItWhite)
    {
        if((type.equals("Rook")) && !isItWhite)
        {
            return bRook;
        }
        else if((type.equals("Knight")) && !isItWhite)
        {
            return bKnight;
        }
        else if((type.equals("Bishop")) && !isItWhite)
        {
            return bBishop;
        }
        else if((type.equals("Queen")) && !isItWhite)
        {
            return bQueen;
        }
        else if((type.equals("King")) && !isItWhite)
        {
            return bKing;
        }
        else if((type.equals("Pawn")) && !isItWhite)
        {
            return bPawn;
        }
        else if((type.equals("Rook")) && isItWhite)
        {
            return wRook;
        }
        else if((type.equals("Knight")) && isItWhite)
        {
            return wKnight;
        }
        else if((type.equals("Bishop")) && isItWhite)
        {
            return wBishop;
        }
        else if((type.equals("Queen")) && isItWhite)
        {
            return wQueen;
        }
        else if((type.equals("King")) && isItWhite)
        {
            return wKing;
        }
        else
        {
            return wPawn;
        }

    }

    public static int getNumOfRows()
    {
        return numOfRows;
    }
    public static int getNumOfCols()
    {
        return numOfCols;
    }
    public static int getWindowHeight()
    {
        return windowHeight;
    }
    public static int getWindowWidth()
    {
        return windowWidth;
    }
    public static boolean getWhiteTurn()
    {
        return whiteTurn;
    }
    public static void setWhiteTurn(boolean newWhiteTurn)
    {
        whiteTurn = newWhiteTurn;
    }

    public PImage getBRook()
    {
        return bRook;
    }
    public PImage getBKnight()
    {
        return bKnight;
    }
    public PImage getBBishop()
    {
        return bBishop;
    }
    public PImage getBQueen()
    {
        return bQueen;
    }
    public PImage getBKing()
    {
        return bKing;
    }
    public PImage getBPawn()
    {
        return bPawn;
    }
    public PImage getWRook()
    {
        return wRook;
    }
    public PImage getWKnight()
    {
        return wKnight;
    }
    public PImage getWBishop()
    {
        return wBishop;
    }
    public PImage getWQueen()
    {
        return wQueen;
    }
    public PImage getWKing()
    {
        return wKing;
    }
    public PImage getWPawn()
    {
        return wPawn;
    }
    public Board getChessBoard()
    {
        return chessBoard;
    }
}
