package se.dms.diarium.backend.loader.operations;

import static se.dms.diarium.backend.constants.DMSConstants.TYPE_ARENDEFAS;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_BEREDNINGSBESLUT;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_BESLUT;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_CHECKLISTA;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_HANDLAGGNINGSSTATUS;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_HANDLINGSTYP;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_KLASS;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_KLASSIFICERINGSSTRUKTUR;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_KLASSTYP;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_LAGRUM;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_ORGANISATIONSDEL;

import java.io.IOException;

import org.nuxeo.ecm.automation.core.annotations.Context;
import org.nuxeo.ecm.automation.core.annotations.Operation;
import org.nuxeo.ecm.automation.core.annotations.OperationMethod;
import org.nuxeo.ecm.automation.core.annotations.Param;
import org.nuxeo.ecm.core.api.Blob;
import org.nuxeo.ecm.core.api.CoreSession;
import org.nuxeo.ecm.core.api.DocumentModel;
import org.nuxeo.ecm.core.api.NuxeoException;
import org.nuxeo.runtime.api.Framework;

import se.dms.diarium.backend.constants.DMSConstants;
import se.dms.diarium.backend.loader.services.CSVLoaderService;

@Operation(id = LoadReferenceData.ID, category = DMSConstants.DMS_OPERATION_CATEGORY, label = LoadReferenceData.LABEL, description = LoadReferenceData.DESCRIPTION)
public class LoadReferenceData {

    public static final String ID = DMSConstants.DMS_OPERATION_CATEGORY + ".LoadReferenceData";

    public static final String LABEL = "DMS - LoadReferenceData";

    public static final String DESCRIPTION = "";

    @Context
    protected CoreSession session;

    @Param(name = "myndighet", required = true, description = "Myndighet / domain")
    protected DocumentModel myndighet;

    @Param(name = "doUpdate", required = false, description = "true = Update existing document if exists, false = error if document already exists")
    protected boolean doUpdate;

    @Param(name = "primaryType", required = true, description = "Type of documents to create/update from CSV file", values = {
            TYPE_ARENDEFAS, TYPE_BEREDNINGSBESLUT, TYPE_BESLUT, TYPE_HANDLAGGNINGSSTATUS, TYPE_KLASSTYP, TYPE_LAGRUM,
            TYPE_CHECKLISTA, TYPE_HANDLINGSTYP, TYPE_KLASSIFICERINGSSTRUKTUR, TYPE_KLASS, TYPE_ORGANISATIONSDEL })

    protected String primaryType;

    @OperationMethod
    public void run(Blob csvBlob) throws IOException {

        if (csvBlob == null) {
            throw new NuxeoException("CSV blob is null");
        }

        CSVLoaderService csvLoaderService = Framework.getService(CSVLoaderService.class);

        csvLoaderService.initializeCSVService(session, primaryType, myndighet, doUpdate);

        csvLoaderService.runImport(csvBlob);
    }

}
