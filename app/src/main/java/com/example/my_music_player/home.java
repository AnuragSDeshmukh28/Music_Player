package com.example.my_music_player;

import android.animation.ObjectAnimator;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.view.animation.LinearInterpolator;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.SeekBar;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.my_music_player.adapter.MusicAdapter;
import com.example.my_music_player.model.MusicModel;

import java.util.ArrayList;
import java.util.List;

public class home extends AppCompatActivity {

    private MediaPlayer mediaPlayer;
    private SeekBar seekBar;
    private Handler handler = new Handler();
    private Runnable runnable;

    private List<MusicModel> musicList;
    private int currentPosition = 0;

    // 🔥 Animation variables
    private ObjectAnimator rotateAnimator;
    private ImageView albumImage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        seekBar = findViewById(R.id.seekBar);
        Button prevBtn = findViewById(R.id.prevBtn);
        Button pauseBtn = findViewById(R.id.pauseBtn);
        Button nextBtn = findViewById(R.id.nextBtn);
        RecyclerView recyclerView = findViewById(R.id.recyclerView);
        albumImage = findViewById(R.id.img2);

        // 🔥 Setup Rotation Animation (Java Only)
        rotateAnimator = ObjectAnimator.ofFloat(albumImage, "rotation", 0f, 360f);
        rotateAnimator.setDuration(3000);
        rotateAnimator.setRepeatCount(ObjectAnimator.INFINITE);
        rotateAnimator.setInterpolator(new LinearInterpolator());

        // Initialize music list
        musicList = new ArrayList<>();
        musicList.add(new MusicModel("Song 1", R.raw.song1));
        musicList.add(new MusicModel("Song 2", R.raw.song2));
        musicList.add(new MusicModel("Song 3", R.raw.song3));

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        MusicAdapter adapter = new MusicAdapter(musicList, music -> {
            currentPosition = musicList.indexOf(music);
            playSong(currentPosition);
        });

        recyclerView.setAdapter(adapter);

        // ▶ PREVIOUS
        prevBtn.setOnClickListener(v -> {
            if (musicList.size() == 0) return;

            if (currentPosition > 0) {
                currentPosition--;
            } else {
                currentPosition = musicList.size() - 1;
            }
            playSong(currentPosition);
        });

        // ⏸ PAUSE
        pauseBtn.setOnClickListener(v -> {

            if (mediaPlayer == null) return;

            if (mediaPlayer.isPlaying()) {
                // ⏸ Pause
                mediaPlayer.pause();
                if (rotateAnimator != null) rotateAnimator.pause();
                pauseBtn.setText("Play");
            } else {
                // ▶ Resume
                mediaPlayer.start();
                if (rotateAnimator != null) rotateAnimator.resume();
                pauseBtn.setText("Pause");
                updateSeekBar(); // resume seekbar updates
            }
        });

        // ⏭ NEXT
        nextBtn.setOnClickListener(v -> {
            if (musicList.size() == 0) return;

            if (currentPosition < musicList.size() - 1) {
                currentPosition++;
            } else {
                currentPosition = 0;
            }
            playSong(currentPosition);
        });

        // SeekBar drag support
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser && mediaPlayer != null) {
                    mediaPlayer.seekTo(progress);
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });
    }

    // 🎵 Play Song
    private void playSong(int position) {

        releaseMediaPlayer();

        mediaPlayer = MediaPlayer.create(this, musicList.get(position).getSongResId());
        mediaPlayer.start();

        // Start rotation
        if (rotateAnimator != null) rotateAnimator.start();

        seekBar.setMax(mediaPlayer.getDuration());
        updateSeekBar();

        // Auto next song
        mediaPlayer.setOnCompletionListener(mp -> {
            if (currentPosition < musicList.size() - 1) {
                currentPosition++;
            } else {
                currentPosition = 0;
            }
            playSong(currentPosition);
        });
    }

    private void updateSeekBar() {
        runnable = new Runnable() {
            @Override
            public void run() {
                if (mediaPlayer != null && mediaPlayer.isPlaying()) {
                    seekBar.setProgress(mediaPlayer.getCurrentPosition());
                    handler.postDelayed(this, 1000);
                }
            }
        };
        handler.post(runnable);
    }

    private void releaseMediaPlayer() {
        if (runnable != null) {
            handler.removeCallbacks(runnable);
        }

        if (rotateAnimator != null) {
            rotateAnimator.cancel();
        }

        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        releaseMediaPlayer();
    }
}