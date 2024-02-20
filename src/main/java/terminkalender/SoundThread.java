package terminkalender;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.sound.sampled.*;
import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;

public class SoundThread implements  Runnable{
    final static Logger logger = LogManager.getLogger(SoundThread.class);
    private Clip clip;
    private FloatControl volumeControl;

    public void init(InputStream inputStream) {
        try {
            // Use of BufferedInputStream for mark and resolve
            //  BufferedInputStream für mark and resolve
            BufferedInputStream bufferedInput = new BufferedInputStream(inputStream);
            bufferedInput.mark(Integer.MAX_VALUE);  // mark

            AudioInputStream audioInputStream = AudioSystem.getAudioInputStream(bufferedInput);
            this.clip = AudioSystem.getClip();
            this.clip.open(audioInputStream);
            logger.info("Music loaded successfully");

            // Get the volume control from the clip
            // Volumenkontrolle
            this.volumeControl = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
        } catch (LineUnavailableException | IOException | UnsupportedAudioFileException e) {
            logger.error("Exception during audio file loading: " + e.getMessage(), e);
        }
    }




    @Override
    public void run() {
        logger.info("Music is now playing");

        // check if clip was already startet
        // Überprüfung ob der Clip schon gestartet wurde
        if (clip != null && !clip.isRunning()) {
            clip.setFramePosition(0); // sets audiofile on zero before starting it
            clip.setFramePosition(0); // Audiodatei wird vor Start auf 0 gesetzt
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