package com.example.issue.service;

import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Component;

// 낙관적 락 방식으로 CouponService의 예외를 감지하고 재시도
@Component
@RequiredArgsConstructor
public class CouponFacade {

  private final CouponService couponService;
  private final RedissonClient redissonClient;

  public void issueOptimistic(Long couponId) throws InterruptedException {
    // 특정 스레드가 호출하면 성공할 때 까지 반복적으로 재시도
    while(true) {
      try {
        couponService.issueOptimistic(couponId);
        break;
      } catch(ObjectOptimisticLockingFailureException e) { // 낙관적 락 실패 시 발생하는 예외
        // 충돌 발생 시
        Thread.sleep(50); // 잠시 대기.. while문 내에서 다시 반복하여 재시도
      } catch(Exception e) {
        break;
      }
    }
  }

  public void issueDistributedLock(Long couponId) {
    RLock lock = redissonClient.getLock("coupon_lock:" + couponId); // lock 이름 설정

    try { // 락 획득 시도 - waitTime(10초) 동안 기다려서 받고, leaseTime(1초) 후 반납(무한점유 방지)
      boolean available = lock.tryLock(10, 1, TimeUnit.SECONDS);
      if( !available ) { // 락 획득 실패
        System.out.println("현재 사용자가 너무 많습니다.");
        // 재시도 또는 종료
        return;
      }
      couponService.issueDistributedLock(couponId);
    } catch (Exception e) {
      throw new RuntimeException(e);
    } finally {
      if(lock.isLocked() && lock.isHeldByCurrentThread()) {
        lock.unlock(); // 락 반납
      }
    }
  }
}
