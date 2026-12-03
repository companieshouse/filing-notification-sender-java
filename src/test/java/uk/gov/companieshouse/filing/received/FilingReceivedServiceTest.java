package uk.gov.companieshouse.filing.received;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import uk.gov.companieshouse.api.chskafka.MessageSend;
import uk.gov.companieshouse.filing.common.client.KafkaApiClient;
import uk.gov.companieshouse.filing.common.client.TransactionsApiClient;
import uk.gov.companieshouse.filing.received.mapper.FilingReceivedMapper;
import uk.gov.companieshouse.filing.received.recipient.RecipientResolverService;

@ExtendWith(MockitoExtension.class)
class FilingReceivedServiceTest {

    @InjectMocks
    private FilingReceivedService filingReceivedService;
    @Mock
    private TransactionsApiClient transactionsApiClient;
    @Mock
    private FilingReceivedMapper filingReceivedMapper;
    @Mock
    private KafkaApiClient kafkaApiClient;
    @Mock
    private RecipientResolverService recipientResolverService;

    @Mock
    private FilingReceived filingReceived;
    @Mock
    private SubmissionRecord submissionRecord;
    @Mock
    private uk.gov.companieshouse.api.model.transaction.Transaction transaction;
    @Mock
    private uk.gov.companieshouse.filing.received.Transaction item1;
    @Mock
    private uk.gov.companieshouse.filing.received.Transaction item2;
    @Mock
    private MessageSend messageSend1;
    @Mock
    private MessageSend messageSend2;
    @Mock
    private MessageSend messageSend3;

    @Test
    void shouldHandlePayloadSuccessfully() {
        // given
        when(filingReceived.getSubmission()).thenReturn(submissionRecord);
        when(submissionRecord.getTransactionId()).thenReturn("transaction-id");
        when(transactionsApiClient.getTransaction(any())).thenReturn(transaction);
        when(filingReceived.getItems()).thenReturn(List.of(item1, item2));
        when(recipientResolverService.resolve(filingReceived, item1)).thenReturn(List.of("presenter"));
        when(recipientResolverService.resolve(filingReceived, item2)).thenReturn(List.of("presenter"));
        when(filingReceivedMapper.map(any(), eq(item1), any(), any())).thenReturn(messageSend1);
        when(filingReceivedMapper.map(any(), eq(item2), any(), any())).thenReturn(messageSend2);

        // when
        filingReceivedService.handlePayload(filingReceived);

        // then
        verify(transactionsApiClient).getTransaction("transaction-id");
        verify(filingReceivedMapper).map(filingReceived, item1, transaction, "presenter");
        verify(filingReceivedMapper).map(filingReceived, item2, transaction, "presenter");
        verify(kafkaApiClient).postMessageSend(messageSend1);
        verify(kafkaApiClient).postMessageSend(messageSend2);
    }

    @Test
    void shouldSendMessagePerResolvedRecipient() {
        // given
        when(filingReceived.getSubmission()).thenReturn(submissionRecord);
        when(submissionRecord.getTransactionId()).thenReturn("transaction-id");
        when(transactionsApiClient.getTransaction(any())).thenReturn(transaction);
        when(filingReceived.getItems()).thenReturn(List.of(item1));
        when(recipientResolverService.resolve(filingReceived, item1))
                .thenReturn(List.of("presenter", "signatory1", "signatory2"));
        when(filingReceivedMapper.map(filingReceived, item1, transaction, "presenter")).thenReturn(messageSend1);
        when(filingReceivedMapper.map(filingReceived, item1, transaction, "signatory1")).thenReturn(messageSend2);
        when(filingReceivedMapper.map(filingReceived, item1, transaction, "signatory2")).thenReturn(messageSend3);

        // when
        filingReceivedService.handlePayload(filingReceived);

        // then
        verify(kafkaApiClient).postMessageSend(messageSend1);
        verify(kafkaApiClient).postMessageSend(messageSend2);
        verify(kafkaApiClient).postMessageSend(messageSend3);
    }
}
