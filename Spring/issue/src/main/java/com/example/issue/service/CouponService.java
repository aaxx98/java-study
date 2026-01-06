package com.example.issue.service;

public interface CouponService {
  void issue(Long couponId);
  void issuePessimistic(Long couponId);
  void issueOptimistic(Long couponId);
  void issueDistributedLock(Long couponId);

  void apply(Long userId); // 요청 및 줄서기
  void publish(Long userId); // 선착순 발급
}
