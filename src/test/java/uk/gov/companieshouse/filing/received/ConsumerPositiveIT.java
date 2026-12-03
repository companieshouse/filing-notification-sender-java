package uk.gov.companieshouse.filing.received;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

@SpringBootTest
class ConsumerPositiveIT extends AbstractFilingReceivedConsumerIT {

    @DynamicPropertySource
    static void props(DynamicPropertyRegistry registry) {
        registry.add("steps", () -> 1);
    }

    @Test
    void shouldConsumeFilingReceivedMessageAndProcessSuccessfully() throws Exception {
        // given
        byte[] message = buildFilingReceivedBytes();

        stubTransactionsApiResponse(TRANSACTIONS_API_RESPONSE_PATH);
        stubKafkaApiResponse(200);

        // when
        publishAndAwaitConsumerLatch(message, 10);

        // then
        assertExpectedRecordsPerTopic(0, 0, 0);
        verifyTransactionsApiRequest(1);
        verifyKafkaApiRequest(1, MESSAGE_SEND_PATH);
    }

    @Test
    void shouldConsumeFilingReceivedMessageAndProcessMultipleFilingsSuccessfully() throws Exception {
        // given
        byte[] message = buildFilingReceivedMultipleBytes();

        stubTransactionsApiResponse(TRANSACTIONS_API_RESPONSE_PATH);
        stubKafkaApiResponse(200);

        // when
        publishAndAwaitConsumerLatch(message, 10);

        // then
        assertExpectedRecordsPerTopic(0, 0, 0);
        verifyTransactionsApiRequest(1);
        verifyKafkaApiRequest(2, MESSAGE_SEND_PATH);
    }

    @Test
    void shouldSendDissolutionFilingReceivedEmailToPresenterAndAllUniqueSignatories() throws Exception {
        // given
        byte[] message = buildFilingReceivedBytes("/received/filing-received-dissolution-multiple-signatories.json");

        stubTransactionsApiResponse("/received/transaction-response-dissolution.json");
        stubKafkaApiResponse(200);

        // when
        publishAndAwaitConsumerLatch(message, 10);

        // then
        assertExpectedRecordsPerTopic(0, 0, 0);
        verifyTransactionsApiRequest(1);
        verifyKafkaApiRequest(3);
        verifyMessageSendForRecipient(PRESENTER_USER_ID, "filing_received_email_ds01");
        verifyMessageSendForRecipient("signatory1", "filing_received_email_ds01");
        verifyMessageSendForRecipient("signatory2", "filing_received_email_ds01");
    }

    @Test
    void shouldSendSingleDissolutionFilingReceivedEmailWhenPresenterIsOnlySignatory() throws Exception {
        // given
        byte[] message = buildFilingReceivedBytes("/received/filing-received-dissolution-single-signatory.json");

        stubTransactionsApiResponse("/received/transaction-response-dissolution.json");
        stubKafkaApiResponse(200);

        // when
        publishAndAwaitConsumerLatch(message, 10);

        // then
        assertExpectedRecordsPerTopic(0, 0, 0);
        verifyKafkaApiRequest(1);
        verifyMessageSendForRecipient(PRESENTER_USER_ID, "filing_received_email_ds01");
    }

    @ParameterizedTest
    @CsvSource({
            "/received/filing-received-cs01.json, /received/transaction-response-cs01.json",
            "/received/filing-received-registered-email-address.json, /received/transaction-response-registered-email-address.json"
    })
    void shouldSendSingleFilingReceivedEmailToPresenterForNonDissolutionFilings(String filingReceivedPath,
            String transactionResponsePath) throws Exception {
        // given
        byte[] message = buildFilingReceivedBytes(filingReceivedPath);

        stubTransactionsApiResponse(transactionResponsePath);
        stubKafkaApiResponse(200);

        // when
        publishAndAwaitConsumerLatch(message, 10);

        // then
        assertExpectedRecordsPerTopic(0, 0, 0);
        verifyKafkaApiRequest(1);
        verifyMessageSendForRecipient(PRESENTER_USER_ID, "filing_received_email");
    }
}
