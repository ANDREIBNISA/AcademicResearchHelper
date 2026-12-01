package com.example.academicresearchhelper.logic;

import com.example.academicresearchhelper.data.Reference;
import com.example.academicresearchhelper.data.Resource;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Checks the Cite form before saving.
 * Returns a map of field name -> error message. An empty map means everything is fine.
 * Field names: authors, title, year, publisher, url, edition, volume, issue, pages, accessDate.
 */
public final class ReferenceValidator {

    public static final int OLDEST_YEAR = 1450; // the printing press

    private ReferenceValidator() { }

    /**
     * @param currentYear for "the year can't be in the future"
     * @param todayIso    today's date as YYYY-MM-DD, for the access date check
     */
    public static Map<String, String> validate(Reference ref, int currentYear, String todayIso) {
        Map<String, String> errors = new LinkedHashMap<>();
        boolean isBook = Resource.TYPE_BOOK.equals(ref.type);
        boolean isArticle = Resource.TYPE_ARTICLE.equals(ref.type);
        boolean isWebsite = Resource.TYPE_WEBSITE.equals(ref.type);

        // ---- Authors ----
        String authors = ref.authors.trim();
        if (authors.isEmpty()) {
            errors.put("authors", "Enter at least one author, or an organization");
        } else {
            for (String person : authors.split(";")) {
                String p = person.trim();
                if (p.isEmpty()) {
                    errors.put("authors", "Remove the extra \";\"");
                    break;
                }
                if (p.contains(",")) {
                    String[] parts = p.split(",");
                    if (parts.length < 2 || parts[0].trim().isEmpty() || parts[1].trim().isEmpty()) {
                        errors.put("authors", "Write each person as Last, First");
                        break;
                    }
                }
            }
        }

        // ---- Title ----
        if (ref.title.trim().isEmpty()) {
            errors.put("title", "Enter the title");
        }

        // ---- Year ----
        String year = ref.year.trim();
        if (year.isEmpty()) {
            errors.put("year", "Enter the year it was published");
        } else if (!year.matches("\\d+")) {
            errors.put("year", "Use numbers only, e.g. 2024");
        } else if (year.length() != 4) {
            errors.put("year", "The year needs 4 digits");
        } else {
            int y = Integer.parseInt(year);
            if (y > currentYear) {
                errors.put("year", "The year can't be after " + currentYear);
            } else if (y < OLDEST_YEAR) {
                errors.put("year", "The year looks too early");
            }
        }

        // ---- Publisher / journal / website name ----
        if (ref.publisher.trim().isEmpty()) {
            if (isArticle) {
                errors.put("publisher", "Enter the journal name");
            } else if (isWebsite) {
                errors.put("publisher", "Enter the website name");
            } else {
                errors.put("publisher", "Enter the publisher");
            }
        }

        // ---- URL ----
        String url = ref.url.trim();
        if (url.isEmpty()) {
            if (isWebsite) {
                errors.put("url", "A website needs its link");
            }
        } else if (!url.matches("https?://[^\\s]+\\.[^\\s]+")) {
            errors.put("url", "Start with https:// and use no spaces");
        }

        // ---- Book only ----
        if (isBook) {
            String edition = ref.edition.trim();
            if (edition.matches("\\d+") && Integer.parseInt(edition) < 1) {
                errors.put("edition", "The edition starts at 1");
            } else if (edition.length() > 20) {
                errors.put("edition", "Keep it short, e.g. 2 or Revised");
            }
        }

        // ---- Article only ----
        if (isArticle) {
            if (!ref.volume.trim().isEmpty() && !ref.volume.trim().matches("[A-Za-z0-9-]+")) {
                errors.put("volume", "Letters and numbers only");
            }
            if (!ref.issue.trim().isEmpty() && !ref.issue.trim().matches("[A-Za-z0-9-]+")) {
                errors.put("issue", "Letters and numbers only");
            }
            String pages = ref.pages.trim();
            if (!pages.isEmpty() && !pages.matches("[A-Za-z]?\\d+(\\s*[-\u2013]\\s*[A-Za-z]?\\d+)?")) {
                errors.put("pages", "Use a page or range, e.g. 12 or 12-20");
            } else if (pages.matches("\\d+\\s*[-\u2013]\\s*\\d+")) {
                String[] ends = pages.split("\\s*[-\u2013]\\s*");
                if (Integer.parseInt(ends[0]) > Integer.parseInt(ends[1])) {
                    errors.put("pages", "The first page must come before the last");
                }
            }
        }

        // ---- Website only ----
        if (isWebsite) {
            String date = ref.accessDate.trim();
            if (!date.isEmpty()) {
                if (CitationFormatter.parseDate(date) == null) {
                    errors.put("accessDate", "Use YYYY-MM-DD, e.g. 2026-11-28");
                } else if (date.compareTo(todayIso) > 0) {
                    errors.put("accessDate", "The access date can't be in the future");
                }
            }
        }
        return errors;
    }
}
