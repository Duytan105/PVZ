
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;


public class Animation {
    private BufferedImage[] frames;
    private int currentFrame;
    private long lastTime, timer;
    private int speed;
    private boolean isLooping;
    private boolean isFinished;


    public Animation(String path, int totalFrame, int speed, int row, int startX, int startY, int frameW, int frameH, boolean isLoop) {
        this.speed = speed;
        this.isLooping = isLoop;
        this.currentFrame = 0;
        this.timer = 0;
        this.isFinished = false;
        LAS(path, totalFrame, row, startX, startY, frameW, frameH);
        this.lastTime = System.currentTimeMillis();
    }


    private void LAS(String path, int totalFrame, int row, int startX, int startY, int frameW, int frameH) {
        try {
            BufferedImage sheet = ImageIO.read(new File(path));
            frames = new BufferedImage[totalFrame];


            for (int i = 0; i < totalFrame; i++) {
                int x = startX + (i * frameW);
                int y = startY + (row * frameH);

                frames[i] = sheet.getSubimage(x, y, frameW, frameH);
            }
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }


    public void update() {
        if (frames == null || isFinished) return;


        timer += System.currentTimeMillis() - lastTime;
        lastTime = System.currentTimeMillis();


        if (timer > speed) {
            if (isLooping) {
                currentFrame = (currentFrame + 1) % frames.length;
            } else {
                currentFrame++;
                if (currentFrame >= frames.length) {
                    currentFrame = frames.length - 1;
                    isFinished = true;
                }
            }
            timer = 0;
        }
    }


    public void reset() {
        this.currentFrame = 0;
        this.timer = 0;
        this.isFinished = false;
        this.lastTime = System.currentTimeMillis();
    }


    public BufferedImage getCurrentFrame() {
        return (frames != null) ? frames[currentFrame] : null;
    }


    public boolean isFinished(){
        return isFinished;
    }
}