package se.dms.diarium.backend.enrichers;

import static org.nuxeo.ecm.core.io.registry.reflect.Instantiations.SINGLETON;
import static org.nuxeo.ecm.core.io.registry.reflect.Priorities.REFERENCE;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.nuxeo.ecm.core.api.DocumentModel;
import org.nuxeo.ecm.core.io.marshallers.json.enrichers.AbstractJsonEnricher;
import org.nuxeo.ecm.core.io.registry.reflect.Setup;
import org.nuxeo.runtime.api.Framework;

import com.fasterxml.jackson.core.JsonGenerator;
import se.dms.diarium.backend.lifecycle.services.DMSLifecycleService;

@Setup(mode = SINGLETON, priority = REFERENCE)
public class DocumentLifeCycleHistoryEnricher extends AbstractJsonEnricher<DocumentModel> {

    private static final Log LOGGER = LogFactory.getLog(DocumentLifeCycleHistoryEnricher.class);

    public static final String NAME = "documentLifecycleHistory";

    public DocumentLifeCycleHistoryEnricher() {
        super(NAME);
    }

    @Override
    public void write(JsonGenerator jg, DocumentModel document) throws IOException {

        // Enricher data
        Map<String, Object> result = new HashMap<>();

        try {
            DMSLifecycleService dmsLifeCycleService = Framework.getService(DMSLifecycleService.class);

            result = dmsLifeCycleService.getDocumentLifeCycleHistory(document);

        } catch (Exception e) {
            LOGGER.error("Error fetching Lifecycle history from audit :", e);
        } finally {
            jg.writeFieldName(NAME);
            jg.writeObject(result);
        }
    }
}