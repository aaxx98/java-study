package com.example.issue.repository;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class CouponRedisRepository {

  private final RedisTemplate<String, String> redisTemplate;

  // Queue의 대기열에 추가 (Producer)
  public void pushToQueue(Long userId) {
    redisTemplate.opsForList().rightPush("coupon_queue", String.valueOf(userId));
  }

  // Queue에서 꺼냄 (Consumer)
  public Long popFromQueue() {
    String userIdStr = redisTemplate.opsForList().leftPop("coupon_queue");
    if(userIdStr == null) {
      return null;
    }
    return Long.valueOf(userIdStr);
  }

  // Queue의 크기 확인
  public Long getSize() {
    Long size = redisTemplate.opsForList().size("coupon_queue");
    return size;
  }
}
