package com.example.pz12;



import java.io.IOException;

import android.app.Activity;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.MediaPlayer.OnCompletionListener;
import android.media.MediaPlayer.OnPreparedListener;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.util.Log;
import android.view.View;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.CompoundButton.OnCheckedChangeListener;
import android.widget.Toast;

public class MainActivity extends Activity implements OnPreparedListener, OnCompletionListener {

    final String LOG_TAG = "myLogs";


    final String DATA_HTTP = "https://jumpshare.com/s/d7xA8K2ofNk6vbTgao7U";
    final String DATA_STREAM = "https://stream.zeno.fm/0r0xa792kwzuv";
    final String DATA_SD = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MUSIC) + "/music.mp3";
    final String DATA_RAW_ALTERNATIVE = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-2.mp3";


    final Uri DATA_URI = Uri.parse("https://jumpshare.com/s/d7xA8K2ofNk6vbTgao7U");

    MediaPlayer mediaPlayer;
    AudioManager am;
    CheckBox chbLoop;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        am = (AudioManager) getSystemService(AUDIO_SERVICE);
        chbLoop = (CheckBox) findViewById(R.id.chbLoop);
        chbLoop.setOnCheckedChangeListener(new OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (mediaPlayer != null)
                    mediaPlayer.setLooping(isChecked);
            }
        });
    }

    public void onClickStart(View view) {
        releaseMP();

        try {
            int viewId = view.getId();

            if (viewId == R.id.btnStartHttp) {
                Log.d(LOG_TAG, "start HTTP");
                mediaPlayer = new MediaPlayer();
                mediaPlayer.setDataSource(DATA_HTTP);
                mediaPlayer.setAudioStreamType(AudioManager.STREAM_MUSIC);
                mediaPlayer.setOnPreparedListener(this);
                mediaPlayer.prepareAsync();
            }
            else if (viewId == R.id.btnStartStream) {
                Log.d(LOG_TAG, "start Stream");
                mediaPlayer = new MediaPlayer();
                mediaPlayer.setDataSource(DATA_STREAM);
                mediaPlayer.setAudioStreamType(AudioManager.STREAM_MUSIC);
                mediaPlayer.setOnPreparedListener(this);
                mediaPlayer.prepareAsync();
            }
            else if (viewId == R.id.btnStartSD) {
                Log.d(LOG_TAG, "start SD");
                // Проверяем доступность файла
                if (!new java.io.File(DATA_SD).exists()) {
                    Toast.makeText(this, "Файл не найден: " + DATA_SD, Toast.LENGTH_LONG).show();
                    return;
                }
                mediaPlayer = new MediaPlayer();
                mediaPlayer.setDataSource(DATA_SD);
                mediaPlayer.setAudioStreamType(AudioManager.STREAM_MUSIC);
                mediaPlayer.setOnPreparedListener(this);
                mediaPlayer.prepareAsync();
            }
            else if (viewId == R.id.btnStartUri) {
                Log.d(LOG_TAG, "start Uri");
                mediaPlayer = new MediaPlayer();
                mediaPlayer.setDataSource(this, DATA_URI);
                mediaPlayer.setAudioStreamType(AudioManager.STREAM_MUSIC);
                mediaPlayer.setOnPreparedListener(this);
                mediaPlayer.prepareAsync();
            }
            else if (viewId == R.id.btnStartRaw) {
                Log.d(LOG_TAG, "start Raw");
                // Вместо raw используем альтернативный HTTP источник
                mediaPlayer = new MediaPlayer();
                mediaPlayer.setDataSource(DATA_RAW_ALTERNATIVE);
                mediaPlayer.setAudioStreamType(AudioManager.STREAM_MUSIC);
                mediaPlayer.setOnPreparedListener(this);
                mediaPlayer.prepareAsync();
            }
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Ошибка загрузки: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }

        if (mediaPlayer == null)
            return;

        mediaPlayer.setLooping(chbLoop.isChecked());
        mediaPlayer.setOnCompletionListener(this);
    }

    private void releaseMP() {
        if (mediaPlayer != null) {
            try {
                mediaPlayer.release();
                mediaPlayer = null;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public void onClick(View view) {
        if (mediaPlayer == null) {
            Toast.makeText(this, "Сначала запустите воспроизведение", Toast.LENGTH_SHORT).show();
            return;
        }

        int viewId = view.getId();

        if (viewId == R.id.btnPause) {
            if (mediaPlayer.isPlaying()) {
                mediaPlayer.pause();
                Toast.makeText(this, "Пауза", Toast.LENGTH_SHORT).show();
            }
        }
        else if (viewId == R.id.btnResume) {
            if (!mediaPlayer.isPlaying()) {
                mediaPlayer.start();
                Toast.makeText(this, "Возобновление", Toast.LENGTH_SHORT).show();
            }
        }
        else if (viewId == R.id.btnStop) {
            mediaPlayer.stop();
            Toast.makeText(this, "Остановлено", Toast.LENGTH_SHORT).show();
        }
        else if (viewId == R.id.btnBackward) {
            int backwardPos = mediaPlayer.getCurrentPosition() - 5000;
            if (backwardPos < 0) backwardPos = 0;
            mediaPlayer.seekTo(backwardPos);
        }
        else if (viewId == R.id.btnForward) {
            int forwardPos = mediaPlayer.getCurrentPosition() + 5000;
            mediaPlayer.seekTo(forwardPos);
        }
        else if (viewId == R.id.btnInfo) {
            Log.d(LOG_TAG, "Playing: " + mediaPlayer.isPlaying());
            Log.d(LOG_TAG, "Time: " + mediaPlayer.getCurrentPosition() + "/" + mediaPlayer.getDuration());
            Log.d(LOG_TAG, "Looping: " + mediaPlayer.isLooping());

            String info = "Playing: " + mediaPlayer.isPlaying() +
                    "\nPosition: " + mediaPlayer.getCurrentPosition()/1000 + "s/" +
                    mediaPlayer.getDuration()/1000 + "s" +
                    "\nLooping: " + mediaPlayer.isLooping();
            Toast.makeText(this, info, Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public void onPrepared(MediaPlayer mp) {
        Log.d(LOG_TAG, "onPrepared");
        mp.start();
        Toast.makeText(this, "Воспроизведение начато", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onCompletion(MediaPlayer mp) {
        Log.d(LOG_TAG, "onCompletion");
        Toast.makeText(this, "Воспроизведение завершено", Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        releaseMP();
    }
}