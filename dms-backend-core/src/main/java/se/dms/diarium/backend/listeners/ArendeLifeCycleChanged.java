package se.dms.diarium.backend.listeners;

import static se.dms.diarium.backend.constants.DMSConstants.LF_STATE_ARENDE_ARKIVERAT;
import static se.dms.diarium.backend.constants.DMSConstants.LF_STATE_ARENDE_AVSLUTATAVHANDLAGGARE;
import static se.dms.diarium.backend.constants.DMSConstants.LF_STATE_ARENDE_AVSTALLT;
import static se.dms.diarium.backend.constants.DMSConstants.LF_STATE_ARENDE_BESLUTAT;
import static se.dms.diarium.backend.constants.DMSConstants.LF_STATE_ARENDE_EXPEDIERAT;
import static se.dms.diarium.backend.constants.DMSConstants.LF_STATE_ARENDE_GALLRAT;
import static se.dms.diarium.backend.constants.DMSConstants.LF_STATE_ARENDE_MAKULERAT;
import static se.dms.diarium.backend.constants.DMSConstants.LF_STATE_ARENDE_REGISTRERAT;
import static se.dms.diarium.backend.constants.DMSConstants.LF_STATE_ARENDE_STANGT;
import static se.dms.diarium.backend.constants.DMSConstants.LF_STATE_ARENDE_UNDERFORDELNING;
import static se.dms.diarium.backend.constants.DMSConstants.LF_STATE_ARENDE_UNDERHANDLAGGNING;
import static se.dms.diarium.backend.constants.DMSConstants.LF_SUPERSTATE_ARENDE_OPPET;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_ARENDE_ARENDESTATUS;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_ARENDE_ARENDETARKIVERATDATUM;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_ARENDE_ARENDETAVSLUTATDATUM;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_ARENDE_ARENDETGALLRATDATUM;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_ARENDE_ARENDETMAKULERATDATUM;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_ARENDE_ARENDETREGISTRERATDATUM;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_ARENDE_AVSTALLTDATUM;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_ARENDE_BEHORIGHETSSTATUS;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_ARENDE_BESLUTATDATUM;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_ARENDE_EXPEDIERATDATUM;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_ARENDE_HANDLAGGNINGSSTATUS;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_ARENDE_STANGTDATUM;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_ARENDE_UNDERFORDELNINGDATUM;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_ARENDE_UNDERHANDLAGGNINGDATUM;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_ARENDE;
import static se.dms.diarium.backend.constants.DMSConstants.VOC_HANDLAGGNINGSSTATUS_HANDLAGGNINGAVSLUTAD;
import static se.dms.diarium.backend.constants.DMSConstants.VOC_HANDLAGGNINGSSTATUS_HANDLAGGNINGEJPABORJAD;
import static se.dms.diarium.backend.constants.DMSConstants.VOC_HANDLAGGNINGSSTATUS_HANDLAGGNINGPAGAR;

import java.util.Calendar;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.nuxeo.ecm.core.api.CoreSession;
import org.nuxeo.ecm.core.api.DocumentModel;
import org.nuxeo.ecm.core.event.Event;
import org.nuxeo.ecm.core.event.EventContext;
import org.nuxeo.ecm.core.event.EventListener;
import org.nuxeo.ecm.core.event.impl.DocumentEventContext;

