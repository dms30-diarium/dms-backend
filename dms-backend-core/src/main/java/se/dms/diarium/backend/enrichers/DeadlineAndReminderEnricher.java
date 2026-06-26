package se.dms.diarium.backend.enrichers;

import static se.dms.diarium.backend.constants.DMSConstants.TYPE_ARENDE;
import static org.nuxeo.ecm.core.io.registry.reflect.Instantiations.SINGLETON;
import static org.nuxeo.ecm.core.io.registry.reflect.Priorities.REFERENCE;

import java.io.IOException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.nuxeo.ecm.core.api.CoreSession;
import org.nuxeo.ecm.core.api.DocumentModel;
import org.nuxeo.ecm.core.api.DocumentModelList;
import org.nuxeo.ecm.core.io.marshallers.json.enrichers.AbstractJsonEnricher;
import org.nuxeo.ecm.core.io.registry.context.RenderingContext.SessionWrapper;
import org.nuxeo.ecm.core.io.registry.reflect.Setup;
import org.nuxeo.ecm.platform.routing.core.impl.GraphRoute;

import com.fasterxml.jackson.core.JsonGenerator;

@Setup(mode = SINGLETON, priority = REFERENCE)
public class DeadlineAndReminderEnricher extends AbstractJsonEnricher<DocumentModel> {

    private static final Log LOGGER = LogFactory.getLog(DeadlineAndReminderEnricher.class);

    public static final String NAME = "deadlineOchPaminnelse";

    public DeadlineAndReminderEnricher() {
        super(NAME);
    }

    @Override
    public void write(JsonGenerator jg, DocumentModel document) throws IOException {
        if (!document.getType().equals(TYPE_ARENDE)) {
            return;
        }

        if (document.getId() == null) {
            return;
        }

        List<Map<String, Serializable>> dates = new ArrayList<Map<String, Serializable>>();

        try (SessionWrapper wrapper = ctx.getSession(document)) {

            DocumentModelList workflows = getWorkflows(wrapper.getSession(), document);

            workflows.forEach(wfDoc -> {
                GraphRoute route = wfDoc.getAdapter(GraphRoute.class);

                if (route.getModelName().equals("DeadlineOchPaminnelse")) {
                    String beskrivning = (String) wfDoc.getPropertyValue("var_DeadlineOchPaminnelse:beskrivning");

                    // Deadline
                    Calendar deadlineDate = (Calendar) wfDoc.getPropertyValue("var_DeadlineOchPaminnelse:deadline");
                    if (deadlineDate != null) {
                        Map<String, Serializable> deadline = new HashMap<String, Serializable>();
                        deadline.put("datum", deadlineDate.toInstant().toString());
                        deadline.put("beskrivning", beskrivning);
                        deadline.put("typ", "deadline");
                        dates.add(deadline);
                    }

                    // Reminder
                    Calendar paminnelseDate = (Calendar) wfDoc.getPropertyValue("var_DeadlineOchPaminnelse:paminnelse");
                    if (paminnelseDate != null) {
                        Map<String, Serializable> paminnelse = new HashMap<String, Serializable>();
                        paminnelse.put("datum", paminnelseDate.toInstant().toString());
                        paminnelse.put("beskrivning", beskrivning);
                        paminnelse.put("typ", "paminnelse");
                        dates.add(paminnelse);
                    }
                }

            });
        } catch (Exception e) {
            LOGGER.error("Error during DeadlineAndReminderEnricher :", e);
        } finally {
            jg.writeFieldName(NAME);
            jg.writeObject(dates);
        }
    }

    /**
     * Return a list of workflows as DocumentModelList having any child documents related to the passed Arende
     * 
     * @param session Current Nuxeo CoreSession
     * @param arende Arende document to check children
     * @return List of workflows
     */
    private DocumentModelList getWorkflows(CoreSession session, DocumentModel arende) {
        List<String> ids = session.getChildren(arende.getRef())
                                  .stream()
                                  .map(DocumentModel::getId)
                                  .collect(Collectors.toList());
        ids.add(arende.getId());

        StringBuilder query = new StringBuilder().append("SELECT * FROM Document")
                                                 .append(" WHERE ecm:isVersion = 0")
                                                 .append(" AND ecm:isTrashed = 0")
                                                 .append(" AND docri:participatingDocuments IN ('")
                                                 .append(String.join("','", ids))
                                                 .append("')");

        return session.query(query.toString());
    }
}