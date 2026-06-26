package se.dms.diarium.backend.mail.operations;

import static se.dms.diarium.backend.constants.DMSConstants.DEFAULT_FIL_NAME;
import static se.dms.diarium.backend.constants.DMSConstants.DEFAULT_HANDLING_NAME;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_ARENDE_BESLUTATDATUM;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_ARENDE_BESLUTEXPEDIERATDATUM;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_DC_TITLE;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_FILE_CONTENT;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_FIL_TYP;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_ARENDE;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_FIL;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_HANDLING;
import static se.dms.diarium.backend.constants.DMSConstants.VOC_FILTYP_HUVUDFIL;

import java.io.Serializable;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.nuxeo.ecm.automation.OperationContext;
import org.nuxeo.ecm.automation.core.annotations.Context;
import org.nuxeo.ecm.automation.core.annotations.Operation;
import org.nuxeo.ecm.automation.core.annotations.OperationMethod;
import org.nuxeo.ecm.automation.core.annotations.Param;
import org.nuxeo.ecm.automation.core.operations.notification.MailBox;
import org.nuxeo.ecm.automation.core.operations.notification.MailTemplateHelper;
import org.nuxeo.ecm.automation.core.scripting.Scripting;
import org.nuxeo.ecm.core.api.Blob;
import org.nuxeo.ecm.core.api.CoreSession;
import org.nuxeo.ecm.core.api.DocumentModel;
import org.nuxeo.ecm.core.api.NuxeoException;
import org.nuxeo.ecm.core.api.impl.blob.StringBlob;
import org.nuxeo.ecm.platform.audit.api.AuditLogger;
import org.nuxeo.ecm.platform.audit.api.LogEntry;
import org.nuxeo.ecm.platform.ec.notification.service.NotificationServiceHelper;
import org.nuxeo.mail.MailMessage;
import org.nuxeo.mail.MailService;
import org.nuxeo.runtime.api.Framework;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import se.dms.diarium.backend.blob.services.BlobService;
import se.dms.diarium.backend.constants.DMSConstants;

@Operation(id = SendMailFromArende.ID, category = DMSConstants.DMS_OPERATION_CATEGORY_MAIL, label = SendMailFromArende.LABEL, description = SendMailFromArende.DESCRIPTION)
public class SendMailFromArende {

    private static final Log LOGGER = LogFactory.getLog(SendMailFromArende.class);

    public static final String ID = DMSConstants.DMS_OPERATION_CATEGORY_MAIL + ".SendMailFromArende";

    public static final String LABEL = "Send Mail From Arende";

    public static final String DESCRIPTION = "";

    @Context
    protected CoreSession session;

    @Context
    protected OperationContext ctx;

    @Param(name = "template", required = true)
    protected DocumentModel template;

    @Param(name = "templateContent", required = true)
    protected String templateContent;

    @Param(name = "subject", required = true)
    protected String subject;

    @Param(name = "to")
    protected List<String> to;

    @Param(name = "cc", required = false)
    protected List<String> cc;

    @Param(name = "bcc", required = false)
    protected List<String> bcc;

    @Param(name = "replyto", required = false)
    protected List<String> replyto;

    @Param(name = "attachHandling", required = false)
    protected Boolean attachHandling;

    @Param(name = "attachedFiles", required = false)
    protected List<String> attachedFiles;

    @Param(name = "handling", required = false)
    protected ObjectNode handling;

    @OperationMethod()
    public DocumentModel run(DocumentModel doc) {
        sendMail(doc);

        if (doc.getType().equals(TYPE_ARENDE) && template.getName().equals("Meddelande om beslut")) {
            if (doc.getPropertyValue(PROP_ARENDE_BESLUTATDATUM) == null) {
                doc.setPropertyValue(PROP_ARENDE_BESLUTATDATUM, Calendar.getInstance());
            }
            doc.setPropertyValue(PROP_ARENDE_BESLUTEXPEDIERATDATUM, Calendar.getInstance());
            session.saveDocument(doc);
        } else if (doc.getType().equals(TYPE_ARENDE) && template.getName().equals("Begäran om komplettering")) {
            handling = new ObjectMapper().createObjectNode();
            handling.put(PROP_DC_TITLE, "Begäran om komplettering");
            createHandling(doc);
        } else if (handling != null) {
            return createHandling(doc);
        }

        return null;
    }

