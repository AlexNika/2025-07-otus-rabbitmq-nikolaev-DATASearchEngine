package ru.pricat.datasearchengine.config;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Getter
@Setter
@Component
@FieldDefaults(level = AccessLevel.PRIVATE)
@ConfigurationProperties(prefix = "app.rabbitmq")
public class RabbitMQProperties {
    String exchangeName;
    String queueName;
    String queueType;
    int deliveryLimit;
    int messageTTL;
    String routingKey;
    String dlExchangeName;
    String dlQueueName;
    String dlQueueType;
    int dlMessageTTL;
    String dlRoutingKey;
    int retryMaxAttempts;
    long retryInitialInterval;
    double retryMultiplier;
    long retryMaxInterval;
}
