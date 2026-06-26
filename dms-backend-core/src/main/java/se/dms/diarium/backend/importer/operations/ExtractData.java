package se.dms.diarium.backend.importer.operations;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.nuxeo.ecm.automation.core.annotations.Context;
import org.nuxeo.ecm.automation.core.annotations.Operation;
import org.nuxeo.ecm.automation.core.annotations.OperationMethod;
import org.nuxeo.ecm.core.api.CoreSession;
import org.nuxeo.ecm.core.api.DocumentModel;
import org.nuxeo.runtime.api.Framework;

import se.dms.diarium.backend.constants.DMSConstants;
import se.dms.diarium.backend.importer.services.DataExtractionService;

@Operation(id = ExtractData.ID, category = DMSConstants.DMS_OPERATION_CATEGORY_IMPORTER, label = ExtractData.LABEL, description = ExtractData.DESCRIPTION)
public class ExtractData {

    private static final Log LOGGER = LogFactory.getLog(ExtractData.class);

    public static final String ID = DMSConstants.DMS_OPERATION_CATEGORY_IMPORTER + ".ExtractData";

    public static final String LABEL = "DMS Importer - Extract Mail Data";

    public static final String DESCRIPTION = "";

    @Context
    protected CoreSession session;

    @OperationMethod()
    public DocumentModel run(DocumentModel doc) {
        DataExtractionService dataExtractionService = Framework.getService(DataExtractionService.class);
        doc = dataExtractionService.extractData(doc);
        return doc;
    }
}