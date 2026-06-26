package se.dms.diarium.backend.listeners;

import static se.dms.diarium.backend.constants.DMSConstants.LF_STATE_ARENDE_REGISTRERAT;
import static se.dms.diarium.backend.constants.DMSConstants.LF_STATE_ARENDE_UNDERFORDELNING;
import static se.dms.diarium.backend.constants.DMSConstants.LF_STATE_ARENDE_UNDERHANDLAGGNING;
import static se.dms.diarium.backend.constants.DMSConstants.LF_TRANSITION_PREFIX;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_ARENDE_ANSVARIGHANDLAGGARE;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_ARENDE_ANSVARIGORGANISATORISKENHET;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_ARENDE;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.nuxeo.ecm.core.api.CoreSession;
import org.nuxeo.ecm.core.api.DocumentModel;
import org.nuxeo.ecm.core.api.NuxeoException;
import org.nuxeo.ecm.core.event.Event;
import org.nuxeo.ecm.core.event.EventContext;
import org.nuxeo.ecm.core.event.EventListener;
import org.nuxeo.ecm.core.event.impl.DocumentEventContext;

public class ArendeCreatedListener implements EventListener {
    public static final Log LOGGER = LogFactory.getLog(ArendeCreatedListener.class);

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

        if (TYPE_ARENDE.equals(doc.getType())) {
            coreSession = ctx.getCoreSession();

            try {
                followTransitionIfArendeIsAssigned(doc);
            } catch (Exception e) {
                throw new NuxeoException(e);
            }
        }
    }

    private void followTransitionIfArendeIsAssigned(DocumentModel arende) {
        String ansvarig_organisatorisk_enhet = (String) arende.getPropertyValue(
                PROP_ARENDE_ANSVARIGORGANISATORISKENHET);
        String ansvarig_handlaggare = (String) arende.getPropertyValue(PROP_ARENDE_ANSVARIGHANDLAGGARE);

        if (ansvarig_organisatorisk_enhet != null && ansvarig_handlaggare == null) {
            if (arende.getCurrentLifeCycleState().equals(LF_STATE_ARENDE_REGISTRERAT)) {
                arende.followTransition(LF_TRANSITION_PREFIX + LF_STATE_ARENDE_UNDERFORDELNING);
                coreSession.saveDocument(arende);
            }
        } else if (ansvarig_handlaggare != null) {
            if (arende.getCurrentLifeCycleState().equals(LF_STATE_ARENDE_REGISTRERAT)
                    || arende.getCurrentLifeCycleState().equals(LF_STATE_ARENDE_UNDERFORDELNING)) {
                arende.followTransition(LF_TRANSITION_PREFIX + LF_STATE_ARENDE_UNDERHANDLAGGNING);
                coreSession.saveDocument(arende);
            }
        }
    }

}
