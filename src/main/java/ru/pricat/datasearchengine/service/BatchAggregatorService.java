package ru.pricat.datasearchengine.service;

import ru.pricat.datasearchengine.model.PriceItemMessage;

public interface BatchAggregatorService {
    void addMessage(PriceItemMessage message);
}
