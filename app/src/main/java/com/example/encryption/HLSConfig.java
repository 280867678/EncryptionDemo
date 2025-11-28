package com.example.encryption;

public class HLSConfig {
    private int segmentDuration = 10;     // 切片时长（秒）
    private int width = 1280;             // 输出宽度
    private int height = 720;             // 输出高度
    private int videoBitrate = 1500000;   // 视频码率
    private int audioBitrate = 128000;    // 音频码率

    public HLSConfig() {}

    // Getters and Setters
    public int getSegmentDuration() { return segmentDuration; }
    public void setSegmentDuration(int segmentDuration) {
        this.segmentDuration = segmentDuration;
    }

    public int getWidth() { return width; }
    public void setWidth(int width) { this.width = width; }

    public int getHeight() { return height; }
    public void setHeight(int height) { this.height = height; }

    public int getVideoBitrate() { return videoBitrate; }
    public void setVideoBitrate(int videoBitrate) { this.videoBitrate = videoBitrate; }

    public int getAudioBitrate() { return audioBitrate; }
    public void setAudioBitrate(int audioBitrate) { this.audioBitrate = audioBitrate; }
}
