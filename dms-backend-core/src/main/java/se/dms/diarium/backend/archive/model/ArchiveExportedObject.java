package se.dms.diarium.backend.archive.model;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Abstract representing default information from Nuxeo
 */
public abstract class ArchiveExportedObject {

    /** Nuxeo repository */
    private String repository;

    /** Nuxeo UID */
    private String uid;

    /** Nuxeo path (e.g. /default-domain/workspaces/...) */
    private String nuxeoPath;

    /** Document type as declared in the Nuxeo content model */
    private String documentType;

    /** Root directory on the filesystem for this object */
    private Path exportDirectory;

    /**
     * All Nuxeo properties of the Nuxeo document, keyed by xpath (e.g. dc:title)
     */
    private Map<String, Object> properties = new LinkedHashMap<>();

    /** Export timestamp */
    private Date exportedAt;

    /** List of warnings raised during export (non-fatal) */
    private List<String> warnings = new ArrayList<>();

    /** Specific getter */

    public String getPropertyValue(String property) {
        Object v = properties.get(property);
        return v != null ? v.toString() : null;
    }

    public boolean hasWarnings() {
        return !warnings.isEmpty();
    }

    public void addWarning(String warning) {
        this.warnings.add(warning);
    }

    /** Getter / Setter */

    public String getRepository() {
        return repository;
    }

    public void setRepository(String repository) {
        this.repository = repository;
    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getNuxeoPath() {
        return nuxeoPath;
    }

    public void setNuxeoPath(String nuxeoPath) {
        this.nuxeoPath = nuxeoPath;
    }

    public String getDocumentType() {
        return documentType;
    }

    public void setDocumentType(String documentType) {
        this.documentType = documentType;
    }

    public Path getExportDirectory() {
        return exportDirectory;
    }

    public void setExportDirectory(Path exportDirectory) {
        this.exportDirectory = exportDirectory;
    }

    public Map<String, Object> getProperties() {
        return properties;
    }

    public void setProperties(Map<String, Object> properties) {
        this.properties = properties;
    }

    public Date getExportedAt() {
        return exportedAt;
    }

    public void setExportedAt(Date exportedAt) {
        this.exportedAt = exportedAt;
    }

    public List<String> getWarnings() {
        return warnings;
    }

    public void setWarnings(List<String> warnings) {
        this.warnings = warnings;
    }

}
