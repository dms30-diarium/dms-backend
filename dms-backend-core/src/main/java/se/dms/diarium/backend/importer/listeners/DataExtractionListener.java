package se.dms.diarium.backend.importer.listeners;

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

import se.dms.diarium.backend.constants.DMSConstants;
import se.dms.diarium.backend.importer.services.DataExtractionService;

public class DataExtractionListener implements PostCommitEventListener {
    private static final Log LOGGER = LogFactory.getLog(DataExtractionListener.class);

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

        if (!Arrays.asList(DMSConstants.TYPE_MAILMESSAGE, DMSConstants.TYPE_IMPORTFIL).contains(doc.getType())) {
            return;
        }

        if (doc.isVersion()) {
            return;
        }

        DataExtractionService dataExtractionService = Framework.getService(DataExtractionService.class);
        dataExtractionService.extractData(doc);
    }

}