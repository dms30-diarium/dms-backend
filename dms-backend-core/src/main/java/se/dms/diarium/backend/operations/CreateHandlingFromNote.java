package se.dms.diarium.backend.operations;

import static se.dms.diarium.backend.constants.DMSConstants.DEFAULT_HANDLING_NAME;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_DC_TITLE;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_FILE_CONTENT;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_FIL_ANTECKNING;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_FIL_TYP;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_HANDLING_HANDLINGSNAMN;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_HANDLING_HANDLINGSRIKTNING;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_HANDLING_HANDLINGSTYP;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_HANDLING_SEKRETESS;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_HANDLING_UPPRATTADDATUM;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_FIL;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_HANDLING;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_HANDLINGSTYP;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_MYNDIGHET;
import static se.dms.diarium.backend.constants.DMSConstants.VOC_FILTYP_HUVUDFIL;

import java.io.IOException;
import java.io.Serializable;
import java.util.Calendar;
import java.util.List;
import java.util.Map;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.nuxeo.ecm.automation.core.annotations.Context;
import org.nuxeo.ecm.automation.core.annotations.Operation;
import org.nuxeo.ecm.automation.core.annotations.OperationMethod;
import org.nuxeo.ecm.automation.core.annotations.Param;
import org.nuxeo.ecm.core.api.Blob;
import org.nuxeo.ecm.core.api.Blobs;
import org.nuxeo.ecm.core.api.CoreSession;
import org.nuxeo.ecm.core.api.DocumentModel;
import org.nuxeo.ecm.core.api.DocumentModelList;
import org.nuxeo.ecm.core.api.IdRef;
import org.nuxeo.ecm.core.api.NuxeoException;
import org.nuxeo.ecm.core.api.blobholder.BlobHolder;
import org.nuxeo.ecm.core.api.blobholder.SimpleBlobHolder;
import org.nuxeo.ecm.core.convert.api.ConversionService;
import org.nuxeo.elasticsearch.api.ElasticSearchService;
import org.nuxeo.elasticsearch.query.NxQueryBuilder;
import org.nuxeo.runtime.api.Framework;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import se.dms.diarium.backend.blob.services.BlobService;
import se.dms.diarium.backend.constants.DMSConstants;
import se.dms.diarium.backend.template.services.TemplateService;

@Operation(id = CreateHandlingFromNote.ID, category = DMSConstants.DMS_OPERATION_CATEGORY_HANDLING, label = CreateHandlingFromNote.LABEL, description = CreateHandlingFromNote.DESCRIPTION)
public class CreateHandlingFromNote {

    private static final Log LOGGER = LogFactory.getLog(CreateHandlingFromNote.class);

    public static final String ID = DMSConstants.DMS_OPERATION_CATEGORY_HANDLING + ".CreateHandlingFromNote";

    public static final String LABEL = "DMS Handling - Create Handling from Note";

    public static final String DESCRIPTION = "";

    @Context
    protected CoreSession session;

    @Param(name = "arende", required = true)
    protected String arende;

    @Param(name = "handling", description = "New Handling properties")
    protected ObjectNode handling;

    @Param(name = "anteckning")
    protected String anteckning;

    @OperationMethod()
    public DocumentModel run() throws IOException {
        if (session.exists(new IdRef(arende.toString()))) {
            DocumentModel arendeDoc = session.getDocument(new IdRef(arende.toString()));
            DocumentModel myndighet = getMyndighet(arendeDoc);

            DocumentModel handlingDoc = createHandling(arendeDoc, myndighet);
            createFilFromNote(handlingDoc, myndighet);
            return handlingDoc;
        } else {
            throw new NuxeoException("Arende " + arende.toString() + " does not exist");
        }
    }

    private DocumentModel getMyndighet(DocumentModel arendeDoc) {
        List<DocumentModel> ancestors = session.getParentDocuments(arendeDoc.getParentRef());
        return ancestors.stream().filter(doc -> doc.getType().equals(TYPE_MYNDIGHET)).findFirst().orElse(null);
    }

