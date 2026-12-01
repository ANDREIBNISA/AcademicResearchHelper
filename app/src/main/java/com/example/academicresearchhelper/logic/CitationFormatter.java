package com.example.academicresearchhelper.logic;

import com.example.academicresearchhelper.data.Reference;
import com.example.academicresearchhelper.data.Resource;

import java.util.ArrayList;
import java.util.List;

/**
 * Task 4: turns a Reference into an APA 7 or MLA 9 reference entry.
 *
 * html = true  gives text with <i>italic</i> tags, for showing on screen.
 * html = false gives plain text, for copying and sharing.
 */
public final class CitationFormatter {

    private static final String[] MONTHS_LONG = {
            "January", "February", "March", "April", "May", "June", "July",
            "August", "September", "October", "November", "December"
    };
    private static final String[] MONTHS_MLA = {
            "Jan.", "Feb.", "Mar.", "Apr.", "May", "June", "July",
            "Aug.", "Sept.", "Oct.", "Nov.", "Dec."
    };

    private CitationFormatter() { }

    public static String format(Reference ref, boolean html) {
        if ("MLA".equals(ref.style)) {
            return formatMla(ref, html);
        }
        return formatApa(ref, html);
    }

    // =============================== APA 7 ===============================

    static String formatApa(Reference ref, boolean html) {
        StringBuilder sb = new StringBuilder();
        List<Person> people = parseAuthors(ref.authors);
        String year = ref.year.trim().isEmpty() ? "n.d." : ref.year.trim();

        if (!people.isEmpty()) {
            sb.append(text(endWithPeriod(apaAuthorList(people)), html)).append(" ");
        }
        sb.append("(").append(text(year, html)).append("). ");

        String title = ref.title.trim();
        String publisher = ref.publisher.trim();

        if (Resource.TYPE_ARTICLE.equals(ref.type)) {
            // Title. Journal, Volume(Issue), pages. URL
            sb.append(text(endWithPeriod(title), html));
            if (!publisher.isEmpty()) {
                sb.append(" ").append(italic(publisher, html));
                if (!ref.volume.trim().isEmpty()) {
                    sb.append(", ").append(italic(ref.volume.trim(), html));
                }
                if (!ref.issue.trim().isEmpty()) {
                    sb.append("(").append(text(ref.issue.trim(), html)).append(")");
                }
                if (!ref.pages.trim().isEmpty()) {
                    sb.append(", ").append(text(dashPages(ref.pages), html));
                }
                sb.append(".");
            }
            appendUrl(sb, ref.url, html);
        } else if (Resource.TYPE_WEBSITE.equals(ref.type)) {
            // Title. Site Name. Retrieved Month Day, Year, from URL
            sb.append(italic(title, html));
            if (!endsWithMark(title)) {
                sb.append(".");
            }
            if (!publisher.isEmpty() && !publisher.equalsIgnoreCase(ref.authors.trim())) {
                sb.append(" ").append(text(endWithPeriod(publisher), html));
            }
            String url = ref.url.trim();
            int[] date = parseDate(ref.accessDate);
            if (date != null && !url.isEmpty()) {
                sb.append(" Retrieved ").append(MONTHS_LONG[date[1] - 1]).append(" ")
                        .append(date[2]).append(", ").append(date[0]).append(", from ")
                        .append(text(url, html));
            } else {
                appendUrl(sb, url, html);
            }
        } else {
            // Book: Title (2nd ed.). Publisher. URL
            sb.append(italic(title, html));
            String edition = editionText(ref.edition);
            if (!edition.isEmpty()) {
                sb.append(" (").append(text(edition, html)).append(")");
                sb.append(".");
            } else if (!endsWithMark(title)) {
                sb.append(".");
            }
            if (!publisher.isEmpty()) {
                sb.append(" ").append(text(endWithPeriod(publisher), html));
            }
            appendUrl(sb, ref.url, html);
        }
        return sb.toString().trim();
    }

    /** "Downey, A. B.", "A, & B", or "A, B, & C". */
    static String apaAuthorList(List<Person> people) {
        List<String> names = new ArrayList<>();
        for (Person p : people) {
            names.add(p.apaName());
        }
        if (names.size() == 1) {
            return names.get(0);
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < names.size(); i++) {
            if (i == names.size() - 1) {
                sb.append(", & ");
            } else if (i > 0) {
                sb.append(", ");
            }
            sb.append(names.get(i));
        }
        return sb.toString();
    }

