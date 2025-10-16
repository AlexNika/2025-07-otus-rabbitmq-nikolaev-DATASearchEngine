package ru.pricat.datasearchengine.service;

public interface ElasticsearchIndexService {
    void applyDelta(String company, PriceListProcessingService.PriceListDelta delta);
}
