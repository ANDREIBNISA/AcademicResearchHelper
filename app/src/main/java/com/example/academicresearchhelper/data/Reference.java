package com.example.academicresearchhelper.data;

import org.json.JSONException;
import org.json.JSONObject;

/**
 * A reference entry the student made on the Cite tab.
 * All fields are kept as text, exactly as typed, so the form can show them again for editing.
 */
public class Reference {

    public long id;            // 0 means "not saved yet"
    public String style = "APA"; // "APA" or "MLA"
    public String type = Resource.TYPE_BOOK;
    public String authors = "";
    public String title = "";
    public String year = "";
    public String publisher = "";  // publisher, journal name or website name
    public String url = "";
    public String edition = "";
    public String volume = "";
    public String issue = "";
    public String pages = "";
    public String accessDate = ""; // YYYY-MM-DD, websites only

    /** Copies a library resource into a new reference (the "Cite" button). */
    public static Reference fromResource(Resource r, String style, String today) {
        Reference ref = new Reference();
        ref.style = style;
        ref.type = r.type;
        ref.authors = r.authors;
        ref.title = r.title;
        ref.year = String.valueOf(r.year);
        ref.publisher = r.publisher;
        ref.url = r.url;
        ref.edition = r.edition;
        ref.volume = r.volume;
        ref.issue = r.issue;
        ref.pages = r.pages;
        if (Resource.TYPE_WEBSITE.equals(r.type)) {
            ref.accessDate = today;
        }
        return ref;
    }

    // ---- Saving to and loading from the phone (JSON text) ----

    public JSONObject toJson() throws JSONException {
        JSONObject o = new JSONObject();
        o.put("id", id);
        o.put("style", style);
        o.put("type", type);
        o.put("authors", authors);
        o.put("title", title);
        o.put("year", year);
        o.put("publisher", publisher);
        o.put("url", url);
        o.put("edition", edition);
        o.put("volume", volume);
        o.put("issue", issue);
        o.put("pages", pages);
        o.put("accessDate", accessDate);
        return o;
    }

    public static Reference fromJson(JSONObject o) {
        Reference ref = new Reference();
        ref.id = o.optLong("id");
        ref.style = o.optString("style", "APA");
        ref.type = o.optString("type", Resource.TYPE_BOOK);
        ref.authors = o.optString("authors");
        ref.title = o.optString("title");
        ref.year = o.optString("year");
        ref.publisher = o.optString("publisher");
        ref.url = o.optString("url");
        ref.edition = o.optString("edition");
        ref.volume = o.optString("volume");
        ref.issue = o.optString("issue");
        ref.pages = o.optString("pages");
        ref.accessDate = o.optString("accessDate");
        return ref;
    }
}
