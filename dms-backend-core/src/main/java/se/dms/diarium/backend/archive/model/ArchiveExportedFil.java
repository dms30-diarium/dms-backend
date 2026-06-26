package se.dms.diarium.backend.archive.model;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents one Fil (File) and its contents as exported to disk.
 */
public class ArchiveExportedFil extends ArchiveExportedObject {

    /** Main content */
    private BlobInfo mainBlob;

    /** Additionnal contents / attachments */
    private List<BlobInfo> filesBlob = new ArrayList<BlobInfo>();

    /** Getter / Setter */

    public BlobInfo getMainBlob() {
        return mainBlob;
    }

    public void setMainBlob(BlobInfo mainBlob) {
        this.mainBlob = mainBlob;
    }

    public List<BlobInfo> getFilesBlob() {
        return filesBlob;
    }

    public void setFilesBlob(List<BlobInfo> filesBlob) {
        this.filesBlob = filesBlob;
    }

    /**
     * Internal class to manage content information
     */
    public class BlobInfo {

        private Path path;

        private String mimeType;

        private String filename;

        private Long size;

        private String digest;

        private String digestAlgorithm;

        public BlobInfo() {
        }

        public Path getPath() {
            return path;
        }

        public void setPath(Path path) {
            this.path = path;
        }

        public String getMimeType() {
            return mimeType;
        }

        public void setMimeType(String mimeType) {
            this.mimeType = mimeType;
        }

        public String getFilename() {
            return filename;
        }

        public void setFilename(String filename) {
            this.filename = filename;
        }

        public Long getSize() {
            return size;
        }

        public void setSize(Long size) {
            this.size = size;
        }

        public String getDigest() {
            return digest;
        }

        public void setDigest(String digest) {
            this.digest = digest;
        }

        public String getDigestAlgorithm() {
            return digestAlgorithm;
        }

        public void setDigestAlgorithm(String digestAlgorithm) {
            this.digestAlgorithm = digestAlgorithm;
        }

    }

}
