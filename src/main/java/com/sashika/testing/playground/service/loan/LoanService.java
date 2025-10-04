package com.sashika.testing.playground.service.loan;

import org.springframework.stereotype.Service;

@Service
public class LoanService {

    public EligibilityResult evaluate(int score) {
        if (score <= 300) {
            return new EligibilityResult(false, CreditCategory.TOO_LOW);
        } else if (score <= 579) {
            return new EligibilityResult(false, CreditCategory.POOR);
        } else if (score <= 669) {
            return new EligibilityResult(true, CreditCategory.FAIR);
        } else if (score <= 739) {
            return new EligibilityResult(true, CreditCategory.GOOD);
        } else if (score <= 799) {
            return new EligibilityResult(true, CreditCategory.VERY_GOOD);
        } else {
            return new EligibilityResult(true, CreditCategory.EXCEPTIONAL);
        }
    }
}
