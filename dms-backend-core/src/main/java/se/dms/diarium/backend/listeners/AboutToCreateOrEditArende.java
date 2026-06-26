package se.dms.diarium.backend.listeners;

import static se.dms.diarium.backend.constants.DMSConstants.LF_STATE_ARENDE_REGISTRERAT;
import static se.dms.diarium.backend.constants.DMSConstants.LF_STATE_ARENDE_UNDERFORDELNING;
import static se.dms.diarium.backend.constants.DMSConstants.LF_STATE_ARENDE_UNDERHANDLAGGNING;
import static se.dms.diarium.backend.constants.DMSConstants.LF_TRANSITION_PREFIX;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_ARENDE_ANSVARIGHANDLAGGARE;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_ARENDE_ANSVARIGORGANISATORISKENHET;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_ARENDE_ARENDEMENING;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_ARENDE_ARENDENUMMER;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_ARENDE_ARENDESTATUS;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_ARENDE_ARENDETREGISTRERATDATUM;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_ARENDE_ARENDETYP;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_ARENDE_BEVARASGALLRAS;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_ARENDE_GALLRINGSFORESKRIFT;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_ARENDE_HANDLAGGNINGSSTATUS;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_ARENDE_LAGRUMSBESKRIVNING;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_ARENDE_SEKRETESS;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_AR_AR;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_CHECKLISTA_CHECKLISTEPUNKT;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_DC_TITLE;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_DIARIUM_ARENDELOPNUMMERLANGD;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_DIARIUM_PREFIX;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_DIARIUM_SUFFIX;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_KLASS_BEVARASGALLRAS;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_KLASS_CHECKLISTA;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_KLASS_GALLRINGSFORESKRIFT;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_AR;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_ARENDE;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_DIARIUM;
import static se.dms.diarium.backend.constants.DMSConstants.VOC_HANDLAGGNINGSSTATUS_HANDLAGGNINGEJPABORJAD;
import static se.dms.diarium.backend.constants.DMSConstants.VOC_SEKRETESS_STARK;
import static se.dms.diarium.backend.constants.DMSConstants.VOC_SEKRETESS_SVAG;
import static org.nuxeo.ecm.core.api.event.DocumentEventTypes.ABOUT_TO_CREATE;
import static org.nuxeo.ecm.core.api.event.DocumentEventTypes.BEFORE_DOC_UPDATE;

import java.util.Calendar;
import java.util.List;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.nuxeo.ecm.core.api.CoreSession;
import org.nuxeo.ecm.core.api.DocumentModel;
import org.nuxeo.ecm.core.api.IdRef;
import org.nuxeo.ecm.core.api.NuxeoException;
import org.nuxeo.ecm.core.api.RecoverableClientException;
import org.nuxeo.ecm.core.event.Event;
import org.nuxeo.ecm.core.event.EventContext;
import org.nuxeo.ecm.core.event.EventListener;
import org.nuxeo.ecm.core.event.impl.DocumentEventContext;
import org.nuxeo.runtime.api.Framework;

import se.dms.diarium.backend.sequencer.services.SequencerService;

