package terminkalender;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import java.io.File;

public class SoundThread implements  Runnable{
    final static Logger logger = LogManager.getLogger(SoundThread.class);
    private Clip clip;
    private FloatControl volumeControl;

    public void init(String filePath) {
        try {
            File musicSource = new File(filePath);
            if (musicSource.exists()) {
                AudioInputStream audioInputStream = AudioSystem.getAudioInputStream(musicSource);
                this.clip = AudioSystem.getClip();
                this.clip.open(audioInputStream);
                logger.info("Music was not loaded");

                // Get the volume control from the clip
                this.volumeControl = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);

            } else {
                logger.info("Soundfile not found");

            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void run() {
        logger.info("Music is now playing");

        // Überprüfen, ob der Clip bereits gestartet wurde
        if (clip != null && !clip.isRunning()) {
            clip.setFramePosition(0); // setzt Wiedergabe der Audiodatei vor Start auf 0
            clip.start();
        }
    }




    public void setVolume(float volume) {
        if (volumeControl != null) {
            // Set the volume using a logarithmic scale (0.0 to 1.0)
            float dB = (float) (Math.log10(volume) * 20);
            volumeControl.setValue(dB);
        }

    }

    public void setVolumeToDefault() {
        setVolume(0.80f);
    }
}