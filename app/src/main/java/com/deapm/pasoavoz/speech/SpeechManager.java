package com.deapm.pasoavoz.speech;

import android.content.Context;
import android.speech.tts.TextToSpeech;

import java.util.Locale;

/** Encapsula el motor de voz para que la UI solo llame a speak(). */
public class SpeechManager implements TextToSpeech.OnInitListener {

    private final TextToSpeech tts;
    private boolean ready = false;
    private float rate;

    public SpeechManager(Context context, float initialRate) {
        this.rate = initialRate;
        this.tts = new TextToSpeech(context, this);
    }

    @Override
    public void onInit(int status) {
        if (status == TextToSpeech.SUCCESS) {
            tts.setLanguage(new Locale("es", "MX"));
            tts.setSpeechRate(rate);
            ready = true;
        }
    }

    public void speak(String text) {
        if (ready && text != null && !text.trim().isEmpty()) {
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "pasoavoz");
        }
    }

    public void setRate(float newRate) {
        rate = newRate;
        if (ready) tts.setSpeechRate(newRate);
    }

    public void shutdown() {
        tts.stop();
        tts.shutdown();
    }
}
