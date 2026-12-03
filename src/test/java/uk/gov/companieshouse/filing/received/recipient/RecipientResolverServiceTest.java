package uk.gov.companieshouse.filing.received.recipient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import uk.gov.companieshouse.filing.received.FilingReceived;
import uk.gov.companieshouse.filing.received.PresenterRecord;
import uk.gov.companieshouse.filing.received.Transaction;

@ExtendWith(MockitoExtension.class)
class RecipientResolverServiceTest {

    @Mock
    private RecipientResolver recipientResolver;

    @Test
    void shouldUseSupportingResolver() {
        FilingReceived payload = payload();
        Transaction item = item("dissolution#ds01");
        when(recipientResolver.supports("dissolution#ds01")).thenReturn(true);
        when(recipientResolver.resolve(payload, item)).thenReturn(List.of("presenter", "signatory"));

        List<String> actual = new RecipientResolverService(List.of(recipientResolver)).resolve(payload, item);

        assertThat(actual).containsExactly("presenter", "signatory");
    }

    @Test
    void shouldDefaultToPresenterWhenNoResolverSupportsKind() {
        FilingReceived payload = payload();
        Transaction item = item("confirmation-statement#confirmation-statement");
        when(recipientResolver.supports("confirmation-statement#confirmation-statement")).thenReturn(false);

        List<String> actual = new RecipientResolverService(List.of(recipientResolver)).resolve(payload, item);

        assertThat(actual).containsExactly("presenter");
        verify(recipientResolver).supports("confirmation-statement#confirmation-statement");
        verifyNoMoreInteractions(recipientResolver);
    }

    private static FilingReceived payload() {
        PresenterRecord presenter = new PresenterRecord();
        presenter.setUserId("presenter");
        FilingReceived payload = new FilingReceived();
        payload.setPresenter(presenter);
        return payload;
    }

    private static Transaction item(String kind) {
        Transaction item = new Transaction();
        item.setKind(kind);
        return item;
    }
}
