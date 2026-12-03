package uk.gov.companieshouse.filing.received.recipient;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import uk.gov.companieshouse.filing.common.Config;
import uk.gov.companieshouse.filing.received.FilingReceived;
import uk.gov.companieshouse.filing.received.PresenterRecord;
import uk.gov.companieshouse.filing.received.Transaction;

class DissolutionRecipientResolverTest {

    private static final String PRESENTER = "presenter";

    private final DissolutionRecipientResolver resolver = new DissolutionRecipientResolver(new Config().objectMapper());

    @ParameterizedTest
    @CsvSource({
            "dissolution#ds01, true",
            "dissolution#llds01, true",
            "dissolution#DS01, true",
            "dissolution#lpds01, false",
            "confirmation-statement#confirmation-statement, false",
            "registered-email-address#registered-email-address, false"
    })
    void shouldSupportDissolutionKindsOnly(String kind, boolean expected) {
        assertThat(resolver.supports(kind)).isEqualTo(expected);
    }

    @Test
    void shouldNotSupportNullKind() {
        assertThat(resolver.supports(null)).isFalse();
    }

    @Test
    void shouldResolvePresenterFirstThenUniqueSignatories() {
        String data = """
                {"company_number":"12345678","officers":[
                  {"email":"a@test.com","user_id":"signatory1"},
                  {"email":"p@test.com","user_id":"presenter"},
                  {"email":"b@test.com","user_id":"signatory2"},
                  {"email":"a2@test.com","user_id":"signatory1"}
                ]}""";

        assertThat(resolver.resolve(payload(), item(data))).containsExactly(PRESENTER, "signatory1", "signatory2");
    }

    @Test
    void shouldResolvePresenterOnlyForSingleSignatory() {
        String data = """
                {"officers":[{"user_id":"presenter"}]}""";

        assertThat(resolver.resolve(payload(), item(data))).containsExactly(PRESENTER);
    }

    @Test
    void shouldSkipSignatoriesWithoutUserId() {
        String data = """
                {"officers":[{"email":"a@test.com"},{"user_id":" "},{"user_id":"signatory1"}]}""";

        assertThat(resolver.resolve(payload(), item(data))).containsExactly(PRESENTER, "signatory1");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"not json", "{\"company_number\":\"12345678\"}", "{\"officers\":\"invalid\"}"})
    void shouldFallBackToPresenterWhenFilingDataIsUnusable(String data) {
        assertThat(resolver.resolve(payload(), item(data))).containsExactly(PRESENTER);
    }

    private static FilingReceived payload() {
        PresenterRecord presenter = new PresenterRecord();
        presenter.setUserId(PRESENTER);
        FilingReceived payload = new FilingReceived();
        payload.setPresenter(presenter);
        return payload;
    }

    private static Transaction item(String data) {
        Transaction item = new Transaction();
        item.setKind("dissolution#ds01");
        item.setSubmissionId("submission-id");
        item.setData(data);
        return item;
    }
}