    // =============================== MLA 9 ===============================

    static String formatMla(Reference ref, boolean html) {
        StringBuilder sb = new StringBuilder();
        List<Person> people = parseAuthors(ref.authors);
        String title = ref.title.trim();
        String publisher = ref.publisher.trim();
        String year = ref.year.trim();

        // MLA skips the author when an organization is both author and publisher.
        boolean skipAuthor = people.size() == 1 && people.get(0).isOrganization
                && people.get(0).last.equalsIgnoreCase(publisher);
        if (!people.isEmpty() && !skipAuthor) {
            sb.append(text(endWithPeriod(mlaAuthorList(people)), html)).append(" ");
        }

        if (Resource.TYPE_BOOK.equals(ref.type)) {
            // Title. 2nd ed., Publisher, Year, URL.
            sb.append(italic(title, html));
            if (!endsWithMark(title)) {
                sb.append(".");
            }
            List<String> parts = new ArrayList<>();
            String edition = editionText(ref.edition);
            if (!edition.isEmpty()) parts.add(edition);
            if (!publisher.isEmpty()) parts.add(publisher);
            if (!year.isEmpty()) parts.add(year);
            if (!ref.url.trim().isEmpty()) parts.add(stripScheme(ref.url));
            if (!parts.isEmpty()) {
                sb.append(" ").append(text(joinElements(parts), html)).append(".");
            }
        } else {
            // "Title." Container, vol. 1, no. 2, Year, pp. 1-10, URL.
            sb.append("“").append(text(endWithPeriod(title), html)).append("”");
            List<String> parts = new ArrayList<>();
            if (Resource.TYPE_ARTICLE.equals(ref.type)) {
                if (!ref.volume.trim().isEmpty()) parts.add("vol. " + ref.volume.trim());
                if (!ref.issue.trim().isEmpty()) parts.add("no. " + ref.issue.trim());
                if (!year.isEmpty()) parts.add(year);
                if (!ref.pages.trim().isEmpty()) {
                    String pages = dashPages(ref.pages);
                    parts.add((pages.contains("–") ? "pp. " : "p. ") + pages);
                }
            } else if (!year.isEmpty()) {
                parts.add(year);
            }
            if (!ref.url.trim().isEmpty()) parts.add(stripScheme(ref.url));

            if (!publisher.isEmpty()) {
                sb.append(" ").append(italic(publisher, html));
                if (!parts.isEmpty()) {
                    sb.append(", ");
                }
            } else if (!parts.isEmpty()) {
                sb.append(" ");
            }
            sb.append(text(joinElements(parts), html));
            if (!publisher.isEmpty() || !parts.isEmpty()) {
                sb.append(".");
            }

            int[] date = parseDate(ref.accessDate);
            if (Resource.TYPE_WEBSITE.equals(ref.type) && date != null) {
                sb.append(" Accessed ").append(date[2]).append(" ")
                        .append(MONTHS_MLA[date[1] - 1]).append(" ").append(date[0]).append(".");
            }
        }
        return sb.toString().trim();
    }

    /** "Downey, Allen B.", "A, and First Last", or "A, et al.". */
    static String mlaAuthorList(List<Person> people) {
        Person first = people.get(0);
        if (people.size() == 1) {
            return first.mlaFirstName();
        }
        if (people.size() == 2) {
            return first.mlaFirstName() + ", and " + people.get(1).mlaOtherName();
        }
        return first.mlaFirstName() + ", et al.";
    }

    // =============================== Helpers ===============================

    /** One author. A person is "Last, First" (maybe ", Jr."); an organization has no comma. */
    static class Person {
        String last;
        String given = "";
        String suffix = "";
        boolean isOrganization;

        String apaName() {
            if (isOrganization) {
                return last;
            }
            String name = last + ", " + initials(given);
            if (!suffix.isEmpty()) {
                name += ", " + suffix;
            }
            return name;
        }

        String mlaFirstName() {
            if (isOrganization) {
                return last;
            }
            String name = last + ", " + given;
            if (!suffix.isEmpty()) {
                name += ", " + suffix;
            }
            return name;
        }

