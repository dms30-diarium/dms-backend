package se.dms.diarium.backend.export.zip.listeners;

import static se.dms.diarium.backend.constants.DMSConstants.TYPE_EXPORT;

import java.io.IOException;
import java.util.Arrays;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.nuxeo.ecm.core.api.DocumentModel;
import org.nuxeo.ecm.core.event.Event;
import org.nuxeo.ecm.core.event.EventBundle;
import org.nuxeo.ecm.core.event.EventContext;
import org.nuxeo.ecm.core.event.PostCommitEventListener;
import org.nuxeo.ecm.core.event.impl.DocumentEventContext;
import org.nuxeo.runtime.api.Framework;

import se.dms.diarium.backend.export.zip.services.ZipExportService;

public class ZipExportListener implements PostCommitEventListener {
    private static final Log LOGGER = LogFactory.getLog(ZipExportListener.class);

    @Override
    public void handleEvent(EventBundle events) {
        events.forEach(this::handleEvent);
    }

    protected void handleEvent(Event event) {
        EventContext ctx = event.getContext();
        if (!(ctx instanceof DocumentEventContext)) {
            return;
        }
        DocumentEventContext docCtx = (DocumentEventContext) ctx;
        DocumentModel doc = docCtx.getSourceDocument();

        if (!Arrays.asList(TYPE_EXPORT).contains(doc.getType())) {
            return;
        }

        if (doc.isVersion()) {
            return;
        }

        ZipExportService exportService = Framework.getService(ZipExportService.class);
        try {
            exportService.runZipExport(doc.getCoreSession(), doc.getId());
        } catch (IOException e) {
            LOGGER.error("Error exporting zip from document " + doc.getId(), e);
        }
    }

}