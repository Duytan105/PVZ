import java.awt.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.util.ArrayList;

public class SunFlower extends Plant {
    private BufferedImage[] idleFrames;
    private BufferedImage[] produceFrames;
    private int currentFrame = 0;
    private int animTimer = 0;
    private boolean isProducing = false;
    private int sunTimer = 0;

    public SunFlower(int x, int y, int row, int col) {
        super(x, y, row, col, 300);
        loadAnimations();
    }

    private void loadAnimations() {
        try {

            BufferedImage idleSheet = ImageIO.read(getClass().getResourceAsStream("/hoaim.png"));
            BufferedImage produceSheet = ImageIO.read(getClass().getResourceAsStream("/hoade.png"));


            int idleCount = 5;
            int idleW = idleSheet.getWidth() / idleCount;
            int idleH = idleSheet.getHeight();
            idleFrames = new BufferedImage[idleCount];
            for (int i = 0; i < idleCount; i++) {
                idleFrames[i] = idleSheet.getSubimage(i * idleW, 0, idleW, idleH);
            }


            int produceCount = 9;
            int produceW = produceSheet.getWidth() / produceCount;
            int produceH = produceSheet.getHeight();
            produceFrames = new BufferedImage[produceCount];
            for (int i = 0; i < produceCount; i++) {
                produceFrames[i] = produceSheet.getSubimage(i * produceW, 0, produceW, produceH);
            }

        } catch (Exception e) {
            System.out.println("Lỗi load ảnh! Check lại tên file hoaim.png và hoade.png");
        }
    }

    @Override
    public void update(ArrayList<Bullet> bullets) {
        animTimer++;
        if (animTimer >= 6) {
            animTimer = 0;
            currentFrame++;

            if (isProducing) {
                if (produceFrames != null && currentFrame >= produceFrames.length) {
                    isProducing = false;
                    currentFrame = 0;
                }
            } else {
                if (idleFrames != null && currentFrame >= idleFrames.length) {
                    currentFrame = 0;
                }
            }
        }

        sunTimer++;
        if (sunTimer >= 400 && !isProducing) {
            isProducing = true;
            currentFrame = 0;
            sunTimer = 0;
        }
    }

    public boolean canProduceSun() {
        if (produceFrames == null) return false;
        return isProducing && currentFrame == produceFrames.length - 1 && animTimer == 0;
    }

    @Override
    public void draw(Graphics2D g2d) {
        BufferedImage[] currentSet = isProducing ? produceFrames : idleFrames;
        if (currentSet != null && currentFrame < currentSet.length) {
            g2d.drawImage(currentSet[currentFrame], x, y, 80, 80, null);
        }
        drawHpBar(g2d);
    }
}