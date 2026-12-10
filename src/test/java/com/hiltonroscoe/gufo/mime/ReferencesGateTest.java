package com.hiltonroscoe.gufo.mime;

import com.hiltonroscoe.gufo.harness.Bundled;
import com.hiltonroscoe.gufo.harness.gate.CqCatalog;
import com.hiltonroscoe.gufo.harness.gate.CqSpec;
import com.hiltonroscoe.gufo.harness.gate.Gate;
import com.hiltonroscoe.gufo.harness.gate.PublicationTransform;
import com.hiltonroscoe.gufo.harness.gate.SupportOntology;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Citation records. The module imports the citation vocabulary and the spine.
 * It does not import the ontologies whose editions differ.
 */
class ReferencesGateTest {

    private static final String NS = "https://hiltonroscoe.com/ns/gufo/mime#";
    private static final String MARKUP = "https://hiltonroscoe.com/ns/gufo/markup#";
    private static final String CITATION = "https://hiltonroscoe.com/ns/gufo/citation#";
    private static final Path ROOT = Path.of(System.getProperty("project.root", ".")).toAbsolutePath();

    @Test
    void referencesPassTheGate() throws Exception {
        var files = List.of(ROOT.resolve("ontology/references.ttl"));
        assertEquals(0, PublicationTransform.countSpecQuotes(NS + "specQuote", files));
        String text = Files.readString(ROOT.resolve("ontology/references.ttl"), StandardCharsets.UTF_8);
        assertFalse(text.contains("owl:imports <https://hiltonroscoe.com/ns/gufo/xmlmedia#>"));
        assertFalse(text.contains("owl:imports <https://hiltonroscoe.com/ns/gufo/html#>"));
        assertFalse(text.contains("owl:imports <https://hiltonroscoe.com/ns/gufo/uri#>"));
        assertTrue(text.contains("<https://hiltonroscoe.com/ns/gufo/citation#>"));

        var cqs = CqCatalog.read(ROOT.resolve("cq/references-cq.ttl"));
        var ids = cqs.stream().map(CqSpec::id).toList();
        assertTrue(ids.contains("media-type-edition"), ids.toString());
        var openWorld = cqs.stream().filter(CqSpec::openWorldNegative).map(CqSpec::id).toList();
        assertTrue(openWorld.isEmpty(), "open-world negative does not count: " + openWorld);

        Path markup = ROOT.resolve("..").resolve("gufo-markup").resolve("ontology").resolve("foundational.ttl")
                .normalize();
        Path citation = ROOT.resolve("..").resolve("gufo-citation").resolve("ontology").resolve("gufo-citation.ttl")
                .normalize();
        Path spine = ROOT.resolve("ontology/foundational.ttl");
        assertTrue(Files.isRegularFile(markup), "sibling ontology is required and was not found: " + markup);
        assertTrue(Files.isRegularFile(citation), "sibling ontology is required and was not found: " + citation);

        var gate = new Gate(NS, files, List.of(
                new SupportOntology(Bundled.GUFO_IRI, Bundled.gufoOntology()),
                new SupportOntology(MARKUP, markup),
                new SupportOntology(NS, spine),
                new SupportOntology(CITATION, citation)),
                List.of(Bundled.gufoShapes()), cqs, null);
        var result = gate.run();
        assertTrue(result.passed(), result.report());
    }
}
