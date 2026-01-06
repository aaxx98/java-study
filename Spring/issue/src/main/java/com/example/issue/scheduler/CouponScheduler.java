package com.example.issue.scheduler;

import com.example.issue.exception.SoldoutException;
import com.example.issue.repository.CouponRedisRepository;
import com.example.issue.service.CouponService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

// 스프링에서 제공하는 간단한 배치 작업 용도 @Scheduled
// redis queue에 있는 userId를 순차적으로 가져와서 couponService의 publish 호출
@Component
@RequiredArgsConstructor
public class CouponScheduler {
  private final CouponRedisRepository couponRedisRepository;
  private final CouponService couponService;

  private boolean isSoldOut = false;

  @Scheduled(fixedDelay = 100) // 1/10초 마다 호출
  public void couponEventScheduler() {
    // 메서드가 끝날 때 까지 반복적으로 redis queue에서 userId를 꺼내서 couponService.publish() 호출
    while (true) {
      Long userId = couponRedisRepository.popFromQueue();
      if(userId == null) {
        break; // 종료하고 다음 스케줄에서 다시 작업
      }
      if( isSoldOut ) {
        // 다양한 비즈니스로직 및 처리 방식이 들어갈 수 있음
        // userId 요청 시점에 soldOut 된 상태를 DB 또는 파일 저장해서 이후 요청에 대응
        continue;
      }

      try {
        couponService.publish(userId);
      } catch (SoldoutException e) {
        isSoldOut = true; // 스케줄 처리 중단을 위해 flag 변경
        System.out.println("선착순 쿠폰이 마감되었습니다.");
      } catch (Exception e) {
        e.printStackTrace();
      }
    }
  }
}
