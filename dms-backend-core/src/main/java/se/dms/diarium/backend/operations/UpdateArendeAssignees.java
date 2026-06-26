package se.dms.diarium.backend.operations;

import java.io.Serializable;
import java.util.List;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.nuxeo.ecm.automation.OperationException;
import org.nuxeo.ecm.automation.core.annotations.Context;
import org.nuxeo.ecm.automation.core.annotations.Operation;
import org.nuxeo.ecm.automation.core.annotations.OperationMethod;
import org.nuxeo.ecm.automation.core.annotations.Param;
import org.nuxeo.ecm.core.api.CoreSession;
import org.nuxeo.ecm.core.api.DocumentModel;
import org.nuxeo.ecm.core.api.IdRef;

import se.dms.diarium.backend.constants.DMSConstants;

@Operation(id = UpdateArendeAssignees.ID, category = DMSConstants.DMS_OPERATION_CATEGORY_ARENDE, label = UpdateArendeAssignees.LABEL, description = UpdateArendeAssignees.DESCRIPTION, aliases = {
        "Document.UpdateArendeAssignees" })
public class UpdateArendeAssignees {

    public static final String ID = DMSConstants.DMS_OPERATION_CATEGORY_ARENDE + ".UpdateArendeAssignees";

    public static final String LABEL = "DMS Arende - Update Arende Assignees";

    public static final String DESCRIPTION = "";

    private static final Log log = LogFactory.getLog(UpdateArendeAssignees.class);

    @Context
    protected CoreSession session;

    @Param(name = "ansvarig_organisatorisk_enhet", required = false, description = "Ansvarig Organisatorisk Enhet")
    protected String ansvarig_organisatorisk_enhet;

    @Param(name = "ansvarig_handlaggare", required = false, description = "Ansvarig Handlaggare")
    protected String ansvarig_handlaggare;

    @Param(name = "medhandlaggare", required = false, description = "Medhandläggare")
    protected List<String> medhandlaggare;

    @OperationMethod
    public DocumentModel run(DocumentModel arende) throws OperationException {
        if (ansvarig_organisatorisk_enhet != null) {
            arende.setPropertyValue(DMSConstants.PROP_ARENDE_ANSVARIGORGANISATORISKENHET,
                    ansvarig_organisatorisk_enhet);

            DocumentModel organisationsdel = session.getDocument(new IdRef(ansvarig_organisatorisk_enhet));
            String chef = (String) organisationsdel.getPropertyValue(DMSConstants.PROP_ORGANISATIONSDEL_ANSVARIG);
            arende.setPropertyValue(DMSConstants.PROP_ARENDE_ANSVARIGORGANISATORISKENHETSCHEF, chef);
        }

        if (ansvarig_handlaggare != null) {
            arende.setPropertyValue(DMSConstants.PROP_ARENDE_ANSVARIGHANDLAGGARE, ansvarig_handlaggare);
        }

        if (medhandlaggare != null) {
            arende.setPropertyValue(DMSConstants.PROP_ARENDE_MEDHANDLAGGARE, (Serializable) medhandlaggare);
        }

        session.saveDocument(arende);

        return arende;
    }

}
