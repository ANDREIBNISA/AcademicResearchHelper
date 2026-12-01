package com.example.academicresearchhelper.data;

import java.util.ArrayList;
import java.util.List;

/**
 * The built-in list of 24 real, free academic resources (4 per subject).
 * This list stands in for a database: the app never changes it, it only reads it.
 */
public final class SampleData {

    public static final String PROGRAMMING = "Programming";
    public static final String MATHEMATICS = "Mathematics";
    public static final String SCIENCE = "Science";
    public static final String ENGLISH = "English";
    public static final String RESEARCH = "Research Skills";
    public static final String SOCIAL = "Social Studies & History";

    /** The subjects, in the order the Library shows them. */
    public static final String[] SUBJECTS = {
            PROGRAMMING, MATHEMATICS, SCIENCE, ENGLISH, RESEARCH, SOCIAL
    };

    private static List<Resource> resources;

    private SampleData() { }

    /** Returns the full list. It is built once, the first time it is asked for. */
    public static List<Resource> all() {
        if (resources == null) {
            resources = build();
        }
        return resources;
    }

    /** Finds one resource by its id, or null if there is none. */
    public static Resource findById(int id) {
        for (Resource r : all()) {
            if (r.id == id) {
                return r;
            }
        }
        return null;
    }

    /** All resources in one subject. */
    public static List<Resource> bySubject(String subject) {
        List<Resource> result = new ArrayList<>();
        for (Resource r : all()) {
            if (r.subject.equals(subject)) {
                result.add(r);
            }
        }
        return result;
    }

