package com.example.academicresearchhelper;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.example.academicresearchhelper.data.Reference;
import com.example.academicresearchhelper.data.Resource;
import com.example.academicresearchhelper.data.SampleData;
import com.example.academicresearchhelper.logic.CitationFormatter;
import com.example.academicresearchhelper.logic.CredibilityChecker;
import com.example.academicresearchhelper.logic.ReferenceValidator;
import com.example.academicresearchhelper.logic.SearchEngine;

import org.junit.Test;

import java.util.List;
import java.util.Map;

/** Tests the search, citation, validation and credibility logic with different inputs. */
public class ResearchLogicTest {

    private static final String ALL = SearchEngine.ALL;

    // ------------------------------ Search ------------------------------

    @Test
    public void emptySearchShowsEverything() {
        List<Resource> r = SearchEngine.search(SampleData.all(), "  ", ALL, ALL, SearchEngine.SORT_BEST);
        assertEquals(24, r.size());
    }

    @Test
    public void partialWordMatchesAndTitleRanksFirst() {
        List<Resource> r = SearchEngine.search(SampleData.all(), "pyth", ALL, ALL, SearchEngine.SORT_BEST);
        assertTrue(r.size() >= 2);
        assertTrue(r.get(0).title.toLowerCase().contains("python"));
    }

    @Test
    public void everyWordMustMatch() {
        assertEquals(0, SearchEngine.search(SampleData.all(), "python dinosaur", ALL, ALL, SearchEngine.SORT_BEST).size());
    }

    @Test
    public void searchFindsAuthorsAndIgnoresCase() {
        List<Resource> r = SearchEngine.search(SampleData.all(), "ORWELL", ALL, ALL, SearchEngine.SORT_BEST);
        assertEquals(1, r.size());
        assertEquals(16, r.get(0).id);
    }

    @Test
    public void filtersAndSortWork() {
        List<Resource> books = SearchEngine.search(SampleData.all(), "", Resource.TYPE_BOOK, SampleData.SCIENCE, SearchEngine.SORT_OLDEST);
        assertEquals(2, books.size());
        assertTrue(books.get(0).year <= books.get(1).year);
        for (Resource r : books) {
            assertEquals(Resource.TYPE_BOOK, r.type);
        }
    }

    @Test
    public void everySubjectHasFourResources() {
        for (String subject : SampleData.SUBJECTS) {
            assertEquals(subject, 4, SampleData.bySubject(subject).size());
        }
    }

    // ------------------------------ Citations ------------------------------

    private Reference cite(int resourceId, String style) {
        return Reference.fromResource(SampleData.findById(resourceId), style, "2026-11-28");
    }

    @Test
    public void apaBook() {
        assertEquals("Downey, A. B. (2024). Think Python: How to Think Like a Computer Scientist (3rd ed.). O'Reilly Media. https://allendowney.github.io/ThinkPython/",
                CitationFormatter.format(cite(3, "APA"), false));
    }

    @Test
    public void apaArticleWithTwoAuthors() {
        assertEquals("Watson, J. D., & Crick, F. H. C. (1953). Molecular structure of nucleic acids: A structure for deoxyribose nucleic acid. Nature, 171(4356), 737–738. https://doi.org/10.1038/171737a0",
                CitationFormatter.format(cite(12, "APA"), false));
    }

    @Test
    public void apaWebsiteWithRetrievalDate() {
        assertEquals("NASA. (2024). Evidence. NASA Science. Retrieved November 28, 2026, from https://science.nasa.gov/climate-change/evidence/",
                CitationFormatter.format(cite(11, "APA"), false));
    }

    @Test
    public void apaThreeAuthorsAndSuffix() {
        String biology = CitationFormatter.format(cite(9, "APA"), false);
        assertTrue(biology, biology.startsWith("Clark, M. A., Douglas, M., & Choi, J. (2018). Biology (2nd ed.). OpenStax."));
        String strunk = CitationFormatter.format(cite(14, "APA"), false);
        assertTrue(strunk, strunk.startsWith("Strunk, W., Jr. (1918). The Elements of Style. W. P. Humphrey."));
    }

