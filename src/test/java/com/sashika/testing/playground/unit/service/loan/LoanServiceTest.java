package com.sashika.testing.playground.unit.service.loan;

import com.sashika.testing.playground.service.loan.CreditCategory;
import com.sashika.testing.playground.service.loan.EligibilityResult;
import com.sashika.testing.playground.service.loan.LoanService;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

public class LoanServiceTest {

    private final LoanService service = new LoanService();

    /**
     * <h3>Testing Features Demonstrated:</h3>
     * <ul>
     *   <li><b>Parameterized Test:</b> Uses {@code @ParameterizedTest} with {@code @CsvSource}
     *   to cover multiple input/output combinations in one concise method, avoiding repetitive tests.</li>
     *
     *   <li><b>Boundary Testing:</b> Includes scores at exact thresholds
     *   (e.g., 300, 301, 579, 580, 669, 670, 739, 740, 799, 800)
     *   to ensure the classification logic handles edge values correctly.</li>
     *
     *   <li><b>Representative Testing:</b> Covers typical values within ranges
     *   (e.g., 100, 450, 700, 850) to confirm normal path behavior, not just edges.</li>
     *
     *   <li><b>Assertion:</b> For each input score, verifies both:
     *     <ul>
     *       <li>Eligibility flag ({@code true} or {@code false})</li>
     *       <li>Credit category (e.g., {@code TOO_LOW}, {@code POOR}, {@code GOOD}, etc.)</li>
     *     </ul>
     *   </li>
     * </ul>
     *
     * <p><b>Purpose:</b> This test expresses the business rules of loan eligibility
     * as a truth table, ensuring that all score ranges are classified correctly
     * and making the rules easy to review by developers and business analysts alike.</p>
     */
    @ParameterizedTest(name = "Score {0} → Eligible: {1}, Category: {2}")
    @CsvSource({
            // Boundary values
            "300, false, TOO_LOW",
            "301, false, POOR",
            "579, false, POOR",
            "580, true, FAIR",
            "669, true, FAIR",
            "670, true, GOOD",
            "739, true, GOOD",
            "740, true, VERY_GOOD",
            "799, true, VERY_GOOD",
            "800, true, EXCEPTIONAL",

            // Representative values
            "100, false, TOO_LOW",
            "450, false, POOR",
            "700, true, GOOD",
            "850, true, EXCEPTIONAL"
    })
    void evaluate_ShouldReturnExpectedResult(int creditScore, boolean expectedEligibility, CreditCategory expectedCategory) {

        EligibilityResult result = service.evaluate(creditScore);

        assertThat(result.eligible()).isEqualTo(expectedEligibility);
        assertThat(result.category()).isEqualTo(expectedCategory);
    }
}
