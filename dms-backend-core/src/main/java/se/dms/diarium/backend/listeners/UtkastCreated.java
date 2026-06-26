package se.dms.diarium.backend.listeners;

import static se.dms.diarium.backend.constants.DMSConstants.LF_STATE_ARENDE_BESLUTAT;
import static se.dms.diarium.backend.constants.DMSConstants.LF_STATE_ARENDE_UNDERHANDLAGGNING;
import static se.dms.diarium.backend.constants.DMSConstants.LF_TRANSITION_PREFIX;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_UTKAST;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.nuxeo.ecm.core.api.CoreSession;
import org.nuxeo.ecm.core.api.DocumentModel;
import org.nuxeo.ecm.core.event.Event;
import org.nuxeo.ecm.core.event.EventContext;
import org.nuxeo.ecm.core.event.EventListener;
import org.nuxeo.ecm.core.event.impl.DocumentEventContext;

public class UtkastCreated implements EventListener {
    public static final Log LOGGER = LogFactory.getLog(UtkastCreated.class);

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

        if (TYPE_UTKAST.equals(doc.getType())) {
            coreSession = ctx.getCoreSession();
            process(doc);
        }
    }

    private void process(DocumentModel doc) {
        // Get Parent arende
        DocumentModel arende = coreSession.getParentDocument(doc.getRef());
        if (arende != null && arende.getCurrentLifeCycleState().equals(LF_STATE_ARENDE_UNDERHANDLAGGNING)) {
            arende.followTransition(LF_TRANSITION_PREFIX + LF_STATE_ARENDE_BESLUTAT);
        }
    }

}
