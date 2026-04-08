import java.awt.*;

public class Bullet {
    public int x, y, damage;
    public int speed = 7;

    public Bullet(int x, int y, int damage) {
        this.x = x; this.y = y;
        this.damage = damage;
    }

    public void update() { x += speed; }
    public void draw(Graphics g) {
        g.setColor(Color.YELLOW); g.fillOval(x, y, 15, 15);
    }
    public boolean isOut() { return x > 1000; }
}