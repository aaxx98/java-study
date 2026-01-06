package com.example.issue.service;

import com.example.issue.entity.Coupon;
import com.example.issue.exception.SoldoutException;
import com.example.issue.repository.CouponRedisRepository;
import com.example.issue.repository.CouponRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CouponServiceImpl implements CouponService{

  private final CouponRepository couponRepository;
  private final CouponRedisRepository couponRedisRepository;

  @Override
  @Transactional
  public void issue(Long couponId) {
    Coupon coupon = couponRepository.findById(couponId)
        .orElseThrow(()-> new IllegalArgumentException("쿠폰 ID가 존재하지 않습니다."));

    coupon.setQuantity(coupon.getQuantity()-1);

    // 동시성 테스트를 위한 delay
    try{
      Thread.sleep(100);
    }catch(InterruptedException e) {
        e.printStackTrace();
    }

    couponRepository.saveAndFlush(coupon);
  }

  @Override
  @Transactional
  public void issuePessimistic(Long couponId) {
    Coupon coupon = couponRepository.findByIdWithLock(couponId)
        .orElseThrow(()-> new IllegalArgumentException("쿠폰 ID가 존재하지 않습니다."));

    coupon.setQuantity(coupon.getQuantity()-1);

    // 동시성 테스트를 위한 delay
    try{
      Thread.sleep(100);
    }catch(InterruptedException e) {
      e.printStackTrace();
    }

    couponRepository.saveAndFlush(coupon);
  }

  @Override
  @Transactional
  public void issueOptimistic(Long couponId) {
    Coupon coupon = couponRepository.findById(couponId)
        .orElseThrow(()-> new IllegalArgumentException("쿠폰 ID가 존재하지 않습니다."));

    coupon.setQuantity(coupon.getQuantity()-1);

    // 동시성 테스트를 위한 delay
    try{
      Thread.sleep(100);
    }catch(InterruptedException e) {
      e.printStackTrace();
    }

    couponRepository.saveAndFlush(coupon);
  }

  @Override
  @Transactional
  public void issueDistributedLock(Long couponId) {
    Coupon coupon = couponRepository.findById(couponId)
        .orElseThrow(()-> new IllegalArgumentException("쿠폰 ID가 존재하지 않습니다."));

    coupon.setQuantity(coupon.getQuantity()-1);

    // 동시성 테스트를 위한 delay
    try{
      Thread.sleep(100);
    }catch(InterruptedException e) {
      e.printStackTrace();
    }

    couponRepository.saveAndFlush(coupon);
  }

  @Override
  public void apply(Long userId) { // Queue: Producer
    couponRedisRepository.pushToQueue(userId);
  }

  @Override
  @Transactional
  public void publish(Long userId) { // Queue: Consumer
    Coupon coupon = couponRepository.findById(1L)
        .orElseThrow();

    // 단순 동시성 제어가 가인 100개 선착순 제한 로직 추가
    if(coupon.getQuantity() <= 0) {
      throw new SoldoutException("[ "+ coupon.getName() +" ]"+" 쿠폰이 모두 소진되었습니다!");
    }

    coupon.setQuantity(coupon.getQuantity()-1);
    System.out.println(coupon.getName() + " 발급 완료... " + userId + " / 잔여 수량: " + coupon.getQuantity());
  }
}
