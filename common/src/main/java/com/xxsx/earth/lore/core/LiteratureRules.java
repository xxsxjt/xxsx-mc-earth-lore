package com.xxsx.earth.lore.core;

import java.util.List;

/**
 * Pure carrier-eligibility rules separating academic knowledge nodes (which allow generic
 * research notes) from specialized discipline forms (e.g. cultivation techniques bound strictly
 * to jade slips / manuals).
 */
public final class LiteratureRules {

    public static final String FORM_NOTES = "notes";

    private LiteratureRules() {}

    public static boolean allowsNotes(List<String> literature) {
        return literature != null && literature.contains(FORM_NOTES);
    }

    public static boolean carrierInvalidForNode(
            List<String> literature, String resolvedForm, boolean hasResearchItems, int ticks) {
        boolean notesAllowed = allowsNotes(literature);
        return (FORM_NOTES.equals(resolvedForm) && !notesAllowed)
                || (!hasResearchItems && ticks <= 0 && !notesAllowed);
    }

    public static boolean researchCandidate(List<String> literature, boolean hasResearchItems, int ticks) {
        return allowsNotes(literature) || hasResearchItems || ticks > 0;
    }
}
