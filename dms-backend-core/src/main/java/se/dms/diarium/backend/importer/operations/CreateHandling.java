package se.dms.diarium.backend.importer.operations;

import static se.dms.diarium.backend.constants.DMSConstants.DEFAULT_ARENDE_NAME;
import static se.dms.diarium.backend.constants.DMSConstants.DEFAULT_FIL_NAME;
import static se.dms.diarium.backend.constants.DMSConstants.DEFAULT_HANDLING_NAME;
import static se.dms.diarium.backend.constants.DMSConstants.DEFAULT_VARIANT_NAME;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_DC_TITLE;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_FILES_FILES;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_FILE_CONTENT;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_FIL_TYP;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_HANDLING_INKANALVIA;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_IMPORT_HARRELATERADEDOKUMENT;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_IMPORT_REFERENSER;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_ARENDE;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_FIL;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_HANDLING;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_VARIANT;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.nuxeo.ecm.automation.core.annotations.Context;
import org.nuxeo.ecm.automation.core.annotations.Operation;
import org.nuxeo.ecm.automation.core.annotations.OperationMethod;
import org.nuxeo.ecm.automation.core.annotations.Param;
import org.nuxeo.ecm.core.api.CoreSession;
import org.nuxeo.ecm.core.api.DocumentModel;
import org.nuxeo.ecm.core.api.IdRef;
import org.nuxeo.ecm.core.api.NuxeoException;
import org.nuxeo.ecm.core.api.UnrestrictedSessionRunner;
import org.nuxeo.ecm.core.api.impl.blob.StringBlob;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import se.dms.diarium.backend.constants.DMSConstants;

@Operation(id = CreateHandling.ID, category = DMSConstants.DMS_OPERATION_CATEGORY_IMPORTER, label = CreateHandling.LABEL, description = CreateHandling.DESCRIPTION)
public class CreateHandling {

    private static final Log LOGGER = LogFactory.getLog(CreateHandling.class);

    public static final String ID = DMSConstants.DMS_OPERATION_CATEGORY_IMPORTER + ".CreateHandling";

    public static final String LABEL = "DMS Importer - Create Handling";

    public static final String DESCRIPTION = "";

    @Context
    protected CoreSession coreSession;

    @Param(name = "arende", description = "New Arende properties or id of an existing one")
    protected Serializable arende;

    @Param(name = "handling", description = "New Handling properties")
    protected ObjectNode handling;

    @Param(name = "filer", description = "Mail attachments to use as Fil or Variant")
    protected List<ObjectNode> filer;

    private Map<String, Serializable> referens = new HashMap<>();

    @OperationMethod()
    public DocumentModel run(DocumentModel importedDoc) {
        DocumentModel arendeDoc = getOrCreateArende();
        DocumentModel handlingDoc = createHandling(arendeDoc, importedDoc);

        List<Map<String, Serializable>> filerList = new ObjectMapper().convertValue(filer, List.class);
        filerList.forEach(filMap -> createFilAndVariant(importedDoc, handlingDoc, filMap));

        List<Map<String, Serializable>> referenser = (List<Map<String, Serializable>>) importedDoc.getPropertyValue(
                PROP_IMPORT_REFERENSER);
        if (referenser == null) {
            referenser = new ArrayList<>();
        }
        referenser.add(referens);
        importedDoc.setPropertyValue(PROP_IMPORT_REFERENSER, (Serializable) referenser);
        importedDoc.setPropertyValue(PROP_IMPORT_HARRELATERADEDOKUMENT, true);

        new UnrestrictedSessionRunner(coreSession) {
            @Override
            public void run() {
                LOGGER.error(session.getPrincipal().getName());
                session.saveDocument(importedDoc);
            }
        }.runUnrestricted();

        return handlingDoc;
    }

