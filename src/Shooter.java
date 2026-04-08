import java.awt.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.util.ArrayList;

public class Shooter extends Plant {
    private BufferedImage[] sleepFrames, attackFrames;
    private int currentFrame = 0, animTimer = 0, shootTimer = 0;
    private boolean isAttacking = false;
    private boolean hasTarget = false;

    public Shooter(int x, int y, int row, int col) {
        super(x, y, row, col, 300);
        loadAnimations();
    }

    public void setHasTarget(boolean hasTarget) {
        this.hasTarget = hasTarget;
    }

    private void loadAnimations() {
        try {
            BufferedImage sSheet = ImageIO.read(getClass().getResourceAsStream("/sleepShoot.png"));
            sleepFrames = new BufferedImage[8];
            for (int i = 0; i < 8; i++) sleepFrames[i] = sSheet.getSubimage(i * (sSheet.getWidth()/8), 0, sSheet.getWidth()/8, sSheet.getHeight());

            BufferedImage aSheet = ImageIO.read(getClass().getResourceAsStream("/AttackShoot.png"));
            attackFrames = new BufferedImage[9];
            for (int i = 0; i < 9; i++) attackFrames[i] = aSheet.getSubimage(i * (aSheet.getWidth()/9), 0, aSheet.getWidth()/9, aSheet.getHeight());
        } catch (Exception e) { System.out.println("Lỗi ảnh Shooter"); }
    }

    @Override
    public void update(ArrayList<Bullet> bullets) {
        if (isDead()) return;
        animTimer++;
        if (animTimer >= 6) {
            animTimer = 0; currentFrame++;
            if (isAttacking) {
                if (currentFrame >= 9) { currentFrame = 0; isAttacking = false; }
            } else {
                if (currentFrame >= 8) currentFrame = 0;
            }
        }

        if (hasTarget) {
            shootTimer++;
            if (shootTimer >= 60) {
                isAttacking = true; currentFrame = 0;
                if (bullets != null) bullets.add(new Bullet(x + 50, y + 20, 20));
                shootTimer = 0;
            }
        } else {
            shootTimer = 0;
        }
    }

    @Override
    public void draw(Graphics2D g2d) {
        if (isDead()) return;
        BufferedImage[] cur = isAttacking ? attackFrames : sleepFrames;
        if (cur != null && currentFrame < cur.length) g2d.drawImage(cur[currentFrame], x, y, 80, 80, null);
        drawHpBar(g2d);
    }
}