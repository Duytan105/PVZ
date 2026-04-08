import java.awt.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.util.ArrayList;

public class Spikeweed extends Plant {
    private BufferedImage[] sleepFrames;
    private BufferedImage[] attackFrames;
    private int damage = 2;
    private int currentFrame = 0;
    private int animTimer = 0;
    private boolean isAttacking = false;

    public Spikeweed(int x, int y, int row, int col) {
        super(x, y, row, col, 300);
        loadAnimations();
    }

    private void loadAnimations() {
        try {
            BufferedImage sleepSheet = ImageIO.read(getClass().getResourceAsStream("/sleepGai.png"));
            BufferedImage attackSheet = ImageIO.read(getClass().getResourceAsStream("/attackGai.png"));

            int sCount = 2;
            int sW = sleepSheet.getWidth() / sCount;
            int sH = sleepSheet.getHeight();
            sleepFrames = new BufferedImage[sCount];
            for (int i = 0; i < sCount; i++) {
                sleepFrames[i] = sleepSheet.getSubimage(i * sW, 0, sW, sH);
            }

            int aCount = 2;
            int aW = attackSheet.getWidth() / aCount;
            int aH = attackSheet.getHeight();
            attackFrames = new BufferedImage[aCount];
            for (int i = 0; i < aCount; i++) {
                attackFrames[i] = attackSheet.getSubimage(i * aW, 0, aW, aH);
            }
        } catch (Exception e) {
            System.out.println("Lỗi load ảnh Spikeweed: " + e.getMessage());
        }
    }

    @Override
    public void update(ArrayList<Bullet> bullets) {
        animTimer++;
        if (animTimer >= 6) {
            animTimer = 0;
            currentFrame++;

            if (isAttacking) {
                if (attackFrames != null && currentFrame >= attackFrames.length) {
                    isAttacking = false;
                    currentFrame = 0;
                }
            } else {
                if (sleepFrames != null && currentFrame >= sleepFrames.length) {
                    currentFrame = 0;
                }
            }
        }
    }



    @Override
    public void draw(Graphics2D g2d) {
        if (isDead()) return;

        BufferedImage[] currentSet = isAttacking ? attackFrames : sleepFrames;
        if (currentSet != null && currentFrame < currentSet.length) {
            g2d.drawImage(currentSet[currentFrame], x, y + 20, 80, 60, null);
        }
}
    @Override
    public boolean blocksZombie() { return false; }

    public void triggerAttack(Zombie z) {
        z.takeDamage(damage);
        if (!isAttacking) {
            isAttacking = true;
            currentFrame = 0;
        }
    }
}