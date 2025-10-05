import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.net.URL;
import java.util.Random;

public class RockPaperScissorsFrame extends JFrame {
    private JTextArea resultsArea;
    private JTextField playerWinsField, computerWinsField, tiesField;
    private int playerWins = 0, computerWins = 0, ties = 0;
    private int rockCount = 0, paperCount = 0, scissorsCount = 0;
    private String lastPlayerMove = "";
    private final Random random = new Random();
    private final Cheat cheat = new Cheat();
    private final RandomStrategy randomStrategy = new RandomStrategy();
    private boolean exploding = false;

    public RockPaperScissorsFrame() {
        super("Rock Paper Scissors Game");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(600, 400);
        setLayout(new BorderLayout());

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                triggerExit();
            }
        });

        JPanel buttonPanel = new JPanel();
        buttonPanel.setBorder(BorderFactory.createTitledBorder("Choose Your Move"));

        JButton rockBtn = new JButton("👊");
        JButton paperBtn = new JButton("✋");
        JButton scissorsBtn = new JButton("✌");
        JButton quitBtn = new JButton("Quit 💣");

        Font emojiFont = new Font("Segoe UI Emoji", Font.PLAIN, 32);
        rockBtn.setFont(emojiFont);
        paperBtn.setFont(emojiFont);
        scissorsBtn.setFont(emojiFont);
        quitBtn.setFont(new Font("Segoe UI", Font.BOLD, 16));

        buttonPanel.add(rockBtn);
        buttonPanel.add(paperBtn);
        buttonPanel.add(scissorsBtn);
        buttonPanel.add(quitBtn);

        add(buttonPanel, BorderLayout.NORTH);

        JPanel statsPanel = new JPanel(new GridLayout(3, 2));
        statsPanel.setBorder(BorderFactory.createTitledBorder("Stats"));
        statsPanel.setFont(emojiFont);

        statsPanel.add(new JLabel("Player Wins:"));
        playerWinsField = new JTextField("0");
        playerWinsField.setEditable(false);
        statsPanel.add(playerWinsField);

        statsPanel.add(new JLabel("Computer Wins:"));
        computerWinsField = new JTextField("0");
        computerWinsField.setEditable(false);
        statsPanel.add(computerWinsField);

        statsPanel.add(new JLabel("Ties:"));
        tiesField = new JTextField("0");
        tiesField.setEditable(false);
        statsPanel.add(tiesField);

        add(statsPanel, BorderLayout.SOUTH);

        resultsArea = new JTextArea();
        resultsArea.setEditable(false);
        resultsArea.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 18));
        add(new JScrollPane(resultsArea), BorderLayout.CENTER);

        ActionListener listener = e -> playGame(e.getActionCommand());
        rockBtn.setActionCommand("R");
        paperBtn.setActionCommand("P");
        scissorsBtn.setActionCommand("S");
        rockBtn.addActionListener(listener);
        paperBtn.addActionListener(listener);
        scissorsBtn.addActionListener(listener);

        quitBtn.addActionListener(e -> triggerExit());
    }

    private void triggerExit() {
        if (exploding)
            return;
        exploding = true;
        explodeAndQuit(loadIcon("BOOM.gif"), 800);
    }

    private ImageIcon loadIcon(String name) {
        URL u = getClass().getResource("/" + name);
        if (u != null)
            return new ImageIcon(u);
        File f = new File(name);
        if (f.exists())
            return new ImageIcon(name);
        return null;
    }

    private void explodeAndQuit(ImageIcon icon, int delayMs) {
        getContentPane().removeAll();
        getContentPane().setBackground(Color.BLACK);
        JLabel boom = new JLabel("", JLabel.CENTER);
        if (icon != null)
            boom.setIcon(icon);
        else
            boom.setText("BOOM!");
        add(boom, BorderLayout.CENTER);
        revalidate();
        repaint();
        Timer t = new Timer(delayMs, e -> System.exit(0));
        t.setRepeats(false);
        t.start();
    }

    private void playGame(String playerMove) {
        recordPlayerMove(playerMove);
        Strategy strategy = chooseStrategy();
        String computerMove = strategy.getMove(playerMove);
        String result = getResult(playerMove, computerMove);
        updateStats(result);
        String playerEmoji = moveToEmoji(playerMove);
        String compEmoji = moveToEmoji(computerMove);
        resultsArea.append("You: " + playerEmoji + " | Computer: " + compEmoji + " → " + result
                + " (" + strategy.getClass().getSimpleName() + ")\n");
        lastPlayerMove = playerMove;
    }

    private Strategy chooseStrategy() {
        int chance = random.nextInt(100) + 1;
        if (chance <= 10)
            return cheat;
        else if (chance <= 30)
            return new LeastUsed();
        else if (chance <= 50)
            return new MostUsed();
        else if (chance <= 70)
            return new LastUsed();
        else
            return randomStrategy;
    }

    private String getResult(String player, String comp) {
        if (player.equals(comp)) {
            ties++;
            return "Tie!";
        }
        return switch (player + comp) {
            case "RS", "PR", "SP" -> {
                playerWins++;
                yield "Player Wins!";
            }
            case "SR", "RP", "PS" -> {
                computerWins++;
                yield "Computer Wins!";
            }
            default -> "Error";
        };
    }

    private void recordPlayerMove(String move) {
        switch (move) {
            case "R" -> rockCount++;
            case "P" -> paperCount++;
            case "S" -> scissorsCount++;
        }
    }

    private void updateStats(String result) {
        playerWinsField.setText(String.valueOf(playerWins));
        computerWinsField.setText(String.valueOf(computerWins));
        tiesField.setText(String.valueOf(ties));
    }

    private String moveToEmoji(String move) {
        return switch (move) {
            case "R" -> "👊";
            case "P" -> "✋";
            case "S" -> "✌";
            default -> "❓";
        };
    }

    private class LeastUsed implements Strategy {
        @Override
        public String getMove(String playerMove) {
            int min = Math.min(rockCount, Math.min(paperCount, scissorsCount));
            if (min == rockCount)
                return "P";
            if (min == paperCount)
                return "S";
            return "R";
        }
    }

    private class MostUsed implements Strategy {
        @Override
        public String getMove(String playerMove) {
            int max = Math.max(rockCount, Math.max(paperCount, scissorsCount));
            if (max == rockCount)
                return "P";
            if (max == paperCount)
                return "S";
            return "R";
        }
    }

    private class LastUsed implements Strategy {
        @Override
        public String getMove(String playerMove) {
            if (lastPlayerMove.isEmpty())
                return randomStrategy.getMove(playerMove);
            return switch (lastPlayerMove) {
                case "R" -> "P";
                case "P" -> "S";
                case "S" -> "R";
                default -> randomStrategy.getMove(playerMove);
            };
        }
    }
}
