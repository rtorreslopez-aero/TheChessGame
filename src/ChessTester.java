import java.util.Scanner;
public class ChessTester
{
    public static void main(String[] args)
    {
        Board b = new Board();
        b.printBoard();

        System.out.println();

        Scanner user = new Scanner(System.in);

        for(int i = 0; i < 1; i++)
        {
            System.out.println("Which row to move?");
            int sR = user.nextInt();
            System.out.println("Which col to move?");
            int sC = user.nextInt();
            System.out.println("Where row to end?");
            int eR = user.nextInt();
            System.out.println("Where col to end?");
            int eC = user.nextInt();

            b.movePiece(sR, sC, eR, eC);

            /*b.printBoard();

            int[][] moves = b.getBoard()[1][2].pawnMoves(b.getBoard(),b);
            for(int[] move: moves)
            {
                for(int val : move)
                {
                    System.out.print(val + ", ");
                }
                System.out.println();
            }*/
        }

        System.out.println();
        System.out.println(b.currentBoardString());
    }
}
