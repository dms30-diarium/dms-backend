package se.dms.diarium.backend.export.zip.operations;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.nuxeo.ecm.automation.core.annotations.Context;
import org.nuxeo.ecm.automation.core.annotations.Operation;
import org.nuxeo.ecm.automation.core.annotations.OperationMethod;
import org.nuxeo.ecm.automation.core.annotations.Param;
import org.nuxeo.ecm.core.api.CoreSession;
import org.nuxeo.ecm.core.api.DocumentModel;
import org.nuxeo.runtime.api.Framework;

import se.dms.diarium.backend.constants.DMSConstants;
import se.dms.diarium.backend.export.zip.model.ZipExportEntries;
import se.dms.diarium.backend.export.zip.model.ZipExportOptions;
import se.dms.diarium.backend.export.zip.services.ZipExportService;

@Operation(id = ZipExport.ID, category = DMSConstants.DMS_OPERATION_CATEGORY_EXPORT, label = ZipExport.LABEL, description = ZipExport.DESCRIPTION, aliases = {
        "DMS.Export.StartaZipExport" })
public class ZipExport {

    public static final String ID = DMSConstants.DMS_OPERATION_CATEGORY_EXPORT + ".ZipExport";

    public static final String LABEL = "DMS Export - Zip Export";

    public static final String DESCRIPTION = "Start Zip export process from one or more Nuxeo Arende documents";

    private static final Logger log = LogManager.getLogger(ZipExport.class);

    @Context
    protected CoreSession session;

    @Param(name = "myndighet", required = true, description = "Domain related to the export process")
    protected DocumentModel myndighet;

    @Param(name = "arendeUids", required = false, description = "List of Arende Ids, including repository")
    protected String arendeUids;

    @Param(name = "handlingUids", required = false, description = "List of Handling Ids, including repository")
    protected String handlingUids;

    @Param(name = "filUids", required = false, description = "List of Fil Ids, including repository")
    protected String filUids;

    @Param(name = "exportOriginalContent", required = false, description = "Specify if original content is exported")
    protected boolean exportOriginalContent = false;

    @Param(name = "exportPDFRenditionContent", required = false, description = "Specify if pdf rendition content is exported")
    protected boolean exportPDFRenditionContent = false;

    @Param(name = "exportWatermarkedContent", required = false, description = "Specify if watermarked content is exported")
    protected boolean exportWatermarkedContent = false;

    @Param(name = "flatExport", required = false, description = "Specify if export must be done flatly or using folders")
    protected boolean flatExport = false;

    @Param(name = "exportOriginalFilename", required = false, description = "Specify if export must include the original file name")
    protected boolean exportOriginalFilename = false;

    @Param(name = "exportConfidentialContent", required = false, description = "Specify if export must include confidential content")
    protected boolean exportConfidentialContent = false;

    @OperationMethod
    public DocumentModel run() throws Exception {

        // Load export service
        ZipExportService exportService = Framework.getService(ZipExportService.class);

        // Build entries from passed parameters
        ZipExportEntries zipExportEntries = new ZipExportEntries(myndighet.getId(), arendeUids, handlingUids, filUids);

        // Build options from passed parameters
        ZipExportOptions zipExportOptions = new ZipExportOptions(exportOriginalContent, exportPDFRenditionContent,
                exportWatermarkedContent, flatExport, exportOriginalFilename, exportConfidentialContent);

        return exportService.initZipExport(session, zipExportEntries, zipExportOptions);

        // long startTime = System.currentTimeMillis();
        //
        // try {
        // if (LOGGER.isDebugEnabled()) {
        // LOGGER.debug("Start Operation StartZipExport");
        // }
        // // Load export service
        // ZipExportService exportService = Framework.getService(ZipExportService.class);
        //
        // // Build options from passed parameters
        // ZipExportOptions zipExportOptions = new ZipExportOptions(arendeUids, handlingUids, filUids,
        // exportOriginalContent, exportPDFRenditionContent, exportWatermarkedContent, flatExport,
        // exportOriginalFilename, exportConfidentialContent);
        //
        // DocumentModel zipExportDocument = exportService.startaZipExport(session, zipExportOptions,
        // myndighet.getId());
        //
        // return zipExportDocument;
        //
        // } finally {
        // long endTime = System.currentTimeMillis();
        // if (LOGGER.isDebugEnabled()) {
        // LOGGER.debug("End Operation StartZipExport - duration=" + (endTime - startTime));
        // }
        //
        // }
    }
}
