package com.example.academicresearchhelper.data;

/**
 * One academic resource (an article, a book or a website) in the shared list.
 * Both the Library tab and the Search tab read from the same list of these.
 */
public class Resource {

    // The three kinds of resources the app knows about.
    public static final String TYPE_ARTICLE = "Article";
    public static final String TYPE_BOOK = "Book";
    public static final String TYPE_WEBSITE = "Website";

    public final int id;
    public final String title;
    /** Authors split by ";". A person is "Last, First". An organization has no comma. */
    public final String authors;
    public final int year;
    public final String type;
    public final String subject;
    /** Book: publisher. Article: journal name. Website: website name. */
    public final String publisher;
    public final String url;
    public final String description;
    /** Extra search words, split by ",". */
    public final String tags;
    // Only some types use these. Empty text means "not used".
    public final String edition;
    public final String volume;
    public final String issue;
    public final String pages;

    public Resource(int id, String title, String authors, int year, String type, String subject,
                    String publisher, String url, String description, String tags,
                    String edition, String volume, String issue, String pages) {
        this.id = id;
        this.title = title;
        this.authors = authors;
        this.year = year;
        this.type = type;
        this.subject = subject;
        this.publisher = publisher;
        this.url = url;
        this.description = description;
        this.tags = tags;
        this.edition = edition;
        this.volume = volume;
        this.issue = issue;
        this.pages = pages;
    }

    /** Short author line for list rows, e.g. "Downey" or "Clark et al.". */
    public String shortAuthors() {
        String[] people = authors.split(";");
        String first = people[0].trim();
        int comma = first.indexOf(',');
        String firstName = comma > 0 ? first.substring(0, comma) : first;
        if (people.length > 1) {
            return firstName + " et al.";
        }
        return firstName;
    }

    /** "Downey · 2024", used under the title in list rows. */
    public String metaLine() {
        return shortAuthors() + " · " + year;
    }
}
