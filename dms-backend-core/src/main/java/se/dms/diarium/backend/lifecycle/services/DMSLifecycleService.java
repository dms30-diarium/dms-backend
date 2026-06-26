package se.dms.diarium.backend.lifecycle.services;

import static se.dms.diarium.backend.constants.DMSConstants.LF_STATE_ARENDE_REGISTRERAT;
import static se.dms.diarium.backend.constants.DMSConstants.LF_STATE_HANDLING_DIARIEFORD;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_ARENDE;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_HANDLING;
import static se.dms.diarium.backend.constants.DMSConstants.VOC_BEHORIGHETSSTATUS;
import static se.dms.diarium.backend.constants.DMSConstants.VOC_HANDLAGGNINGSSTATUS;

import java.io.IOException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.nuxeo.common.utils.DateUtils;
import org.nuxeo.ecm.core.api.DocumentModel;
import org.nuxeo.ecm.core.api.DocumentModelList;
import org.nuxeo.ecm.core.api.SortInfo;
import org.nuxeo.ecm.core.api.event.DocumentEventTypes;
import org.nuxeo.ecm.core.lifecycle.LifeCycle;
import org.nuxeo.ecm.core.lifecycle.LifeCycleService;
import org.nuxeo.ecm.core.lifecycle.LifeCycleState;
import org.nuxeo.ecm.core.lifecycle.LifeCycleTransition;
import org.nuxeo.ecm.directory.Directory;
import org.nuxeo.ecm.directory.Session;
import org.nuxeo.ecm.directory.api.DirectoryService;
import org.nuxeo.ecm.platform.audit.api.LogEntry;
import org.nuxeo.ecm.platform.query.api.PageProvider;
import org.nuxeo.ecm.platform.query.api.PageProviderDefinition;
import org.nuxeo.ecm.platform.query.api.PageProviderService;
import org.nuxeo.runtime.api.Framework;
import org.nuxeo.runtime.model.DefaultComponent;

public class DMSLifecycleService extends DefaultComponent {

    private static final Logger log = LogManager.getLogger(DMSLifecycleService.class);

    /**
     * @param session
     * @param document
     * @return
     * @throws IOException
     */
    public Map<String, Object> getLifeCycleTransitions(DocumentModel document) throws IOException {

        // Build response
        Map<String, Object> result = new HashMap<>();

        if (!document.getType().equals(TYPE_ARENDE) && !document.getType().equals(TYPE_HANDLING)) {
            return result;
        }

        if (document.getId() == null) {
            return result;
        }

        Collection<String> transitions = document.getAllowedStateTransitions();

        result.put("currentState", document.getCurrentLifeCycleState());
        result.put("currentStateLabel", "label.ui.state." + document.getCurrentLifeCycleState());
        result.put("allowedTransitions", new ArrayList<>(transitions));

        // Destination state
        LifeCycleService lcs = Framework.getService(LifeCycleService.class);
        LifeCycle lc = lcs.getLifeCycleByName(document.getLifeCyclePolicy());
        LifeCycleState state = lc.getStateByName(document.getCurrentLifeCycleState());

        List<Map<String, String>> details = state.getAllowedStateTransitions().stream().map(tName -> {
            LifeCycleTransition t = lc.getTransitionByName(tName);
            Map<String, String> m = new HashMap<>();
            m.put("name", t.getName());
            m.put("destinationState", t.getDestinationStateName());
            m.put("destinationStateLabel", "label.ui.state." + t.getDestinationStateName());

            return m;
        }).collect(Collectors.toList());

        result.put("transitions", details);

        return result;
        // return Blobs.createJSONBlobFromValue(result);
    }

