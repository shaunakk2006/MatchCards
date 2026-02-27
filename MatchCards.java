import java.awt.*;
import java.util.ArrayList;
import java.util.Collections;
import javax.swing.*;
import java.io.File;

public class MatchCards {
    //I used the KennyYip base code and images, then I added the two-player functionality, and picking a random card from the deck.
    //Inner class representing a card
    class Card {
        String name;      //Card identifier, e.g., "A-C" for Ace of Clubs
        ImageIcon icon;   //Card image

        Card(String name, ImageIcon icon) {
            this.name = name;
            this.icon = icon;
        }
    }

    //Standard card suits and ranks
    String[] suits = {"C", "D", "H", "S"};
    String[] ranks = {"A","2","3","4","5","6","7","8","9","10","J","Q","K"};

    //Board layout and card size
    int rows = 4;
    int cols = 5;
    int cardWidth = 90;
    int cardHeight = 128;

    //Card and button storage
    ArrayList<Card> cardSet;
    ArrayList<JButton> buttons;

    //GUI components
    JFrame frame = new JFrame("Memory Match - Two Player");
    JLabel turnLabel = new JLabel("Player 1's Turn", JLabel.CENTER);
    JLabel scoreLabel = new JLabel("P1: 0  |  P2: 0", JLabel.CENTER);
    JButton restartButton = new JButton("Restart Game");

    //Card back and game state
    ImageIcon backIcon;
    JButton firstCard = null;
    JButton secondCard = null;
    boolean gameReady = false;

    //Player state
    int playerTurn = 1; // 1 = Player 1, 2 = Player 2
    int player1Score = 0;
    int player2Score = 0;

    Timer timer;

    //Constructor: sets up the game
    public MatchCards() {
        System.out.println("Working Directory: " + System.getProperty("user.dir"));

        setupCards();   //Load images
        shuffleCards(); //Shuffle cards

        //Setup frame
        frame.setLayout(new BorderLayout());
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        //Turn and score labels at top
        turnLabel.setFont(new Font("Arial", Font.BOLD, 18));
        scoreLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        JPanel topPanel = new JPanel(new GridLayout(2,1));
        topPanel.add(turnLabel);
        topPanel.add(scoreLabel);
        frame.add(topPanel, BorderLayout.NORTH);

        //Board panel for card buttons
        JPanel boardPanel = new JPanel(new GridLayout(rows, cols));
        buttons = new ArrayList<>();

        for (int i = 0; i < cardSet.size(); i++) {
            JButton btn = new JButton();
            btn.setPreferredSize(new Dimension(cardWidth, cardHeight));
            btn.setFocusable(false);
            btn.setIcon(backIcon); //start face-down
            int index = i; //for lambda capture
            btn.addActionListener(e -> handleClick(btn, index));
            buttons.add(btn);
            boardPanel.add(btn);
        }
        frame.add(boardPanel, BorderLayout.CENTER);

        //Restart button at bottom
        restartButton.setEnabled(false);
        restartButton.addActionListener(e -> restartGame());
        frame.add(restartButton, BorderLayout.SOUTH);

        //Timer to flip back mismatched cards
        timer = new Timer(1500, e -> hideCards());
        timer.setRepeats(false);

        //Show the frame
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setResizable(false);
        frame.setVisible(true);

        gameReady = true; //game ready for first click
    }

