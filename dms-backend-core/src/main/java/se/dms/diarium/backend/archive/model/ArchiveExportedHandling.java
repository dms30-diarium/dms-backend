package se.dms.diarium.backend.archive.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents one Handling (Document) and its child documents as exported to disk.
 */
public class ArchiveExportedHandling extends ArchiveExportedObject {

    /** Exported child documents */
    private List<ArchiveExportedFil> filer = new ArrayList<>();

    /** Getter / Setter */

    public List<ArchiveExportedFil> getFiler() {
        return filer;
    }

    public void setFiler(List<ArchiveExportedFil> filer) {
        this.filer = filer;
    }

}
