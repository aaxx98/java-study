package com.example.issue.service;

public interface CouponService {
  void issue(Long couponId);
  void issuePessimistic(Long couponId);
  void issueOptimistic(Long couponId);
  void issueDistributedLock(Long couponId);
}
