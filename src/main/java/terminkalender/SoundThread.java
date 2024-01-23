package terminkalender;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.sound.sampled.*;
import java.io.File;
import java.io.IOException;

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
                logger.info("Music loaded successfully");

                // Get the volume control from the clip
                this.volumeControl = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
            } else {
                logger.info("Soundfile not found at: " + filePath);
            }
        } catch (LineUnavailableException e) {
            logger.error("LineUnavailableException: " + e.getMessage());
        } catch (IOException e) {
            logger.error("IOException: " + e.getMessage());
        } catch (UnsupportedAudioFileException e) {
            logger.error("UnsupportedAudioFileException: " + e.getMessage());
        } catch (Exception e) {
            logger.error("Exception: " + e.getMessage());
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