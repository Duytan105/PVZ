import java.awt.*;
import java.util.ArrayList;

public class Plant {
    public int x, y, row, col, health, maxHealth;

    public Plant(int x, int y, int row, int col, int health) {
        this.x = x; this.y = y;
        this.row = row; this.col = col;
        this.health = health;
        this.maxHealth = health;
    }

    public void update(ArrayList<Bullet> bullets) {}
    public void draw(Graphics2D g2d) {}

    public void drawHpBar(Graphics2D g2d) {
        if (health < maxHealth && health > 0) {
            g2d.setColor(Color.RED); g2d.fillRect(x + 10, y - 10, 60, 6);
            g2d.setColor(Color.GREEN);
            int w = (int) (60.0 * ((double) health / maxHealth));
            g2d.fillRect(x + 10, y - 10, w, 6);
            g2d.setColor(Color.BLACK); g2d.drawRect(x + 10, y - 10, 60, 6);
        }
    }

    public void takeDamage(int d) { this.health -= d; }
    public boolean isDead() { return health <= 0; }

    public boolean blocksZombie() { return true; }
}