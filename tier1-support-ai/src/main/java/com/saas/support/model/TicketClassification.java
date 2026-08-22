package com.saas.support.model;

import dev.langchain4j.service.Description;

public class TicketClassification {
    public enum Category {
        BILLING,
        TECHNICAL,
        ACCOUNT_ACCESS,
        OUT_OF_SCOPE
    }

    @Description("The categorized domain of the ticket: BILLING, TECHNICAL, ACCOUNT_ACCESS, or OUT_OF_SCOPE")
    public Category category;

    @Description("Confidence score for classification from 0.0 to 1.0")
    public double confidence;

    @Description("Justification for this category assignment")
    public String reasoning;
}
