package org.jeecg.modules.service.impl;


import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.modules.service.FileCompress;
import org.springframework.stereotype.Component;
import ws.schild.jave.Encoder;
import ws.schild.jave.EncoderException;
import ws.schild.jave.MultimediaObject;
import ws.schild.jave.encode.AudioAttributes;
import ws.schild.jave.encode.EncodingAttributes;
import ws.schild.jave.encode.VideoAttributes;

import java.io.File;

/**
 * 视频文件压缩  目前仅MP4文件
 * @author 13603
 */
@Component("video")
@Slf4j
public class VideoCompress implements FileCompress {

    /**
     * 压缩
     * @param source 源文件
     * @param target 目标文件
     */
    @Override
    public void compress(File source, File target) {
        log.info("MP4文件开始压缩");
        // TODO 音频编码属性配置
        AudioAttributes audio = new AudioAttributes();
        // 使用MP3编码
        audio.setCodec("libmp3lame");
        // 设置音频比特率为128kbps
        audio.setBitRate(128000);
        // 双声道立体声
        audio.setChannels(2);
        // 设置采样率为44.1kHz
        audio.setSamplingRate(44100);

        //TODO 视频编码属性配置
        VideoAttributes video = new VideoAttributes();
        // 使用H.264编码
        video.setCodec("libx264");
        // 设置视频比特率为1Mbps（这个值可以根据需要调整） 调大文件大 调小文件小
        video.setBitRate(1000000);
        // 设置帧率为24fps
        video.setFrameRate(24);

        // 编码设置
        EncodingAttributes attr = new EncodingAttributes();
        attr.setOutputFormat("mp4");
        attr.setAudioAttributes(audio);
        attr.setVideoAttributes(video);
        // 创建编码器实例
        Encoder encoder = new Encoder();
        try {
            // 执行编码
            encoder.encode(new MultimediaObject(source), target, attr);
        } catch (EncoderException e) {
            // 处理编码异常
            e.printStackTrace();
            log.info("视频文件压缩错误！！");
            throw new JeecgBootException("视频文件压缩错误！！");
        }
        log.info("MP4文件开始压缩结束");
    }

    /**
     * 压缩
     * @param sourcePath 原文件路径
     * @param targetPath 压缩文件路径
     */
    @Override
    public void compress(String sourcePath, String targetPath) {
        // 压缩前文件路径
        File source = new File(sourcePath);
        // 压缩后的文件路径
        File target = new File(targetPath);
        this.compress(source,target);
    }
}
