package se.dms.diarium.backend.export.zip.operations;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.nuxeo.ecm.automation.core.annotations.Context;
import org.nuxeo.ecm.automation.core.annotations.Operation;
import org.nuxeo.ecm.automation.core.annotations.OperationMethod;
import org.nuxeo.ecm.automation.core.annotations.Param;
import org.nuxeo.ecm.core.api.Blob;
import org.nuxeo.ecm.core.api.CoreSession;
import org.nuxeo.runtime.api.Framework;

import se.dms.diarium.backend.constants.DMSConstants;
import se.dms.diarium.backend.export.zip.model.ZipExportEntries;
import se.dms.diarium.backend.export.zip.model.ZipExportOptions;
import se.dms.diarium.backend.export.zip.services.ZipExportService;

@Operation(id = DownloadZipExport.ID, category = DMSConstants.DMS_OPERATION_CATEGORY_EXPORT, label = DownloadZipExport.LABEL, description = DownloadZipExport.DESCRIPTION, aliases = {
        "DMS.Export.LaddanerZipExport" })
public class DownloadZipExport {

    public static final String ID = DMSConstants.DMS_OPERATION_CATEGORY_EXPORT + ".DownloadZipExport";

    public static final String LABEL = "DMS Export - Download Zip Export";

    public static final String DESCRIPTION = "Run export prsocess and download exported ZIP result from one or more Nuxeo Arende documents";

    private static final Logger log = LogManager.getLogger(DownloadZipExport.class);

    @Context
    protected CoreSession session;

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
    public Blob run() throws Exception {
        // Load export service
        ZipExportService exportService = Framework.getService(ZipExportService.class);

        /// Build entries from passed parameters
        ZipExportEntries zipExportEntries = new ZipExportEntries(null, arendeUids, handlingUids, filUids);

        // Build options from passed parameters
        ZipExportOptions zipExportOptions = new ZipExportOptions(exportOriginalContent, exportPDFRenditionContent,
                exportWatermarkedContent, flatExport, exportOriginalFilename, exportConfidentialContent);

        return exportService.downloadZipExport(session, zipExportEntries, zipExportOptions);
    }
}
