package com.example.academicresearchhelper.logic;

import com.example.academicresearchhelper.data.Resource;
import com.example.academicresearchhelper.data.SampleData;

/**
 * The "check sources" checklist shown on every resource page.
 * Three simple checks: is an author listed, is the publisher well known, and is it recent enough.
 */
public final class CredibilityChecker {

    /** Publishers, journals and sites the app treats as well known. */
    private static final String[] KNOWN_PUBLISHERS = {
            "OpenStax", "O'Reilly Media", "Python documentation", "MDN Web Docs",
            "Khan Academy", "NASA Science", "Purdue OWL", "Nature",
            "PLOS Computational Biology", "Communications on Pure and Applied Mathematics",
            "BCcampus", "Google Scholar", "Common Sense Education",
            "LOEX Quarterly"
    };

    /** In fast-changing subjects a source must be this many years old or less. */
    public static final int RECENT_YEARS = 5;

    private CredibilityChecker() { }

    public static boolean hasAuthor(Resource r) {
        return r.authors != null && !r.authors.trim().isEmpty();
    }

    public static boolean isKnownPublisher(Resource r) {
        for (String known : KNOWN_PUBLISHERS) {
            if (known.equalsIgnoreCase(r.publisher)) {
                return true;
            }
        }
        return false;
    }

    /** Programming and Science change fast, so only they need a recent source. */
    public static boolean needsRecentSource(String subject) {
        return SampleData.PROGRAMMING.equals(subject) || SampleData.SCIENCE.equals(subject);
    }

    public static boolean isRecentEnough(Resource r, int currentYear) {
        if (!needsRecentSource(r.subject)) {
            return true;
        }
        return currentYear - r.year <= RECENT_YEARS;
    }

    /** How many of the 3 checks pass. */
    public static int score(Resource r, int currentYear) {
        int passed = 0;
        if (hasAuthor(r)) passed++;
        if (isKnownPublisher(r)) passed++;
        if (isRecentEnough(r, currentYear)) passed++;
        return passed;
    }

    public static String verdict(int score) {
        if (score == 3) {
            return "Looks credible";
        } else if (score == 2) {
            return "Mostly credible: double-check it";
        }
        return "Be careful with this source";
    }
}
