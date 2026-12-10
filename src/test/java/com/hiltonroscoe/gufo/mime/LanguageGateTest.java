package com.hiltonroscoe.gufo.mime;

import com.hiltonroscoe.gufo.harness.Bundled;
import com.hiltonroscoe.gufo.harness.gate.CoverageSpec;
import com.hiltonroscoe.gufo.harness.gate.CqCatalog;
import com.hiltonroscoe.gufo.harness.gate.CqSpec;
import com.hiltonroscoe.gufo.harness.gate.Gate;
import com.hiltonroscoe.gufo.harness.gate.PublicationTransform;
import com.hiltonroscoe.gufo.harness.gate.SupportOntology;
import org.apache.jena.rdf.model.Model;
import org.apache.jena.rdf.model.ModelFactory;
import org.apache.jena.rdf.model.ResIterator;
import org.apache.jena.vocabulary.OWL;
import org.apache.jena.vocabulary.RDF;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Phase 2. MIME is a formal language. A media type is an abstract individual.
 * The spine still declares no domain class.
 */
class LanguageGateTest {

    private static final String NS = "https://hiltonroscoe.com/ns/gufo/mime#";
    private static final String MARKUP = "https://hiltonroscoe.com/ns/gufo/markup#";
    private static final String ABNF = "https://hiltonroscoe.com/ns/gufo/abnf#";
    private static final Path ROOT = Path.of(System.getProperty("project.root", ".")).toAbsolutePath();

    @Test
    void languagePassesTheGlobalGate() throws Exception {
        // The root is the spine, so its imports are the closure the profile sees.
        // ABNF's language file is unioned before registration.ttl so abnf:Rule is
        // declared in that root. registration.ttl still owl:imports it.
        Path abnfLanguage = ROOT.resolve("..").resolve("gufo-rfc5234-abnf").resolve("ontology")
                .resolve("language.ttl").normalize();
        var files = List.of(
                ROOT.resolve("ontology/foundational.ttl"),
                ROOT.resolve("ontology/language.ttl"),
                ROOT.resolve("ontology/language-abox.ttl"),
                abnfLanguage,
                ROOT.resolve("ontology/registration.ttl"),
                ROOT.resolve("ontology/registration-abox.ttl"),
                ROOT.resolve("ontology/alignment.ttl"));
        var counted = List.of(
                ROOT.resolve("ontology/foundational.ttl"),
                ROOT.resolve("ontology/language.ttl"),
                ROOT.resolve("ontology/language-abox.ttl"),
                ROOT.resolve("ontology/registration.ttl"),
                ROOT.resolve("ontology/registration-abox.ttl"),
                ROOT.resolve("ontology/alignment.ttl"));
        assertEquals(0, PublicationTransform.countSpecQuotes(NS + "specQuote", counted));
        assertEquals(28, domainClassCount(counted));
        for (var relative : List.of(
                "ontology/language.ttl",
                "ontology/language-abox.ttl",
                "ontology/registration.ttl",
                "ontology/registration-abox.ttl",
                "ontology/alignment.ttl",
                "cq/language-cq.ttl")) {
            var text = Files.readString(ROOT.resolve(relative), StandardCharsets.UTF_8);
            assertFalse(text.contains("mime:Document"), relative);
            assertFalse(text.contains("does not exist yet"), relative);
            assertFalse(text.contains("owl:imports <https://hiltonroscoe.com/ns/gufo/xmlmedia#>"), relative);
            assertFalse(text.contains("owl:imports <https://hiltonroscoe.com/ns/gufo/html#>"), relative);
            assertFalse(text.contains("owl:imports <https://hiltonroscoe.com/ns/gufo/uri#>"), relative);
            assertFalse(text.contains("owl:imports <https://hiltonroscoe.com/ns/gufo/citation#>"), relative);
        }

        var catalog = ROOT.resolve("cq/language-cq.ttl");
        var cqs = CqCatalog.read(catalog);
        var ids = cqs.stream().map(CqSpec::id).toList();
        assertTrue(ids.contains("language-is-formal"), ids.toString());
        assertTrue(ids.contains("plain-absent-charset"), ids.toString());
        assertTrue(ids.contains("entity-is-complex"), ids.toString());
        assertTrue(ids.contains("type-name-is-rule"), ids.toString());
        assertTrue(ids.contains("media-type-aligns"), ids.toString());
        assertTrue(ids.contains("media-type-not-entity"), ids.toString());
        assertTrue(ids.contains("message-not-body-part"), ids.toString());
        assertTrue(ids.contains("top-level-not-media-type"), ids.toString());
        assertTrue(ids.contains("publication-not-language"), ids.toString());
        var openWorld = cqs.stream().filter(CqSpec::openWorldNegative).map(CqSpec::id).toList();
        assertTrue(openWorld.isEmpty(), "open-world negative does not count: " + openWorld);

        Path markup = ROOT.resolve("..").resolve("gufo-markup").resolve("ontology").resolve("foundational.ttl")
                .normalize();
        Path abnf = ROOT.resolve("..").resolve("gufo-rfc5234-abnf").resolve("ontology").resolve("foundational.ttl")
                .normalize();
        assertTrue(Files.isRegularFile(markup), "sibling ontology is required and was not found: " + markup);
        assertTrue(Files.isRegularFile(abnfLanguage), "sibling ontology is required and was not found: " + abnfLanguage);

        var coverage = new CoverageSpec(
                ROOT.resolve("ontology/clauses.ttl"),
                ROOT.resolve("ontology/coverage.ttl"),
                null, null, null,
                ROOT.resolve("ontology/provisions.tsv"));
        var gate = new Gate(NS, files, List.of(
                new SupportOntology(Bundled.GUFO_IRI, Bundled.gufoOntology()),
                new SupportOntology(MARKUP, markup),
                new SupportOntology(ABNF, abnf),
                new SupportOntology(ABNF + "language", abnfLanguage)),
                List.of(Bundled.gufoShapes()), cqs, coverage);
        var result = gate.run();
        assertTrue(result.passed(), result.report());
    }

    private static int domainClassCount(List<Path> files) {
        int count = 0;
        for (Path file : files) {
            Model model = ModelFactory.createDefaultModel();
            model.read(file.toUri().toString(), "TTL");
            ResIterator classes = model.listSubjectsWithProperty(RDF.type, OWL.Class);
            while (classes.hasNext()) {
                var resource = classes.next();
                if (resource.isURIResource() && resource.getURI().startsWith(NS)) {
                    count++;
                }
            }
        }
        return count;
    }
}