    /**
     * @param session
     * @param document
     * @return
     * @throws IOException
     */
    public Map<String, Object> getDocumentLifeCycleHistory(DocumentModel document) throws IOException {

        // Build response
        Map<String, Object> result = new HashMap<>();

        if (!document.getType().equals(TYPE_ARENDE) && !document.getType().equals(TYPE_HANDLING)) {
            return result;
        }

        if (document.getId() == null) {
            return result;
        }

        PageProviderService pps = Framework.getService(PageProviderService.class);

        DocumentModel searchDoc = document.getCoreSession().createDocumentModel("BasicAuditSearch");

        PageProvider<?> pp;
        List<LogEntry> logEntries;

        PageProviderDefinition ppdef = pps.getPageProviderDefinition("DOCUMENT_HISTORY_PROVIDER");

        List<SortInfo> sorts = List.of(new SortInfo("id", true));

        pp = pps.getPageProvider("DOCUMENT_HISTORY_PROVIDER", sorts, 500L, 0L, new HashMap<>(), document);
        pp.setSearchDocumentModel(searchDoc);

        // filter on eventId
        searchDoc.setPropertyValue("basicauditsearch:eventIds",
                new String[] { "documentCreated", "lifecycle_transition_event" });
        searchDoc.setPropertyValue("basicauditsearch:eventCategories", null);
        pp.setSearchDocumentModel(searchDoc);
        logEntries = (List<LogEntry>) pp.getCurrentPage();

        result.put("currentState", document.getCurrentLifeCycleState());
        result.put("currentStateLabel", "label.ui.state." + document.getCurrentLifeCycleState());

        String directoryName = document.getType().equals(TYPE_ARENDE) ? VOC_BEHORIGHETSSTATUS : VOC_HANDLAGGNINGSSTATUS;

        List<Map<String, Object>> rows = getValuesFromDirectory(directoryName);
        Map<String, Map<String, Object>> details = new HashMap<String, Map<String, Object>>();

        int orderInt = 1;
        for (Map<String, Object> row : rows) {

            Map<String, Object> detail = new HashMap<>();

            String stateName = (String) row.get("id");

            detail.put("state", stateName);
            detail.put("stateLabel", "label.ui.state." + stateName);
            detail.put("date", null);
            detail.put("principalName", null);
            detail.put("order", orderInt);
            detail.put("reached", false);

            details.put(stateName, detail);
            orderInt++;
        }

        for (LogEntry logEntry : logEntries) {
            String stateName;
            if (DocumentEventTypes.DOCUMENT_CREATED.equals(logEntry.getEventId())
                    && document.getType().equals(TYPE_ARENDE)) {
                stateName = LF_STATE_ARENDE_REGISTRERAT;
            } else if (DocumentEventTypes.DOCUMENT_CREATED.equals(logEntry.getEventId())
                    && document.getType().equals(TYPE_HANDLING)) {
                stateName = LF_STATE_HANDLING_DIARIEFORD;
            } else {
                stateName = logEntry.getDocLifeCycle();
            }

            if (details.containsKey(stateName)) {
                Map<String, Object> detail = details.get(stateName);
                detail.put("date", DateUtils.formatISODateTime(logEntry.getEventDate()));
                detail.put("principalName", logEntry.getPrincipalName());
                detail.put("reached", true);
                details.put(stateName, detail);
            }
        }

        result.put("history", details.values());

        return result;
    }

    protected List<Map<String, Object>> getValuesFromDirectory(String directoryName) {

        DirectoryService directoryService = Framework.getService(DirectoryService.class);
        Directory directory = directoryService.getDirectory(directoryName);
        try (Session session = directory.getSession()) {
            DocumentModelList entries = session.query(new HashMap<String, Serializable>());
            List<Map<String, Object>> rows = new ArrayList<>();
            for (DocumentModel entry : entries) {
                Map<String, Object> obj = new LinkedHashMap<>();
                obj.put("id", entry.getId());
                obj.put("ordering", (Long) entry.getPropertyValue("ordering"));
                rows.add(obj);
            }
            rows.sort((a, b) -> {
                Object oa = a.get("ordering");
                Object ob = b.get("ordering");
                int ia = oa == null ? Integer.MAX_VALUE : ((Number) oa).intValue();
                int ib = ob == null ? Integer.MAX_VALUE : ((Number) ob).intValue();
                return Integer.compare(ia, ib);
            });
            return rows;
        }
    }

}
