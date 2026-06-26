package se.dms.diarium.backend.mail.operations;

import static se.dms.diarium.backend.constants.DMSConstants.PROP_EPOSTMALL_AMNE;

import java.io.IOException;
import java.util.Map;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.json.JSONObject;
import org.nuxeo.ecm.automation.OperationContext;
import org.nuxeo.ecm.automation.OperationException;
import org.nuxeo.ecm.automation.core.annotations.Context;
import org.nuxeo.ecm.automation.core.annotations.Operation;
import org.nuxeo.ecm.automation.core.annotations.OperationMethod;
import org.nuxeo.ecm.automation.core.annotations.Param;
import org.nuxeo.ecm.automation.core.operations.notification.MailTemplateHelper;
import org.nuxeo.ecm.automation.core.scripting.Scripting;
import org.nuxeo.ecm.core.api.CoreSession;
import org.nuxeo.ecm.core.api.DocumentModel;
import org.nuxeo.ecm.core.api.NuxeoException;
import org.nuxeo.ecm.core.api.impl.blob.StringBlob;
import org.nuxeo.ecm.platform.ec.notification.service.NotificationServiceHelper;
import org.nuxeo.runtime.api.Framework;

import se.dms.diarium.backend.constants.DMSConstants;
import se.dms.diarium.backend.template.services.TemplateService;

import freemarker.template.TemplateException;

@Operation(id = GetRenderedMailTemplate.ID, category = DMSConstants.DMS_OPERATION_CATEGORY_MAIL, label = GetRenderedMailTemplate.LABEL, description = GetRenderedMailTemplate.DESCRIPTION)
public class GetRenderedMailTemplate {

    private static final Log LOGGER = LogFactory.getLog(GetRenderedMailTemplate.class);

    public static final String ID = DMSConstants.DMS_OPERATION_CATEGORY_MAIL + ".GetRenderedMailTemplate";

    public static final String LABEL = "Mail - Get Rendered Mail Template";

    public static final String DESCRIPTION = "";

    @Context
    protected CoreSession session;

    @Context
    protected OperationContext ctx;

    @Param(name = "template", required = true)
    protected DocumentModel template;

    @OperationMethod()
    public StringBlob run(DocumentModel doc) {
        String subject = "";
        String content = "";
        try {
            Map<String, Object> map = Scripting.initBindings(ctx);
            map.put("Document", doc);
            map.put("docUrl", MailTemplateHelper.getDocumentUrl(doc, "view_documents"));
            map.put("baseUrl", NotificationServiceHelper.getNotificationService().getServerUrlPrefix());
            map.put("Runtime", Framework.getRuntime());

            subject = getSubject(map);
            TemplateService templateService = Framework.getService(TemplateService.class);
            content = templateService.renderHTML(templateService.getTemplateString(template), map);
            // content = TemplateHelper.renderHTML(TemplateHelper.getTemplateString(template), map);

        } catch (Exception e) {
            throw new NuxeoException(e);
        }

        JSONObject result = new JSONObject();
        result.put("subject", subject);
        result.put("content", content);

        return new StringBlob(result.toString(), "application/json");
    }

    protected String getSubject(Map<String, Object> map) throws TemplateException, IOException, OperationException {
        String subjectTemplate = (String) template.getPropertyValue(PROP_EPOSTMALL_AMNE);
        TemplateService templateService = Framework.getService(TemplateService.class);
        return templateService.renderHTML(subjectTemplate, map);
        // return TemplateHelper.renderHTML(subjectTemplate, map);
    }

}