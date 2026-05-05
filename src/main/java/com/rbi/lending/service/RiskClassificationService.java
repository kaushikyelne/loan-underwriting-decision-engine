package com.rbi.lending.service;

import com.rbi.lending.domain.RiskBand;
import org.springframework.stereotype.Service;

@Service
public class RiskClassificationService {

    public RiskBand classify(int creditScore) {
        if (creditScore >= 750) {
            return RiskBand.LOW;
        }
        if (creditScore >= 650) {
            return RiskBand.MEDIUM;
        }
        return RiskBand.HIGH;
    }
}
