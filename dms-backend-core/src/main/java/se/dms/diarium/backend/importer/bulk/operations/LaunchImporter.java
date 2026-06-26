package se.dms.diarium.backend.importer.bulk.operations;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.nuxeo.ecm.automation.core.annotations.Context;
import org.nuxeo.ecm.automation.core.annotations.Operation;
import org.nuxeo.ecm.automation.core.annotations.OperationMethod;
import org.nuxeo.ecm.automation.core.annotations.Param;
import org.nuxeo.ecm.core.api.CoreSession;
import org.nuxeo.ecm.core.api.DocumentModel;
import org.nuxeo.runtime.api.Framework;

import se.dms.diarium.backend.constants.DMSConstants;
import se.dms.diarium.backend.importer.bulk.services.DMSImporterService;

@Operation(id = LaunchImporter.ID, category = DMSConstants.DMS_OPERATION_CATEGORY_IMPORTER, label = LaunchImporter.LABEL, description = LaunchImporter.DESCRIPTION)
public class LaunchImporter {

    private static final Log LOGGER = LogFactory.getLog(LaunchImporter.class);

    public static final String ID = DMSConstants.DMS_OPERATION_CATEGORY_IMPORTER + ".LaunchImporter";

    public static final String LABEL = "DMS Importer - Launch Importer";

    public static final String DESCRIPTION = "";

    @Context
    protected CoreSession session;

    @Param(name = "importFolder", required = false)
    protected DocumentModel importFolder;

    @OperationMethod()
    public void run() {
        DMSImporterService importerService = Framework.getService(DMSImporterService.class);

        if (importFolder != null) {
            importerService.startImporter(importFolder);
        } else {
            importerService.startAllImporters(session);
        }
    }
}