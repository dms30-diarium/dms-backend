package se.dms.diarium.backend.listeners;

import static se.dms.diarium.backend.constants.DMSConstants.LF_STATE_HANDLING_ARKIVERAD;
import static se.dms.diarium.backend.constants.DMSConstants.LF_STATE_HANDLING_AVSTALLD;
import static se.dms.diarium.backend.constants.DMSConstants.LF_STATE_HANDLING_DIARIEFORD;
import static se.dms.diarium.backend.constants.DMSConstants.LF_STATE_HANDLING_GALLRAD;
import static se.dms.diarium.backend.constants.DMSConstants.LF_STATE_HANDLING_MAKULERAD;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_HANDLING_ARKIVERADDATUM;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_HANDLING_AVSTALLDATUM;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_HANDLING_GALLRADDATUM;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_HANDLING_HANDLINGSSTATUS;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_HANDLING_MAKULERADDATUM;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_HANDLING;

import java.util.Calendar;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.nuxeo.ecm.core.api.CoreSession;
import org.nuxeo.ecm.core.api.DocumentModel;
import org.nuxeo.ecm.core.event.Event;
import org.nuxeo.ecm.core.event.EventContext;
import org.nuxeo.ecm.core.event.EventListener;
import org.nuxeo.ecm.core.event.impl.DocumentEventContext;

public class HandlingLifeCycleChanged implements EventListener {
    public static final Log LOGGER = LogFactory.getLog(HandlingLifeCycleChanged.class);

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

        if (TYPE_HANDLING.equals(doc.getType())) {
            coreSession = ctx.getCoreSession();
            process(doc);
        }
    }

    private void process(DocumentModel doc) {

        switch (doc.getCurrentLifeCycleState()) {
        case LF_STATE_HANDLING_DIARIEFORD -> {
            doc.setPropertyValue(PROP_HANDLING_HANDLINGSSTATUS, LF_STATE_HANDLING_DIARIEFORD);
            // In fact, using dc;created
        }
        case LF_STATE_HANDLING_ARKIVERAD -> {
            doc.setPropertyValue(PROP_HANDLING_HANDLINGSSTATUS, LF_STATE_HANDLING_ARKIVERAD);
            if (doc.getPropertyValue(PROP_HANDLING_ARKIVERADDATUM) == null) {
                doc.setPropertyValue(PROP_HANDLING_ARKIVERADDATUM, Calendar.getInstance());
            }
        }
        case LF_STATE_HANDLING_GALLRAD -> {
            doc.setPropertyValue(PROP_HANDLING_HANDLINGSSTATUS, LF_STATE_HANDLING_GALLRAD);
            if (doc.getPropertyValue(PROP_HANDLING_GALLRADDATUM) == null) {
                doc.setPropertyValue(PROP_HANDLING_GALLRADDATUM, Calendar.getInstance());
            }
        }
        case LF_STATE_HANDLING_AVSTALLD -> {
            doc.setPropertyValue(PROP_HANDLING_HANDLINGSSTATUS, LF_STATE_HANDLING_AVSTALLD);
            if (doc.getPropertyValue(PROP_HANDLING_AVSTALLDATUM) == null) {
                doc.setPropertyValue(PROP_HANDLING_AVSTALLDATUM, Calendar.getInstance());
            }
        }
        case LF_STATE_HANDLING_MAKULERAD -> {
            doc.setPropertyValue(PROP_HANDLING_HANDLINGSSTATUS, LF_STATE_HANDLING_MAKULERAD);
            if (doc.getPropertyValue(PROP_HANDLING_MAKULERADDATUM) == null) {
                doc.setPropertyValue(PROP_HANDLING_MAKULERADDATUM, Calendar.getInstance());
            }
        }
        default -> {
            // WARN ?
        }
        }
    }
}
