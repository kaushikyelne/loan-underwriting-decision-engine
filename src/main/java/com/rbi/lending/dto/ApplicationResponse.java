package com.rbi.lending.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.rbi.lending.domain.ApplicationStatus;
import com.rbi.lending.domain.RiskBand;

import java.util.List;
import java.util.UUID;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApplicationResponse(
        UUID applicationId,
        ApplicationStatus status,
        @JsonInclude(JsonInclude.Include.ALWAYS)
        RiskBand riskBand,
        OfferDto offer,
        List<String> rejectionReasons
) {
}
