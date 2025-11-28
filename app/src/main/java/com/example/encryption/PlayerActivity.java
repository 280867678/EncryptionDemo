package com.example.encryption;

import androidx.appcompat.app.AppCompatActivity;


import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import com.google.android.exoplayer2.MediaItem;
import com.google.android.exoplayer2.PlaybackException;
import com.google.android.exoplayer2.Player;
import com.google.android.exoplayer2.SimpleExoPlayer;
import com.google.android.exoplayer2.source.MediaSource;
import com.google.android.exoplayer2.source.hls.HlsMediaSource;
import com.google.android.exoplayer2.ui.PlayerView;
import com.google.android.exoplayer2.upstream.DataSource;
import com.google.android.exoplayer2.upstream.DefaultHttpDataSource;

public class PlayerActivity extends AppCompatActivity {
private String path;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_player);
        path = getIntent().getStringExtra("path");
        initializePlayer();
    }



    // ... 在您的Activity或Fragment中 ...
    private SimpleExoPlayer player;
    private PlayerView playerView; // 布局文件中的播放器视图

    private void initializePlayer() {
        // 1. 创建播放器实例
        player = new SimpleExoPlayer.Builder(this).build();

        // 将播放器关联到视图
        playerView = findViewById(R.id.player_view);
        playerView.setPlayer(player);

        // 2. 创建数据源工厂
        // 这是最基础的数据源工厂，适用于公开或无需额外认证的密钥
        DataSource.Factory dataSourceFactory = new MyDefaultHttpDataSource.Factory();

        // 3. 创建HLS媒体源
        // 将您的加密m3u8文件URL放在这里
        Uri hlsUri = Uri.parse(path);

        HlsMediaSource.Factory hlsMediaSourceFactory = new HlsMediaSource.Factory(dataSourceFactory);
        MediaSource mediaSource = hlsMediaSourceFactory.createMediaSource(MediaItem.fromUri(hlsUri));

        // 4. 准备并开始播放
        player.setMediaSource(mediaSource);
        player.prepare();
         player.play(); // 如果需要自动播放，可以调用此方法

        player.addListener(new Player.Listener() {
            @Override
            public void onPlayerError(PlaybackException error) {
                // 处理播放错误
                Log.e("ExoPlayer", "播放出错: ", error);
                String errorMessage;
                int errorCode = error.errorCode;
                if (errorCode == PlaybackException.ERROR_CODE_DRM_LICENSE_ACQUISITION_FAILED) {
                    errorMessage = "DRM许可证获取失败，请检查网络或授权";
                } else if (errorCode == PlaybackException.ERROR_CODE_DRM_DEVICE_REVOKED) {
                    errorMessage = "设备未授权";
                } else if (errorCode == PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED) {
                    errorMessage = "网络连接失败";
                } else {
                    errorMessage = "播放发生错误: " + error.getLocalizedMessage();
                }
                // 可以在这里向用户提示错误信息
                Toast.makeText(PlayerActivity.this, errorMessage, Toast.LENGTH_LONG).show();
            }

            @Override
            public void onPlaybackStateChanged(int playbackState) {
                if (playbackState == Player.STATE_READY) {
                    Log.i("ExoPlayer", "播放器准备就绪");
                }
            }
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (player == null) {
            initializePlayer();
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        // 在合适的生命周期方法中释放播放器资源
        if (player != null) {
            player.release();
            player = null;
        }
    }


}