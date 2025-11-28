package com.example.encryption;

import android.content.Context;
import android.util.Log;

import com.mobile.ffmpeg.FFmpeg;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

/**
 * 加密的 HLS 转换器
 */
public class EncryptedHLSConverter {
    private Context context;

    public EncryptedHLSConverter(Context context) {
        this.context = context;
    }

    public interface EncryptionListener {
        void onSuccess(String outputPath, String keyUrl);
        void onFailure(String error);
        void onProgress(float progress);
    }

    public void convertToEncryptedHLS(String inputPath, String outputPath,
                                      HLSConfig config, EncryptionListener listener) {
        try {
            // 1. 生成加密密钥
            HLSEncryptionHelper.EncryptionKeys keys =
                    HLSEncryptionHelper.generateEncryptionKeys(outputPath);

            // 2. 创建密钥信息文件
            String keyInfoContent = createKeyInfoFile(keys, outputPath);

            // 3. 执行加密转换
            String command = buildEncryptedHLSCommand(inputPath, outputPath, config, keyInfoContent, keys);

            Log.i("EncryptedHLS", "Executing: " + command);

            int returnCode = FFmpeg.execute(command);

            if (returnCode == 0) {
                // 4. 生成加密的 M3U8 文件
                generateEncryptedPlaylist(outputPath, keys, config);

                if (listener != null) {
                    listener.onSuccess(outputPath, keys.keyFilePath);
                }
            } else {
                if (listener != null) {
                    listener.onFailure("Encryption failed with return code: " + returnCode);
                }
            }

        } catch (Exception e) {
            Log.e("EncryptedHLS", "Encryption error", e);
            if (listener != null) {
                listener.onFailure("Encryption error: " + e.getMessage());
            }
        }
    }

    public String createKeyInfoFile(HLSEncryptionHelper.EncryptionKeys keys, String outputPath) {
        try {
            // keyinfo 文件格式: key URL | key file path | IV (optional)
            String keyInfoPath = outputPath + "/keyinfo.keyinfo";
            FileWriter writer = new FileWriter(keyInfoPath);

            // 格式: keyURL\nkeyFilePath\n[IV]
            writer.write(keys.keyFilePath + "\n");  // 密钥URL（本地文件路径）
            writer.write(keys.keyFilePath + "\n");  // 密钥文件路径
            writer.write(keys.iv + "\n");           // IV

            writer.close();
            return keyInfoPath;

        } catch (IOException e) {
            throw new RuntimeException("Failed to create keyinfo file", e);
        }
    }

    public String buildEncryptedHLSCommand(String inputPath, String outputPath,
                                           HLSConfig config, String keyInfoPath,
                                           HLSEncryptionHelper.EncryptionKeys keys) {
        StringBuilder cmd = new StringBuilder();

        cmd.append("-i ").append(escapePath(inputPath)).append(" ");

        // 视频编码设置
        cmd.append("-c:v libx264 ");
        cmd.append("-profile:v baseline ");
        cmd.append("-level 3.1 ");
        cmd.append("-pix_fmt yuv420p ");

        // 音频编码设置
        cmd.append("-c:a aac ");
        cmd.append("-ac 2 ");
        cmd.append("-ar 44100 ");

        // HLS 加密设置
        cmd.append("-f hls ");
        cmd.append("-hls_time ").append(config.getSegmentDuration()).append(" ");
        cmd.append("-hls_list_size 0 ");
        cmd.append("-hls_segment_filename ").append(escapePath(outputPath + "/segment%03d.ts")).append(" ");
        cmd.append("-hls_key_info_file ").append(escapePath(keyInfoPath)).append(" ");

        // 强制关键帧
        cmd.append("-force_key_frames \"expr:gte(t,n_forced*").append(config.getSegmentDuration()).append(")\" ");
        cmd.append("-g ").append(config.getSegmentDuration() * 30).append(" ");

        cmd.append(escapePath(outputPath + "/playlist.m3u8"));

        return cmd.toString();
    }

    public void generateEncryptedPlaylist(String outputPath,
                                          HLSEncryptionHelper.EncryptionKeys keys,
                                          HLSConfig config) {
        try {
            File playlistFile = new File(outputPath, "index.m3u8");
            File encryptedPlaylistFile = new File(outputPath, "encrypted_playlist.m3u8");

            BufferedReader reader = new BufferedReader(new FileReader(playlistFile));
            StringBuilder content = new StringBuilder();
            String line;

            // 添加加密头信息
            content.append("#EXTM3U\n");
            content.append("#EXT-X-VERSION:3\n");
            content.append("#EXT-X-MEDIA-SEQUENCE:0\n");
            content.append("#EXT-X-TARGETDURATION:").append(config.getSegmentDuration() + 1).append("\n");
            content.append("#EXT-X-PLAYLIST-TYPE:VOD\n");

            // 添加密钥信息
            content.append("#EXT-X-KEY:METHOD=AES-128,URI=\"")
                    .append("encryption.key")
                    .append("\",IV=0x")
                    .append(keys.iv)
                    .append("\n");

            // 复制原有的片段信息
            boolean isFirstSegment = true;
            while ((line = reader.readLine()) != null) {
                if (line.startsWith("#EXTINF")) {
                    content.append(line).append("\n");
                } else if (line.endsWith(".ts") && !line.startsWith("#")) {
                    content.append(line).append("\n");

                    // 在每个片段后添加密钥信息（如果需要重新加密）
                    if (isFirstSegment) {
                        isFirstSegment = false;
                    }
                }
            }

            content.append("#EXT-X-ENDLIST\n");
            reader.close();


            // === 新增：对 M3U8 内容进行加密 ===
            String originalContent = content.toString();
            Log.e("=== 新增：对 M3U8 内容进行加密 ===",originalContent);
            String encryptedContent = M3U8Encryptor.encryptM3U8Content(originalContent, keys);


            // 写入加密的播放列表
            FileWriter writer = new FileWriter(encryptedPlaylistFile);
            writer.write(encryptedContent);


            File m3u8_playlist = new File(outputPath, "m3u8_playlist.m3u8");
            FileWriter m3u8_writers = new FileWriter(m3u8_playlist);
            m3u8_writers.write(content.toString());

            writer.close();
            m3u8_writers.close();
            Log.i("EncryptedPlaylist", "Encrypted playlist generated: " + encryptedPlaylistFile.getAbsolutePath());

        } catch (IOException e) {
            Log.e("EncryptedPlaylist", "Error generating encrypted playlist", e);
        }
    }

    private String escapePath(String path) {
        return "\"" + path + "\"";
    }
}
