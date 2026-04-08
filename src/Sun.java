import javax.swing.*;
import java.awt.*;
import java.net.URL;

public class Sun {
    public int x, y;
    public int size = 60;
    public int targetY;
    private int aliveTimer = 0;
    private Image sunImage;

    public Sun(int x, int y, int targetY) {
        this.x = x;
        this.y = y;
        this.targetY = targetY;
        loadSunImage();
    }

    private void loadSunImage() {
        try {
            URL imageUrl = getClass().getResource("/sun.png");
            if (imageUrl != null) {
                sunImage = new ImageIcon(imageUrl).getImage();
            } else {
                System.err.println("Khong tim thay tep sun.png trong thu muc resources!");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void update() {
        if (y < targetY) {
            y += 2;
        } else {
            aliveTimer++;
        }
    }

    public boolean isExpired() {
        return aliveTimer > 300;
    }

    public void draw(Graphics g) {
        if (sunImage != null) {
            g.drawImage(sunImage, x, y, size, size, null);
        } else {
            g.setColor(new Color(255, 255, 0, 200));
            g.fillOval(x, y, size, size);
            g.setColor(Color.ORANGE);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setStroke(new BasicStroke(2));
            g2d.drawOval(x, y, size, size);
        }
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, size, size);
    }
}