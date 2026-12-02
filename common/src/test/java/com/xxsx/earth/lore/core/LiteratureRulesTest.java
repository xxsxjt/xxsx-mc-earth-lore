package com.xxsx.earth.lore.core;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class LiteratureRulesTest {

    @Test
    void techniqueNodeWithoutNotesRejectsBlankNotesAndFreeResearch() {
        List<String> techniqueForms = List.of("jade_slip");
        assertFalse(LiteratureRules.allowsNotes(techniqueForms));
        assertTrue(LiteratureRules.carrierInvalidForNode(techniqueForms, "notes", true, 100));
        assertTrue(LiteratureRules.carrierInvalidForNode(techniqueForms, "jade_slip", false, 0));
        assertFalse(LiteratureRules.researchCandidate(techniqueForms, false, 0));
        assertFalse(LiteratureRules.carrierInvalidForNode(techniqueForms, "jade_slip", true, 120));
    }

    @Test
    void academicNodeAllowsNotesAndResearchTableListing() {
        List<String> academicForms = List.of("notes", "treatise");
        assertTrue(LiteratureRules.allowsNotes(academicForms));
        assertFalse(LiteratureRules.carrierInvalidForNode(academicForms, "notes", true, 60));
        assertTrue(LiteratureRules.researchCandidate(academicForms, false, 0));
    }
}
