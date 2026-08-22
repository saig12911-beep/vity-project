package com.saas.support.service;

import com.saas.support.model.TicketClassification;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;

public interface TicketClassifier {
    @SystemMessage("You are an automated Tier-1 support classifier. "
            + "Classify the ticket into BILLING, TECHNICAL, ACCOUNT_ACCESS, or OUT_OF_SCOPE. "
            + "Return a confidence score between 0.0 and 1.0.")
    TicketClassification classify(@UserMessage String query);
}
