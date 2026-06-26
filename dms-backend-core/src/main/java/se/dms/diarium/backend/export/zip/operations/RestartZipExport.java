package se.dms.diarium.backend.export.zip.operations;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.nuxeo.ecm.automation.core.annotations.Context;
import org.nuxeo.ecm.automation.core.annotations.Operation;
import org.nuxeo.ecm.automation.core.annotations.OperationMethod;
import org.nuxeo.ecm.core.api.CoreSession;
import org.nuxeo.ecm.core.api.DocumentModel;
import org.nuxeo.runtime.api.Framework;

import se.dms.diarium.backend.constants.DMSConstants;
import se.dms.diarium.backend.export.zip.services.ZipExportService;

@Operation(id = RestartZipExport.ID, category = DMSConstants.DMS_OPERATION_CATEGORY_EXPORT, label = RestartZipExport.LABEL, description = RestartZipExport.DESCRIPTION, aliases = {
        "DMS.Export.KorZipExport" })
public class RestartZipExport {

    public static final String ID = DMSConstants.DMS_OPERATION_CATEGORY_EXPORT + ".RestartZipExport";

    public static final String LABEL = "DMS Export - Restart Zip Export";

    public static final String DESCRIPTION = "Restart exporting process from one or more Nuxeo Arende documents";

    private static final Logger log = LogManager.getLogger(RestartZipExport.class);

    @Context
    protected CoreSession session;

    @OperationMethod
    public DocumentModel run(DocumentModel arkivDocument) throws Exception {
        // Load export service
        ZipExportService exportService = Framework.getService(ZipExportService.class);

        return exportService.runZipExport(session, arkivDocument.getId());
    }
}
