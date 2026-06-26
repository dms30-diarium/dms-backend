package se.dms.diarium.backend.importer.services;

import static se.dms.diarium.backend.constants.DMSConstants.PROP_DC_TITLE;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_IMPORT_ARDATAEXTRAHERAD;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_IMPORT_DATUMNARDATAEXTRAHERADES;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_IMPORT_EXTRAHERADEDATA;

import java.io.Serializable;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.nuxeo.ecm.core.api.CoreSession;
import org.nuxeo.ecm.core.api.DocumentModel;
import org.nuxeo.runtime.model.DefaultComponent;

public class DataExtractionService extends DefaultComponent {
    private static final Log LOGGER = LogFactory.getLog(DataExtractionService.class);

    public DocumentModel extractData(DocumentModel doc) {
        Map<String, Serializable> extraheradeData = new HashMap<>();

        Boolean isDataExtracted = extractArendeNummer(doc, extraheradeData);

        doc.setPropertyValue(PROP_IMPORT_EXTRAHERADEDATA, (Serializable) extraheradeData);
        doc.setPropertyValue(PROP_IMPORT_DATUMNARDATAEXTRAHERADES, new Date());
        doc.setPropertyValue(PROP_IMPORT_ARDATAEXTRAHERAD, isDataExtracted);

        CoreSession session = doc.getCoreSession();
        session.saveDocument(doc);

        return doc;
    }

    private Boolean extractArendeNummer(DocumentModel doc, Map<String, Serializable> extraheradeData) {
        Pattern pattern = Pattern.compile("\\d{4}-\\d{7}");

        // From subject
        Matcher matcher = pattern.matcher((String) doc.getPropertyValue(PROP_DC_TITLE));
        if (matcher.find()) {
            addExtractedDataProperty(extraheradeData, "arendenummer", "ämne", matcher.group());
            return true;
        }
        return false;
    }

    private void addExtractedDataProperty(Map<String, Serializable> extraheradeData, String propertyName,
            String location, String value) {
        Map<String, Serializable> extractedData = new HashMap<>();
        extractedData.put("plats", location);
        extractedData.put("varde", value);

        extraheradeData.put(propertyName, (Serializable) extractedData);
    }

}