package com.africinvest.erp.agentic.reporting.model;

import java.io.Serializable;

/**
 * One editable mark in template-fill mode, shown in the title-grouped review and
 * sent back for filling.
 *
 * <p>{@code location} is the parser-owned structural id of the node the value is
 * written into (e.g. {@code slide[3]/shape[5]}); several marks may share one
 * location (a multi-field box), in which case their values are written as separate
 * lines. The user never sees or edits {@code location}.
 *
 * <p>{@code group} ("Slide 2 · Year of investment") groups the row under its slide
 * and section title. {@code label} ("Sector") is the field name shown. {@code type}
 * is the value kind (DATE/VALUE/CURRENCY/PROSE/LIST). {@code instruction}
 * ("the sector of Agrid") is the editable free-text Phase 2 fills from.
 *
 * <p>{@code box} locates the mark on its slide for the faithful-render review overlay
 * (a numbered pin). It is presentational only — null when geometry is unavailable, and
 * ignored by Phase 2, which writes by structural {@code location} id.
 *
 * <p>{@code chartKind} is the deterministic chart signal the user sets in the confirm UI:
 * {@code null}/blank means a normal text fill (the default), {@code "PIE"} turns the mark
 * into a chart drawn from a grounded dataset. It is a structured property — never parsed
 * from the instruction text — so the weak model is never asked to interpret chart intent.
 *
 * <p>{@code cachedValue} carries this box's already-resolved text from a PRIOR fill. On a
 * re-fill (the user edited only some boxes and submitted again), a mark that still has its
 * cached value is written back verbatim and skips resolution/narration entirely — so only the
 * boxes the user actually changed are regenerated. The frontend clears it when the box is edited.
 */
public record TemplateMark(
        String location,
        String group,
        String label,
        String type,
        String instruction,
        int capacityChars,
        MarkBox box,
        String chartKind,
        String cachedValue
) implements Serializable {}
