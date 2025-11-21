import java.util.Random;
import java.util.Scanner;

/**
 * Race to 30 - simple 2-player board game demonstrating Java operators.
 * Save as BoardGame.java, compile: javac BoardGame.java, run: java BoardGame
 */
public class BoardGame {
    static final int WIN_POS = 30;
    static final Random rand = new Random();

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.println("=== Race to " + WIN_POS + " ===");
        System.out.print("Enter Player 1 name: ");
        String p1 = sc.nextLine().trim();
        System.out.print("Enter Player 2 name: ");
        String p2 = sc.nextLine().trim();

        int pos1 = 0, pos2 = 0;                 // positions (uses assignment operator)
        boolean p1Turn = true;                 // boolean to control turns

        // Example of arrays and modulus usage: squares that are boost or trap
        // We'll mark boosts at positions divisible by 7 and traps at positions divisible by 5
        while (true) {
            // choose whose turn
            String currentPlayer = p1Turn ? p1 : p2;     // ternary operator
            int currentPos = p1Turn ? pos1 : pos2;

            System.out.println("\n" + currentPlayer + "'s turn. Current position: " + currentPos);
            System.out.print("Press Enter to roll the die...");
            sc.nextLine();

            int roll = rollDie();                           // arithmetic/random
            System.out.println(currentPlayer + " rolled a " + roll + ".");

            // move forward using += (assignment operator)
            currentPos += roll;                             // currentPos = currentPos + roll

            // If goes beyond WIN_POS, bounce back by the excess (uses relational and subtraction)
            if (currentPos > WIN_POS) {
                int excess = currentPos - WIN_POS;          // subtraction
                currentPos = WIN_POS - excess;              // bounce back
                System.out.println("Went past " + WIN_POS + "! Bounced back to " + currentPos + ".");
            }

            // Boost on positions divisible by 7 (modulus %) and trap on divisible by 5
            if (currentPos != 0 && currentPos % 7 == 0) {   // modulus and equality operators
                currentPos += 3;                            // boost: +=
                System.out.println("Lucky! Landed on a boost (+3). Now at " + currentPos + ".");
            } else if (currentPos != 0 && currentPos % 5 == 0) {
                currentPos -= 2;                            // trap: -=
                // ensure not negative using ternary
                currentPos = (currentPos < 0) ? 0 : currentPos;
                System.out.println("Oh no! Trap (-2). Now at " + currentPos + ".");
            }

            // small extra: if lands on same square as opponent, send opponent back 1 (uses relational & decrement)
            if (p1Turn) {
                // compare positions (==)
                if (currentPos == pos2 && pos2 != 0) {
                    System.out.println(currentPlayer + " landed on " + p2 + ". " + p2 + " moves back 1!");
                    pos2 = Math.max(0, pos2 - 1);         // use Math.max to avoid negative
                }
                pos1 = currentPos;                         // update stored position
            } else {
                if (currentPos == pos1 && pos1 != 0) {
                    System.out.println(currentPlayer + " landed on " + p1 + ". " + p1 + " moves back 1!");
                    pos1 = Math.max(0, pos1 - 1);
                }
                pos2 = currentPos;
            }

            // Print both players positions (uses relational operators for formatting)
            System.out.println(p1 + ": " + pos1 + " | " + p2 + ": " + pos2);

            // Check for win using equality operator ==
            if (pos1 == WIN_POS) {
                System.out.println("\n🎉 " + p1 + " wins! Reached " + WIN_POS + ".");
                break;
            } else if (pos2 == WIN_POS) {
                System.out.println("\n🎉 " + p2 + " wins! Reached " + WIN_POS + ".");
                break;
            }

            // toggle turn using logical NOT ! or by flipping boolean
            p1Turn = !p1Turn;    // boolean flip (uses logical not implicitly)
        }

        sc.close();
    }

    // roll a 1..6 die (uses arithmetic and modulus indirectly via random)
    static int rollDie() {
        // rand.nextInt(6) returns 0..5; add 1 to make 1..6 (uses + operator)
        return rand.nextInt(6) + 1;
    }
}
