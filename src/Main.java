import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import javax.swing.Timer;

public class Main extends JPanel {

  /* GameState */
  private int gameState = 0;
  private boolean gameOver = false;
  private boolean gameWin  = false;

  /* WaveTime */
  private static final int GAME_DURATION  = 9000;
  private int gameTick = 0;
  private int currentWave = 0;

  private static final int[][] WAVES = {
    // {startTick, interval, hp,  speed, damage, count}
    {    0, 250, 100, 1, 2, 1 },
    { 1500, 200, 200, 1, 2, 1 },
    { 3000, 140, 300, 1, 3, 1 },
    { 5000,  90, 420, 2, 4, 2 },
    { 7000,  60, 600, 2, 5, 3 },
  };


  private int waveBannerTimer = 0;
  private static final int WAVE_BANNER_DURATION = 120;

  /* Muzik */
  private final AudioManager audio = new AudioManager();

  /* ================= OBJECT LIST ================= */
  private ArrayList<Plant> plants = new ArrayList<>();
  private ArrayList<Zombie> zombies = new ArrayList<>();
  private ArrayList<Bullet> bullets = new ArrayList<>();
  private ArrayList<Sun> suns = new ArrayList<>();

  /* ================= GAME DATA ================= */
  private String selectedPlant = "NONE";
  public static int sunMoney = 200;
  private int sunSpawnTimer = 0;
  private int zombieSpawnTimer = 0;

  /* ================= GRID CONFIG ================= */
  private static final int GRID_X = 80;
  private static final int GRID_Y = 160;
  private static final int CELL_W = 100;
  private static final int CELL_H = 100;
  private static final int GRID_COLS = 9;
  private static final int GRID_ROWS = 5;

  /* ================= CARD UI ================= */
  private static final int CARD_START_X = 240;
  private static final int CARD_GAP = 90;

  /* ================= IMAGES ================= */
  private Image imgMenuBg;
  private Image imgSunCard, imgPeaCard, imgWallCard, imgSpikeCard;
  private Image imgLawnBg;

  /* ================= MENU UI ================= */
  private Rectangle btnStart = new Rectangle(370, 190, 260, 70);
  private Rectangle btnSound = new Rectangle(370, 280, 260, 70);
  private Rectangle btnGuide = new Rectangle(370, 370, 260, 70);
  private boolean soundOn = true;

  private long lastShootSoundTime = 0;

  public Main() {
    loadResources();

    audio.setSoundOn(soundOn);
    audio.playBackgroundLoop("/1.wav");

    new Timer(20, e -> {
      if (gameState == 1 && !gameOver) {
        updateGame();
      }
      repaint();
    }).start();

    addMouseListener(new MouseAdapter() {
      @Override
      public void mousePressed(MouseEvent e) {
        int mx = e.getX();
        int my = e.getY();

        if (gameState == 0) {
          if (btnStart.contains(mx, my)) {
            gameState = 1;
            if (soundOn) audio.playBackgroundLoop("/2.wav");
          } else if (btnSound.contains(mx, my)) {
            soundOn = !soundOn;
            audio.setSoundOn(soundOn);
            if (soundOn) {
              if (gameState == 0) audio.playBackgroundLoop("/1.wav");
              else audio.playBackgroundLoop("/2.wav");
            } else {
              audio.stopBackground();
            }
          } else if (btnGuide.contains(mx, my)) {
            JOptionPane.showMessageDialog(Main.this,
                "MỤC LỤC / HƯỚNG DẪN\n\n" +
                "- Chọn thẻ cây ở thanh trên\n" +
                "- Click vào ô đất để trồng\n" +
                "- Thu thập mặt trời để có tài nguyên\n" +
                "- Đừng để zombie đi tới nhà!",
                "Hướng dẫn",
                JOptionPane.INFORMATION_MESSAGE);
          }
          return;
        }

        if (gameOver) {
          resetGame();
          return;
        }

        if (my >= 110) {
          Iterator<Sun> it = suns.iterator();
          while (it.hasNext()) {
            Sun s = it.next();
            if (new Rectangle(s.x, s.y, s.size, s.size).contains(mx, my)) {
              sunMoney += 25;
              it.remove();
              return;
            }
          }
        }

        if (my < 110) {
          if (mx >= CARD_START_X && mx <= CARD_START_X + 70) selectedPlant = "SUNFLOWER";
          else if (mx >= CARD_START_X + CARD_GAP && mx <= CARD_START_X + CARD_GAP + 70) selectedPlant = "SHOOTER";
          else if (mx >= CARD_START_X + CARD_GAP * 2 && mx <= CARD_START_X + CARD_GAP * 2 + 70) selectedPlant = "WALLNUT";
          else if (mx >= CARD_START_X + CARD_GAP * 3 && mx <= CARD_START_X + CARD_GAP * 3 + 70) selectedPlant = "SPIKEWEED";
        } else if (my >= GRID_Y) {
          int col = (mx - GRID_X) / CELL_W;
          int row = (my - GRID_Y) / CELL_H;
          if (mx >= GRID_X && row >= 0 && row < GRID_ROWS && col >= 0 && col < GRID_COLS) {
            placePlant(GRID_X + col * CELL_W + 10, GRID_Y + row * CELL_H + 10, row, col);
          }
        }
      }
    });
  }