public class ArendeLifeCycleChanged implements EventListener {
    public static final Log LOGGER = LogFactory.getLog(ArendeLifeCycleChanged.class);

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
            process(doc);
        }
    }

    private void process(DocumentModel doc) {

        // Synchronize vocabulary with Lifecycle state
        doc.setPropertyValue(PROP_ARENDE_BEHORIGHETSSTATUS, doc.getCurrentLifeCycleState());

        switch (doc.getCurrentLifeCycleState()) {
        case LF_STATE_ARENDE_REGISTRERAT -> {
            // Non reachable out of the box
            doc.setPropertyValue(PROP_ARENDE_ARENDESTATUS, LF_STATE_ARENDE_REGISTRERAT);
            doc.setPropertyValue(PROP_ARENDE_HANDLAGGNINGSSTATUS, VOC_HANDLAGGNINGSSTATUS_HANDLAGGNINGEJPABORJAD);
            if (doc.getPropertyValue(PROP_ARENDE_ARENDETREGISTRERATDATUM) == null) {
                doc.setPropertyValue(PROP_ARENDE_ARENDETREGISTRERATDATUM, Calendar.getInstance());
            }
        }
        case LF_STATE_ARENDE_UNDERFORDELNING -> {
            doc.setPropertyValue(PROP_ARENDE_ARENDESTATUS, LF_SUPERSTATE_ARENDE_OPPET);
            doc.setPropertyValue(PROP_ARENDE_HANDLAGGNINGSSTATUS, VOC_HANDLAGGNINGSSTATUS_HANDLAGGNINGEJPABORJAD);
            if (doc.getPropertyValue(PROP_ARENDE_UNDERFORDELNINGDATUM) == null) {
                doc.setPropertyValue(PROP_ARENDE_UNDERFORDELNINGDATUM, Calendar.getInstance());
            }
        }
        case LF_STATE_ARENDE_UNDERHANDLAGGNING -> {
            doc.setPropertyValue(PROP_ARENDE_ARENDESTATUS, LF_SUPERSTATE_ARENDE_OPPET);
            doc.setPropertyValue(PROP_ARENDE_HANDLAGGNINGSSTATUS, VOC_HANDLAGGNINGSSTATUS_HANDLAGGNINGPAGAR);
            if (doc.getPropertyValue(PROP_ARENDE_UNDERHANDLAGGNINGDATUM) == null) {
                doc.setPropertyValue(PROP_ARENDE_UNDERHANDLAGGNINGDATUM, Calendar.getInstance());
            }
        }
        case LF_STATE_ARENDE_BESLUTAT -> {
            doc.setPropertyValue(PROP_ARENDE_ARENDESTATUS, LF_SUPERSTATE_ARENDE_OPPET);
            doc.setPropertyValue(PROP_ARENDE_HANDLAGGNINGSSTATUS, VOC_HANDLAGGNINGSSTATUS_HANDLAGGNINGPAGAR);
            if (doc.getPropertyValue(PROP_ARENDE_BESLUTATDATUM) == null) {
                doc.setPropertyValue(PROP_ARENDE_BESLUTATDATUM, Calendar.getInstance());
            }
        }
        case LF_STATE_ARENDE_EXPEDIERAT -> {
            doc.setPropertyValue(PROP_ARENDE_ARENDESTATUS, LF_SUPERSTATE_ARENDE_OPPET);
            doc.setPropertyValue(PROP_ARENDE_HANDLAGGNINGSSTATUS, VOC_HANDLAGGNINGSSTATUS_HANDLAGGNINGPAGAR);
            if (doc.getPropertyValue(PROP_ARENDE_EXPEDIERATDATUM) == null) {
                doc.setPropertyValue(PROP_ARENDE_EXPEDIERATDATUM, Calendar.getInstance());
            }
        }
        case LF_STATE_ARENDE_AVSLUTATAVHANDLAGGARE -> {
            doc.setPropertyValue(PROP_ARENDE_ARENDESTATUS, LF_SUPERSTATE_ARENDE_OPPET);
            doc.setPropertyValue(PROP_ARENDE_HANDLAGGNINGSSTATUS, VOC_HANDLAGGNINGSSTATUS_HANDLAGGNINGAVSLUTAD);
            // TODO : Add avslutatAvHandlaggareDatum into the Arende schema ?
            if (doc.getPropertyValue(PROP_ARENDE_ARENDETAVSLUTATDATUM) == null) {
                doc.setPropertyValue(PROP_ARENDE_ARENDETAVSLUTATDATUM, Calendar.getInstance());
            }
        }
        case LF_STATE_ARENDE_STANGT -> {
            doc.setPropertyValue(PROP_ARENDE_ARENDESTATUS, LF_STATE_ARENDE_STANGT);
            doc.setPropertyValue(PROP_ARENDE_HANDLAGGNINGSSTATUS, VOC_HANDLAGGNINGSSTATUS_HANDLAGGNINGAVSLUTAD);
            if (doc.getPropertyValue(PROP_ARENDE_STANGTDATUM) == null) {
                doc.setPropertyValue(PROP_ARENDE_STANGTDATUM, Calendar.getInstance());
            }
        }
        case LF_STATE_ARENDE_GALLRAT -> {
            doc.setPropertyValue(PROP_ARENDE_ARENDESTATUS, LF_STATE_ARENDE_GALLRAT);
            doc.setPropertyValue(PROP_ARENDE_HANDLAGGNINGSSTATUS, VOC_HANDLAGGNINGSSTATUS_HANDLAGGNINGAVSLUTAD);
            // TODO : Add gallratDatum into the Arende schema ?
            if (doc.getPropertyValue(PROP_ARENDE_ARENDETGALLRATDATUM) == null) {
                doc.setPropertyValue(PROP_ARENDE_ARENDETGALLRATDATUM, Calendar.getInstance());
            }
        }
        case LF_STATE_ARENDE_AVSTALLT -> {
            doc.setPropertyValue(PROP_ARENDE_ARENDESTATUS, LF_STATE_ARENDE_AVSTALLT);
            doc.setPropertyValue(PROP_ARENDE_HANDLAGGNINGSSTATUS, VOC_HANDLAGGNINGSSTATUS_HANDLAGGNINGAVSLUTAD);
            if (doc.getPropertyValue(PROP_ARENDE_AVSTALLTDATUM) == null) {
                doc.setPropertyValue(PROP_ARENDE_AVSTALLTDATUM, Calendar.getInstance());
            }
        }
        case LF_STATE_ARENDE_MAKULERAT -> {
            doc.setPropertyValue(PROP_ARENDE_ARENDESTATUS, LF_STATE_ARENDE_MAKULERAT);
            doc.setPropertyValue(PROP_ARENDE_HANDLAGGNINGSSTATUS, VOC_HANDLAGGNINGSSTATUS_HANDLAGGNINGAVSLUTAD);
            if (doc.getPropertyValue(PROP_ARENDE_ARENDETMAKULERATDATUM) == null) {
                doc.setPropertyValue(PROP_ARENDE_ARENDETMAKULERATDATUM, Calendar.getInstance());
            }
        }
        case LF_STATE_ARENDE_ARKIVERAT -> {
            doc.setPropertyValue(PROP_ARENDE_ARENDESTATUS, LF_STATE_ARENDE_ARKIVERAT);
            doc.setPropertyValue(PROP_ARENDE_HANDLAGGNINGSSTATUS, VOC_HANDLAGGNINGSSTATUS_HANDLAGGNINGAVSLUTAD);
            if (doc.getPropertyValue(PROP_ARENDE_ARENDETARKIVERATDATUM) == null) {
                doc.setPropertyValue(PROP_ARENDE_ARENDETARKIVERATDATUM, Calendar.getInstance());
            }
        }
        default -> {
            // WARN ?
        }
        }
    }
}
