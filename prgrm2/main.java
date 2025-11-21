
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

public class main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.println("=== Race to 30 (All-in-one OOP) ===");
        System.out.print("Enter Player 1 name: ");
        String p1 = sc.nextLine().trim();
        System.out.print("Enter Player 2 name: ");
        String p2 = sc.nextLine().trim();

        Game game = new Game(p1, p2, 30);
        game.start();

        sc.close();
    }
}
enum SquareType {
    NORMAL, BOOST, TRAP
}

/** A board square */
class Square {
    private final int position;
    private final SquareType type;

    public Square(int position, SquareType type) {
        this.position = position;
        this.type = type;
    }

    public int getPosition() {
        return position;
    }

    public SquareType getType() {
        return type;
    }

    /** Effect delta: BOOST +3, TRAP -2, NORMAL 0 */
    public int effect() {
        switch (type) {
            case BOOST: return +3;
            case TRAP:  return -2;
            default:    return 0;
        }
    }

    @Override
    public String toString() {
        return String.format("Square[%d,%s]", position, type);
    }
}

/** Board: builds squares, applies bounce and square effects */
class Board {
    private final int winPosition;
    private final List<Square> squares;

    public Board(int winPosition) {
        this.winPosition = winPosition;
        this.squares = new ArrayList<>(winPosition + 1);
        initializeSquares();
    }

    private void initializeSquares() {
        for (int i = 0; i <= winPosition; i++) {
            SquareType t = SquareType.NORMAL;
            if (i != 0 && i % 7 == 0) t = SquareType.BOOST;
            else if (i != 0 && i % 5 == 0) t = SquareType.TRAP;
            squares.add(new Square(i, t));
        }
    }

    public int getWinPosition() {
        return winPosition;
    }

    public Square getSquare(int pos) {
        if (pos < 0) pos = 0;
        if (pos > winPosition) pos = winPosition;
        return squares.get(pos);
    }

    /** If newPos > winPosition, bounce back by the excess. */
    public int applyBounce(int newPos) {
        if (newPos > winPosition) {
            int excess = newPos - winPosition;
            int bounced = winPosition - excess;
            return Math.max(0, bounced);
        }
        return newPos;
    }

    /** Apply square effect (boost/trap). Returns final position after applying effect. */
    public int applySquareEffect(int pos) {
        Square s = getSquare(pos);
        int delta = s.effect();
        int after = pos + delta;
        if (after < 0) after = 0;
        if (after > winPosition) after = winPosition;
        return after;
    }
}

/** Die class for rolling */
class Die {
    private final Random rand;
    private final int faces;

    public Die(int faces) {
        this.faces = faces;
        this.rand = new Random();
    }

    public int roll() {
        return rand.nextInt(faces) + 1;
    }
}

/** Simple Player class */
class Player {
    private final String name;
    private int position;

    public Player(String name) {
        this.name = (name == null || name.isBlank()) ? "Player" : name.trim();
        this.position = 0;
    }

    public String getName() {
        return name;
    }

    public int getPosition() {
        return position;
    }

    public void setPosition(int pos) {
        this.position = Math.max(0, pos);
    }

    public void moveBy(int delta) {
        this.position += delta;
        if (this.position < 0) this.position = 0;
    }

    @Override
    public String toString() {
        return name + " (" + position + ")";
    }
}

/** Game: orchestrates turns, rules and I/O */
class Game {
    private final Board board;
    private final Die die;
    private final Player[] players;
    private int currentPlayerIndex = 0;
    private final Scanner scanner;

    public Game(String p1Name, String p2Name, int winPos) {
        this.board = new Board(winPos);
        this.die = new Die(6);
        this.players = new Player[] { new Player(p1Name), new Player(p2Name) };
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        System.out.println("\nStarting game: first to reach exactly " + board.getWinPosition() + " wins.");
        printPositions();

        while (true) {
            Player cur = players[currentPlayerIndex];
            Player other = players[1 - currentPlayerIndex];

            System.out.println("\n" + cur.getName() + "'s turn. Current position: " + cur.getPosition());
            System.out.print("Press Enter to roll the die...");
            scanner.nextLine();

            int roll = die.roll();
            System.out.println(cur.getName() + " rolled a " + roll + ".");

            // 1) move by roll (uses assignment operator +=)
            cur.moveBy(roll);

            // 2) bounce if over win
            int afterBounce = board.applyBounce(cur.getPosition());
            if (afterBounce != cur.getPosition()) {
                System.out.println("Went past " + board.getWinPosition() + "! Bounced back to " + afterBounce + ".");
                cur.setPosition(afterBounce);
            }

            // 3) apply square effect (boost/trap)
            int afterEffect = board.applySquareEffect(cur.getPosition());
            if (afterEffect != cur.getPosition()) {
                SquareType type = board.getSquare(cur.getPosition()).getType();
                int delta = afterEffect - cur.getPosition();
                System.out.printf("Landed on a %s (%+d). Now at %d.%n", type, delta, afterEffect);
                cur.setPosition(afterEffect);
            }

            // 4) collision rule
            if (cur.getPosition() == other.getPosition() && other.getPosition() != 0) {
                System.out.println(cur.getName() + " landed on " + other.getName() + ". " + other.getName() + " moves back 1!");
                other.setPosition(Math.max(0, other.getPosition() - 1));
            }

            printPositions();

            // 5) win check
            if (cur.getPosition() == board.getWinPosition()) {
                System.out.println("\n🎉 " + cur.getName() + " wins! Reached " + board.getWinPosition() + ".");
                break;
            }

            // 6) flip turn (boolean flip)
            currentPlayerIndex = 1 - currentPlayerIndex;
        }

        // scanner closed in main; avoid closing shared System.in here
    }

    private void printPositions() {
        System.out.printf("%s: %d | %s: %d%n",
                players[0].getName(), players[0].getPosition(),
                players[1].getName(), players[1].getPosition());
    }
}