  private void loadResources() {
    try {
      imgMenuBg = new ImageIcon(getClass().getResource("/glass_background.png")).getImage();
      imgSunCard = new ImageIcon(getClass().getResource("/card_sunflower.png")).getImage();
      imgPeaCard = new ImageIcon(getClass().getResource("/card_peashooter.png")).getImage();
      imgWallCard = new ImageIcon(getClass().getResource("/card_wallnut.png")).getImage();
      imgSpikeCard = new ImageIcon(getClass().getResource("/card_spikeweed.png")).getImage();

      try { imgLawnBg = new ImageIcon(getClass().getResource("/lawn_bg.png")).getImage(); }
      catch (Exception ignored) { imgLawnBg = null; }

    } catch (Exception e) {
      System.out.println("Thiếu ảnh resources: " + e.getMessage());
    }
  }

  private void placePlant(int px, int py, int r, int c) {
    for (Plant p : plants) if (p.row == r && p.col == c) return;

    boolean placed = false;
    switch (selectedPlant) {
      case "SUNFLOWER":
        if (sunMoney >= 50)  { plants.add(new SunFlower(px, py, r, c)); sunMoney -= 50;  placed = true; }
        break;
      case "SHOOTER":
        if (sunMoney >= 100) { plants.add(new Shooter(px, py, r, c));   sunMoney -= 100; placed = true; }
        break;
      case "WALLNUT":
        if (sunMoney >= 50)  { plants.add(new WallPlant(px, py, r, c)); sunMoney -= 50;  placed = true; }
        break;
      case "SPIKEWEED":
        if (sunMoney >= 100) { plants.add(new Spikeweed(px, py, r, c)); sunMoney -= 100; placed = true; }
        break;
    }
    if (placed) selectedPlant = "NONE";
  }