        String mlaOtherName() {
            if (isOrganization) {
                return last;
            }
            String name = given + " " + last;
            if (!suffix.isEmpty()) {
                name += ", " + suffix;
            }
            return name;
        }
    }

    static List<Person> parseAuthors(String authors) {
        List<Person> people = new ArrayList<>();
        if (authors == null) {
            return people;
        }
        for (String raw : authors.split(";")) {
            String piece = raw.trim();
            if (piece.isEmpty()) {
                continue;
            }
            Person p = new Person();
            String[] parts = piece.split(",");
            if (parts.length == 1) {
                p.isOrganization = true;
                p.last = piece;
            } else {
                p.last = parts[0].trim();
                p.given = parts[1].trim();
                if (parts.length > 2) {
                    p.suffix = parts[2].trim();
                }
            }
            people.add(p);
        }
        return people;
    }

    /** "Allen B." becomes "A. B."; "Mary-Ann" becomes "M.-A.". */
    static String initials(String given) {
        StringBuilder sb = new StringBuilder();
        for (String word : given.trim().split("\\s+")) {
            if (word.isEmpty()) {
                continue;
            }
            if (sb.length() > 0) {
                sb.append(" ");
            }
            String[] hyphenParts = word.split("-");
            for (int i = 0; i < hyphenParts.length; i++) {
                if (hyphenParts[i].isEmpty()) {
                    continue;
                }
                if (i > 0) {
                    sb.append("-");
                }
                sb.append(Character.toUpperCase(hyphenParts[i].charAt(0))).append(".");
            }
        }
        return sb.toString();
    }

    /** "2" becomes "2nd ed."; "Revised" becomes "Revised ed."; empty stays empty. */
    public static String editionText(String edition) {
        String e = edition == null ? "" : edition.trim();
        if (e.isEmpty()) {
            return "";
        }
        if (e.matches("\\d+")) {
            int n = Integer.parseInt(e);
            String suffix = "th";
            if (n % 100 < 11 || n % 100 > 13) {
                if (n % 10 == 1) suffix = "st";
                else if (n % 10 == 2) suffix = "nd";
                else if (n % 10 == 3) suffix = "rd";
            }
            return n + suffix + " ed.";
        }
        if (e.toLowerCase().endsWith("ed.") || e.toLowerCase().endsWith("edition")) {
            return e;
        }
        return e + " ed.";
    }

    /** Reads "2026-11-28" into {2026, 11, 28}, or null if it is not a valid date. */
    public static int[] parseDate(String iso) {
        if (iso == null || !iso.trim().matches("\\d{4}-\\d{2}-\\d{2}")) {
            return null;
        }
        String[] p = iso.trim().split("-");
        int y = Integer.parseInt(p[0]);
        int m = Integer.parseInt(p[1]);
        int d = Integer.parseInt(p[2]);
        if (m < 1 || m > 12 || d < 1 || d > daysInMonth(y, m)) {
            return null;
        }
        return new int[]{y, m, d};
    }

    static int daysInMonth(int year, int month) {
        int[] days = {31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31};
        boolean leap = (year % 4 == 0 && year % 100 != 0) || year % 400 == 0;
        if (month == 2 && leap) {
            return 29;
        }
        return days[month - 1];
    }

    private static void appendUrl(StringBuilder sb, String url, boolean html) {
        if (url != null && !url.trim().isEmpty()) {
            sb.append(" ").append(text(url.trim(), html));
        }
    }

    private static String joinElements(List<String> parts) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parts.size(); i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(parts.get(i));
        }
        return sb.toString();
    }

    static String dashPages(String pages) {
        return pages.trim().replaceAll("\\s*-\\s*", "–");
    }

    static String stripScheme(String url) {
        return url.trim().replaceFirst("^https?://", "");
    }

    static boolean endsWithMark(String s) {
        return s.endsWith(".") || s.endsWith("?") || s.endsWith("!");
    }

    static String endWithPeriod(String s) {
        String t = s.trim();
        if (t.isEmpty() || endsWithMark(t)) {
            return t;
        }
        return t + ".";
    }

    private static String italic(String s, boolean html) {
        return html ? "<i>" + escape(s) + "</i>" : s;
    }

    private static String text(String s, boolean html) {
        return html ? escape(s) : s;
    }

    private static String escape(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
