package se.dms.diarium.backend.blob.services;

import static se.dms.diarium.backend.constants.DMSConstants.PROP_FILE_CONTENT;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_ARENDE;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_HANDLING;
import static org.nuxeo.ecm.platform.mimetype.interfaces.MimetypeRegistry.PDF_EXTENSION;
import static org.nuxeo.ecm.platform.mimetype.interfaces.MimetypeRegistry.PDF_MIMETYPE;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.pdfbox.multipdf.PDFMergerUtility;
import org.nuxeo.ecm.core.api.Blob;
import org.nuxeo.ecm.core.api.Blobs;
import org.nuxeo.ecm.core.api.CoreSession;
import org.nuxeo.ecm.core.api.DocumentModel;
import org.nuxeo.ecm.core.api.DocumentModelList;
import org.nuxeo.ecm.core.api.IdRef;
import org.nuxeo.ecm.core.api.blobholder.SimpleBlobHolder;
import org.nuxeo.ecm.core.convert.api.ConversionService;
import org.nuxeo.ecm.core.utils.BlobUtils;
import org.nuxeo.runtime.api.Framework;
import org.nuxeo.runtime.model.DefaultComponent;

import se.dms.diarium.backend.constants.DMSConstants;

public class BlobService extends DefaultComponent {
    private static final Logger log = LogManager.getLogger(BlobService.class);

    public List<Blob> getBlobs(CoreSession session, DocumentModel doc, List<String> files) {
        if (doc.getType().equals(TYPE_HANDLING) && !isConfidential(doc)) {
            return getHandlingFiles(session, doc);
        } else if (doc.getType().equals(TYPE_ARENDE) && files != null && !files.isEmpty()) {
            Map<String, List<String>> sortedIds = sortIdsByHandling(session, files);

            List<Blob> blobs = new ArrayList<>();
            sortedIds.forEach((handlingId, filerIds) -> {
                DocumentModel handling = session.getDocument(new IdRef(handlingId));
                if (!isConfidential(handling) && filerIds.isEmpty()) {
                    blobs.addAll(getHandlingFiles(session, handling));
                } else {
                    List<Blob> mergeablePDF = new ArrayList<>();
                    List<Blob> notMergeableBlobs = new ArrayList<>();

                    filerIds.stream()
                            .map(IdRef::new)
                            .map(session::getDocument)
                            .map(file -> (Blob) file.getPropertyValue(PROP_FILE_CONTENT))
                            .forEach(blob -> {
                                Blob pdf = convertToPDF(blob);
                                if (pdf != null) {
                                    mergeablePDF.add(pdf);
                                } else {
                                    blob.setFilename(handling.getTitle() + "_fil_" + (notMergeableBlobs.size() + 1));
                                    notMergeableBlobs.add(blob);
                                }
                            });

                    blobs.add(merge(mergeablePDF, handling.getTitle()));
                    blobs.addAll(notMergeableBlobs);
                }
            });
            return blobs;
        }

        return Collections.emptyList();
    }

    public boolean isConfidential(DocumentModel handling) {
        String sekretess = (String) handling.getPropertyValue(DMSConstants.PROP_HANDLING_SEKRETESS);
        return sekretess != null
                && List.of(DMSConstants.VOC_SEKRETESS_SVAG, DMSConstants.VOC_SEKRETESS_STARK).contains(sekretess);
    }

    public Map<String, List<String>> sortIdsByHandling(CoreSession session, List<String> files) {
        Map<String, List<String>> sortedIds = new HashMap<>();

        files.forEach(docId -> {
            DocumentModel doc = session.getDocument(new IdRef(docId));
            if (doc.getType().equals(DMSConstants.TYPE_HANDLING)) {
                if (!sortedIds.keySet().contains(docId)) {
                    sortedIds.put(docId, new ArrayList<>());
                }
            } else if (doc.getType().equals(DMSConstants.TYPE_FIL)) {
                DocumentModel handling = session.getParentDocument(doc.getRef());
                if (!sortedIds.keySet().contains(handling.getId())) {
                    List<String> filer = new ArrayList<>();
                    filer.add(docId);
                    sortedIds.put(handling.getId(), filer);
                } else {
                    sortedIds.get(handling.getId()).add(docId);
                }
            }
        });

        return sortedIds;
    }

    public List<Blob> getHandlingFiles(CoreSession session, DocumentModel handling) {
        DocumentModelList files = session.query(
                String.format("SELECT * FROM Document WHERE ecm:ancestorId = '%s'", handling.getId()));

        List<Blob> mergeablePDF = new ArrayList<>();
        List<Blob> notMergeableBlobs = new ArrayList<>();

        files.stream().map(file -> (Blob) file.getPropertyValue(PROP_FILE_CONTENT)).forEach(blob -> {
            Blob pdf = convertToPDF(blob);
            if (pdf != null) {
                mergeablePDF.add(pdf);
            } else {
                notMergeableBlobs.add(blob);
            }
        });

        List<Blob> result = new ArrayList<>();
        result.add(merge(mergeablePDF, handling.getTitle()));
        result.addAll(notMergeableBlobs);
        return result;
    }

    public Blob convertToPDF(Blob blob) {
        try {
            ConversionService conversionService = Framework.getService(ConversionService.class);
            return conversionService.convertToMimeType(PDF_MIMETYPE, new SimpleBlobHolder(blob), Collections.emptyMap())
                                    .getBlob();
        } catch (Exception e) {
            log.error("Can't convert blob to PDF : " + blob.getFilename(), e);
        }
        return null;
    }

    public Blob merge(List<Blob> blobs, String filename) {
        try {
            PDFMergerUtility ut = new PDFMergerUtility();

            for (Blob blob : blobs) {
                ut.addSource(blob.getStream());
            }

            File tempFile = Framework.createTempFile(filename, PDF_EXTENSION);

            ut.setDestinationFileName(tempFile.getAbsolutePath());
            ut.mergeDocuments();

            Blob blob = Blobs.createBlob(tempFile);
            Framework.trackFile(tempFile, blob);
            blob.setFilename(filename + PDF_EXTENSION);
            blob.setMimeType(PDF_MIMETYPE);
            return blob;
        } catch (Exception e) {
            log.error("Can't merge PDF", e);
        }
        return null;
    }

    public Blob zip(List<Blob> blobs, String filename) throws IOException {
        return BlobUtils.zip(blobs, filename);
    }
}