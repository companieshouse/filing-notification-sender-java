package uk.gov.companieshouse.filing.received.recipient;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * Partial model of a dissolution filing, deserialising only the officers whose {@code user_id} identifies a signatory to be
 * notified.
 */
record DissolutionFilingData(@JsonProperty("officers") List<Officer> officers) {

    record Officer(@JsonProperty("user_id") String userId) {

    }
}
