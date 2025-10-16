package ru.pricat.datasearchengine.service;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.pricat.datasearchengine.model.PriceItemMessage;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@SuppressWarnings("SpellCheckingInspection")
public class BatchAggregatorServiceImpl implements BatchAggregatorService {

    final Map<UUID, AggregationContext> aggregationContexts = new ConcurrentHashMap<>();

    final PriceListProcessingService pricelistProcessingService;

    @Override
    public void addMessage(PriceItemMessage message) {
        if (!message.isValid()) {
            log.warn("Пропущено невалидное сообщение: messageId={}", message.messageId());
            return;
        }
        UUID batchId = message.batchId();
        AggregationContext context = aggregationContexts.computeIfAbsent(
                batchId,
                id -> new AggregationContext(message.totalItemsInBatch(), message.company())
        );
        synchronized (context) {
            context.addMessage(message);
            log.debug("Батч {}: получено {}/{} сообщений", batchId, context.getReceivedCount(), context.getTotalCount());

            if (context.isComplete()) {
                aggregationContexts.remove(batchId);
                log.info("Батч {} завершён. Запуск обработки...", batchId);
                pricelistProcessingService.processPriceList(context.getCompany(), batchId, context.getMessages());
            }
        }
    }

    @Getter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    private static class AggregationContext {

        final int totalCount;

        final String company;

        final List<PriceItemMessage> messages = new CopyOnWriteArrayList<>();

        public AggregationContext(int totalCount, String company) {
            this.totalCount = totalCount;
            this.company = company;
        }

        public synchronized void addMessage(PriceItemMessage message) {
            messages.add(message);
        }

        public boolean isComplete() {
            return messages.size() >= totalCount;
        }

        public int getReceivedCount() {
            return messages.size();
        }
    }
}
