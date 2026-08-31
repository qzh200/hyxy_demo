package com.hyxy.portalssm.service.impl;

import com.aliyun.dyvmsapi20170525.Client;
import com.aliyun.dyvmsapi20170525.models.SingleCallByTtsRequest;
import com.aliyun.dyvmsapi20170525.models.SingleCallByTtsResponse;
import com.aliyun.teaopenapi.models.Config;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hyxy.portalssm.config.AliyunVoiceProperties;
import com.hyxy.portalssm.dto.VoiceCallResult;
import com.hyxy.portalssm.service.AliyunVoiceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AliyunVoiceServiceImpl implements AliyunVoiceService {

  private final AliyunVoiceProperties properties;
  private final ObjectMapper objectMapper = new ObjectMapper();

  @Override
  public VoiceCallResult singleCallByTts(String phone, String voiceContent,
                                         String areaName, String roomName,
                                         String warnParam, String exceedValue) {
    if (!StringUtils.hasText(phone)) {
      return VoiceCallResult.fail("负责人手机号为空");
    }
    if (!properties.isEnabled()
        || !StringUtils.hasText(properties.getAccessKeyId())
        || !StringUtils.hasText(properties.getAccessKeySecret())
        || !StringUtils.hasText(properties.getTtsCode())) {
      String mockId = "MOCK-" + UUID.randomUUID().toString().replace("-", "").substring(0, 16);
      log.info("[语音模拟] phone={}, content={}", phone, voiceContent);
      return VoiceCallResult.mock(mockId, "未启用阿里云语音或凭证未配置，已模拟拨打");
    }
    try {
      Client client = createClient();
      SingleCallByTtsRequest request = new SingleCallByTtsRequest()
          .setCalledNumber(phone.trim())
          .setTtsCode(properties.getTtsCode())
          .setTtsParam(buildTtsParam(voiceContent, areaName, roomName, warnParam, exceedValue));
      if (StringUtils.hasText(properties.getCalledShowNumber())) {
        request.setCalledShowNumber(properties.getCalledShowNumber());
      }
      SingleCallByTtsResponse response = client.singleCallByTts(request);
      if (response == null || response.getBody() == null) {
        return VoiceCallResult.fail("阿里云无响应");
      }
      String code = response.getBody().getCode();
      String callId = response.getBody().getCallId();
      String message = response.getBody().getMessage();
      if ("OK".equalsIgnoreCase(code)) {
        return VoiceCallResult.success(callId, message != null ? message : "呼叫成功");
      }
      return VoiceCallResult.fail(code + ": " + message);
    } catch (Exception e) {
      log.error("阿里云语音拨打失败 phone={}", phone, e);
      return VoiceCallResult.fail(e.getMessage());
    }
  }

  private Client createClient() throws Exception {
    Config config = new Config()
        .setAccessKeyId(properties.getAccessKeyId())
        .setAccessKeySecret(properties.getAccessKeySecret());
    config.endpoint = properties.getEndpoint();
    return new Client(config);
  }

  private String buildTtsParam(String voiceContent, String areaName, String roomName,
                               String warnParam, String exceedValue) throws Exception {
    Map<String, String> map = new HashMap<>(4);
    if ("multi".equalsIgnoreCase(properties.getTtsParamMode())) {
      map.put("area", nullToEmpty(areaName));
      map.put("room", nullToEmpty(roomName));
      map.put("param", nullToEmpty(warnParam));
      map.put("value", nullToEmpty(exceedValue));
    } else {
      map.put("content", nullToEmpty(voiceContent));
    }
    return objectMapper.writeValueAsString(map);
  }

  private String nullToEmpty(String s) {
    return s == null ? "" : s;
  }
}
