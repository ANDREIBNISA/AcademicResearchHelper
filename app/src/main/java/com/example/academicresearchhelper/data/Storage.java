package com.example.academicresearchhelper.data;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Everything the app remembers after it is closed, saved on the phone only
 * (SharedPreferences, like a small private notebook for the app).
 *
 * Bookmarks, saved references, recently viewed items, the display name and the settings
 * all live here. Nothing is sent anywhere.
 */
public class Storage {

    private static final String FILE = "research_helper";
    private static final String KEY_BOOKMARKS = "bookmarks";   // {"3": {"note": "...", "savedAt": 123}}
    private static final String KEY_REFERENCES = "references"; // [ {reference}, ... ]
    private static final String KEY_RECENT = "recent";         // [3, 7, 1]
    private static final String KEY_NAME = "name";
    private static final String KEY_STYLE = "cite_style";
    private static final String KEY_DARK = "dark_mode";
    private static final int MAX_RECENT = 5;

    private final SharedPreferences prefs;

    public Storage(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    // ===================== Bookmarks (Task 3) =====================

    private JSONObject readBookmarks() {
        try {
            return new JSONObject(prefs.getString(KEY_BOOKMARKS, "{}"));
        } catch (JSONException e) {
            return new JSONObject();
        }
    }

    private void writeBookmarks(JSONObject bookmarks) {
        prefs.edit().putString(KEY_BOOKMARKS, bookmarks.toString()).apply();
    }

    public boolean isBookmarked(int resourceId) {
        return readBookmarks().has(String.valueOf(resourceId));
    }

    /** Create: adds a bookmark with an empty note. */
    public void addBookmark(int resourceId) {
        JSONObject all = readBookmarks();
        try {
            JSONObject entry = new JSONObject();
            entry.put("note", "");
            entry.put("savedAt", System.currentTimeMillis());
            all.put(String.valueOf(resourceId), entry);
        } catch (JSONException ignored) { }
        writeBookmarks(all);
    }

    /** Delete: removes a bookmark (and its note). */
    public void removeBookmark(int resourceId) {
        JSONObject all = readBookmarks();
        all.remove(String.valueOf(resourceId));
        writeBookmarks(all);
    }

    public String getNote(int resourceId) {
        JSONObject entry = readBookmarks().optJSONObject(String.valueOf(resourceId));
        return entry == null ? "" : entry.optString("note");
    }

    /** Update: changes the personal note on a bookmark. */
    public void setNote(int resourceId, String note) {
        JSONObject all = readBookmarks();
        JSONObject entry = all.optJSONObject(String.valueOf(resourceId));
        if (entry == null) {
            return;
        }
        try {
            entry.put("note", note);
        } catch (JSONException ignored) { }
        writeBookmarks(all);
    }

    /** Read: all bookmarked resources, newest bookmark first. */
    public List<Resource> getBookmarkedResources() {
        JSONObject all = readBookmarks();
        List<Resource> result = new ArrayList<>();
        List<Long> times = new ArrayList<>();
        Iterator<String> keys = all.keys();
        while (keys.hasNext()) {
            String key = keys.next();
            Resource r = SampleData.findById(Integer.parseInt(key));
            if (r == null) {
                continue;
            }
            long savedAt = all.optJSONObject(key).optLong("savedAt");
            // Insert in the right place so the newest stays at the top.
            int pos = 0;
            while (pos < times.size() && times.get(pos) > savedAt) {
                pos++;
            }
            times.add(pos, savedAt);
            result.add(pos, r);
        }
        return result;
    }

    // ===================== References (Task 4) =====================

    public List<Reference> getReferences() {
        List<Reference> result = new ArrayList<>();
        try {
            JSONArray arr = new JSONArray(prefs.getString(KEY_REFERENCES, "[]"));
            for (int i = 0; i < arr.length(); i++) {
                result.add(Reference.fromJson(arr.getJSONObject(i)));
            }
        } catch (JSONException ignored) { }
        return result;
    }

    public Reference getReference(long id) {
        for (Reference ref : getReferences()) {
            if (ref.id == id) {
                return ref;
            }
        }
        return null;
    }

    /** Create or update: a new reference goes to the top, an edited one stays where it was. */
    public void saveReference(Reference ref) {
        List<Reference> list = getReferences();
        if (ref.id == 0) {
            ref.id = System.currentTimeMillis();
            list.add(0, ref);
        } else {
            for (int i = 0; i < list.size(); i++) {
                if (list.get(i).id == ref.id) {
                    list.set(i, ref);
                }
            }
        }
        writeReferences(list);
    }

    public void deleteReference(long id) {
        List<Reference> list = getReferences();
        for (int i = list.size() - 1; i >= 0; i--) {
            if (list.get(i).id == id) {
                list.remove(i);
            }
        }
        writeReferences(list);
    }

    private void writeReferences(List<Reference> list) {
        JSONArray arr = new JSONArray();
        for (Reference ref : list) {
            try {
                arr.put(ref.toJson());
            } catch (JSONException ignored) { }
        }
        prefs.edit().putString(KEY_REFERENCES, arr.toString()).apply();
    }

    // ===================== Recently viewed (Home tab) =====================

    public void addRecent(int resourceId) {
        List<Integer> ids = getRecentIds();
        ids.remove(Integer.valueOf(resourceId)); // move it to the front if it was already there
        ids.add(0, resourceId);
        while (ids.size() > MAX_RECENT) {
            ids.remove(ids.size() - 1);
        }
        JSONArray arr = new JSONArray();
        for (int id : ids) {
            arr.put(id);
        }
        prefs.edit().putString(KEY_RECENT, arr.toString()).apply();
    }

    public List<Integer> getRecentIds() {
        List<Integer> ids = new ArrayList<>();
        try {
            JSONArray arr = new JSONArray(prefs.getString(KEY_RECENT, "[]"));
            for (int i = 0; i < arr.length(); i++) {
                ids.add(arr.getInt(i));
            }
        } catch (JSONException ignored) { }
        return ids;
    }

    // ===================== Profile and settings =====================

    public String getName() {
        return prefs.getString(KEY_NAME, "");
    }

    public void setName(String name) {
        prefs.edit().putString(KEY_NAME, name).apply();
    }

    public String getCiteStyle() {
        return prefs.getString(KEY_STYLE, "APA");
    }

    public void setCiteStyle(String style) {
        prefs.edit().putString(KEY_STYLE, style).apply();
    }

    public boolean isDarkMode() {
        return prefs.getBoolean(KEY_DARK, false);
    }

    public void setDarkMode(boolean dark) {
        prefs.edit().putBoolean(KEY_DARK, dark).apply();
    }

    /** Clears bookmarks, notes, references and history. Keeps the name and the settings. */
    public void clearSavedData() {
        prefs.edit()
                .remove(KEY_BOOKMARKS)
                .remove(KEY_REFERENCES)
                .remove(KEY_RECENT)
                .apply();
    }
}
