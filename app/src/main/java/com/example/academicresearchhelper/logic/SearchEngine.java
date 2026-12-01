package com.example.academicresearchhelper.logic;

import com.example.academicresearchhelper.data.Resource;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Task 1: the search logic. Plain Java (no Android code), so it can be tested on the PC.
 *
 * A resource matches when EVERY word typed appears somewhere in its title, authors,
 * subject or tags. Parts of words count: "pyth" finds "Python".
 */
public final class SearchEngine {

    public static final String ALL = "All";
    public static final String SORT_BEST = "Best match";
    public static final String SORT_NEWEST = "Newest first";
    public static final String SORT_OLDEST = "Oldest first";

    private SearchEngine() { }

    /**
     * @param resources the list to search in
     * @param query     the words typed by the user (may be empty: then everything matches)
     * @param type      "All", "Article", "Book" or "Website"
     * @param subject   "All" or one subject name
     * @param sort      one of the SORT_ values
     */
    public static List<Resource> search(List<Resource> resources, String query,
                                        String type, String subject, String sort) {
        String[] words = splitWords(query);
        final List<Resource> matches = new ArrayList<>();
        final List<Integer> scores = new ArrayList<>();

        for (Resource r : resources) {
            // Filters first: skip anything of the wrong type or subject.
            if (!ALL.equals(type) && !r.type.equals(type)) {
                continue;
            }
            if (!ALL.equals(subject) && !r.subject.equals(subject)) {
                continue;
            }
            int score = score(r, words);
            if (score > 0) {
                matches.add(r);
                scores.add(score);
            }
        }

        // Sort. For "best match" we sort by score, so we sort positions and rebuild the list.
        List<Integer> order = new ArrayList<>();
        for (int i = 0; i < matches.size(); i++) {
            order.add(i);
        }
        if (SORT_NEWEST.equals(sort)) {
            Collections.sort(order, new Comparator<Integer>() {
                @Override
                public int compare(Integer a, Integer b) {
                    return matches.get(b).year - matches.get(a).year;
                }
            });
        } else if (SORT_OLDEST.equals(sort)) {
            Collections.sort(order, new Comparator<Integer>() {
                @Override
                public int compare(Integer a, Integer b) {
                    return matches.get(a).year - matches.get(b).year;
                }
            });
        } else if (words.length > 0) {
            Collections.sort(order, new Comparator<Integer>() {
                @Override
                public int compare(Integer a, Integer b) {
                    return scores.get(b) - scores.get(a);
                }
            });
        }

        List<Resource> result = new ArrayList<>();
        for (int i : order) {
            result.add(matches.get(i));
        }
        return result;
    }

    /**
     * Gives points for each word: 3 if it is in the title, 2 in the tags,
     * 1 in the authors or subject. Returns 0 if any word is missing everywhere.
     * With no words at all, every resource gets 1 point (shows everything).
     */
    static int score(Resource r, String[] words) {
        if (words.length == 0) {
            return 1;
        }
        String title = lower(r.title);
        String tags = lower(r.tags);
        String authors = lower(r.authors);
        String subject = lower(r.subject);

        int total = 0;
        for (String word : words) {
            int points = 0;
            if (title.contains(word)) {
                points = 3;
            } else if (tags.contains(word)) {
                points = 2;
            } else if (authors.contains(word) || subject.contains(word)) {
                points = 1;
            }
            if (points == 0) {
                return 0; // one word is missing, so this resource does not match
            }
            total += points;
        }
        return total;
    }

    /** "  Python   Loops " becomes ["python", "loops"]. */
    static String[] splitWords(String query) {
        if (query == null) {
            return new String[0];
        }
        String cleaned = lower(query).trim();
        if (cleaned.isEmpty()) {
            return new String[0];
        }
        return cleaned.split("\\s+");
    }

    private static String lower(String s) {
        return s == null ? "" : s.toLowerCase(Locale.ROOT);
    }
}
