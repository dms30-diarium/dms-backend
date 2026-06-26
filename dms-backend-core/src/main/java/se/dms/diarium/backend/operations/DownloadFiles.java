package se.dms.diarium.backend.operations;

import java.io.IOException;
import java.util.List;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.nuxeo.ecm.automation.core.annotations.Context;
import org.nuxeo.ecm.automation.core.annotations.Operation;
import org.nuxeo.ecm.automation.core.annotations.OperationMethod;
import org.nuxeo.ecm.automation.core.annotations.Param;
import org.nuxeo.ecm.core.api.Blob;
import org.nuxeo.ecm.core.api.CoreSession;
import org.nuxeo.ecm.core.api.DocumentModel;
import org.nuxeo.ecm.core.convert.api.ConversionService;
import org.nuxeo.runtime.api.Framework;

import se.dms.diarium.backend.blob.services.BlobService;
import se.dms.diarium.backend.constants.DMSConstants;

@Deprecated
@Operation(id = DownloadFiles.ID, category = DMSConstants.DMS_OPERATION_CATEGORY_ARENDE, label = DownloadFiles.LABEL, description = DownloadFiles.DESCRIPTION)
public class DownloadFiles {

    private static final Log LOGGER = LogFactory.getLog(DownloadFiles.class);

    public static final String ID = DMSConstants.DMS_OPERATION_CATEGORY_ARENDE + ".DownloadFiles";

    public static final String LABEL = "DMS Arende - Download Files";

    public static final String DESCRIPTION = "";

    @Context
    protected CoreSession session;

    @Context
    protected ConversionService conversionService;

    @Param(name = "ids", required = true)
    protected List<String> ids;

    @OperationMethod()
    public Blob run(DocumentModel doc) throws IOException {
        BlobService blobService = Framework.getService(BlobService.class);
        return blobService.zip(blobService.getBlobs(session, doc, ids), doc.getTitle() + "_filer.zip");
    }

}