    protected DocumentModel createHandling(DocumentModel doc) {
        DocumentModel handlingDoc = session.createDocumentModel(doc.getPathAsString(), DEFAULT_HANDLING_NAME,
                TYPE_HANDLING);

        Map<String, Serializable> handlingProps = new ObjectMapper().convertValue(handling, Map.class);
        handlingProps.forEach(handlingDoc::setPropertyValue);

        handlingDoc = session.createDocument(handlingDoc);
        DocumentModel fil = session.createDocumentModel(handlingDoc.getPathAsString(), DEFAULT_FIL_NAME, TYPE_FIL);
        Blob blob = new StringBlob(templateContent, "text/html", "UTF-8");
        blob.setFilename("epost.html");
        fil.setPropertyValue(PROP_FIL_TYP, VOC_FILTYP_HUVUDFIL);
        fil.setPropertyValue(PROP_FILE_CONTENT, (Serializable) blob);
        session.createDocument(fil);

        return handlingDoc;
    }

    protected String sendMail(DocumentModel doc) {
        try {
            String from = Framework.getProperty("mail.from");

            Map<String, Object> map = Scripting.initBindings(ctx);

            map.put("Document", doc);
            map.put("docUrl", MailTemplateHelper.getDocumentUrl(doc, "view_documents"));
            map.put("to", to);
            map.put("from", from);
            map.put("cc", cc);
            map.put("bcc", bcc);
            map.put("baseUrl", NotificationServiceHelper.getNotificationService().getServerUrlPrefix());
            map.put("Runtime", Framework.getRuntime());
            map.put("subject", subject);

            List<MailBox> tos = MailBox.fetchPersonsFromList(to, true);
            List<MailBox> froms = MailBox.fetchPersonsFromString(from, true);
            List<MailBox> ccs = MailBox.fetchPersonsFromList(cc, true);
            List<MailBox> bccs = MailBox.fetchPersonsFromList(bcc, true);
            List<MailBox> replytos = MailBox.fetchPersonsFromList(replyto, true);

            var contentType = String.format("text/%s ; charset=utf-8", "html");

            BlobService blobService = Framework.getService(BlobService.class);

            var msg = new MailMessage.Builder(asStringList(tos)).from(asStringList(froms))
                                                                .cc(asStringList(ccs))
                                                                .bcc(asStringList(bccs))
                                                                .replyTo(asStringList(replytos))
                                                                // .attachments(BlobHelper.getBlobs(session, doc,
                                                                // attachedFiles))
                                                                .attachments(blobService.getBlobs(session, doc,
                                                                        attachedFiles))
                                                                .subject(subject)
                                                                .content(templateContent, contentType)
                                                                .build();

            Framework.getService(MailService.class).sendMail(msg);

            addAuditLog(doc, Stream.of(to, cc, bcc).flatMap(List::stream).toList());

            return templateContent;
        } catch (Exception e) {
            throw new NuxeoException(e);
        }
    }

    protected <P> List<String> asStringList(List<P> inputList) {
        return inputList.stream().map(Objects::toString).collect(Collectors.toList());
    }

    protected void addAuditLog(DocumentModel doc, List<String> tos) {
        AuditLogger logger = Framework.getService(AuditLogger.class);

        LogEntry entry = logger.newLogEntry();
        entry.setEventId("mailSent");
        entry.setEventDate(new Date());
        entry.setCategory("Mail");
        entry.setDocUUID(doc.getId());
        entry.setDocPath(doc.getPathAsString());
        entry.setComment(
                "Mail sent to \"" + String.join("; ", tos) + "\" using template \"" + template.getTitle() + "\"");
        entry.setPrincipalName(session.getPrincipal().getName());
        entry.setDocType(doc.getType());
        entry.setRepositoryId(doc.getRepositoryName());
        entry.setDocLifeCycle(doc.getCurrentLifeCycleState());

        logger.addLogEntries(Collections.singletonList(entry));
    }
}