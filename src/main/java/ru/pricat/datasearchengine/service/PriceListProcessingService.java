package ru.pricat.datasearchengine.service;

import ru.pricat.datasearchengine.model.PriceItemMessage;
import ru.pricat.datasearchengine.model.PriceListCurrentState;

import java.util.List;
import java.util.UUID;

public interface PriceListProcessingService {

    void processPriceList(String company, UUID batchId, List<PriceItemMessage> messages);

    record PriceListDelta(
            List<PriceListCurrentState> addedProducts,
            List<PriceListCurrentState> updatedProducts,
            List<String> deletedProductIds
    ) {
        public int totalChanges() {
            return addedProducts.size() + updatedProducts.size() + deletedProductIds.size();
        }
    }
}
