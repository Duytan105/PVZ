import java.awt.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.util.ArrayList;

public class WallPlant extends Plant {
    private BufferedImage[] frames;
    private int currentFrame = 0, animTimer = 0;

    public WallPlant(int x, int y, int row, int col) {
        super(x, y, row, col, 4000);
        try {
            BufferedImage sheet = ImageIO.read(getClass().getResourceAsStream("/wall.png"));
            frames = new BufferedImage[9];
            for (int i = 0; i < 9; i++) frames[i] = sheet.getSubimage(i * (sheet.getWidth()/9), 0, sheet.getWidth()/9, sheet.getHeight());
        } catch (Exception e) {}
    }

    @Override
    public void update(ArrayList<Bullet> bullets) {
        animTimer++;
        if (animTimer >= 8) {
            animTimer = 0;
            double ratio = (double) health / maxHealth;
            if (ratio > 0.66) { if (currentFrame >= 2) currentFrame = 0; else currentFrame++; }
            else if (ratio > 0.33) { if (currentFrame < 3 || currentFrame >= 5) currentFrame = 3; else currentFrame++; }
            else { if (currentFrame < 6 || currentFrame >= 8) currentFrame = 6; else currentFrame++; }
        }
    }

    @Override
    public void draw(Graphics2D g2d) {
        if (frames != null) g2d.drawImage(frames[currentFrame], x, y, 80, 80, null);
        drawHpBar(g2d);
    }
}