package com.mycom.myapp.controller;

import com.mycom.myapp.service.SlackApiService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SlackMessageController {
  private final SlackApiService slackApiService;

  public SlackMessageController(SlackApiService slackApiService) {
    this.slackApiService = slackApiService;
  }

  @GetMapping("/notify")
  public String sendSlackNotification() {
    slackApiService.sendMessage("알림: \uD83D\uDD14SpringBootApiTestApp에서 메세지를 전송했습니다.");
    return "Slack에 메세지 전송 완료";
  }
}
