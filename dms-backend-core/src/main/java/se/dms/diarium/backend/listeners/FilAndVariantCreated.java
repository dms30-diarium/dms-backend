package se.dms.diarium.backend.listeners;

import static se.dms.diarium.backend.constants.DMSConstants.PROP_VATTENSTAMPEL;
import static se.dms.diarium.backend.constants.DMSConstants.SCHEMA_FIL;
import static se.dms.diarium.backend.constants.DMSConstants.SCHEMA_VARIANT;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_FIL;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_UTKAST;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_VARIANT;
import static org.nuxeo.ecm.platform.mimetype.interfaces.MimetypeRegistry.PDF_MIMETYPE;

import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Date;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.nuxeo.ecm.core.api.Blob;
import org.nuxeo.ecm.core.api.CoreSession;
import org.nuxeo.ecm.core.api.DocumentModel;
import org.nuxeo.ecm.core.api.blobholder.BlobHolder;
import org.nuxeo.ecm.core.api.blobholder.SimpleBlobHolder;
import org.nuxeo.ecm.core.convert.api.ConversionService;
import org.nuxeo.ecm.core.event.Event;
import org.nuxeo.ecm.core.event.EventContext;
import org.nuxeo.ecm.core.event.EventListener;
import org.nuxeo.ecm.core.event.impl.DocumentEventContext;
import org.nuxeo.runtime.api.Framework;

import se.dms.diarium.backend.blob.services.WatermarkService;

public class FilAndVariantCreated implements EventListener {
    public static final Log LOGGER = LogFactory.getLog(FilAndVariantCreated.class);

    public CoreSession coreSession;

    @Override
    public void handleEvent(Event event) {
        EventContext ctx = event.getContext();
        if (!(ctx instanceof DocumentEventContext)) {
            return;
        }
        DocumentModel doc = ((DocumentEventContext) ctx).getSourceDocument();
        if (doc == null || doc.isVersion()) {
            return;
        }

        if (TYPE_FIL.equals(doc.getType()) || TYPE_VARIANT.equals(doc.getType())) {
            coreSession = ctx.getCoreSession();
            process(doc);
        }
    }

    // TODO duplication of code with UtkastToHandling Operation
    private void process(DocumentModel doc) {

        // check if parent is of type utkast
        if (!isUtkast(doc)) {
            return;
        }

        // convert to pdf if not already pdf
        BlobHolder bh = doc.getAdapter(BlobHolder.class);
        Blob blob = bh != null ? bh.getBlob() : null;

        if (blob == null) {
            return;
        }
        ConversionService conversionService = Framework.getService(ConversionService.class);
        if (!PDF_MIMETYPE.equals(blob.getMimeType())) {
            bh = conversionService.convertToMimeType(PDF_MIMETYPE, new SimpleBlobHolder(blob), Collections.emptyMap());
        }

        // create watermark
        blob = bh != null ? bh.getBlob() : null;
        if (blob != null) {
            WatermarkService watermarkService = Framework.getService(WatermarkService.class);
            blob = watermarkService.addWatermarkToBlob(blob,
                    "UTKAST: " + new SimpleDateFormat("MMMM dd yyyy").format(new Date()), "middleRed");
            // blob = WatermarkHelper.addWatermarkToBlob(blob, "UTKAST: " + new SimpleDateFormat("MMMM dd
            // yyyy").format(new Date()), "middleRed");
        } else {
            LOGGER.warn("The file {} is not PDF convertible.");
        }

        // copy watermarked content in new metadata
        if (TYPE_FIL.equals(doc.getType())) {
            doc.setProperty(SCHEMA_FIL, PROP_VATTENSTAMPEL, blob);
        } else if (TYPE_VARIANT.equals(doc.getType())) {
            doc.setProperty(SCHEMA_VARIANT, PROP_VATTENSTAMPEL, blob);
        }

        coreSession.saveDocument(doc);
    }

    private boolean isUtkast(DocumentModel doc) {
        DocumentModel parentHandling = coreSession.getParentDocument(doc.getRef());

        // for the variant type we check if the parent is fil, then check the fil parent
        if (TYPE_FIL.equals(parentHandling.getType())) {
            parentHandling = coreSession.getParentDocument(parentHandling.getRef());
        }

        return TYPE_UTKAST.equals(parentHandling.getType());
    }

}
