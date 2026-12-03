package uk.gov.companieshouse.filing.received.recipient;

import uk.gov.companieshouse.filing.received.FilingReceived;
import uk.gov.companieshouse.filing.received.Transaction;

import java.util.List;

/**
 * Resolves the user ids that should receive the filing received email for a given filing kind.
 */
public interface RecipientResolver {

    boolean supports(String kind);

    /**
     * @return the distinct recipient user ids (including the presenter user id) for a given filing
     */
    List<String> resolve(FilingReceived payload, Transaction item);
}
