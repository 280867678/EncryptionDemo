package com.example.encryption;

import android.content.Context;
import android.util.Log;

//import com.arthenica.ffmpegkit.FFmpegKit;
//import com.arthenica.ffmpegkit.FFmpegSession;
//import com.arthenica.ffmpegkit.FFmpegSessionCompleteCallback;
//import com.arthenica.ffmpegkit.ReturnCode;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

public class HLSConverter {
    private Context context;

    public HLSConverter(Context context) {
        this.context = context;
    }

    public interface HLSConversionListener {
        void onSuccess(String outputPath);
        void onFailure(String error);
        void onProgress(float progress);
    }

    public void convertToHLS(String inputPath, String outputPath, HLSConfig config, HLSConversionListener listener) {
//        String ffmpegCommand = buildFFmpegCommand(inputPath, outputPath, config);



//        FFmpegSession session = FFmpegKit.executeAsync(ffmpegCommand, new FFmpegSessionCompleteCallback() {
//            @Override
//            public void apply(FFmpegSession session) {
//                ReturnCode returnCode = session.getReturnCode();
//
//                if (ReturnCode.isSuccess(returnCode)) {
//                    Log.i("HLSConverter", "HLS conversion successful");
//                    generateMasterPlaylist(outputPath, config);
//                    if (listener != null) {
//                        listener.onSuccess(outputPath);
//                    }
//                } else {
//                    String error = session.getFailStackTrace();
//                    Log.e("HLSConverter", "HLS conversion failed: " + error);
//                    if (listener != null) {
//                        listener.onFailure(error);
//                    }
//                }
//            }
//        });
    }

    public String buildFFmpegCommand(String inputPath, String outputPath, HLSConfig config) {
        StringBuilder command = new StringBuilder();

        command.append("-i ").append(inputPath).append(" ");
        command.append("-c:v libx264 ");
        command.append("- c:a aac ");
//        command.append("-profile:v baseline ");
//        command.append("-level 3.0 ");
        command.append("-start_number 0 ");
        command.append("-hls_time ").append(config.getSegmentDuration()).append(" ");
        command.append("-hls_list_size 0 ");
        command.append("-f hls ");

        // 添加分辨率设置
//        if (config.getWidth() > 0 && config.getHeight() > 0) {
//            command.append("-vf scale=").append(config.getWidth()).append(":").append(config.getHeight()).append(" ");
//        }
        command.append("-s ").append("1280x720").append(" ");
        // 设置码率
        if (config.getVideoBitrate() > 0) {
            command.append("-b:v ").append("1500k").append(" ");
        }


        if (config.getAudioBitrate() > 0) {
            command.append("-b:a ").append("1280k").append(" ");
        }



        command.append(outputPath).append("/playlist.m3u8");

        return command.toString();
    }

//    private static String buildWatermarkCommand(VideoFile file, VideoTimeRange timeRange, String outputPath, String fontPath) {
//        FFmpegKitConfig.setFontconfigConfigurationPath(fontPath);
//
//        String drawtextFilter = String.format(
//                "drawtext=text='%s':fontfile=%s:fontcolor=white:fontsize=20:x=0:y=30",
//                DEFAULT_WATERMARK, fontPath
//        );
//
//        List<String> commandList = new ArrayList<>();
//        commandList.add("-ss");                              // 指定输入文件的开始时间，格式：HH:MM:SS
//        commandList.add(timeRange.startTime);
//        commandList.add("-i");                               // 输入文件路径
//        commandList.add(file.filePath);
//        commandList.add("-t");                               // 指定持续时间，格式：HH:MM:SS
//        commandList.add(timeRange.durationStr);
//        commandList.add("-vf");                              // 视频滤镜，用于添加水印文字
//        commandList.add(drawtextFilter);
//        commandList.add("-c:v");                             // 视频编码器设置
//        commandList.add(VIDEO_CODEC);                        // 使用H.264软件编码器
//        commandList.add("-preset");                          // 编码速度预设
//        commandList.add(VIDEO_PRESET);                       // ultrafast：最快编码速度，文件稍大
//        commandList.add("-crf");                             // 恒定质量因子（0-51，越小质量越好）
//        commandList.add(String.valueOf(VIDEO_CRF));          // 23：平衡质量和文件大小的推荐值
//        commandList.add("-c:a");                             // 音频编码器设置
//        commandList.add("copy");                             // 直接复制音频流，不重新编码
//        commandList.add("-r");
//        commandList.add("20");                               // 每秒20帧
//        commandList.add("-avoid_negative_ts");               // 避免负时间戳问题
//        commandList.add("make_zero");                        // 将负时间戳调整为0
//        commandList.add(outputPath);                         // 输出文件路径
//
//        return String.join(" ", commandList);
//    }



    private void generateMasterPlaylist(String outputPath, HLSConfig config) {
        try {
            StringBuilder playlist = new StringBuilder();
            playlist.append("#EXTM3U\n");
            playlist.append("#EXT-X-VERSION:3\n");

            // 添加流信息
            playlist.append(String.format("#EXT-X-STREAM-INF:BANDWIDTH=%d,RESOLUTION=%dx%d\n",
                    config.getVideoBitrate(), config.getWidth(), config.getHeight()));
            playlist.append("playlist.m3u8\n");

            File masterFile = new File(outputPath, "master.m3u8");
            FileWriter writer = new FileWriter(masterFile);
            writer.write(playlist.toString());
            writer.close();

            Log.i("HLSConverter", "Master playlist generated: " + masterFile.getAbsolutePath());
        } catch (IOException e) {
            Log.e("HLSConverter", "Error writing master playlist", e);
        }
    }
}