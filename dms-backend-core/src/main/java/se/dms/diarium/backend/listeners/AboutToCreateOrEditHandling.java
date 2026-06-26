package se.dms.diarium.backend.listeners;

import static se.dms.diarium.backend.constants.DMSConstants.PROP_DC_TITLE;
import static org.nuxeo.ecm.core.api.event.DocumentEventTypes.ABOUT_TO_CREATE;
import static org.nuxeo.ecm.core.api.event.DocumentEventTypes.BEFORE_DOC_UPDATE;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.nuxeo.ecm.core.api.CoreSession;
import org.nuxeo.ecm.core.api.DocumentModel;
import org.nuxeo.ecm.core.api.NuxeoException;
import org.nuxeo.ecm.core.api.RecoverableClientException;
import org.nuxeo.ecm.core.event.Event;
import org.nuxeo.ecm.core.event.EventContext;
import org.nuxeo.ecm.core.event.EventListener;
import org.nuxeo.ecm.core.event.impl.DocumentEventContext;
import org.nuxeo.runtime.api.Framework;

import se.dms.diarium.backend.constants.DMSConstants;
import se.dms.diarium.backend.sequencer.services.SequencerService;

public class AboutToCreateOrEditHandling implements EventListener {
    public static final Log LOGGER = LogFactory.getLog(AboutToCreateOrEditHandling.class);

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

        if (DMSConstants.TYPE_HANDLING.equals(doc.getType())) {
            coreSession = ctx.getCoreSession();

            try {
                if (event.getName().equals(ABOUT_TO_CREATE)) {
                    processCreation(doc);
                } else if (event.getName().equals(BEFORE_DOC_UPDATE)) {
                    processEdition(doc);
                }
            } catch (Exception e) {
                event.markBubbleException();
                event.markRollBack();
                throw new RecoverableClientException(e.getMessage(), e.getMessage(), null);
            }
        }
    }

    private void processCreation(DocumentModel doc) {
        String handlingsnummer = getHandlingsnummer(doc);
        doc.setPropertyValue(DMSConstants.PROP_HANDLING_HANDLINGSNUMMER, handlingsnummer);
        computeTitle(doc);
        validateLagrum(doc);
        updateArendeSekretess(doc);
    }

    private void processEdition(DocumentModel doc) {
        computeTitle(doc);
        validateLagrum(doc);
        updateArendeSekretess(doc);
    }

    private void computeTitle(DocumentModel doc) {
        String handlingsnummer = (String) doc.getPropertyValue(DMSConstants.PROP_HANDLING_HANDLINGSNUMMER);
        String title = handlingsnummer + " " + doc.getPropertyValue(DMSConstants.PROP_HANDLING_HANDLINGSNAMN);
        doc.setPropertyValue(PROP_DC_TITLE, title);
    }

    private String getHandlingsnummer(DocumentModel handling) {
        // Get parent Arendenummer
        DocumentModel arende = coreSession.getDocument(handling.getParentRef());
        String arendenummer = (String) arende.getPropertyValue(DMSConstants.PROP_ARENDE_ARENDENUMMER);
        handling.setPropertyValue(DMSConstants.PROP_HANDLING_ARENDENUMMER, arendenummer);

        DocumentModel diarium = coreSession.getParentDocuments(arende.getRef())
                                           .stream()
                                           .filter(doc -> doc.getType().equals(DMSConstants.TYPE_DIARIUM))
                                           .findFirst()
                                           .orElse(null);

        long handlingslopnummerlangd = 3L;
        if (diarium != null) {
            handlingslopnummerlangd = (long) diarium.getPropertyValue(DMSConstants.PROP_DIARIUM_HANDLINGLOPNUMMERLANGD);
        }

        // long nextId = NummerGenerationHelper.getNextId("handling-nummergen", arendenummer);
        SequencerService service = Framework.getService(SequencerService.class);
        long nextId = service.getNextId("handling-nummergen", arendenummer);

        return new StringBuilder().append(arendenummer)
                                  .append("-")
                                  .append(String.format("%0" + handlingslopnummerlangd + "d", nextId))
                                  .toString();
    }

    private void validateLagrum(DocumentModel doc) {
        String sekretess = (String) doc.getPropertyValue(DMSConstants.PROP_HANDLING_SEKRETESS);
        String lagrumsbeskrivning = (String) doc.getPropertyValue(DMSConstants.PROP_HANDLING_LAGRUMSBESKRIVNING);
        if (isConfidential(sekretess) && lagrumsbeskrivning == null) {
            throw new NuxeoException("lagrumsbeskrivning krävs för denna sekretessnivå");
        }
    }

    private void updateArendeSekretess(DocumentModel doc) {
        String handlingSekretess = (String) doc.getPropertyValue(DMSConstants.PROP_HANDLING_SEKRETESS);

        if (isConfidential(handlingSekretess)) {
            DocumentModel arende = coreSession.getParentDocument(doc.getRef());
            String arendeSekretess = (String) arende.getPropertyValue(DMSConstants.PROP_ARENDE_SEKRETESS);
            arende.setPropertyValue(DMSConstants.PROP_ARENDE_SEKRETESS,
                    getStrongerSekretess(handlingSekretess, arendeSekretess));

            String[] arendeLagrums = (String[]) arende.getPropertyValue(DMSConstants.PROP_ARENDE_LAGRUMSBESKRIVNING);
            List<String> lagrums = arendeLagrums != null ? new ArrayList<>(Arrays.asList(arendeLagrums))
                    : new ArrayList<>();
            String handlingLagrum = (String) doc.getPropertyValue(DMSConstants.PROP_HANDLING_LAGRUMSBESKRIVNING);
            if (!lagrums.contains(handlingLagrum)) {
                lagrums.add(handlingLagrum);
            }
            arende.setPropertyValue(DMSConstants.PROP_ARENDE_LAGRUMSBESKRIVNING, (Serializable) lagrums);
            coreSession.saveDocument(arende);
        }
    }

    private boolean isConfidential(String sekretess) {
        return sekretess != null && (sekretess.equals(DMSConstants.VOC_SEKRETESS_SVAG)
                || sekretess.equals(DMSConstants.VOC_SEKRETESS_STARK));
    }

    private String getStrongerSekretess(String handlingSekretess, String arendeSekretess) {
        return handlingSekretess.equals(DMSConstants.VOC_SEKRETESS_STARK)
                || arendeSekretess.equals(DMSConstants.VOC_SEKRETESS_STARK) ? DMSConstants.VOC_SEKRETESS_STARK
                        : DMSConstants.VOC_SEKRETESS_SVAG;
    }

}
