package com.saas.support.model;

import java.util.List;

public record SupportResponse(
    String category,
    boolean escalatedToHuman,
    String escalationReason,
    double confidenceScore,
    String answer,
    List<String> sources
) {}
