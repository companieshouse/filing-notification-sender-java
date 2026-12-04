package uk.gov.companieshouse.filing.received.recipient;

import org.springframework.stereotype.Service;
import uk.gov.companieshouse.filing.received.FilingReceived;
import uk.gov.companieshouse.filing.received.Transaction;

import java.util.List;

@Service
public class RecipientResolverService {

    private final List<RecipientResolver> recipientResolvers;

    public RecipientResolverService(List<RecipientResolver> recipientResolvers) {
        this.recipientResolvers = recipientResolvers;
    }

    public List<String> resolve(FilingReceived payload, Transaction item) {
        return recipientResolvers.stream()
                .filter(resolver -> resolver.supports(item.getKind()))
                .findFirst()
                .map(resolver -> resolver.resolve(payload, item))
                .orElseGet(() -> List.of(payload.getPresenter().getUserId()));
    }
}