  private void updateGame() {
    gameTick++;

    if (gameTick >= GAME_DURATION && !gameOver) {
      gameWin = true;
      gameOver = true;
      audio.stopBackground();
      return;
    }

    int nextWave = currentWave;
    for (int i = WAVES.length - 1; i >= 0; i--) {
      if (gameTick >= WAVES[i][0]) { nextWave = i; break; }
    }
    if (nextWave != currentWave) {
      currentWave = nextWave;
      waveBannerTimer = WAVE_BANNER_DURATION;
    }
    if (waveBannerTimer > 0) waveBannerTimer--;

    int spawnInterval = WAVES[currentWave][1];
    int zHP    = WAVES[currentWave][2];
    int zSpeed = WAVES[currentWave][3];
    int zDmg   = WAVES[currentWave][4];
    int zCount = WAVES[currentWave][5];

    // 1) Spawn Sun
    sunSpawnTimer++;
    if (sunSpawnTimer >= 150) {
      suns.add(new Sun(new Random().nextInt(800) + 100, -50, new Random().nextInt(400) + 200));
      sunSpawnTimer = 0;
    }

    // 2) Spawn Zombie
    zombieSpawnTimer++;
    if (zombieSpawnTimer >= spawnInterval) {
      for (int i = 0; i < zCount; i++) {
        int randomRow = new Random().nextInt(5);
        zombies.add(new Zombie(1000 + i * 60, GRID_Y + randomRow * CELL_H, randomRow,
                               zHP, zSpeed, zDmg));
      }
      zombieSpawnTimer = 0;
    }

    // 3) Update Plants
    for (Plant p : plants) {
      if (p instanceof Shooter) {
        boolean targetFound = false;
        for (Zombie z : zombies) {
          if (z.row == p.row && z.x > p.x) {
            targetFound = true;
            break;
          }
        }
        ((Shooter) p).setHasTarget(targetFound);
      }

      int before = bullets.size();
      p.update(bullets);
      if (bullets.size() > before) {
        long now = System.currentTimeMillis();
        if (now - lastShootSoundTime > 120) {
          audio.playOnce("/shoot.wav");
          lastShootSoundTime = now;
        }
      }
      if (p instanceof SunFlower && ((SunFlower) p).canProduceSun()) {
        suns.add(new Sun(p.x, p.y, p.y + 20));
      }
      if (p instanceof Spikeweed) {
        for (Zombie z : zombies) {
          if (z.row == p.row && z.x >= p.x - CELL_W + 40 && z.x <= p.x + CELL_W - 40) {
            ((Spikeweed) p).triggerAttack(z);
          }
        }
      }
    }

    // 4) Update Bullets
    for (Bullet b : bullets) {
      b.update();
      for (Zombie z : zombies) {
        if (z.row == (b.y - GRID_Y) / CELL_H && Math.abs(b.x - z.x) < 30) {
          z.takeDamage(b.damage);
          b.x = 2000;
        }
      }
    }

    // 5) Update Sun + Zombie
    for (Sun s : suns) s.update();
    for (Zombie z : zombies) {
      z.update(plants);
      if (z.x <= 60) { gameOver = true; gameWin = false; audio.stopBackground(); }
    }

    // 6) Cleanup
    zombies.removeIf(z -> !z.isAlive());
    plants.removeIf(Plant::isDead);
    bullets.removeIf(Bullet::isOut);
    suns.removeIf(Sun::isExpired);
  }

  @Override
  protected void paintComponent(Graphics g) {
    super.paintComponent(g);
    Graphics2D g2d = (Graphics2D) g;

    if (gameState == 0) {
      if (imgMenuBg != null) g2d.drawImage(imgMenuBg, 0, 0, getWidth(), getHeight(), null);
      drawMenu(g2d);
      return;
    }

    if (imgLawnBg != null) {
      g2d.drawImage(imgLawnBg, 0, 110, getWidth(), getHeight() - 110, null);
    } else {
      g2d.setColor(new Color(34, 139, 34));
      g2d.fillRect(0, 110, getWidth(), getHeight());
    }

    drawGrid(g2d);

    g2d.setColor(new Color(50, 50, 50));
    g2d.fillRect(0, 0, getWidth(), 110);
    drawSunCounter(g2d);

    for (Plant p : plants) p.draw(g2d);
    for (Zombie z : zombies) z.draw(g2d);
    for (Bullet b : bullets) b.draw(g2d);
    for (Sun s : suns) s.draw(g2d);

    drawCard(g2d, imgSunCard,   CARD_START_X,                selectedPlant.equals("SUNFLOWER"), "50");
    drawCard(g2d, imgPeaCard,   CARD_START_X + CARD_GAP,     selectedPlant.equals("SHOOTER"),   "100");
    drawCard(g2d, imgWallCard,  CARD_START_X + CARD_GAP * 2, selectedPlant.equals("WALLNUT"),   "50");
    drawCard(g2d, imgSpikeCard, CARD_START_X + CARD_GAP * 3, selectedPlant.equals("SPIKEWEED"), "100");

    drawTimerBar(g2d);
    drawWaveLabel(g2d);
    if (waveBannerTimer > 0) drawWaveBanner(g2d);
    if (gameOver) { if (gameWin) drawWin(g2d); else drawGameOver(g2d); }
  }