    private DocumentModel createHandling(DocumentModel arendeDoc, DocumentModel myndighet) {
        DocumentModel handlingDoc = session.createDocumentModel(arendeDoc.getPathAsString(), DEFAULT_HANDLING_NAME,
                TYPE_HANDLING);

        handlingDoc.setPropertyValue(PROP_DC_TITLE, "Tjänsteanteckning");
        handlingDoc.setPropertyValue(PROP_HANDLING_HANDLINGSNAMN, "Tjänsteanteckning");
        handlingDoc.setPropertyValue(PROP_HANDLING_HANDLINGSRIKTNING, "intern");
        handlingDoc.setPropertyValue(PROP_HANDLING_SEKRETESS, "ingenSekretess");
        handlingDoc.setPropertyValue(PROP_HANDLING_UPPRATTADDATUM, Calendar.getInstance());

        DocumentModel handlingstyp = getTjansteanteckningHandlingstyp(arendeDoc, myndighet);
        if (handlingstyp != null) {
            handlingDoc.setPropertyValue(PROP_HANDLING_HANDLINGSTYP, handlingstyp.getId());
        }

        Map<String, Serializable> handlingProps = new ObjectMapper().convertValue(handling, Map.class);
        handlingProps.forEach(handlingDoc::setPropertyValue);
        handlingDoc = session.createDocument(handlingDoc);
        return handlingDoc;
    }

    private DocumentModel getTjansteanteckningHandlingstyp(DocumentModel arendeDoc, DocumentModel myndighet) {
        String query = "SELECT * FROM " + TYPE_HANDLINGSTYP + " WHERE ecm:isTrashed = 0" + " AND ecm:isVersion = 0"
                + " AND ecm:ancestorId = '" + myndighet.getId() + "'" + " AND dc:title = 'Tjänsteanteckning'";

        ElasticSearchService ess = Framework.getService(ElasticSearchService.class);
        DocumentModelList results = ess.query(new NxQueryBuilder(session).nxql(query).limit(1000));

        if (results != null && !results.isEmpty()) {
            return results.get(0);
        } else {
            return null;
        }
    }

    private DocumentModel createFilFromNote(DocumentModel handlingDoc, DocumentModel myndighet) throws IOException {
        Blob htmlBlob = Blobs.createBlob(anteckning, "text/html", "UTF-8", "temp.html");
        BlobHolder htmlBlobHolder = new SimpleBlobHolder(htmlBlob);
        ConversionService conversionService = Framework.getService(ConversionService.class);

        DocumentModel filDoc = session.createDocumentModel(handlingDoc.getPathAsString(), "Anteckning", TYPE_FIL);
        filDoc.setPropertyValue(PROP_DC_TITLE, "Tjänsteanteckning");
        filDoc.setPropertyValue(PROP_FIL_TYP, VOC_FILTYP_HUVUDFIL);
        filDoc.setPropertyValue(PROP_FIL_ANTECKNING, anteckning);
        filDoc = session.createDocument(filDoc);

        DocumentModel template = getTemplate(myndighet);
        TemplateService templateService = Framework.getService(TemplateService.class);
        Blob blob = templateService.render(filDoc, template);
        blob.setMimeType(((Blob) template.getPropertyValue(PROP_FILE_CONTENT)).getMimeType());
        BlobService blobService = Framework.getService(BlobService.class);
        filDoc.setPropertyValue(PROP_FILE_CONTENT, (Serializable) blobService.convertToPDF(blob));
        filDoc = session.saveDocument(filDoc);

        return filDoc;
    }

    private DocumentModel getTemplate(DocumentModel myndighet) {
        String query = "SELECT * FROM TemplateSource WHERE dc:title = 'Tjänsteanteckning' AND ecm:isVersion = 0 AND ecm:isTrashed = 0 AND ecm:ancestorId = '"
                + myndighet.getId() + "'";
        ElasticSearchService ess = Framework.getService(ElasticSearchService.class);
        DocumentModelList templates = ess.query(new NxQueryBuilder(session).nxql(query).limit(1000));

        if (templates == null || templates.isEmpty()) {
            throw new NuxeoException("Template 'Tjänsteanteckning' not found");
        }

        return templates.get(0);
    }

}