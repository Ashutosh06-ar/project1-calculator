
import javax.sound.sampled.*;

public class SoundManager {

    private boolean enabled = true;

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void click() {
        if (!enabled) return;

        Thread soundThread = new Thread(() -> {
            try {
                float sampleRate = 44100;
                int duration = 35;
                int samples = (int) (sampleRate * duration / 1000);

                byte[] data = new byte[samples];

                for (int i = 0; i < samples; i++) {
                    double envelope = 1.0 - (double) i / samples;
                    double wave = Math.sin(
                            2 * Math.PI * 850 * i / sampleRate
                    );

                    data[i] = (byte) (wave * envelope * 65);
                }

                AudioFormat format = new AudioFormat(
                        sampleRate, 8, 1, true, false
                );

                try (Clip clip = AudioSystem.getClip()) {
                    clip.open(format, data, 0, data.length);
                    clip.start();
                }

            } catch (Exception ex) {
                java.awt.Toolkit.getDefaultToolkit().beep();
            }
        });

        soundThread.setDaemon(true);
        soundThread.start();
    }
}
