package uk.gov.companieshouse.filing.received;

import org.springframework.stereotype.Component;
import uk.gov.companieshouse.api.chskafka.MessageSend;
import uk.gov.companieshouse.api.model.transaction.Transaction;
import uk.gov.companieshouse.filing.common.Service;
import uk.gov.companieshouse.filing.common.client.KafkaApiClient;
import uk.gov.companieshouse.filing.common.client.TransactionsApiClient;
import uk.gov.companieshouse.filing.received.mapper.FilingReceivedMapper;
import uk.gov.companieshouse.filing.received.recipient.RecipientResolverService;

@Component
public class FilingReceivedService implements Service<FilingReceived> {

    private final TransactionsApiClient transactionsApiClient;
    private final FilingReceivedMapper filingReceivedMapper;
    private final KafkaApiClient kafkaApiClient;
    private final RecipientResolverService recipientResolverService;

    public FilingReceivedService(TransactionsApiClient transactionsApiClient, FilingReceivedMapper filingReceivedMapper,
                                 KafkaApiClient kafkaApiClient, RecipientResolverService recipientResolverService) {
        this.transactionsApiClient = transactionsApiClient;
        this.filingReceivedMapper = filingReceivedMapper;
        this.kafkaApiClient = kafkaApiClient;
        this.recipientResolverService = recipientResolverService;
    }

    @Override
    public void handlePayload(FilingReceived payload) {
        Transaction transaction = transactionsApiClient.getTransaction(payload.getSubmission().getTransactionId());
        // As of April 2026, there are no front end flows to submit multiple filings per transactions. If made possible, it
        // introduces risk of duplicate emails e.g. when the first POST succeeds but the second POST fails, the whole message
        // would be retried. The same risk applies when a filing requires notifying multiple recipients (e.g. dissolution signatories),
        // however, the risk is preferable to dropping emails.
        // Once possible, emails should be changed to go through gov notify - where duplicate emails can be tracked by ID.
        // See KAF-432 for more details
        payload.getItems().forEach(item ->
                recipientResolverService.resolve(payload, item).forEach(recipient -> {
                    MessageSend messageSend = filingReceivedMapper.map(payload, item, transaction, recipient);
                    kafkaApiClient.postMessageSend(messageSend);
                }));
    }
}
