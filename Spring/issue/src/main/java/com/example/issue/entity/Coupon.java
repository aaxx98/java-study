package com.example.issue.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Version;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.boot.autoconfigure.web.WebProperties.Resources.Chain.Strategy;

@Entity
@Data
@NoArgsConstructor
public class Coupon {
  @Id
  @GeneratedValue(strategy=GenerationType.IDENTITY)
  private Long id;
  private String name;
  private int quantity;

  public Coupon(String name, int quantity) {
    this.name = name;
    this.quantity = quantity;
  }

  // 낙관적 락을 위한 버전 관리 field
  @Version
  private Long version;
}
