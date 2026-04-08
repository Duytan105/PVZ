import javax.swing.JFrame;

public class GameLauncher {

    public static void main(String[] args) {
        JFrame window = new JFrame("Plants vs Zombies - Simple");

        Main gamePanel = new Main();
        window.add(gamePanel);

        window.setSize(1000, 600);
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.setLocationRelativeTo(null);
        window.setResizable(false);
        window.setVisible(true);
    }}