package se.dms.diarium.backend.archive.operations;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.nuxeo.ecm.automation.core.annotations.Context;
import org.nuxeo.ecm.automation.core.annotations.Operation;
import org.nuxeo.ecm.automation.core.annotations.OperationMethod;
import org.nuxeo.ecm.core.api.CoreSession;
import org.nuxeo.ecm.core.api.DocumentModel;
import org.nuxeo.runtime.api.Framework;

import se.dms.diarium.backend.archive.services.ArchiveExportService;
import se.dms.diarium.backend.constants.DMSConstants;

@Operation(id = RunArchiveExport.ID, category = DMSConstants.DMS_OPERATION_CATEGORY_ARCHIVE, label = RunArchiveExport.LABEL, description = RunArchiveExport.DESCRIPTION)
public class RunArchiveExport {

    public static final String ID = DMSConstants.DMS_OPERATION_CATEGORY_ARCHIVE + ".RunArchiveExport";

    public static final String LABEL = "DMS Archive - Run Archive Export";

    public static final String DESCRIPTION = "Run archiving process from one or more Nuxeo Arende documents using a named mapping profile";

    private static final Logger log = LogManager.getLogger(RunArchiveExport.class);

    @Context
    protected CoreSession session;

    @OperationMethod
    public DocumentModel run(DocumentModel arkivDocument) throws Exception {

        // Load archive export service
        ArchiveExportService archiveExportService = Framework.getService(ArchiveExportService.class);

        return archiveExportService.runArchiveExport(session, arkivDocument.getId());
    }
}
