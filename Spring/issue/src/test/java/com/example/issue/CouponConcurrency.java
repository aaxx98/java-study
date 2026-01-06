package com.example.issue;


import static org.assertj.core.api.Assertions.assertThat;
import com.example.issue.entity.Coupon;
import com.example.issue.repository.CouponRedisRepository;
import com.example.issue.repository.CouponRepository;
import com.example.issue.service.CouponFacade;
import com.example.issue.service.CouponService;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.RedisTemplate;

@SpringBootTest
public class CouponConcurrency {
  @Autowired
  private CouponService couponService;
  @Autowired
  private CouponFacade couponFacade;

  @Autowired
  private CouponRepository couponRepository;
  @Autowired
  private CouponRedisRepository couponRedisRepository;
  @Autowired
  private RedisTemplate<String, String> redisTemplate;


  int initialQuantity = 100;
  @BeforeEach
  void setUp() {
    couponRepository.save(new Coupon("100명 선착순 쿠폰", initialQuantity));
    redisTemplate.delete("coupon_queue");
  }

  @Test
  void 동시성_테스트() throws Exception {
    Long couponId = 1L;

    int threadCount = 1000;
    ExecutorService executorService = Executors.newFixedThreadPool(32);
    CountDownLatch latch = new CountDownLatch(threadCount);

    AtomicInteger successCount = new AtomicInteger(0);
    AtomicInteger failCount = new AtomicInteger(0);

    for (int i = 0; i < threadCount; i++) {
      executorService.submit(() -> {
        try {
          couponService.issue(couponId);
          successCount.incrementAndGet();
        } catch (Exception e) {
          failCount.incrementAndGet();
        } finally {
          latch.countDown();
        }
      });
    }

    latch.await();
    executorService.shutdown();

    // then
    Coupon coupon = couponRepository.findById(couponId)
        .orElseThrow();

    System.out.println("성공 요청 수 = " + successCount.get());
    System.out.println("실패 요청 수 = " + failCount.get());
    System.out.println("남은 쿠폰 수량 = " + coupon.getQuantity());

    assertThat(successCount.get()).isEqualTo(initialQuantity);
    assertThat(failCount.get()).isEqualTo(threadCount - initialQuantity);
    assertThat(coupon.getQuantity()).isEqualTo(0);
  }

  @Test
  void 비관적_락_테스트() throws Exception {
    Long couponId = 1L;

    int threadCount = 1000;
    ExecutorService executorService = Executors.newFixedThreadPool(32);
    CountDownLatch latch = new CountDownLatch(threadCount);

    AtomicInteger successCount = new AtomicInteger(0);
    AtomicInteger failCount = new AtomicInteger(0);

    for (int i = 0; i < threadCount; i++) {
      executorService.submit(() -> {
        try {
          couponService.issuePessimistic(couponId);
          successCount.incrementAndGet();
        } catch (Exception e) {
          failCount.incrementAndGet();
        } finally {
          latch.countDown();
        }
      });
    }

    latch.await();
    executorService.shutdown();

    // then
    Coupon coupon = couponRepository.findById(couponId)
        .orElseThrow();

    System.out.println("성공 요청 수 = " + successCount.get());
    System.out.println("실패 요청 수 = " + failCount.get());
    System.out.println("남은 쿠폰 수량 = " + coupon.getQuantity());

    assertThat(successCount.get()).isEqualTo(initialQuantity);
    assertThat(failCount.get()).isEqualTo(threadCount - initialQuantity);
    assertThat(coupon.getQuantity()).isEqualTo(0);
  }

  @Test
  void 낙관적_락_테스트() throws Exception {
    Long couponId = 1L;

    int threadCount = 1000;
    ExecutorService executorService = Executors.newFixedThreadPool(32);
    CountDownLatch latch = new CountDownLatch(threadCount);

    AtomicInteger successCount = new AtomicInteger(0);
    AtomicInteger failCount = new AtomicInteger(0);

    for (int i = 0; i < threadCount; i++) {
      executorService.submit(() -> {
        try {
          couponFacade.issueOptimistic(couponId);
          successCount.incrementAndGet();
        } catch (Exception e) {
          failCount.incrementAndGet();
        } finally {
          latch.countDown();
        }
      });
    }

    latch.await();
    executorService.shutdown();

    // then
    Coupon coupon = couponRepository.findById(couponId)
        .orElseThrow();

    System.out.println("성공 요청 수 = " + successCount.get());
    System.out.println("실패 요청 수 = " + failCount.get());
    System.out.println("남은 쿠폰 수량 = " + coupon.getQuantity());

    assertThat(successCount.get()).isEqualTo(initialQuantity);
    assertThat(failCount.get()).isEqualTo(threadCount - initialQuantity);
    assertThat(coupon.getQuantity()).isEqualTo(0);
  }

  @Test
  void 분산_락_테스트() throws Exception {
    Long couponId = 1L;

    int threadCount = 1000;
    ExecutorService executorService = Executors.newFixedThreadPool(32);
    CountDownLatch latch = new CountDownLatch(threadCount);

    AtomicInteger successCount = new AtomicInteger(0);
    AtomicInteger failCount = new AtomicInteger(0);

    for (int i = 0; i < threadCount; i++) {
      executorService.submit(() -> {
        try {
          couponFacade.issueDistributedLock(couponId);
          successCount.incrementAndGet();
        } catch (Exception e) {
          failCount.incrementAndGet();
        } finally {
          latch.countDown();
        }
      });
    }

    latch.await();
    executorService.shutdown();

    // then
    Coupon coupon = couponRepository.findById(couponId)
        .orElseThrow();

    System.out.println("성공 요청 수 = " + successCount.get());
    System.out.println("실패 요청 수 = " + failCount.get());
    System.out.println("남은 쿠폰 수량 = " + coupon.getQuantity());

    assertThat(successCount.get()).isEqualTo(initialQuantity);
    assertThat(failCount.get()).isEqualTo(threadCount - initialQuantity);
    assertThat(coupon.getQuantity()).isEqualTo(0);
  }

  @Test
  void 선착순_큐_테스트() throws Exception {
    Long couponId = 1L;

    int threadCount = 1000;
    ExecutorService executorService = Executors.newFixedThreadPool(32);
    CountDownLatch latch = new CountDownLatch(threadCount);

    for (int i = 0; i < threadCount; i++) {
      long userId = i;
      executorService.submit(() -> {
        try {
          couponService.apply(userId);
        } catch (Exception e) {
          e.printStackTrace();
        } finally {
          latch.countDown();
        }
      });
    }

    latch.await();

    /// 1000명의 대기열
    // Scheduler 실행 시간 부여 (10초)
    Thread.sleep(10000);

    executorService.shutdown();

    // then
    Coupon coupon = couponRepository.findById(couponId)
        .orElseThrow();

    System.out.println("남은 쿠폰 수량 = " + coupon.getQuantity());
    assertThat(coupon.getQuantity()).isEqualTo(0);
  }
}