  private void drawGrid(Graphics2D g2d) {
    for (int r = 0; r < GRID_ROWS; r++) {
      for (int c = 0; c < GRID_COLS; c++) {
        int x = GRID_X + c * CELL_W;
        int y = GRID_Y + r * CELL_H;
        g2d.setColor(((r + c) % 2 == 0) ? new Color(255, 255, 255, 24) : new Color(0, 0, 0, 14));
        g2d.fillRect(x, y, CELL_W, CELL_H);
      }
    }

    g2d.setColor(new Color(255, 255, 255, 55));
    g2d.setStroke(new BasicStroke(1.5f));
    for (int c = 0; c <= GRID_COLS; c++) {
      int x = GRID_X + c * CELL_W;
      g2d.drawLine(x, GRID_Y, x, GRID_Y + GRID_ROWS * CELL_H);
    }
    for (int r = 0; r <= GRID_ROWS; r++) {
      int y = GRID_Y + r * CELL_H;
      g2d.drawLine(GRID_X, y, GRID_X + GRID_COLS * CELL_W, y);
    }
  }

  private void drawSunCounter(Graphics2D g2d) {
    int bx = 10, by = 12, bw = 180, bh = 42;

    g2d.setColor(new Color(0, 0, 0, 110));
    g2d.fillRoundRect(bx + 2, by + 2, bw, bh, 16, 16);

    g2d.setColor(new Color(255, 220, 90, 230));
    g2d.fillRoundRect(bx, by, bw, bh, 16, 16);

    g2d.setColor(new Color(140, 100, 20));
    g2d.setStroke(new BasicStroke(2f));
    g2d.drawRoundRect(bx, by, bw, bh, 16, 16);

    g2d.setFont(new Font("Arial", Font.BOLD, 36));
    g2d.setColor(new Color(70, 45, 0));
    g2d.drawString("SUN: " + sunMoney, bx + 14, by + 32);
  }

  private void drawMenu(Graphics2D g2d) {
    g2d.setColor(new Color(0, 0, 0, 70));
    g2d.fillRect(0, 0, getWidth(), getHeight());

    drawMenuButton(g2d, btnStart, "BẮT ĐẦU");
    drawMenuButton(g2d, btnSound, soundOn ? "ÂM THANH: BẬT" : "ÂM THANH: TẮT");
    drawMenuButton(g2d, btnGuide, "HƯỚNG DẪN");
  }

  private void drawMenuButton(Graphics2D g2d, Rectangle r, String text) {
    g2d.setColor(new Color(0, 0, 0, 90));
    g2d.fillRoundRect(r.x + 4, r.y + 4, r.width, r.height, 20, 20);

    g2d.setColor(new Color(80, 88, 76, 230));
    g2d.fillRoundRect(r.x, r.y, r.width, r.height, 20, 20);

    g2d.setColor(new Color(170, 180, 150, 170));
    g2d.setStroke(new BasicStroke(2f));
    g2d.drawRoundRect(r.x, r.y, r.width, r.height, 20, 20);

    g2d.setColor(new Color(255, 232, 92));
    g2d.setFont(new Font("Arial", Font.BOLD, 20));
    FontMetrics fm = g2d.getFontMetrics();
    int tx = r.x + (r.width - fm.stringWidth(text)) / 2;
    int ty = r.y + (r.height + fm.getAscent() - fm.getDescent()) / 2;
    g2d.drawString(text, tx, ty);
  }

