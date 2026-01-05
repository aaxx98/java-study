package com.mycom.myapp.service;

import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
public class SlackApiServiceImpl implements SlackApiService{

  @Value("${slack.bot.token}")
  private String slackBotToken;

  @Value("${slack.bot.channel}")
  private String slackChannel;

  private final WebClient webClient;

  public SlackApiServiceImpl() {
    this.webClient = WebClient.builder()
        .baseUrl("https://slack.com/api")
        .defaultHeader("Content-Type", "application/json; charset=utf-8")
        .build();
  }

  @Override
  public void sendMessage(String message) {
    sendMessageToChannel(slackBotToken, slackChannel, message);
  }

  private void sendMessageToChannel(String token, String channel, String message)  {
    webClient.post()
        .uri("/chat.postMessage")
        .header("Authorization", "Bearer " + token)
        .bodyValue(Map.of(
            "channel", channel,
            "text", message
        ))
        .retrieve()
        .bodyToMono(String.class)
        .doOnSuccess(res -> System.out.println("Success Response: " + res))
        .doOnError(err -> System.err.println("Error Response: " + err.getMessage()))
        .subscribe();
  }
}
