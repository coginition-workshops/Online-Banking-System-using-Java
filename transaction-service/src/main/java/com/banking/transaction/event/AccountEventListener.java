package com.banking.transaction.event;

import com.banking.transaction.dto.CreateTransactionRequest;
import com.banking.transaction.entity.TransactionType;
import com.banking.transaction.service.TransactionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "app.rabbitmq.enabled", havingValue = "true", matchIfMissing = false)
public class AccountEventListener {

    private static final Logger log = LoggerFactory.getLogger(AccountEventListener.class);

    private final TransactionService transactionService;

    public AccountEventListener(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @RabbitListener(queues = "${app.rabbitmq.queue:account-events-queue}", containerFactory = "rabbitListenerContainerFactory")
    public void handleAccountEvent(AccountEvent event) {
        log.info("Received account event: {} for customer: {}", event.eventType(), event.customerId());

        try {
            TransactionType transactionType = mapEventToTransactionType(event.eventType());

            if (transactionType != null) {
                CreateTransactionRequest request = createTransactionRequest(event, transactionType);
                transactionService.createTransaction(request);
                log.info("Transaction recorded for event: {}", event.eventType());
            } else {
                log.debug("Event type {} does not require transaction recording", event.eventType());
            }
        } catch (Exception e) {
            log.error("Failed to process account event: {}", event, e);
        }
    }

    private TransactionType mapEventToTransactionType(String eventType) {
        return switch (eventType) {
            case AccountEvent.EVENT_DEPOSIT -> TransactionType.DEPOSIT;
            case AccountEvent.EVENT_WITHDRAWAL -> TransactionType.WITHDRAWAL;
            case AccountEvent.EVENT_TRANSFER -> TransactionType.TRANSFER;
            default -> null;
        };
    }

    private CreateTransactionRequest createTransactionRequest(AccountEvent event, TransactionType transactionType) {
        String fromAccount = null;
        String toAccount = null;

        switch (transactionType) {
            case DEPOSIT -> toAccount = event.accountNumber();
            case WITHDRAWAL -> fromAccount = event.accountNumber();
            case TRANSFER -> {
                fromAccount = event.accountNumber();
                toAccount = event.description();
            }
            default -> {
            }
        }

        return new CreateTransactionRequest(
                transactionType,
                event.amount(),
                fromAccount,
                toAccount,
                event.customerId(),
                event.description()
        );
    }
}
