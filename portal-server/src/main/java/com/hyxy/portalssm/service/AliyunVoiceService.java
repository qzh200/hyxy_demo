package com.hyxy.portalssm.service;


import com.hyxy.portalssm.dto.VoiceCallResult;

public interface AliyunVoiceService {

  /**
   * 向指定手机拨打 TTS 语音通知
   *
   * @param phone        被叫号码
   * @param voiceContent 完整播报文字（content 模式）
   * @param areaName     机房区域
   * @param roomName     机房名称
   * @param warnParam    报警参数
   * @param exceedValue  超出值
   */
  VoiceCallResult singleCallByTts(String phone, String voiceContent,
                                  String areaName, String roomName,
                                  String warnParam, String exceedValue);
}
