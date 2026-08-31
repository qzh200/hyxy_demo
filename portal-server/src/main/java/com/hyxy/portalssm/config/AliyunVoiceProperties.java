package com.hyxy.portalssm.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "aliyun.voice")
public class AliyunVoiceProperties {

  /** false 时仅模拟拨打并写记录，不调阿里云 */
  private boolean enabled = false;

  private String accessKeyId = "";

  private String accessKeySecret = "";

  private String endpoint = "dyvmsapi.aliyuncs.com";

  /** 审核通过的 TTS 模板 ID，如 TTS_xxxx */
  private String ttsCode = "";

  /** 专属模式显号，公共模式可留空 */
  private String calledShowNumber = "";

  /**
   * 模板变量模式：
   * content - 单变量 {"content":"完整播报文字"}
   * multi - 多变量 {"area","room","param","value"}
   */
  private String ttsParamMode = "content";
}