public class AboutToCreateOrEditArende implements EventListener {
    public static final Log LOGGER = LogFactory.getLog(AboutToCreateOrEditArende.class);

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
                if (event.getName().equals(ABOUT_TO_CREATE)) {
                    processCreation(doc);
                } else if (event.getName().equals(BEFORE_DOC_UPDATE)) {
                    processEdition(doc, (DocumentModel) ctx.getProperties().get("previousDocumentModel"));
                }
            } catch (Exception e) {
                event.markBubbleException();
                event.markRollBack();
                throw new RecoverableClientException(e.getMessage(), e.getMessage(), null);
            }
        }
    }

    private void processCreation(DocumentModel doc) throws Exception {
        String arendenummer = getArendenummer(doc);
        doc.setPropertyValue(PROP_ARENDE_ARENDENUMMER, arendenummer);

        computeTitle(doc);

        doc.setPropertyValue(PROP_ARENDE_ARENDETREGISTRERATDATUM, Calendar.getInstance());
        doc.setPropertyValue(PROP_ARENDE_ARENDESTATUS, LF_STATE_ARENDE_REGISTRERAT);
        doc.setPropertyValue(PROP_ARENDE_HANDLAGGNINGSSTATUS, VOC_HANDLAGGNINGSSTATUS_HANDLAGGNINGEJPABORJAD);

        updateInheritedMetadataFromKlass(doc);
        validateLagrum(doc);
    }

    private void processEdition(DocumentModel doc, DocumentModel previousDoc) throws Exception {
        computeTitle(doc);
        validateLagrum(doc);

        if (previousDoc.getPropertyValue(PROP_ARENDE_ARENDETYP) == null
                || !doc.getPropertyValue(PROP_ARENDE_ARENDETYP)
                       .equals(previousDoc.getPropertyValue(PROP_ARENDE_ARENDETYP))) {
            updateInheritedMetadataFromKlass(doc);
        }
        followTransitionIfArendeIsAssigned(doc);
    }

    private void validateLagrum(DocumentModel doc) {
        String sekretess = (String) doc.getPropertyValue(PROP_ARENDE_SEKRETESS);
        String[] lagrumsbeskrivning = (String[]) doc.getPropertyValue(PROP_ARENDE_LAGRUMSBESKRIVNING);
        if (sekretess != null && (sekretess.equals(VOC_SEKRETESS_SVAG) || sekretess.equals(VOC_SEKRETESS_STARK))
                && (lagrumsbeskrivning == null || lagrumsbeskrivning.length == 0)) {
            throw new NuxeoException("lagrumsbeskrivning krävs för denna sekretessnivå");
        }
    }

    private void computeTitle(DocumentModel doc) {
        String arendenummer = (String) doc.getPropertyValue(PROP_ARENDE_ARENDENUMMER);
        String title = arendenummer + " " + doc.getPropertyValue(PROP_ARENDE_ARENDEMENING);
        doc.setPropertyValue(PROP_DC_TITLE, title);
    }

    private void updateInheritedMetadataFromKlass(DocumentModel doc) {
        String arendetypId = (String) doc.getPropertyValue(PROP_ARENDE_ARENDETYP);

        if (arendetypId != null) {
            DocumentModel arendetyp = coreSession.getDocument(new IdRef(arendetypId));

            if (arendetyp != null) {
                doc.setPropertyValue(PROP_ARENDE_BEVARASGALLRAS, arendetyp.getPropertyValue(PROP_KLASS_BEVARASGALLRAS));
                doc.setPropertyValue(PROP_ARENDE_GALLRINGSFORESKRIFT,
                        arendetyp.getPropertyValue(PROP_KLASS_GALLRINGSFORESKRIFT));
                copyChecklista(doc, arendetyp);
            }
        }
    }

    private void copyChecklista(DocumentModel doc, DocumentModel arendetyp) {
        // Get Checklista
        String checklistaId = (String) arendetyp.getPropertyValue(PROP_KLASS_CHECKLISTA);

        if (checklistaId != null && coreSession.exists(new IdRef(checklistaId))) {
            DocumentModel checklista = coreSession.getDocument(new IdRef(checklistaId));

            doc.setPropertyValue(PROP_CHECKLISTA_CHECKLISTEPUNKT,
                    checklista.getPropertyValue(PROP_CHECKLISTA_CHECKLISTEPUNKT));
        }
    }

    private void followTransitionIfArendeIsAssigned(DocumentModel arende) {
        String ansvarig_organisatorisk_enhet = (String) arende.getPropertyValue(
                PROP_ARENDE_ANSVARIGORGANISATORISKENHET);
        String ansvarig_handlaggare = (String) arende.getPropertyValue(PROP_ARENDE_ANSVARIGHANDLAGGARE);

        if (ansvarig_organisatorisk_enhet != null && ansvarig_handlaggare == null) {
            if (arende.getCurrentLifeCycleState().equals(LF_STATE_ARENDE_REGISTRERAT)) {
                arende.followTransition(LF_TRANSITION_PREFIX + LF_STATE_ARENDE_UNDERFORDELNING);
            }
        } else if (ansvarig_handlaggare != null) {
            if (arende.getCurrentLifeCycleState().equals(LF_STATE_ARENDE_REGISTRERAT)
                    || arende.getCurrentLifeCycleState().equals(LF_STATE_ARENDE_UNDERFORDELNING)) {
                arende.followTransition(LF_TRANSITION_PREFIX + LF_STATE_ARENDE_UNDERHANDLAGGNING);
            }
        }
    }

    private String getArendenummer(DocumentModel arende) {
        // Get Diarium
        List<DocumentModel> ancestors = coreSession.getParentDocuments(arende.getParentRef());
        DocumentModel diarium = ancestors.stream()
                                         .filter(doc -> doc.getType().equals(TYPE_DIARIUM))
                                         .findFirst()
                                         .orElse(null);

        DocumentModel ar = ancestors.stream().filter(doc -> doc.getType().equals(TYPE_AR)).findFirst().orElse(null);

        if (diarium == null || ar == null) {
            throw new NuxeoException("Couldn't generate arendenummer : Diarium not found");
        }

        String prefix = (String) diarium.getPropertyValue(PROP_DIARIUM_PREFIX);
        String suffix = (String) diarium.getPropertyValue(PROP_DIARIUM_SUFFIX);
        long lopnummerlangd = (long) diarium.getPropertyValue(PROP_DIARIUM_ARENDELOPNUMMERLANGD);
        String year = ar.getPropertyValue(PROP_AR_AR).toString();

        // long nextId = NummerGenerationHelper.getNextId("arende-nummergen", String.format("arendenummer_%s_%s_%s_%s",
        // ar.getId(), year, prefix, suffix));
        SequencerService service = Framework.getService(SequencerService.class);
        long nextId = service.getNextId("arende-nummergen",
                String.format("arendenummer_%s_%s_%s_%s", ar.getId(), year, prefix, suffix));

        return new StringBuilder().append(prefix)
                                  .append(year)
                                  .append("-")
                                  .append(String.format("%0" + lopnummerlangd + "d", nextId))
                                  .append(suffix)
                                  .toString();
    }
}
