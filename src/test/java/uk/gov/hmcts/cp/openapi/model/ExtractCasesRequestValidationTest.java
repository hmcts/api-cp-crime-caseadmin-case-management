package uk.gov.hmcts.cp.openapi.model;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.validation.Validation;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class ExtractCasesRequestValidationTest {

    private static ExtractCasesRequest.ExtractCasesRequestBuilder validRequest() {
        return ExtractCasesRequest.builder()
                .caseIds(List.of(UUID.randomUUID(), UUID.randomUUID()))
                .newGroup(true)
                .resultingIntent(ResultingIntent.ADJOURN);
    }

    private static LeadCase.LeadCaseBuilder newLeadCase() {
        return LeadCase.builder()
                .leadCaseId(UUID.randomUUID())
                .caseUrn("SAMPLEURN0001")
                .defendantName("Sample Defendant");
    }

    private static boolean hasViolation(ExtractCasesRequest request, String property) {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            return !factory.getValidator().validateProperty(request, property).isEmpty();
        }
    }

    @Test
    void fully_populated_request_should_pass_validation() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            assertThat(factory.getValidator().validate(validRequest().build())).isEmpty();
        }
    }

    @Test
    void lead_case_is_optional() {
        var request = validRequest().leadCase(null).build();

        assertThat(hasViolation(request, "leadCase")).isFalse();
    }

    @Test
    void lead_case_without_lead_case_id_should_fail_validation() {
        var request = validRequest().leadCase(newLeadCase().leadCaseId(null).build()).build();

        try (var factory = Validation.buildDefaultValidatorFactory()) {
            assertThat(factory.getValidator().validate(request)).isNotEmpty();
        }
    }

    @Test
    void lead_case_without_case_urn_should_fail_validation() {
        var request = validRequest().leadCase(newLeadCase().caseUrn(null).build()).build();

        try (var factory = Validation.buildDefaultValidatorFactory()) {
            assertThat(factory.getValidator().validate(request)).isNotEmpty();
        }
    }

    @Test
    void lead_case_without_defendant_name_should_fail_validation() {
        var request = validRequest().leadCase(newLeadCase().defendantName(null).build()).build();

        try (var factory = Validation.buildDefaultValidatorFactory()) {
            assertThat(factory.getValidator().validate(request)).isNotEmpty();
        }
    }

    @Test
    void missing_case_ids_should_fail_validation() {
        assertThat(hasViolation(validRequest().caseIds(null).build(), "caseIds")).isTrue();
    }

    @Test
    void empty_case_ids_should_fail_validation() {
        assertThat(hasViolation(validRequest().caseIds(List.of()).build(), "caseIds")).isTrue();
    }

    @Test
    void single_case_id_should_pass_validation() {
        var request = validRequest().caseIds(List.of(UUID.randomUUID())).build();

        assertThat(hasViolation(request, "caseIds")).isFalse();
    }

    @Test
    void missing_new_group_flag_should_fail_validation() {
        assertThat(hasViolation(validRequest().newGroup(null).build(), "newGroup")).isTrue();
    }

    @Test
    void missing_resulting_intent_should_fail_validation() {
        assertThat(hasViolation(validRequest().resultingIntent(null).build(), "resultingIntent")).isTrue();
    }

    @Test
    void removing_the_lead_case_with_a_new_lead_case_should_pass_validation() {
        var request = ExtractCasesRequest.builder()
                .caseIds(List.of(UUID.randomUUID()))
                .leadCase(newLeadCase().build())
                .newGroup(false)
                .resultingIntent(ResultingIntent.GRANT)
                .build();

        try (var factory = Validation.buildDefaultValidatorFactory()) {
            assertThat(factory.getValidator().validate(request)).isEmpty();
        }
    }

    @Test
    void new_group_lead_case_is_optional_in_the_schema() {
        var request = validRequest().newGroupLeadCase(null).build();

        assertThat(hasViolation(request, "newGroupLeadCase")).isFalse();
    }

    @Test
    void new_group_lead_case_without_lead_case_id_should_fail_validation() {
        var request = validRequest().newGroupLeadCase(newLeadCase().leadCaseId(null).build()).build();

        try (var factory = Validation.buildDefaultValidatorFactory()) {
            assertThat(factory.getValidator().validate(request)).isNotEmpty();
        }
    }

    @Test
    void moving_cases_with_both_lead_cases_should_pass_validation() {
        var request = validRequest()
                .leadCase(newLeadCase().build())
                .newGroupLeadCase(newLeadCase().defendantDoB(java.time.LocalDate.of(1980, 5, 14)).build())
                .build();

        try (var factory = Validation.buildDefaultValidatorFactory()) {
            assertThat(factory.getValidator().validate(request)).isEmpty();
        }
    }
}
