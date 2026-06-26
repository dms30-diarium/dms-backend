package se.dms.diarium.backend.archive.model;

import java.util.Set;

/**
 * Options controlling how Cases and Documents are exported to the filesystem.
 */
public class ArchiveExportOptions {

    /**
     * If true, all binary blobs are copied to the {@code content/} folder. Default: true
     */
    private boolean includeBlobs = true;

    /** If true, metadata is also serialized as Dublin Core XML. Default: true */
    private boolean includeDcXml = true;

    /** If true, metadata is also serialized as JSON. Default: true */
    private boolean includeJson = true;

    /**
     * If non-empty, only document types in this set are exported as children. Empty set = export all child types.
     */
    private Set<String> includedDocumentTypes = Set.of();

    /**
     * XPath properties to include in metadata export. Empty set = export all properties.
     */
    private Set<String> includedProperties = Set.of();

    /** Maximum depth of child document traversal. Default: unlimited (-1) */
    private int maxDepth = -1;

    /** If true, trashed documents are skipped. Default: true */
    private boolean skipTrashed = true;

    // ── Factory methods ──────────────────────────────────────────────────────

    public static ArchiveExportOptions defaults() {
        return new ArchiveExportOptions();
    }

    public static ArchiveExportOptions metadataOnly() {
        ArchiveExportOptions o = new ArchiveExportOptions();
        o.includeBlobs = false;
        return o;
    }

    // ── Fluent builder ───────────────────────────────────────────────────────

    public ArchiveExportOptions withBlobs(boolean includeBlobs) {
        this.includeBlobs = includeBlobs;
        return this;
    }

    public ArchiveExportOptions withDocumentTypes(String... types) {
        this.includedDocumentTypes = Set.of(types);
        return this;
    }

    public ArchiveExportOptions withMaxDepth(int depth) {
        this.maxDepth = depth;
        return this;
    }

    public ArchiveExportOptions withSkipTrashed(boolean skipTrashed) {
        this.skipTrashed = skipTrashed;
        return this;
    }

    // ── Getters ──────────────────────────────────────────────────────────────

    public boolean isIncludeBlobs() {
        return includeBlobs;
    }

    public boolean isIncludeDcXml() {
        return includeDcXml;
    }

    public boolean isIncludeJson() {
        return includeJson;
    }

    public Set<String> getIncludedDocumentTypes() {
        return includedDocumentTypes;
    }

    public Set<String> getIncludedProperties() {
        return includedProperties;
    }

    public int getMaxDepth() {
        return maxDepth;
    }

    public boolean isSkipTrashed() {
        return skipTrashed;
    }
}
