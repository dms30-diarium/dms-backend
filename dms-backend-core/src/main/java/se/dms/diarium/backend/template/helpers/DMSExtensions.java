package se.dms.diarium.backend.template.helpers;

import static se.dms.diarium.backend.constants.DMSConstants.PROP_FIL_MALLEGENSKAPER;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_HANDLING;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_UTKAST;
import static org.nuxeo.ecm.automation.features.SuggestConstants.DEFAULT_LANG;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

import org.nuxeo.common.utils.i18n.I18NUtils;
import org.nuxeo.ecm.core.api.DocumentModel;
import org.nuxeo.ecm.core.api.IdRef;
import org.nuxeo.ecm.platform.usermanager.UserManager;
import org.nuxeo.runtime.api.Framework;
import org.nuxeo.template.api.context.DocumentWrapper;

public class DMSExtensions {

    protected final DocumentModel doc;

    protected final DocumentWrapper nuxeoWrapper;

    public DMSExtensions(DocumentModel doc, DocumentWrapper nuxeoWrapper) {
        this.doc = doc;
        this.nuxeoWrapper = nuxeoWrapper;
    }

    public DocumentModel getDocument(String id) {
        return id != null && doc.getCoreSession().exists(new IdRef(id))
                ? doc.getCoreSession().getDocument(new IdRef(id))
                : null;
    }

    public String getDocumentTitle(String id) {
        return getDocument(id) != null ? getDocument(id).getTitle() : "";
    }

    public String getLabel(String prefix, String key) {
        if (prefix != null && !prefix.isEmpty()) {
            return I18NUtils.getMessageString("messages", prefix + key, new Object[0], new Locale(DEFAULT_LANG));
        }
        return I18NUtils.getMessageString("messages", key, new Object[0], new Locale(DEFAULT_LANG));
    }

    public DocumentModel getAncestor(String type) {
        return getAncestor(doc, type);
    }

    public DocumentModel getAncestor(DocumentModel document, String type) {
        return doc.getCoreSession()
                  .getParentDocuments(document.getRef())
                  .stream()
                  .filter(doc -> doc.getType().equals(type))
                  .findFirst()
                  .orElse(null);
    }

    public List<DocumentModel> getChildren(String type) {
        return getChildren(doc, type);
    }

    public List<DocumentModel> getChildren(DocumentModel document, String type) {
        return doc.getCoreSession().getChildren(document.getRef(), type);
    }

    public List<DocumentModel> getHandlingar() {
        return doc.getCoreSession().getChildren(doc.getRef(), TYPE_HANDLING);
    }

    public List<DocumentModel> getUtkast() {
        return doc.getCoreSession().getChildren(doc.getRef(), TYPE_UTKAST);
    }

    // Handling Avsandare > handling:avsandare/namn
    // Handling Mottagare > handling:mottagare/namn
    public String getSubPropertyListAsString(DocumentModel document, String property, String subProperty) {
        List<Map<String, Serializable>> value = (List<Map<String, Serializable>>) document.getPropertyValue(property);
        return value != null ? value.stream().map(map -> (String) map.get("namn")).collect(Collectors.joining(", "))
                : "";
    }

    public String getSubProperty(DocumentModel doc, String property, String subProperty) {
        String value = (String) ((Map<String, Serializable>) doc.getPropertyValue(property)).get(subProperty);
        return value != null ? value : "";
    }

    public String getTemplateProperty(String propertyName) {
        List<Map<String, Serializable>> templateProperties = (List<Map<String, Serializable>>) doc.getPropertyValue(
                PROP_FIL_MALLEGENSKAPER);

        return templateProperties.stream()
                                 .filter(prop -> prop.get("nyckel").equals(propertyName))
                                 .findFirst()
                                 .map(prop -> (String) prop.get("varde"))
                                 .orElse("");
    }

    public String getCurrentDate() {
        return new SimpleDateFormat("MM/dd/yyyy").format(Calendar.getInstance().getTime());
    }

    public String getCurrentUser() {
        return getFullName(doc.getCoreSession().getPrincipal().getName());
    }

    public String getFullName(String username) {
        UserManager userManager = Framework.getService(UserManager.class);
        DocumentModel user = userManager.getUserModel(username);
        String firstName = (String) user.getPropertyValue("firstName");
        String lastName = (String) user.getPropertyValue("lastName");

        return firstName != null || lastName != null ? firstName + " " + lastName : username;
    }
}
