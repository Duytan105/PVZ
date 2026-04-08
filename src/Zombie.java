import java.awt.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.util.ArrayList;

public class Zombie {
    public int x, y, row;

    private int health = 120;
    private int speed = 1;
    private int damage = 2;

    private boolean alive = true;
    private boolean dying = false;
    private boolean dead = false;

    private enum State { WALK, ATTACK, DIE, DEAD }
    private State state = State.WALK;

    //Sprite sheets config
    private static final int WALK_FRAME_W = 42;
    private static final int WALK_FRAME_H = 54;
    private static final int WALK_FRAMES = 7;

    private static final int ATTACK_FRAME_W = 37;
    private static final int ATTACK_FRAME_H = 51;
    private static final int ATTACK_FRAMES = 7;

    private static final int DIE_FRAME_W = 44;
    private static final int DIE_FRAME_H = 34;
    private static final int DIE_FRAMES = 9;

    //Render scale
    private static final int DRAW_WALK_W = 84;
    private static final int DRAW_WALK_H = 108;
    private static final int DRAW_ATTACK_W = 84;
    private static final int DRAW_ATTACK_H = 108;
    private static final int DRAW_DIE_W = 88;
    private static final int DRAW_DIE_H = 68;

    private BufferedImage[] walkFrames;
    private BufferedImage[] attackFrames;
    private BufferedImage[] dieFrames;

    private int frameIndex = 0;
    private int animTick = 0;
    private int animSpeed = 6;

    private int maxHealth = 120;

    public Zombie(int x, int y, int row) {
        this(x, y, row, 120, 1, 2); // default stats
    }

    public Zombie(int x, int y, int row, int hp, int spd, int dmg) {
        this.x = x;
        this.y = y;
        this.row = row;
        this.health = hp;
        this.maxHealth = hp;
        this.speed = spd;
        this.damage = dmg;
        loadAnimations();
    }

    private void loadAnimations() {
        walkFrames = loadStrip("/walk.png", WALK_FRAME_W, WALK_FRAME_H, WALK_FRAMES);
        attackFrames = loadStrip("/attack.png", ATTACK_FRAME_W, ATTACK_FRAME_H, ATTACK_FRAMES);
        dieFrames = loadStrip("/die.png", DIE_FRAME_W, DIE_FRAME_H, DIE_FRAMES);

        if (walkFrames == null) walkFrames = new BufferedImage[0];
        if (attackFrames == null) attackFrames = new BufferedImage[0];
        if (dieFrames == null) dieFrames = new BufferedImage[0];
    }


    private BufferedImage[] loadStrip(String resourcePath, int fw, int fh, int frameCount) {
        try {
            BufferedImage sheet = ImageIO.read(getClass().getResourceAsStream(resourcePath));
            if (sheet == null) {
                System.out.println("Không tìm thấy: " + resourcePath);
                return null;
            }

            BufferedImage[] frames = new BufferedImage[frameCount];
            for (int i = 0; i < frameCount; i++) {
                int sx = i * fw;
                int sy = 0;
                if (sx + fw <= sheet.getWidth() && sy + fh <= sheet.getHeight()) {
                    frames[i] = sheet.getSubimage(sx, sy, fw, fh);
                } else {
                    frames[i] = null;
                }
            }
            return frames;
        } catch (Exception e) {
            System.out.println("Lỗi load " + resourcePath + ": " + e.getMessage());
            return null;
        }
    }

    public void update(ArrayList<Plant> plants) {
        if (!alive || dead) return;

        if (health <= 0 && !dying) {
            dying = true;
            state = State.DIE;
            frameIndex = 0;
            animTick = 0;
        }

        if (state == State.DIE) {
            playDieAnimation();
            return;
        }


        Plant target = null;
        for (Plant p : plants) {
            if (p.row == this.row && Math.abs(p.x - this.x) < 45 && p.blocksZombie()) {
                target = p;
                break;
            }
        }

        if (target != null) {
            state = State.ATTACK;
            target.takeDamage(damage);
        } else {
            state = State.WALK;
            x -= speed;
        }

        updateLoopAnimation();
    }

    private void updateLoopAnimation() {
        animTick++;
        if (animTick >= animSpeed) {
            animTick = 0;
            BufferedImage[] arr = getCurrentFrames();
            if (arr.length > 0) {
                frameIndex = (frameIndex + 1) % arr.length;
            } else {
                frameIndex = 0;
            }
        }
    }

    private void playDieAnimation() {
        animTick++;
        if (animTick >= 7) {
            animTick = 0;
            if (frameIndex < dieFrames.length - 1) {
                frameIndex++;
            } else {
                state = State.DEAD;
                dead = true;
                alive = false;
            }
        }
    }

    private BufferedImage[] getCurrentFrames() {
        switch (state) {
            case ATTACK: return attackFrames;
            case DIE:    return dieFrames;
            case WALK:
            default:     return walkFrames;
        }
    }

    public void draw(Graphics2D g2d) {
        if (!alive) return;

        BufferedImage[] frames = getCurrentFrames();
        BufferedImage frame = null;
        if (frames.length > 0 && frameIndex >= 0 && frameIndex < frames.length) {
            frame = frames[frameIndex];
        }

        if (frame == null) {
            g2d.setColor(Color.GRAY);
            g2d.fillRect(x, y, 60, 90);
            drawHealth(g2d, x, y);
            return;
        }

        int drawW, drawH, drawX, drawY;

        if (state == State.DIE) {
            drawW = DRAW_DIE_W;
            drawH = DRAW_DIE_H;
            drawX = x - 4;
            drawY = y + 34;
        } else if (state == State.ATTACK) {
            drawW = DRAW_ATTACK_W;
            drawH = DRAW_ATTACK_H;
            drawX = x - 10;
            drawY = y - 8;
        } else {
            drawW = DRAW_WALK_W;
            drawH = DRAW_WALK_H;
            drawX = x - 10;
            drawY = y - 10;
        }

        g2d.drawImage(frame, drawX, drawY, drawW, drawH, null);

        if (state != State.DIE) {
            drawHealth(g2d, x, y);
        }
    }

    private void drawHealth(Graphics2D g2d, int px, int py) {
        g2d.setColor(Color.RED);
        g2d.fillRect(px + 10, py - 10, 40, 5);
        g2d.setColor(Color.GREEN);
        int hpw = (int) (40 * Math.max(0, health) / (double) maxHealth);
        g2d.fillRect(px + 10, py - 10, hpw, 5);
    }

    public void takeDamage(int d) {
        if (dead) return;
        health -= d;
        if (health <= 0) {
            health = 0;
            if (!dying) {
                dying = true;
                state = State.DIE;
                frameIndex = 0;
                animTick = 0;
            }
        }
    }

    public boolean isAlive() {
        return alive && !dead;
    }
}