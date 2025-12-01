package com.buyticket.service;

import com.buyticket.model.Coupon;
import com.buyticket.repository.CouponRepository;
import org.springframework.stereotype.Service;

@Service
public class CouponService {

    private final CouponRepository couponRepository;

    public CouponService(CouponRepository couponRepository) {
        this.couponRepository = couponRepository;
    }

    public int resolveDiscountRate(String code) {
        if (code == null || code.isBlank()) {
            return 0;
        }
        return couponRepository.findByCodeIgnoreCase(code)
                .filter(Coupon::isActive)
                .map(Coupon::getDiscountRate)
                .orElse(0);
    }
}

