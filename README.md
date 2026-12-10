# gUFO-MIME

A gUFO specification ontology. Namespace `https://hiltonroscoe.com/ns/gufo/mime#`. Turtle prefix `mime`.

The gate is `com.hiltonroscoe.gufo:gufo-harness`. This repository does not vendor gUFO or the gUFO shapes. `Bundled.gufoOntology()` and `Bundled.gufoShapes()` supply them. Manifest and registry terms are `https://hiltonroscoe.com/ns/gufo/coverage#`, prefix `cov`, from `com.hiltonroscoe.gufo:gufo-coverage`. Clause and coverage individuals stay in this namespace. The spine declares `cov:clauseNumber` and does not import the vocabulary. Glossary generation, content-model automata, and infoset lowering are not part of the harness. Add them here only when this specification needs them.


The modeled edition is the MIME family recorded for this repository: RFC 2045, RFC 2046, RFC 2047, RFC 2049, RFC 2387, RFC 2854, RFC 2978, RFC 3236, RFC 4289, RFC 6657, RFC 6838, RFC 6839, RFC 8081, and RFC 9694. BCP 13 is pinned as those constituents that the current index lists (RFC 6838, RFC 4289, and RFC 9694), not as the index page. RFC 2048 is a citation, not a pinned edition. Each file in `references/` is the datatracker HTML. The gate re-extracts each `.html`, `.htm`, `.xhtml`, `.xml`, and `.txt` file there and compares it with `ontology/extracted-manifest.txt` and `ontology/provisions.tsv`. `gufo-harness-html` is a test dependency. A PDF edition adds `com.hiltonroscoe.gufo:gufo-harness-pdf` and is not part of that comparison.

The ontology is licensed under [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/legalcode).


```powershell
.\ci\gate.ps1
```

The gate is the OWL 2 DL profile, HermiT consistency and coherence, gUFO SHACL, the competency catalog, and a coverage entry for every leaf. `cq/foundational-cq.ttl` is the phase-1 question list. `cq/language-cq.ttl` and `cq/references-cq.ttl` are the later lists. A negative is an inconsistency probe or an asserted `owl:disjointWith`. A phase passes only when all of them pass. The sibling checkout `../gufo-markup` supplies the markup import. `../gufo-rfc5234-abnf` supplies the ABNF import. `../gufo-citation` supplies the citation vocabulary. Those checkouts follow `ci/upstream.lock` at branch `main`.

Definitions in the Turtle are original wording. `mime:specQuote` is declared and unused.

When the gate fails, use `skills/ontology-inconsistency-triage/`. Fix a modeling error. Stop when the specification text does not force the reading.


```
references/                    pinned datatracker HTML
ontology/foundational.ttl      Phase 1 spine. Imports gUFO and markup. No domain class
ontology/foundational-abox.ttl Phase 1 examples. Empty
ontology/language.ttl          Phase 2 classes
ontology/language-abox.ttl     publications, media types, and the sample entity
ontology/registration.ttl      imports the language module and the ABNF language
ontology/registration-abox.ttl trees, suffixes, access types, font types, ABNF rules
ontology/alignment.ttl         markup:alignsWith only. Does not import the other ontology
ontology/references.ttl        citation records. Imports the citation vocabulary
ontology/clauses.ttl           leaf manifest
ontology/coverage.ttl          one Coverage- entry per leaf
ontology/extracted-manifest.txt  re-extraction of references/
ontology/provisions.tsv        requirement rows from that extraction
cq/                            competency-question catalogs the gate executes
docs/clause-map.md             clause to phase map and the reference rows
tests are under src/test/java
skills/ontology-inconsistency-triage/
ci/gate.ps1
```

The spine declares no domain class. Domain classes are in `ontology/language.ttl`. For each construct that also exists in another ontology, the reference row is in that module's comment before the axiom. Modules of this specification import one another. This ontology does not add classes to another specification's namespace.

`mime:MediaType` is not a subclass of `xmlmedia:MediaType`. The edition test fails: this family defines media types in RFC 2046, November 1996, and `https://hiltonroscoe.com/ns/gufo/xmlmedia#` models RFC 7303, July 2014. text/html and application/xhtml+xml stay in the HTML ontology. `mime:FragmentIdentifier` is not a subclass of `uri:URI`.

## Event-B

This repository declares no `gufo:EventType` and commits no Camille machine and no Rodin file. Base64, quoted-printable, encoded-word transforms, the multipart boundary scan, and registration step sequences are recorded in `ontology/coverage.ttl`, because OWL 2 DL does not state those byte mappings or those action sequences. A later behavior formalization would be Camille text and would not be committed as a Rodin save.
