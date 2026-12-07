package uk.gov.companieshouse.filing.received.recipient;

import static uk.gov.companieshouse.filing.Application.NAMESPACE;
import static uk.gov.companieshouse.filing.common.mapper.Constants.DS01;
import static uk.gov.companieshouse.filing.common.mapper.Constants.LLDS01;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import uk.gov.companieshouse.filing.common.logging.DataMapHolder;
import uk.gov.companieshouse.filing.received.FilingReceived;
import uk.gov.companieshouse.filing.received.Transaction;
import uk.gov.companieshouse.logging.Logger;
import uk.gov.companieshouse.logging.LoggerFactory;

/**
 * Sends the dissolution filing received email to the applicant/presenter and every unique signatory.
 */
@Component
public class DissolutionRecipientResolver implements RecipientResolver {

    private static final Logger LOGGER = LoggerFactory.getLogger(NAMESPACE);
    private static final Set<String> SUPPORTED_KINDS = Set.of(DS01, LLDS01);

    private final ObjectMapper objectMapper;

    public DissolutionRecipientResolver(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public boolean supports(String kind) {
        return kind != null && SUPPORTED_KINDS.contains(kind.toLowerCase(Locale.ROOT));
    }

    @Override
    public List<String> resolve(FilingReceived payload, Transaction item) {
        String presenterId = payload.getPresenter().getUserId();
        List<DissolutionFilingData.Officer> signatories = deserialise(item).map(DissolutionFilingData::officers)
                .orElse(List.of());

        if (signatories.isEmpty()) {
            return List.of(presenterId);
        }

        Set<String> recipients = new LinkedHashSet<>();
        recipients.add(presenterId);

        signatories.forEach(officer -> {
            if (officer == null || StringUtils.isBlank(officer.userId())) {
                LOGGER.info(
                        "Skipping dissolution signatory with no user_id for submission [%s]".formatted(item.getSubmissionId()),
                        DataMapHolder.getLogMap());
            } else {
                recipients.add(officer.userId());
            }
        });

        return new ArrayList<>(recipients);
    }

    private Optional<DissolutionFilingData> deserialise(Transaction item) {
        final var json = item.getData();
        final var submissionId = item.getSubmissionId();

        if (StringUtils.isBlank(json)) {
            LOGGER.error("No filing data for dissolution submission [%s], sending to presenter only".formatted(submissionId),
                    DataMapHolder.getLogMap());
            return Optional.empty();
        }

        try {
            return Optional.ofNullable(objectMapper.readValue(json, DissolutionFilingData.class));
        } catch (JsonProcessingException ex) {
            LOGGER.error("Failed to deserialise filing data for dissolution submission [%s], sending to presenter only".formatted(
                    submissionId), ex, DataMapHolder.getLogMap());
            return Optional.empty();
        }
    }
}
