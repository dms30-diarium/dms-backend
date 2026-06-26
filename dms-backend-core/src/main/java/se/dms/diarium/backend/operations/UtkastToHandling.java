package se.dms.diarium.backend.operations;

import static se.dms.diarium.backend.constants.DMSConstants.PROP_DC_TITLE;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_HANDLING_UPPRATTADDATUM;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_HANDLING;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_UTKAST;

import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Objects;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.nuxeo.ecm.automation.OperationException;
import org.nuxeo.ecm.automation.core.annotations.Context;
import org.nuxeo.ecm.automation.core.annotations.Operation;
import org.nuxeo.ecm.automation.core.annotations.OperationMethod;
import org.nuxeo.ecm.core.api.Blob;
import org.nuxeo.ecm.core.api.CoreSession;
import org.nuxeo.ecm.core.api.DocumentModel;
import org.nuxeo.ecm.core.api.DocumentModelList;
import org.nuxeo.ecm.core.api.DocumentRef;
import org.nuxeo.ecm.core.api.blobholder.BlobHolder;
import org.nuxeo.ecm.core.api.blobholder.SimpleBlobHolder;
import org.nuxeo.ecm.core.convert.api.ConversionService;
import org.nuxeo.ecm.platform.mimetype.interfaces.MimetypeRegistry;
import org.nuxeo.runtime.api.Framework;

import se.dms.diarium.backend.blob.services.WatermarkService;
import se.dms.diarium.backend.constants.DMSConstants;

@Operation(id = UtkastToHandling.ID, category = DMSConstants.DMS_OPERATION_CATEGORY_HANDLING, label = UtkastToHandling.LABEL, description = UtkastToHandling.DESCRIPTION, aliases = {
        "Document.UtkastToHandling" })
public class UtkastToHandling {

    public static final String ID = DMSConstants.DMS_OPERATION_CATEGORY_HANDLING + ".UtkastToHandling";

    public static final String LABEL = "DMS Handling - Utkast To Handling";

    public static final String DESCRIPTION = "";

    private static final Log log = LogFactory.getLog(UtkastToHandling.class);

    @Context
    protected CoreSession session;

    protected DocumentModel handling;

    @OperationMethod
    public DocumentModel run(DocumentModel doc) throws OperationException {

        if (doc.getType().equals(TYPE_UTKAST)) {

            DocumentModel arende = session.getParentDocument(doc.getRef());

            // Create handling
            handling = session.createDocumentModel(arende.getPathAsString(), doc.getName(), TYPE_HANDLING);
            handling.setPropertyValue(PROP_DC_TITLE, doc.getTitle());
            handling.setProperties("handling", doc.getProperties("handling"));
            handling.setProperties("arbetsfloden", doc.getProperties("arbetsfloden"));
            handling.setPropertyValue(PROP_HANDLING_UPPRATTADDATUM, new Date());
            handling = session.createDocument(handling);

            // Move Fil & Variants
            DocumentModelList filDocuments = session.getChildren(doc.getRef());

            List<DocumentRef> refsToMove = filDocuments.stream().map(fil -> {
                try {
                    handleWatermark(fil, getWatermarkMessage());
                    return fil.getRef();
                } catch (Exception e) {
                    // log something
                    log.error("Could not add watermark to fil: " + fil.getTitle(), e);
                    return fil.getRef();
                }
            }).filter(Objects::nonNull).toList();
            session.move(refsToMove, handling.getRef());

            // Remove Utkast
            session.removeDocument(doc.getRef());

            return handling;
        }
        return doc;
    }

    private String getWatermarkMessage() {
        String message = "";
        message += handling.getPropertyValue(DMSConstants.PROP_HANDLING_ANSVARIGHANDLAGGARE);
        message += " - ";
        message += handling.getPropertyValue(DMSConstants.PROP_HANDLING_ARENDENUMMER);
        message += " - ";
        message += new SimpleDateFormat("MMMM dd yyyy").format(new Date());

        return message;
    }

    // TODO duplication of code with FilAndVariantCreated listener
    private DocumentModel handleWatermark(DocumentModel fil, String message) {

        DocumentModelList docList = fil.getCoreSession().getChildren(fil.getRef());
        docList.add(fil);

        for (DocumentModel doc : docList) {
            // convert to pdf if not already pdf
            BlobHolder bh = fil.getAdapter(BlobHolder.class);
            Blob blob = bh != null ? bh.getBlob() : null;

            if (blob == null) {
                continue;
            }
            ConversionService conversionService = Framework.getService(ConversionService.class);
            if (!MimetypeRegistry.PDF_MIMETYPE.equals(blob.getMimeType())) {
                bh = conversionService.convertToMimeType(MimetypeRegistry.PDF_MIMETYPE, new SimpleBlobHolder(blob),
                        Collections.emptyMap());
            }

            // create watermark
            blob = bh != null ? bh.getBlob() : null;
            if (blob != null) {
                WatermarkService watermarkService = Framework.getService(WatermarkService.class);
                blob = watermarkService.addWatermarkToBlob(blob, message, "sideBlack");
                // blob = WatermarkHelper.addWatermarkToBlob(blob, message, "bottomBlack");
            } else {
                log.warn("The file {} is not PDF convertible.");
            }

            // copy watermarked content in new metadata
            if (DMSConstants.TYPE_FIL.equals(doc.getType())) {
                doc.setProperty(DMSConstants.SCHEMA_FIL, DMSConstants.PROP_VATTENSTAMPEL, blob);
            } else if (DMSConstants.TYPE_VARIANT.equals(doc.getType())) {
                doc.setProperty(DMSConstants.SCHEMA_VARIANT, DMSConstants.PROP_VATTENSTAMPEL, blob);
            }
        }

        session.saveDocument(fil);

        return fil;
    }
}
