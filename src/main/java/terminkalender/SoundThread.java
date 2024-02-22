package terminkalender;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.sound.sampled.*;
import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;

public class SoundThread {

    final static Logger log = LogManager.getLogger(SoundThread.class);
    private Clip clip;
    private FloatControl volumeControl;

    public void init(InputStream inputStream){
        try{
            BufferedInputStream bufferedInput = new BufferedInputStream(inputStream);
            bufferedInput.mark(Integer.MAX_VALUE);

            AudioInputStream audioInputStream = AudioSystem.getAudioInputStream(bufferedInput);
            this.clip = AudioSystem.getClip();
            this.clip.open(audioInputStream);
            log.info("Sound erfolgreich abgespielt");

            this.volumeControl = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);

        } catch (UnsupportedAudioFileException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        } catch (LineUnavailableException e) {
            throw new RuntimeException(e);
        }
    }

    //@Override
    public void run() {
        log.info("Music is now playing");

        // check if clip was already startet
        if (clip != null && !clip.isRunning()) {
            clip.setFramePosition(0); // sets audiofile on zero before starting it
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
