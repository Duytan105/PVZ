import javax.sound.sampled.*;
import java.io.BufferedInputStream;
import java.io.InputStream;

public class AudioManager {
    private Clip bgClip;
    private boolean soundOn = true;

    public void setSoundOn(boolean on) {
        soundOn = on;
        if (!on) stopBackground();
    }

    public boolean isSoundOn() {
        return soundOn;
    }

    public void playBackgroundLoop(String resourcePath) {
        if (!soundOn) return;
        try {
            stopBackground();
            InputStream raw = getClass().getResourceAsStream(resourcePath);
            if (raw == null) {
                System.out.println("Không tìm thấy nhạc nền: " + resourcePath);
                return;
            }

            AudioInputStream ais = AudioSystem.getAudioInputStream(new BufferedInputStream(raw));
            bgClip = AudioSystem.getClip();
            bgClip.open(ais);
            bgClip.loop(Clip.LOOP_CONTINUOUSLY);
            bgClip.start();
        } catch (Exception e) {
            System.out.println("Không phát được nhạc nền: " + resourcePath + " | " + e.getMessage());
        }
    }

    public void playOnce(String resourcePath) {
        if (!soundOn) return;
        new Thread(() -> {
            try {
                InputStream raw = getClass().getResourceAsStream(resourcePath);
                if (raw == null) {
                    System.out.println("Không tìm thấy hiệu ứng: " + resourcePath);
                    return;
                }

                AudioInputStream ais = AudioSystem.getAudioInputStream(new BufferedInputStream(raw));
                Clip clip = AudioSystem.getClip();
                clip.open(ais);
                clip.start();
                clip.addLineListener(event -> {
                    if (event.getType() == LineEvent.Type.STOP) {
                        clip.close();
                    }
                });
            } catch (Exception e) {
                System.out.println("Không phát được hiệu ứng: " + resourcePath + " | " + e.getMessage());
            }
        }).start();
    }

    public void stopBackground() {
        try {
            if (bgClip != null) {
                bgClip.stop();
                bgClip.close();
                bgClip = null;
            }
        } catch (Exception ignored) {}
    }
}