    private static List<Resource> build() {
        List<Resource> list = new ArrayList<>();
        String A = Resource.TYPE_ARTICLE;
        String B = Resource.TYPE_BOOK;
        String W = Resource.TYPE_WEBSITE;

        // ---------- Programming ----------
        list.add(new Resource(1, "The Python Tutorial",
                "Python Software Foundation", 2025, W, PROGRAMMING,
                "Python documentation", "https://docs.python.org/3/tutorial/",
                "The official beginner tutorial for Python: variables, lists, loops, functions, classes and modules, with small examples you can try.",
                "python, coding, beginner, loops, functions", "", "", "", ""));
        list.add(new Resource(2, "HTML: HyperText Markup Language",
                "MDN contributors", 2025, W, PROGRAMMING,
                "MDN Web Docs", "https://developer.mozilla.org/en-US/docs/Web/HTML",
                "Mozilla's reference and guides for HTML, the language that structures every web page. Covers elements, attributes and forms.",
                "html, web, website, markup, basics", "", "", "", ""));
        list.add(new Resource(3, "Think Python: How to Think Like a Computer Scientist",
                "Downey, Allen B.", 2024, B, PROGRAMMING,
                "O'Reilly Media", "https://allendowney.github.io/ThinkPython/",
                "A free introductory textbook that teaches programming step by step with Python, focusing on how to break problems into small pieces.",
                "python, textbook, computer science, problem solving", "3", "", "", ""));
        list.add(new Resource(4, "Ten simple rules for making research software more robust",
                "Taschuk, Morgan; Wilson, Greg", 2017, A, PROGRAMMING,
                "PLOS Computational Biology", "https://doi.org/10.1371/journal.pcbi.1005412",
                "A short journal article with practical rules for writing research code that other people can run and trust.",
                "software, research, testing, code quality", "", "13", "4", "e1005412"));

        // ---------- Mathematics ----------
        list.add(new Resource(5, "Calculus Volume 1",
                "Strang, Gilbert; Herman, Edwin", 2016, B, MATHEMATICS,
                "OpenStax", "https://openstax.org/details/books/calculus-volume-1",
                "A free, peer-reviewed college textbook covering functions, limits, derivatives and an introduction to integration.",
                "calculus, limits, derivatives, textbook", "", "", "", ""));
        list.add(new Resource(6, "College Algebra",
                "Abramson, Jay", 2021, B, MATHEMATICS,
                "OpenStax", "https://openstax.org/details/books/college-algebra-2e",
                "A free textbook on equations, functions, graphs, polynomials, exponents and logarithms, with worked examples.",
                "algebra, equations, functions, graphs, textbook", "2", "", "", ""));
        list.add(new Resource(7, "Algebra 1",
                "Khan Academy", 2025, W, MATHEMATICS,
                "Khan Academy", "https://www.khanacademy.org/math/algebra",
                "A free online course with short videos and practice exercises for linear equations, inequalities and functions.",
                "algebra, practice, videos, equations", "", "", "", ""));
        list.add(new Resource(8, "The unreasonable effectiveness of mathematics in the natural sciences",
                "Wigner, Eugene P.", 1960, A, MATHEMATICS,
                "Communications on Pure and Applied Mathematics", "https://doi.org/10.1002/cpa.3160130102",
                "A famous essay asking why mathematics, often invented for its own sake, describes the physical world so well.",
                "philosophy, physics, essay, classic", "", "13", "1", "1-14"));

        // ---------- Science ----------
        list.add(new Resource(9, "Biology",
                "Clark, Mary Ann; Douglas, Matthew; Choi, Jung", 2018, B, SCIENCE,
                "OpenStax", "https://openstax.org/details/books/biology-2e",
                "A free textbook for a full introductory biology course: cells, genetics, evolution, ecology and the human body.",
                "biology, cells, genetics, evolution, textbook", "2", "", "", ""));
        list.add(new Resource(10, "Chemistry",
                "Flowers, Paul; Theopold, Klaus; Langley, Richard; Robinson, William R.", 2019, B, SCIENCE,
                "OpenStax", "https://openstax.org/details/books/chemistry-2e",
                "A free textbook on atoms, chemical reactions, bonding, gases and solutions, with many practice problems.",
                "chemistry, atoms, reactions, textbook", "2", "", "", ""));
        list.add(new Resource(11, "Evidence",
                "NASA", 2024, W, SCIENCE,
                "NASA Science", "https://science.nasa.gov/climate-change/evidence/",
                "NASA's summary of the scientific evidence for climate change, from temperature records to sea level and ice data.",
                "climate, environment, earth, data", "", "", "", ""));
        list.add(new Resource(12, "Molecular structure of nucleic acids: A structure for deoxyribose nucleic acid",
                "Watson, J. D.; Crick, F. H. C.", 1953, A, SCIENCE,
                "Nature", "https://doi.org/10.1038/171737a0",
                "The one-page 1953 paper that proposed the double-helix structure of DNA. A classic, but very old for a science source.",
                "dna, genetics, double helix, classic", "", "171", "4356", "737-738"));

        // ---------- English ----------
        list.add(new Resource(13, "General Writing",
                "Purdue Online Writing Lab", 2025, W, ENGLISH,
                "Purdue OWL", "https://owl.purdue.edu/owl/general_writing/index.html",
                "Guides on the writing process, grammar, punctuation and academic writing from Purdue University's writing lab.",
                "writing, grammar, essay, punctuation", "", "", "", ""));
        list.add(new Resource(14, "The Elements of Style",
                "Strunk, William, Jr.", 1918, B, ENGLISH,
                "W. P. Humphrey", "https://www.gutenberg.org/ebooks/37134",
                "A short, classic guide to clear English writing. This is the free 1918 edition on Project Gutenberg.",
                "style, grammar, writing, classic", "", "", "", ""));
        list.add(new Resource(15, "Writing Guide with Handbook",
                "Robinson, Michelle Bachelor; Jerskey, Maria", 2021, B, ENGLISH,
                "OpenStax", "https://openstax.org/details/books/writing-guide",
                "A free textbook on writing essays, arguments and research papers, with a grammar handbook at the end.",
                "writing, essay, argument, research paper, textbook", "", "", "", ""));
        list.add(new Resource(16, "Politics and the English language",
                "Orwell, George", 1946, A, ENGLISH,
                "Horizon", "https://www.orwellfoundation.com/the-orwell-foundation/orwell/essays-and-other-works/politics-and-the-english-language/",
                "Orwell's essay arguing that vague, lazy language leads to vague, lazy thinking, with six rules for clear writing.",
                "essay, language, clear writing, classic", "", "13", "76", ""));

        // ---------- Research Skills ----------
        list.add(new Resource(17, "Research Methods for the Social Sciences: An Introduction",
                "Sheppard, Valerie", 2020, B, RESEARCH,
                "BCcampus", "https://opentextbc.ca/researchmethods/",
                "A free open textbook on how research is planned and done: research questions, sampling, surveys and ethics.",
                "research methods, surveys, sampling, ethics", "", "", "", ""));
        list.add(new Resource(18, "APA Formatting and Style Guide (7th Edition)",
                "Purdue Online Writing Lab", 2025, W, RESEARCH,
                "Purdue OWL", "https://owl.purdue.edu/owl/research_and_citation/apa_style/apa_formatting_and_style_guide/general_format.html",
                "Purdue OWL's guide to APA 7 format: paper layout, in-text citations and the reference list.",
                "apa, citation, references, format", "", "", "", ""));
        list.add(new Resource(19, "The CRAAP test",
                "Blakeslee, Sarah", 2004, A, RESEARCH,
                "LOEX Quarterly", "https://commons.emich.edu/loexquarterly/vol31/iss3/4",
                "The article behind the CRAAP test: check a source's Currency, Relevance, Authority, Accuracy and Purpose.",
                "evaluating sources, credibility, craap, information literacy", "", "31", "3", ""));
        list.add(new Resource(20, "Search Tips",
                "Google", 2025, W, RESEARCH,
                "Google Scholar", "https://scholar.google.com/intl/en/scholar/help.html",
                "Official help for Google Scholar: how to find articles, search by author, and get the full text.",
                "google scholar, searching, articles, search engine", "", "", "", ""));

        // ---------- Social Studies & History ----------
        list.add(new Resource(21, "Introduction to Sociology",
                "Conerly, Tonja R.; Holmes, Kathleen; Tamang, Asha Lal", 2021, B, SOCIAL,
                "OpenStax", "https://openstax.org/details/books/introduction-sociology-3e",
                "A free textbook on how societies work: culture, groups, family, education, inequality and social change.",
                "sociology, society, culture, groups, textbook", "3", "", "", ""));
        list.add(new Resource(22, "World History Volume 1, to 1500",
                "Kordas, Ann; Lynch, Ryan J.; Nelson, Brooke; Tatlock, Julie", 2022, B, SOCIAL,
                "OpenStax", "https://openstax.org/details/books/world-history-volume-1",
                "A free textbook on world history from early humans and the first civilizations up to the year 1500.",
                "world history, ancient, civilizations, textbook", "", "", "", ""));
        list.add(new Resource(23, "World History",
                "Khan Academy", 2025, W, SOCIAL,
                "Khan Academy", "https://www.khanacademy.org/humanities/world-history",
                "Free videos and articles on world history, from the first civilizations and empires to the modern world.",
                "world history, civilizations, empires, videos", "", "", "", ""));
        list.add(new Resource(24, "Digital Citizenship Curriculum",
                "Common Sense Media", 2025, W, SOCIAL,
                "Common Sense Education", "https://www.commonsense.org/education/digital-citizenship",
                "Free lessons on online safety, privacy, media literacy and being a responsible digital citizen.",
                "digital citizenship, privacy, media literacy, online safety", "", "", "", ""));

        return list;
    }
}