  private void drawCard(Graphics2D g2d, Image img, int x, boolean select, String price) {
    int cardY = 10, cardW = 70, cardH = 90;

    g2d.setColor(new Color(35, 35, 35, 220));
    g2d.fillRoundRect(x, cardY, cardW, cardH, 12, 12);

    if (select) {
      g2d.setColor(Color.YELLOW);
      g2d.setStroke(new BasicStroke(3));
      g2d.drawRoundRect(x, cardY, cardW, cardH, 12, 12);
    } else {
      g2d.setColor(new Color(255, 255, 255, 80));
      g2d.setStroke(new BasicStroke(1.5f));
      g2d.drawRoundRect(x, cardY, cardW, cardH, 12, 12);
    }

    int iconW = 56, iconH = 56;
    int iconX = x + (cardW - iconW) / 2;
    int iconY = cardY + 6;

    if (img != null) g2d.drawImage(img, iconX, iconY, iconW, iconH, null);
    else {
      g2d.setColor(Color.WHITE);
      g2d.drawRect(iconX, iconY, iconW, iconH);
    }

    g2d.setColor(new Color(255, 205, 40));
    g2d.setFont(new Font("Arial", Font.BOLD, 30));
    FontMetrics fm = g2d.getFontMetrics();
    int tx = x + (cardW - fm.stringWidth(price)) / 2;
    g2d.drawString(price, tx, cardY + 84);
  }

  private void drawTimerBar(Graphics2D g2d) {
    int barX = getWidth() - 210, barY = 14, barW = 200, barH = 18;
    int secondsLeft = Math.max(0, (GAME_DURATION - gameTick) / 50);
    int mm = secondsLeft / 60, ss = secondsLeft % 60;

    g2d.setColor(new Color(0, 0, 0, 130));
    g2d.fillRoundRect(barX - 2, barY - 2, barW + 4, barH + 4, 8, 8);

    float ratio = Math.max(0f, 1f - (float) gameTick / GAME_DURATION);
    Color barColor = ratio > 0.4f ? new Color(80, 200, 100)
                   : ratio > 0.2f ? new Color(240, 180, 30)
                   : new Color(220, 60, 60);
    g2d.setColor(barColor);
    g2d.fillRoundRect(barX, barY, (int)(barW * ratio), barH, 6, 6);

    g2d.setColor(new Color(200, 200, 200, 160));
    g2d.setStroke(new BasicStroke(1.5f));
    g2d.drawRoundRect(barX, barY, barW, barH, 6, 6);

    g2d.setFont(new Font("Arial", Font.BOLD, 14));
    g2d.setColor(Color.WHITE);
    String timeStr = String.format("%d:%02d", mm, ss);
    FontMetrics fm = g2d.getFontMetrics();
    g2d.drawString(timeStr, barX + (barW - fm.stringWidth(timeStr)) / 2, barY + 14);

    g2d.setFont(new Font("Arial", Font.BOLD, 12));
    g2d.setColor(new Color(200, 200, 200));
    g2d.drawString("THỜI GIAN", barX, barY - 3);
  }

  private void drawWaveLabel(Graphics2D g2d) {
    String label = "WAVE " + (currentWave + 1) + " / " + WAVES.length;
    Color[] waveColors = {
      new Color(100, 220, 100),  // green
      new Color(240, 200,  40),  // yelow
      new Color(240, 140,  30),  // orange
      new Color(220,  60,  60),  // red
      new Color(180,  40, 220),  // purple (horde)
    };
    Color wc = waveColors[Math.min(currentWave, waveColors.length - 1)];

    g2d.setFont(new Font("Arial", Font.BOLD, 14));
    FontMetrics fm = g2d.getFontMetrics();
    int tx = getWidth() - 10 - fm.stringWidth(label);

    g2d.setColor(new Color(0, 0, 0, 130));
    g2d.drawString(label, tx + 1, 52);
    g2d.setColor(wc);
    g2d.drawString(label, tx, 51);
  }

