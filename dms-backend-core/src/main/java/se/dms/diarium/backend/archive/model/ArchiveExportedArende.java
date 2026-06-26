package se.dms.diarium.backend.archive.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents one Ärende (Case) and its child documents as exported to disk.
 */
public class ArchiveExportedArende extends ArchiveExportedObject {

    /** Exported child documents as list of handlingar */
    private List<ArchiveExportedHandling> handlingar = new ArrayList<>();

    /** Getter / Setter */

    public List<ArchiveExportedHandling> getHandlingar() {
        return handlingar;
    }

    public void setHandlingar(List<ArchiveExportedHandling> handlingar) {
        this.handlingar = handlingar;
    }
}