    private DocumentModel getOrCreateArende() {
        if (arende instanceof String) {
            if (coreSession.exists(new IdRef(arende.toString()))) {
                DocumentModel arendeDoc = coreSession.getDocument(new IdRef(arende.toString()));
                referens.put("arende", arendeDoc.getId());
                return arendeDoc;
            } else {
                throw new NuxeoException("Arende " + arende.toString() + " does not exist");
            }
        } else {
            Map<String, Serializable> arendeProps = new ObjectMapper().convertValue(arende, Map.class);

            if (!arendeProps.containsKey("parentId")) {
                throw new NuxeoException("No Arende.parentId found");
            }

            String parentId = (String) arendeProps.get("parentId");
            IdRef parentIdRef = new IdRef(parentId);
            if (!coreSession.exists(parentIdRef)) {
                throw new NuxeoException("Parent " + parentId + " does not exist");
            }

            arendeProps.remove("parentId");

            DocumentModel parent = coreSession.getDocument(new IdRef(parentId));
            DocumentModel arendeDoc = coreSession.createDocumentModel(parent.getPathAsString(), DEFAULT_ARENDE_NAME,
                    TYPE_ARENDE);

            arendeProps.forEach(arendeDoc::setPropertyValue);

            arendeDoc = coreSession.createDocument(arendeDoc);
            referens.put("arende", arendeDoc.getId());
            return arendeDoc;
        }

    }

    private DocumentModel createHandling(DocumentModel arendeDoc, DocumentModel importedDoc) {
        DocumentModel handlingDoc = coreSession.createDocumentModel(arendeDoc.getPathAsString(), DEFAULT_HANDLING_NAME,
                TYPE_HANDLING);

        Map<String, Serializable> handlingProps = new ObjectMapper().convertValue(handling, Map.class);
        handlingProps.forEach(handlingDoc::setPropertyValue);

        if (importedDoc.getType().equals(DMSConstants.TYPE_MAILMESSAGE)) {
            handlingDoc.setPropertyValue(PROP_HANDLING_INKANALVIA, "e-post");
        } else if (importedDoc.getType().equals(DMSConstants.TYPE_IMPORTFIL)) {
            handlingDoc.setPropertyValue(PROP_HANDLING_INKANALVIA, "skanning");
        }

        handlingDoc = coreSession.createDocument(handlingDoc);
        referens.put("handling", handlingDoc.getId());
        return handlingDoc;
    }

    private void createFilAndVariant(DocumentModel mailMessage, DocumentModel handlingDoc,
            Map<String, Serializable> fil) {

        DocumentModel filDoc = coreSession.createDocumentModel(handlingDoc.getPathAsString(), DEFAULT_FIL_NAME,
                TYPE_FIL);
        filDoc.setPropertyValue(PROP_DC_TITLE, fil.get("title"));
        filDoc.setPropertyValue(PROP_FIL_TYP, fil.get("type"));
        filDoc.setPropertyValue(PROP_FILE_CONTENT, getMailAttachment(mailMessage, (String) fil.get("attachment")));
        filDoc = coreSession.createDocument(filDoc);

        List<Map<String, Serializable>> filerList = new ArrayList<>();
        if (referens.containsKey("filer")) {
            filerList = (List<Map<String, Serializable>>) referens.get("filer");
        }
        Map<String, Serializable> filMap = new HashMap<>();
        filMap.put("fil", filDoc.getId());
        filMap.put("bilaga", fil.get("attachment"));
        filerList.add(filMap);

        // Create variants
        List<Map<String, Serializable>> variants = (List<Map<String, Serializable>>) fil.get("variants");
        if (variants != null) {
            for (Map<String, Serializable> variant : variants) {
                DocumentModel variantDoc = coreSession.createDocumentModel(filDoc.getPathAsString(),
                        DEFAULT_VARIANT_NAME, TYPE_VARIANT);
                variantDoc.setPropertyValue(PROP_FILE_CONTENT,
                        getMailAttachment(mailMessage, (String) variant.get("attachment")));
                variantDoc.setPropertyValue(PROP_DC_TITLE, variant.get("title"));
                variantDoc = coreSession.createDocument(variantDoc);

                Map<String, Serializable> variantMap = new HashMap<>();
                variantMap.put("fil", variantDoc.getId());
                variantMap.put("bilaga", variant.get("attachment"));
                filerList.add(variantMap);
            }
        }
        referens.put("filer", (Serializable) filerList);
    }

    private Serializable getMailAttachment(DocumentModel mailMessage, String attachment) {
        if (attachment.contains("attachment-")) {
            return mailMessage.getPropertyValue(
                    PROP_FILES_FILES + "/" + attachment.replace("attachment-", "") + "/file");
        } else if (attachment.equals("body")) {
            String htmlBody = (String) mailMessage.getPropertyValue("mail:htmlText");
            StringBlob blob = new StringBlob(htmlBody);
            blob.setFilename("brödtext.html");
            blob.setMimeType("text/html");
            return blob;
        } else if (attachment.equals("content")) {
            return mailMessage.getPropertyValue(PROP_FILE_CONTENT);
        }
        return null;
    }

}