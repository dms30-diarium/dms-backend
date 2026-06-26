package se.dms.diarium.backend.lifecycle.operations;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.nuxeo.ecm.automation.core.annotations.Context;
import org.nuxeo.ecm.automation.core.annotations.Operation;
import org.nuxeo.ecm.automation.core.annotations.OperationMethod;
import org.nuxeo.ecm.core.api.Blob;
import org.nuxeo.ecm.core.api.Blobs;
import org.nuxeo.ecm.core.api.CoreSession;
import org.nuxeo.ecm.core.api.DocumentModel;
import org.nuxeo.runtime.api.Framework;

import se.dms.diarium.backend.constants.DMSConstants;
import se.dms.diarium.backend.lifecycle.services.DMSLifecycleService;
import se.dms.diarium.backend.operations.CreateHandlingFromNote;

@Operation(id = GetLifecycleTransitions.ID, category = DMSConstants.DMS_OPERATION_CATEGORY_LIFECYCLE, label = GetLifecycleTransitions.LABEL, description = GetLifecycleTransitions.DESCRIPTION)
public class GetLifecycleTransitions {

    private static final Log LOGGER = LogFactory.getLog(CreateHandlingFromNote.class);

    public static final String ID = DMSConstants.DMS_OPERATION_CATEGORY_LIFECYCLE + ".GetLifecycleTransitions";

    public static final String LABEL = "DMS Lifecycle - Get Lifecycle Transitions";

    public static final String DESCRIPTION = "";

    @Context
    protected CoreSession session;

    @OperationMethod
    public Blob run(DocumentModel document) throws IOException {

        // Enricher data
        Map<String, Object> result = new HashMap<>();

        DMSLifecycleService dmsLifeCycleService = Framework.getService(DMSLifecycleService.class);
        result = dmsLifeCycleService.getLifeCycleTransitions(document);
        return Blobs.createJSONBlobFromValue(result);
    }
}