  private void drawWaveBanner(Graphics2D g2d) {
    float alpha = Math.min(1f, waveBannerTimer / 30f)
                * Math.min(1f, (float) waveBannerTimer / WAVE_BANNER_DURATION * 3);
    int a = (int)(alpha * 220);

    String[] waveNames = { "WAVE 1 – Bắt Đầu!", "WAVE 2 – Tăng Tốc!",
                           "WAVE 3 – Nguy Hiểm!", "WAVE 4 – Báo Động!",
                           "WAVE 5 – HORDE CUỐI!" };
    String text = waveNames[Math.min(currentWave, waveNames.length - 1)];

    g2d.setFont(new Font("Arial", Font.BOLD, 40));
    FontMetrics fm = g2d.getFontMetrics();
    int tw = fm.stringWidth(text);
    int tx = (getWidth() - tw) / 2;
    int ty = getHeight() / 2 - 60;

    g2d.setColor(new Color(0, 0, 0, Math.min(a, 150)));
    g2d.fillRoundRect(tx - 20, ty - 44, tw + 40, 60, 16, 16);

    g2d.setColor(new Color(0, 0, 0, a));
    g2d.drawString(text, tx + 2, ty + 2);

    Color[] waveColors = { new Color(100,220,100,a), new Color(240,200,40,a),
                           new Color(240,140,30,a),  new Color(220,60,60,a),
                           new Color(180,40,220,a) };
    g2d.setColor(waveColors[Math.min(currentWave, waveColors.length - 1)]);
    g2d.drawString(text, tx, ty);
  }

  private void drawGameOver(Graphics2D g2d) {
    g2d.setColor(new Color(0, 0, 0, 180));
    g2d.fillRect(0, 0, getWidth(), getHeight());
    g2d.setColor(Color.RED);
    g2d.setFont(new Font("Arial", Font.BOLD, 60));
    FontMetrics fm = g2d.getFontMetrics();
    String txt = "YOU LOSE";
    g2d.drawString(txt, (getWidth() - fm.stringWidth(txt)) / 2, getHeight() / 2 - 20);
    g2d.setFont(new Font("Arial", Font.PLAIN, 22));
    g2d.setColor(Color.LIGHT_GRAY);
    String sub = "Click để chơi lại";
    fm = g2d.getFontMetrics();
    g2d.drawString(sub, (getWidth() - fm.stringWidth(sub)) / 2, getHeight() / 2 + 30);
  }

  private void drawWin(Graphics2D g2d) {
    g2d.setColor(new Color(0, 0, 0, 180));
    g2d.fillRect(0, 0, getWidth(), getHeight());
    g2d.setColor(new Color(80, 230, 100));
    g2d.setFont(new Font("Arial", Font.BOLD, 60));
    FontMetrics fm = g2d.getFontMetrics();
    String txt = "YOU WIN!";
    g2d.drawString(txt, (getWidth() - fm.stringWidth(txt)) / 2, getHeight() / 2 - 30);
    g2d.setColor(Color.YELLOW);
    g2d.setFont(new Font("Arial", Font.BOLD, 26));
    fm = g2d.getFontMetrics();
    String sub = "Bạn đã phòng thủ thành công 3 phút!";
    g2d.drawString(sub, (getWidth() - fm.stringWidth(sub)) / 2, getHeight() / 2 + 20);
    g2d.setColor(Color.LIGHT_GRAY);
    g2d.setFont(new Font("Arial", Font.PLAIN, 20));
    fm = g2d.getFontMetrics();
    String sub2 = "Click để chơi lại";
    g2d.drawString(sub2, (getWidth() - fm.stringWidth(sub2)) / 2, getHeight() / 2 + 58);
  }

  private void resetGame() {
    plants.clear();
    zombies.clear();
    bullets.clear();
    suns.clear();
    sunMoney = 200;
    gameOver = false;
    gameWin  = false;
    selectedPlant = "NONE";
    sunSpawnTimer = 0;
    zombieSpawnTimer = 0;
    gameTick = 0;
    currentWave = 0;
    waveBannerTimer = 0;
    gameState = 0;

    if (soundOn) audio.playBackgroundLoop("/1.wav");
    else audio.stopBackground();
  }

  public static void main(String[] args) {
    JFrame f = new JFrame("PvZ Thắng Edition");
    f.add(new Main());
    f.setSize(1016, 720);
    f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    f.setResizable(false);
    f.setLocationRelativeTo(null);
    f.setVisible(true);
  }
}