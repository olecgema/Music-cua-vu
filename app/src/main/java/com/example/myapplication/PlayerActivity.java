package com.example.myapplication;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import android.media.MediaPlayer;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import android.os.Handler;
import android.os.Looper;

import java.util.Random;

public class PlayerActivity extends AppCompatActivity {
    private final int[] backgrounds = {
            R.drawable.bg_music,
            R.drawable.bg_music2,
            R.drawable.bg_music3,
            R.drawable.bg_music4
    };
    private ImageView imgCover;
    private TextView txtSongTitle, txtArtist, txtCurrentTime, txtTotalTime;
    private ImageButton btnPlayPause, btnPrevious, btnNext;
    private SeekBar seekBar;
    private MediaPlayer mediaPlayer;
    private Handler handler = new Handler(Looper.getMainLooper());
    private Runnable updateSeekBar;
    private ImageButton btnRepeat;
    private boolean isRepeat = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_player);

        // Ánh xạ view
        imgCover = findViewById(R.id.imgCover);
        txtSongTitle = findViewById(R.id.txtSongTitle);
        txtArtist = findViewById(R.id.txtArtist);
        btnPlayPause = findViewById(R.id.btnPlayPause);
        btnPrevious = findViewById(R.id.btnPrevious);
        btnNext = findViewById(R.id.btnNext);
        seekBar = findViewById(R.id.seekBar);
        txtCurrentTime = findViewById(R.id.txtCurrentTime);
        txtTotalTime = findViewById(R.id.txtTotalTime);
        btnRepeat = findViewById(R.id.btnRepeat);
        View rootLayout = findViewById(R.id.rootLayout);
        // random background
        Random random = new Random();
        int randomIndex = random.nextInt(backgrounds.length); // 0, 1, 2, 3
        rootLayout.setBackgroundResource(backgrounds[randomIndex]);

        // Nhận dữ liệu
        String title = getIntent().getStringExtra("title");
        String artist = getIntent().getStringExtra("artist");
        String audio = getIntent().getStringExtra("audio");
        String image = getIntent().getStringExtra("image");

        txtSongTitle.setText(title != null ? title : "Unknown");
        txtArtist.setText(artist != null ? artist : "Unknown");
        Glide.with(this).load(image).placeholder(R.drawable.placeholder).into(imgCover);

        // MediaPlayer
        mediaPlayer = new MediaPlayer();
        try {
            mediaPlayer.setDataSource(audio);
            mediaPlayer.prepareAsync();
            mediaPlayer.setOnPreparedListener(mp -> {
                mp.start();
                btnPlayPause.setImageResource(R.drawable.ic_pause);
                txtTotalTime.setText(formatTime(mp.getDuration()));
                seekBar.setMax(mp.getDuration());

                // Cập nhật SeekBar mỗi 100ms
                updateSeekBar = new Runnable() {
                    @Override
                    public void run() {
                        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
                            int current = mediaPlayer.getCurrentPosition();
                            seekBar.setProgress(current);
                            txtCurrentTime.setText(formatTime(current));
                        }
                        handler.postDelayed(this, 100);
                    }
                };
                handler.post(updateSeekBar);
            });

            mediaPlayer.setOnCompletionListener(mp -> {
                btnPlayPause.setImageResource(R.drawable.ic_play);
                seekBar.setProgress(0);
                txtCurrentTime.setText("0:00");
            });

        } catch (Exception e) {
            Toast.makeText(this, "Lỗi phát nhạc", Toast.LENGTH_SHORT).show();
        }

        // Nút Play/Pause
        btnPlayPause.setOnClickListener(v -> {
            if (mediaPlayer.isPlaying()) {
                mediaPlayer.pause();
                btnPlayPause.setImageResource(R.drawable.ic_play);
            } else {
                mediaPlayer.start();
                btnPlayPause.setImageResource(R.drawable.ic_pause);
            }
        });

        // SeekBar kéo
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser && mediaPlayer != null) {
                    mediaPlayer.seekTo(progress);
                    txtCurrentTime.setText(formatTime(progress));
                }
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        // Previous / Next (tua 10s)
        btnPrevious.setOnClickListener(v -> {
            int pos = mediaPlayer.getCurrentPosition();
            mediaPlayer.seekTo(Math.max(0, pos - 10000));
        });

        btnNext.setOnClickListener(v -> {
            int pos = mediaPlayer.getCurrentPosition();
            int dur = mediaPlayer.getDuration();
            mediaPlayer.seekTo(Math.min(dur, pos + 10000));
        });
        mediaPlayer.setLooping(false); // Không lặp
        btnRepeat.setColorFilter(ContextCompat.getColor(this, android.R.color.white));
        btnRepeat.setOnClickListener(v -> {
            isRepeat = !isRepeat; // Toggle

            if (isRepeat) {
                mediaPlayer.setLooping(true);
                btnRepeat.setColorFilter(ContextCompat.getColor(this, R.color.black)); // Xanh
                Toast.makeText(this, "Lặp lại: BẬT", Toast.LENGTH_SHORT).show();
            } else {
                mediaPlayer.setLooping(false);
                btnRepeat.setColorFilter(ContextCompat.getColor(this, android.R.color.white)); // Trắng
                Toast.makeText(this, "Lặp lại: TẮT", Toast.LENGTH_SHORT).show();
            }
        });

        // Khi bài hát kết thúc
        mediaPlayer.setOnCompletionListener(mp -> {
            if (!isRepeat) {
                btnPlayPause.setImageResource(R.drawable.ic_play);
                seekBar.setProgress(0);
                txtCurrentTime.setText("0:00");
            }
            // Nếu isRepeat = true → tự động phát lại (do setLooping(true))
        });
    }

    // Format milliseconds → mm:ss
    private String formatTime(int millis) {
        int seconds = millis / 1000;
        int minutes = seconds / 60;
        seconds = seconds % 60;
        return String.format("%d:%02d", minutes, seconds);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mediaPlayer != null) {
            handler.removeCallbacks(updateSeekBar);
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }
}

