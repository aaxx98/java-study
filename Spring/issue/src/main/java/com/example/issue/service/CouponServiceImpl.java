package com.example.issue.service;

import com.example.issue.entity.Coupon;
import com.example.issue.repository.CouponRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CouponServiceImpl implements CouponService{

  private final CouponRepository couponRepository;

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
}
