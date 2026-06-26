package se.dms.diarium.backend.template.operations;

import static se.dms.diarium.backend.constants.DMSConstants.DEFAULT_FIL_NAME;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_DC_TITLE;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_FILE_CONTENT;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_FIL_TYP;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_FIL;
import static se.dms.diarium.backend.constants.DMSConstants.VOC_FILTYP_HUVUDFIL;
import static org.nuxeo.ecm.platform.mimetype.interfaces.MimetypeRegistry.PDF_MIMETYPE;

import java.io.Serializable;
import java.util.Collections;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.nuxeo.ecm.automation.core.annotations.Context;
import org.nuxeo.ecm.automation.core.annotations.Operation;
import org.nuxeo.ecm.automation.core.annotations.OperationMethod;
import org.nuxeo.ecm.automation.core.annotations.Param;
import org.nuxeo.ecm.core.api.Blob;
import org.nuxeo.ecm.core.api.CoreSession;
import org.nuxeo.ecm.core.api.DocumentModel;
import org.nuxeo.ecm.core.api.NuxeoException;
import org.nuxeo.ecm.core.api.blobholder.SimpleBlobHolder;
import org.nuxeo.ecm.core.convert.api.ConversionService;
import org.nuxeo.runtime.api.Framework;

import se.dms.diarium.backend.constants.DMSConstants;
import se.dms.diarium.backend.template.services.TemplateService;

@Operation(id = GenerateFromTemplate.ID, category = DMSConstants.DMS_OPERATION_CATEGORY_TEMPLATE, label = GenerateFromTemplate.LABEL, description = GenerateFromTemplate.DESCRIPTION, aliases = {
        "DMS.TR.GenerateFromTemplate" })

public class GenerateFromTemplate {

    private static final Log LOGGER = LogFactory.getLog(GenerateFromTemplate.class);

    public static final String ID = DMSConstants.DMS_OPERATION_CATEGORY_TEMPLATE + ".GenerateFromTemplate";

    public static final String LABEL = "DMS Template - Generate From Template";

    public static final String DESCRIPTION = "";

    @Context
    protected CoreSession session;

    @Param(name = "convertToPDF")
    protected Boolean convertToPDF = false;

    @Param(name = "template", required = true, description = "The template document id")
    protected DocumentModel template;

    @OperationMethod()
    public DocumentModel run(DocumentModel doc) {
        try {
            TemplateService templateService = Framework.getService(TemplateService.class);
            Blob blob = templateService.render(doc, template);
            // Blob blob = TemplateHelper.render(doc, template);

            Blob templateBlob = (Blob) template.getPropertyValue(PROP_FILE_CONTENT);
            blob.setMimeType(templateBlob.getMimeType());

            if (convertToPDF) {
                blob = convertToPDF(blob);
                blob.setMimeType(PDF_MIMETYPE);
            }

            return createFil(doc, blob);
        } catch (Exception e) {
            throw new NuxeoException(e);
        }
    }

    private DocumentModel createFil(DocumentModel doc, Blob blob) {
        DocumentModel huvudfil = session.createDocumentModel(doc.getPathAsString(), DEFAULT_FIL_NAME, TYPE_FIL);
        huvudfil.setPropertyValue(PROP_FILE_CONTENT, (Serializable) blob);
        huvudfil.setPropertyValue(PROP_DC_TITLE, blob.getFilename());
        huvudfil.setPropertyValue(PROP_FIL_TYP, VOC_FILTYP_HUVUDFIL);
        return session.createDocument(huvudfil);
    }

    private Blob convertToPDF(Blob blob) {
        ConversionService conversionService = Framework.getService(ConversionService.class);
        return conversionService.convertToMimeType(PDF_MIMETYPE, new SimpleBlobHolder(blob), Collections.emptyMap())
                                .getBlob();
    }

}