# Academic Research Helper: Programming Concepts Used

Academic Research Helper is an Android app (Java, with XML screens) that combines four of the activity's tasks into one research tool:

| Task | Where it is in the app |
|---|---|
| Task 1: Academic Search Engine | **Search** tab |
| Task 2: Mobile Academic Library | **Library** tab and the resource page |
| Task 3: My Academic Bookmarks | **Bookmark** button, saved list on the **Profile** tab |
| Task 4: Academic Reference Finder | **Cite** tab, saved references on the **Profile** tab |

The app uses 24 real, free academic resources stored inside the app (4 for each of 6 subjects). No internet or database is needed. Bookmarks, notes, references and settings are saved on the phone only.

---

## 1. Variables and data types

Each resource is an object with typed variables: text (`String title`), whole numbers (`int year`) and true/false values (`boolean` results such as `isBookmarked`).

- `data/Resource.java`: the fields of one resource (title, authors, year, type, subject, publisher, link, tags).
- `data/Reference.java`: the fields of one reference entry made on the Cite tab.

## 2. Arrays and lists (data organization)

- **Array:** `SampleData.SUBJECTS` is a fixed array of the 6 subject names. `UiHelper.subjectIcon()` and `subjectColor()` give each subject its own vector symbol and tile colour.
- **List:** `SampleData.all()` returns a `List<Resource>` with all 24 records. Search, Library, Home and Profile all read from this one shared list.
- Saved references are kept in a `List<Reference>`. Bookmarks are kept as a list of resources sorted newest first.

## 3. Loops

- **Search:** `SearchEngine.search()` uses a `for` loop to check every resource, and a second loop to check every word the user typed.
- **Library:** `LibraryFragment` loops through the subjects array to make one card per subject.
- **Grouping bookmarks:** `ProfileFragment.showBookmarks()` uses nested loops. The outer loop goes through each subject and the inner loop collects that subject's bookmarks.
- **Sorting bookmarks:** `Storage.getBookmarkedResources()` uses a `while` loop to insert each bookmark at the right position, so the newest is at the top.

## 4. Conditionals (if / else)

- **Filters:** Search skips a resource with `continue` if its type or subject doesn't match the chosen filter.
- **Validation:** `ReferenceValidator` checks every box on the Cite form. For example, the year must be numbers only, have 4 digits and not be in the future.
- **Credibility:** `CredibilityChecker.isRecentEnough()` uses an `if` to apply a different rule by subject. Programming and Science sources must be 5 years old or less. Older sources are fine for the other subjects.
- **Citation styles:** `CitationFormatter.format()` chooses APA or MLA, then formats a book, article or website differently.

## 5. Functions / methods

The app splits its work into small reusable methods that take inputs and return results:

- `SearchEngine.search(list, query, type, subject, sort)` returns the matching resources.
- `CitationFormatter.format(reference, html)` returns the finished reference text.
- `ReferenceValidator.validate(reference, year, today)` returns a list of errors.
- `UiHelper.addResourceRow(...)` builds one result card. It is reused by Home, Library, Search and the "related resources" list.

## 6. Search logic (keyword matching)

1. The typed text is changed to lowercase and split into words (`"Python Loops"` becomes `["python", "loops"]`).
2. A resource matches only if **every** word appears in its title, tags, authors or subject. Part of a word is enough, so `pyth` finds "Python".
3. Each match gets points: 3 for a title match, 2 for a tag match and 1 for an author or subject match. With "Best match" sorting, results with more points come first.
4. Results can also be sorted by year (newest or oldest first), and filtered by type (Article, Book, Website) and subject.

## 7. Strings and formatting

`CitationFormatter` builds APA 7 and MLA 9 references with `StringBuilder`, `split`, `trim` and `replace`. For example:

- **APA:** `Downey, Allen B.` becomes `Downey, A. B.`, and two authors are joined with `, &`.
- **MLA:** three or more authors become `First author, et al.`
- **Editions:** `2` becomes `2nd ed.`
- **Pages:** `737-738` becomes `737–738` (an en dash).
- **Dates:** `2026-11-28` becomes `November 28, 2026` (APA) or `28 Nov. 2026` (MLA).

Each reference is made in two versions: one with italics for the screen, and plain text for Copy and Share.

## 8. Input validation

The Cite form checks the input before saving. A mistake shows a red message under that box, and the reference isn't saved until it's fixed. Some examples:

| Input | Message |
|---|---|
| Year `20a4` | "Use numbers only, e.g. 2024" |
| Year `3025` | "The year can't be after 2026" |
| Author `Santos,` | "Write each person as Last, First" |
| Pages `20-12` | "The first page must come before the last" |
| Website with no link | "A website needs its link" |

## 9. CRUD operations

| | Bookmarks (Task 3) | References (Task 4) |
|---|---|---|
| **Create** | Bookmark button | Save reference |
| **Read** | Saved list on Profile, grouped by subject | Saved list on Profile |
| **Update** | Write or change a personal note | Edit, then Update reference |
| **Delete** | Remove (with Undo) | Delete (with a confirmation) |

## 10. Data persistence

`Storage.java` saves data with Android's **SharedPreferences**, converted to and from **JSON** text. That way bookmarks, notes, references, recently viewed items, the display name and settings are still there after the app is closed. Nothing leaves the phone, which follows the "protect data" rule from the activity.

## 11. User interface and navigation

- Every screen and repeated card is designed in **XML** (`res/layout/`). Java only fills in the text and reacts to taps.
- A **bottom navigation bar** switches between 5 tabs (Home, Library, Search, Cite, Profile). Each tab is a **Fragment**.
- **Intents** open other screens (a subject list, a resource page), open the real source in the browser, and share a reference to other apps.
- Settings include the default citation style and a **dark mode** switch.

## 12. Responsible use of academic information

Each resource page shows a **source check** with three items: is an author listed, is the publisher well known, and is the source recent enough for its subject. It gives a score out of 3. This reminds students that search results are not automatically reliable. The Cite tab helps them give credit to original creators.

## 13. Testing

`app/src/test/.../ResearchLogicTest.java` has 18 automated JUnit tests that try the logic with different inputs:

- **Search:** empty searches, partial words, wrong words, filters and sorting.
- **Citations:** exact APA and MLA output for books, articles and websites.
- **Validation:** bad years, bad dates, bad page ranges and missing fields.
- **Credibility:** the subject-based "recent enough" rule.

All 18 tests pass.
