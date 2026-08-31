package com.hyxy.portalssm.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VoiceCallResult {

  /** 0失败 1成功 2模拟成功 */
  private int status;

  private String callId;

  private String msg;

  public static VoiceCallResult success(String callId, String msg) {
    return new VoiceCallResult(1, callId, msg);
  }

  public static VoiceCallResult mock(String callId, String msg) {
    return new VoiceCallResult(2, callId, msg);
  }

  public static VoiceCallResult fail(String msg) {
    return new VoiceCallResult(0, null, msg);
  }
}
