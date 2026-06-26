package se.dms.diarium.backend.archive.operations;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.nuxeo.ecm.automation.core.annotations.Context;
import org.nuxeo.ecm.automation.core.annotations.Operation;
import org.nuxeo.ecm.automation.core.annotations.OperationMethod;
import org.nuxeo.ecm.automation.core.annotations.Param;
import org.nuxeo.ecm.core.api.CoreSession;
import org.nuxeo.ecm.core.api.DocumentModel;
import org.nuxeo.runtime.api.Framework;

import se.dms.diarium.backend.archive.model.ArchiveExportEntries;
import se.dms.diarium.backend.archive.services.ArchiveExportService;
import se.dms.diarium.backend.constants.DMSConstants;

@Operation(id = InitArchiveExport.ID, category = DMSConstants.DMS_OPERATION_CATEGORY_ARCHIVE, label = InitArchiveExport.LABEL, description = InitArchiveExport.DESCRIPTION)
public class InitArchiveExport {

    public static final String ID = DMSConstants.DMS_OPERATION_CATEGORY_ARCHIVE + ".InitArchiveExport";

    public static final String LABEL = "DMS Archive - Init Archive Export";

    public static final String DESCRIPTION = "Initilialize archiving process from one or more Nuxeo Arende documents using a named mapping profile";

    private static final Logger log = LogManager.getLogger(InitArchiveExport.class);

    @Context
    protected CoreSession session;

    @Param(name = "exportProfileId", required = false, description = "Mapping profile ID")
    protected String exportProfileId = "default";

    @Param(name = "arendeUids", required = false, description = "List of Arende Ids, including repository")
    protected String arendeUids;

    @Param(name = "myndighet", required = true, description = "Domain related to the archiving process")
    protected DocumentModel myndighet;

    @Param(name = "nxqlQuery", required = false, description = "NXQL query to select Arende documents")
    protected String nxqlQuery;

    @OperationMethod
    public DocumentModel run() throws Exception {

        // Load archive export service
        ArchiveExportService archiveExportService = Framework.getService(ArchiveExportService.class);

        // Build options from passed parameters
        ArchiveExportEntries archiveExportEntries = new ArchiveExportEntries(myndighet.getId(), arendeUids,
                exportProfileId, nxqlQuery);

        return archiveExportService.initArchiveExport(session, archiveExportEntries);

    }
}
