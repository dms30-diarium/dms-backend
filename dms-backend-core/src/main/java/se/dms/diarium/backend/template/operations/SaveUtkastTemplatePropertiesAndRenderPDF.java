package se.dms.diarium.backend.template.operations;

import static se.dms.diarium.backend.constants.DMSConstants.PROP_FILE_CONTENT;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_FIL_MALLEGENSKAPER;

import java.io.IOException;
import java.io.Serializable;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.nuxeo.ecm.automation.OperationException;
import org.nuxeo.ecm.automation.core.annotations.Context;
import org.nuxeo.ecm.automation.core.annotations.Operation;
import org.nuxeo.ecm.automation.core.annotations.OperationMethod;
import org.nuxeo.ecm.automation.core.annotations.Param;
import org.nuxeo.ecm.core.api.Blob;
import org.nuxeo.ecm.core.api.CoreSession;
import org.nuxeo.ecm.core.api.DocumentModel;
import org.nuxeo.ecm.core.api.VersioningOption;
import org.nuxeo.ecm.core.api.versioning.VersioningService;
import org.nuxeo.runtime.api.Framework;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import se.dms.diarium.backend.blob.services.BlobService;
import se.dms.diarium.backend.constants.DMSConstants;
import se.dms.diarium.backend.template.services.TemplateService;

import freemarker.template.TemplateException;

@Operation(id = SaveUtkastTemplatePropertiesAndRenderPDF.ID, category = DMSConstants.DMS_OPERATION_CATEGORY_TEMPLATE, label = SaveUtkastTemplatePropertiesAndRenderPDF.LABEL, description = SaveUtkastTemplatePropertiesAndRenderPDF.DESCRIPTION, aliases = {
        "SaveUtkastTemplatePropertiesAndRenderPDF" })
public class SaveUtkastTemplatePropertiesAndRenderPDF {

    private static final Log LOGGER = LogFactory.getLog(SaveUtkastTemplatePropertiesAndRenderPDF.class);

    public static final String ID = DMSConstants.DMS_OPERATION_CATEGORY_TEMPLATE
            + ".SaveUtkastTemplatePropertiesAndRenderPDF";

    public static final String LABEL = "DMS Template - Save Utkast Template Properties And Render PDF";

    public static final String DESCRIPTION = "";

    @Context
    protected CoreSession session;

    @Param(name = "template", required = true)
    protected DocumentModel template;

    @Param(name = "templateProperties", required = true)
    protected List<ObjectNode> templateProperties;

    @OperationMethod()
    public void run(DocumentModel fil) throws TemplateException, IOException, OperationException {
        fil.setPropertyValue(PROP_FIL_MALLEGENSKAPER, convertToProperty(templateProperties));
        fil.setPropertyValue(PROP_FILE_CONTENT, (Serializable) generatePdf(fil));
        fil.putContextData(VersioningService.VERSIONING_OPTION, VersioningOption.MINOR);
        session.saveDocument(fil);
    }

    private Blob generatePdf(DocumentModel fil) throws IOException, TemplateException, OperationException {
        TemplateService templateService = Framework.getService(TemplateService.class);
        Blob blob = templateService.render(fil, template);
        // Blob blob = TemplateHelper.render(fil, template);
        blob.setMimeType(((Blob) template.getPropertyValue(PROP_FILE_CONTENT)).getMimeType());
        BlobService blobService = Framework.getService(BlobService.class);
        return blobService.convertToPDF(blob);
    }

    private Serializable convertToProperty(List<ObjectNode> properties) {
        ObjectMapper mapper = new ObjectMapper();
        return (Serializable) properties.stream()
                                        .map(node -> mapper.convertValue(node, Map.class))
                                        .collect(Collectors.toList());
    }
}