    @Test
    public void mlaBookArticleAndWebsite() {
        assertEquals("Downey, Allen B. Think Python: How to Think Like a Computer Scientist. 3rd ed., O'Reilly Media, 2024, allendowney.github.io/ThinkPython/.",
                CitationFormatter.format(cite(3, "MLA"), false));
        assertEquals("Watson, J. D., and F. H. C. Crick. “Molecular structure of nucleic acids: A structure for deoxyribose nucleic acid.” Nature, vol. 171, no. 4356, 1953, pp. 737–738, doi.org/10.1038/171737a0.",
                CitationFormatter.format(cite(12, "MLA"), false));
        assertEquals("NASA. “Evidence.” NASA Science, 2024, science.nasa.gov/climate-change/evidence/. Accessed 28 Nov. 2026.",
                CitationFormatter.format(cite(11, "MLA"), false));
    }

    @Test
    public void mlaThreeOrMoreAuthorsUsesEtAl() {
        String s = CitationFormatter.format(cite(10, "MLA"), false);
        assertTrue(s, s.startsWith("Flowers, Paul, et al. Chemistry. 2nd ed., OpenStax, 2019"));
    }

    @Test
    public void mlaSkipsOrganizationThatIsAlsoThePublisher() {
        String s = CitationFormatter.format(cite(7, "MLA"), false);
        assertTrue(s, s.startsWith("“Algebra 1.” Khan Academy, 2025"));
    }

    @Test
    public void htmlVersionHasItalics() {
        String s = CitationFormatter.format(cite(3, "APA"), true);
        assertTrue(s, s.contains("<i>Think Python: How to Think Like a Computer Scientist</i>"));
    }

    // ------------------------------ Validation ------------------------------

    @Test
    public void sampleDataPassesValidation() {
        for (Resource r : SampleData.all()) {
            Map<String, String> errors = ReferenceValidator.validate(
                    Reference.fromResource(r, "APA", "2026-11-28"), 2026, "2026-11-28");
            assertTrue(r.title + " " + errors, errors.isEmpty());
        }
    }

    @Test
    public void badInputsAreCaught() {
        Reference ref = new Reference();
        ref.type = Resource.TYPE_WEBSITE;
        ref.authors = "Santos,";
        ref.year = "3025";
        ref.url = "www no spaces";
        ref.accessDate = "2026-02-30";
        Map<String, String> errors = ReferenceValidator.validate(ref, 2026, "2026-11-28");
        assertEquals("Write each person as Last, First", errors.get("authors"));
        assertEquals("Enter the title", errors.get("title"));
        assertEquals("The year can't be after 2026", errors.get("year"));
        assertEquals("Enter the website name", errors.get("publisher"));
        assertTrue(errors.containsKey("url"));
        assertTrue(errors.containsKey("accessDate"));
    }

    @Test
    public void yearWithLettersAndBackwardsPagesAreCaught() {
        Reference ref = new Reference();
        ref.type = Resource.TYPE_ARTICLE;
        ref.authors = "Santos, A.";
        ref.title = "Web basics";
        ref.year = "20a4";
        ref.publisher = "Journal";
        ref.pages = "20-12";
        Map<String, String> errors = ReferenceValidator.validate(ref, 2026, "2026-11-28");
        assertEquals("Use numbers only, e.g. 2024", errors.get("year"));
        assertEquals("The first page must come before the last", errors.get("pages"));
        assertFalse(errors.containsKey("url")); // URL is optional for articles
    }

    // ------------------------------ Credibility ------------------------------

    @Test
    public void credibilityDependsOnSubject() {
        // Old science paper: not recent enough.
        assertFalse(CredibilityChecker.isRecentEnough(SampleData.findById(12), 2026));
        // Old English essay: age is fine for English.
        assertTrue(CredibilityChecker.isRecentEnough(SampleData.findById(16), 2026));
        // OpenStax textbook: well-known publisher.
        assertEquals(3, CredibilityChecker.score(SampleData.findById(5), 2026));
    }
}
