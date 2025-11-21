
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

public class main{
    public static void main(String[] args) {
        System.out.println("=== Race to 30 (All-in-one OOP) with Exception Handling ===");
        
        try (Scanner scanner = new Scanner(System.in)) {
            // Read player names (validate; fallback to defaults)
            String p1 = readPlayerName(scanner, "Enter Player 1 name: ", "Player1");
            String p2 = readPlayerName(scanner, "Enter Player 2 name: ", "Player2");

            
            int winPos = 30; // default
            int dieFaces = 6; // default

            System.out.print("Use default board target 30 and 6-faced die? (y/n): ");
            String resp = scanner.nextLine().trim();
            if (resp.equalsIgnoreCase("n") || resp.equalsIgnoreCase("no")) {
                System.out.print("Enter winning position (positive integer, e.g. 30): ");
                try {
                    String w = scanner.nextLine().trim();
                    if (!w.isEmpty()) winPos = Integer.parseInt(w);
                } catch (NumberFormatException e) {
                    System.out.println("Invalid number entered for winning position — using default 30.");
                    winPos = 30;
                }

                System.out.print("Enter die faces (integer >=2, e.g. 6): ");
                try {
                    String f = scanner.nextLine().trim();
                    if (!f.isEmpty()) dieFaces = Integer.parseInt(f);
                } catch (NumberFormatException e) {
                    System.out.println("Invalid number entered for die faces — using default 6.");
                    dieFaces = 6;
                }
            }

            try {
                Game game = new Game(p1, p2, winPos, dieFaces, scanner);
                game.start();
            } catch (GameConfigurationException gce) {
                System.err.println("Game configuration error: " + gce.getMessage());
                System.err.println("Please restart and provide valid configuration (win position > 0; die faces >= 2).");
            } catch (Exception ex) {
                System.err.println("Unexpected fatal error starting game: " + ex.getMessage());
                ex.printStackTrace(System.err);
            }

        } catch (Exception e) {
            System.err.println("Fatal error: unable to start input: " + e.getMessage());
            e.printStackTrace(System.err);
        }
    }

    private static String readPlayerName(Scanner scanner, String prompt, String defaultName) {
        System.out.print(prompt);
        String name = scanner.nextLine();
        if (name == null) name = "";
        name = name.trim();
        if (name.isEmpty()) {
            System.out.println("No name entered — using default: " + defaultName);
            return defaultName;
        }
        return name;
    }
}


class GameConfigurationException extends Exception {
    public GameConfigurationException(String message) {
        super(message);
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

class Board {
    private final int winPosition;
    private final List<Square> squares;

    public Board(int winPosition) throws GameConfigurationException {
        if (winPosition <= 0) throw new GameConfigurationException("winPosition must be > 0");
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

    public Die(int faces) throws GameConfigurationException {
        if (faces < 2) throw new GameConfigurationException("Die must have at least 2 faces");
        this.faces = faces;
        this.rand = new Random();
    }

    public int roll() {
        // Defensive: faces should always be >=2 due to validation, but guard anyway
        if (faces <= 0) throw new IllegalStateException("Die faces invalid: " + faces);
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
    private boolean quitRequested = false;

    public Game(String p1Name, String p2Name, int winPos, int dieFaces, Scanner scanner) throws GameConfigurationException {
        if (scanner == null) throw new IllegalArgumentException("Scanner cannot be null");
        this.board = new Board(winPos);               // may throw GameConfigurationException
        this.die = new Die(dieFaces);                 // may throw GameConfigurationException
        this.players = new Player[] { new Player(p1Name), new Player(p2Name) };
        this.scanner = scanner;
    }

    public void start() {
        System.out.println("\nStarting game: first to reach exactly " + board.getWinPosition() + " wins.");
        System.out.println("Tip: type 'q' or 'quit' and press Enter at the roll prompt to exit game early.");
        printPositions();

        while (!quitRequested) {
            Player cur = players[currentPlayerIndex];
            Player other = players[1 - currentPlayerIndex];

            try {
                System.out.println("\n" + cur.getName() + "'s turn. Current position: " + cur.getPosition());
                System.out.print("Press Enter to roll the die (or type 'q' to quit): ");
                String line = scanner.nextLine();
                if (line != null) {
                    String trimmed = line.trim();
                    if (trimmed.equalsIgnoreCase("q") || trimmed.equalsIgnoreCase("quit")) {
                        // Graceful quit
                        quitRequested = true;
                        System.out.println("Quit requested. Exiting game...");
                        break;
                    }
                }

                int roll;
                try {
                    roll = die.roll();
                } catch (RuntimeException re) {
                    // Die roll should not fail in normal conditions; if it does, recover gracefully
                    System.err.println("Error rolling die: " + re.getMessage());
                    System.err.println("Using fallback roll of 1.");
                    roll = 1;
                }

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

            } catch (Exception e) {
                // Catch any per-turn unexpected exception so the game can continue.
                System.err.println("An unexpected error occurred during the turn: " + e.getMessage());
                e.printStackTrace(System.err);
                System.out.println("Turn aborted. Switching to next player.");
            } finally {
                // advance to next player unless quit requested or someone already won
                if (!quitRequested && !isGameWon()) {
                    currentPlayerIndex = 1 - currentPlayerIndex;
                } else {
                    // will exit loop if quitRequested or won
                }
            }
        }

        if (quitRequested) {
            System.out.println("Game ended early by user. Final positions:");
            printPositions();
        }
        System.out.println("Thanks for playing!");
    }

    private boolean isGameWon() {
        for (Player p : players) {
            if (p.getPosition() == board.getWinPosition()) return true;
        }
        return false;
    }

    private void printPositions() {
        System.out.printf("%s: %d | %s: %d%n",
                players[0].getName(), players[0].getPosition(),
                players[1].getName(), players[1].getPosition());
    }
}