    //Load card images
    void setupCards() {
        cardSet = new ArrayList<>();
        ArrayList<Card> fullDeck = new ArrayList<>();
        String basePath = "C:\\Users\\shaun\\OneDrive\\Desktop\\CodingProjects\\Java\\Concentration\\img\\";

        //Load all card images
        for (String suit : suits) {
            for (String rank : ranks) {
                String cardName = rank + "-" + suit;
                String path = basePath + cardName + ".png";
                File file = new File(path);
                if (!file.exists()) {
                    System.out.println("Missing image: " + path);
                    continue;
                }
                Image img = new ImageIcon(path).getImage();
                Image scaled = img.getScaledInstance(cardWidth, cardHeight, Image.SCALE_SMOOTH);
                ImageIcon icon = new ImageIcon(scaled);
                fullDeck.add(new Card(cardName, icon));
            }
        }

        if (fullDeck.size() < 10) {
            System.out.println("Warning: less than 10 card images found. Game may not work properly.");
        }

        //Pick 10 random cards and duplicate for pairs
        Collections.shuffle(fullDeck);
        for (int i = 0; i < 10; i++) {
            cardSet.add(fullDeck.get(i));
        }
        cardSet.addAll(new ArrayList<>(cardSet));

        //Load back image
        String backPath = basePath + "BACK.png";
        File backFile = new File(backPath);
        if (!backFile.exists()) {
            System.out.println("Missing back image: " + backPath);
            JOptionPane.showMessageDialog(null, "Missing BACK.png image in img folder!");
            System.exit(1);
        }
        Image backImg = new ImageIcon(backPath).getImage();
        Image scaledBack = backImg.getScaledInstance(cardWidth, cardHeight, Image.SCALE_SMOOTH);
        backIcon = new ImageIcon(scaledBack);
    }

    //Shuffle cards for random layout
    void shuffleCards() {
        Collections.shuffle(cardSet);
    }

    //Handle user clicking a card
    void handleClick(JButton btn, int index) {
        if (!gameReady) return;            //ignore clicks if not ready
        if (btn.getIcon() != backIcon) return; //ignore already revealed cards

        btn.setIcon(cardSet.get(index).icon); //reveal card

        if (firstCard == null) { //first card clicked
            firstCard = btn;
        } else if (secondCard == null) { //second card clicked
            secondCard = btn;
            String name1 = cardSet.get(buttons.indexOf(firstCard)).name;
            String name2 = cardSet.get(index).name;

            if (!name1.equals(name2)) { //not a match
                gameReady = false;       //block further clicks
                timer.restart();         //flip back after 1.5s
                //Switch turn to other player
                playerTurn = (playerTurn == 1) ? 2 : 1;
                turnLabel.setText("Player " + playerTurn + "'s Turn");
            } else { //match found
                if (playerTurn == 1) player1Score++;
                else player2Score++;
                scoreLabel.setText("P1: " + player1Score + "  |  P2: " + player2Score);
                firstCard = null;
                secondCard = null;

                //Check for game end
                if (allCardsMatched()) {
                    String winner;
                    if (player1Score > player2Score) winner = "Player 1 wins!";
                    else if (player2Score > player1Score) winner = "Player 2 wins!";
                    else winner = "It's a tie!";
                    JOptionPane.showMessageDialog(frame, winner);
                    restartButton.setEnabled(true);
                }
            }
        }
    }

    //Flip back mismatched cards
    void hideCards() {
        if (firstCard != null && secondCard != null) {
            firstCard.setIcon(backIcon);
            secondCard.setIcon(backIcon);
            firstCard = null;
            secondCard = null;
        }
        gameReady = true;
    }

    //Check if all pairs have been matched
    boolean allCardsMatched() {
        for (JButton btn : buttons) {
            if (btn.getIcon() == backIcon) return false;
        }
        return true;
    }

    //Restart the game
    void restartGame() {
        gameReady = false;
        playerTurn = 1;
        player1Score = 0;
        player2Score = 0;
        turnLabel.setText("Player 1's Turn");
        scoreLabel.setText("P1: 0  |  P2: 0");
        firstCard = null;
        secondCard = null;

        setupCards();
        shuffleCards();

        for (JButton btn : buttons) {
            btn.setIcon(backIcon);
        }

        gameReady = true;
        restartButton.setEnabled(false);
    }

    //Main method: run the GUI safely on Swing thread
    public static void main(String[] args) {
        SwingUtilities.invokeLater(MatchCards::new);
    }
}