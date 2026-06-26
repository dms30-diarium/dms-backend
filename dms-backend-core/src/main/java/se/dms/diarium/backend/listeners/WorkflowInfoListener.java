package se.dms.diarium.backend.listeners;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.nuxeo.ecm.core.api.CoreSession;
import org.nuxeo.ecm.core.api.DocumentModel;
import org.nuxeo.ecm.core.api.IdRef;
import org.nuxeo.ecm.core.event.Event;
import org.nuxeo.ecm.core.event.EventContext;
import org.nuxeo.ecm.core.event.EventListener;
import org.nuxeo.ecm.core.event.impl.DocumentEventContext;
import org.nuxeo.ecm.platform.routing.core.impl.GraphRoute;
import org.nuxeo.ecm.platform.task.Task;

public class WorkflowInfoListener implements EventListener {
    public static final Log LOGGER = LogFactory.getLog(AboutToCreateOrEditHandling.class);

    @Override
    public void handleEvent(Event event) {
        EventContext ctx = event.getContext();
        if (!(ctx instanceof DocumentEventContext)) {
            return;
        }
        DocumentModel doc = ((DocumentEventContext) ctx).getSourceDocument();
        if (doc == null || doc.isVersion()) {
            return;
        }

        CoreSession session = ctx.getCoreSession();

        Task task = null;
        GraphRoute route = null;
        DocumentModel attachedDoc = doc;

        if (ctx.getProperty("taskInstance") != null) {
            task = (Task) ctx.getProperty("taskInstance");
            route = session.getDocument(new IdRef(task.getProcessId())).getAdapter(GraphRoute.class);
        } else if ("DocumentRoute".equals(doc.getType())) {
            route = doc.getAdapter(GraphRoute.class);
            attachedDoc = route.getAttachedDocumentModels().get(0);
        }

        if (route != null && !route.getModelName().equals("SkickaForGranskning")
                && !route.getModelName().equals("StickaForGodkannande")
                && !route.getModelName().equals("AllmantArbetsflode")) {
            return;
        }

        if (!attachedDoc.hasSchema("arbetsfloden")) {
            return;
        }

        switch (event.getName()) {
        case "afterWorkflowStarted" -> afterWorkflowStarted(session, attachedDoc, task, route);
        case "workflowTaskAssigned" -> workflowTaskAssigned(session, attachedDoc, task, route);
        case "workflowTaskDelegated", "workflowTaskReassigned" -> workflowTaskDelegatedOrReassign(session, attachedDoc,
                task);
        case "workflowTaskCompleted" -> workflowTaskCompleted(session, attachedDoc, task,
                (String) ctx.getProperty("workflowTaskCompletionAction"), route);
        case "workflowCanceled" -> workflowCanceled(session, attachedDoc, (String) ctx.getProperty("wfId"));
        }
    }

    // -------------------------------------------------------------------------
    // Event methods
    // -------------------------------------------------------------------------
    private void afterWorkflowStarted(CoreSession session, DocumentModel attachedDoc, Task task, GraphRoute route) {
        List<Map<String, Serializable>> workflowList = getWorkflowList(attachedDoc);

        if (route != null && route.getModelName().equals("AllmantArbetsflode")) {

            Map<String, Serializable> taskMap = new HashMap<>();
            taskMap.put("uppgift_id", "00000000-0000-0000-0000-000000000000");
            taskMap.put("namn", "Handlaggare");
            taskMap.put("aktorer", (Serializable) Arrays.asList(route.getInitiator()));
            taskMap.put("delegerad_aktorer", new ArrayList<>());
            taskMap.put("atgard", "init");
            taskMap.put("atgard_datum", Calendar.getInstance().getTime());
            taskMap.put("kommentar", route.getVariables().get("ursprungligKommentar"));

            if (workflowList.stream().anyMatch(wf -> wf.get("arbetsflodesid").equals(route.getDocument().getId()))) {
                updateWorkflow(workflowList, route.getDocument().getId(), wf -> {
                    List<Map<String, Serializable>> tasks = getTasks(wf);
                    tasks.add(taskMap);
                    wf.replace("uppgifter", (Serializable) tasks);
                });
            } else {
                Map<String, Serializable> wf = new HashMap<>();
                wf.put("arbetsflodesid", route.getDocument().getId());
                wf.put("arbetsflodesnamn", route.getModelName());
                wf.put("initiativtagare", route.getInitiator());
                wf.put("startdatum", Calendar.getInstance().getTime());
                wf.put("status", "Pagaende");
                wf.put("beskrivning", route.getVariables().get("beskrivning"));
                // TODO Add variabler multi valued with appropriate variables
                wf.put("multipel", route.getVariables().get("multipel"));
                wf.put("uppgifter", (Serializable) List.of(taskMap));
                workflowList.add(wf);
            }

            saveWorkflowList(session, attachedDoc, workflowList);
        }
    }

    private void workflowTaskAssigned(CoreSession session, DocumentModel attachedDoc, Task task, GraphRoute route) {
        List<Map<String, Serializable>> workflowList = getWorkflowList(attachedDoc);

        Map<String, Serializable> taskMap = new HashMap<>();
        taskMap.put("uppgift_id", task.getId());
        taskMap.put("namn", task.getName());
        taskMap.put("aktorer", (Serializable) task.getActors());
        taskMap.put("delegerad_aktorer", new ArrayList<>());

        if (workflowList.stream().anyMatch(wf -> wf.get("arbetsflodesid").equals(task.getProcessId()))) {
            updateWorkflow(workflowList, task.getProcessId(), wf -> {
                List<Map<String, Serializable>> tasks = getTasks(wf);
                tasks.add(taskMap);
                wf.replace("uppgifter", (Serializable) tasks);
            });
        } else {
            Map<String, Serializable> wf = new HashMap<>();
            wf.put("arbetsflodesid", route.getDocument().getId());
            wf.put("arbetsflodesnamn", route.getModelName());
            wf.put("initiativtagare", route.getInitiator());
            wf.put("startdatum", Calendar.getInstance().getTime());
            wf.put("status", "Pagaende");
            wf.put("beskrivning", route.getVariables().get("beskrivning"));
            wf.put("multipel", route.getVariables().get("multipel"));
            wf.put("uppgifter", (Serializable) List.of(taskMap));
            workflowList.add(wf);
        }

        saveWorkflowList(session, attachedDoc, workflowList);
    }

    private void workflowTaskDelegatedOrReassign(CoreSession session, DocumentModel attachedDoc, Task task) {
        List<Map<String, Serializable>> workflowList = getWorkflowList(attachedDoc);

        updateTask(workflowList, task.getProcessId(), task.getId(), taskMap -> {
            taskMap.put("aktorer", (Serializable) task.getActors());
            taskMap.put("delegerad_aktorer", (Serializable) task.getDelegatedActors());
        });

        saveWorkflowList(session, attachedDoc, workflowList);
    }

    private void workflowTaskCompleted(CoreSession session, DocumentModel attachedDoc, Task task, String action,
            GraphRoute route) {
        List<Map<String, Serializable>> workflowList = getWorkflowList(attachedDoc);
        updateTask(workflowList, task.getProcessId(), task.getId(), taskMap -> {
            taskMap.put("atgard", action);
            taskMap.put("atgard_datum", Calendar.getInstance().getTime());
            taskMap.put("kommentar", route.getNode(task.getType()).getVariables().get("kommentar"));
        });

        // Is workflow done ?
        if (route.isDone()) {
            updateWorkflow(workflowList, route.getDocument().getId(), wf -> {
                wf.put("slutdatum", Calendar.getInstance().getTime());
                wf.replace("status", "Avslutad");
            });
        }

        saveWorkflowList(session, attachedDoc, workflowList);
    }

    private void workflowCanceled(CoreSession session, DocumentModel attachedDoc, String wfId) {
        List<Map<String, Serializable>> workflowList = getWorkflowList(attachedDoc);

        updateWorkflow(workflowList, wfId, wf -> {
            wf.put("slutdatum", Calendar.getInstance().getTime());
            wf.replace("status", "Avbokad");
        });

        saveWorkflowList(session, attachedDoc, workflowList);
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------
    private List<Map<String, Serializable>> getWorkflowList(DocumentModel doc) {
        List<Map<String, Serializable>> workflowList = (List<Map<String, Serializable>>) doc.getPropertyValue(
                "arbetsfloden:arbetsfloden");
        return workflowList != null ? workflowList : new ArrayList<>();
    }

    private void saveWorkflowList(CoreSession session, DocumentModel doc,
            List<Map<String, Serializable>> workflowList) {
        doc.setPropertyValue("arbetsfloden:arbetsfloden", (Serializable) workflowList);
        session.saveDocument(doc);
    }

    private void updateWorkflow(List<Map<String, Serializable>> workflowList, String workflowId,
            Consumer<Map<String, Serializable>> consumer) {
        workflowList.stream().filter(wf -> wf.get("arbetsflodesid").equals(workflowId)).findFirst().ifPresent(consumer);
    }

    private List<Map<String, Serializable>> getTasks(Map<String, Serializable> wf) {
        return (List<Map<String, Serializable>>) wf.get("uppgifter");
    }

    private void updateTask(List<Map<String, Serializable>> workflowList, String workflowId, String taskId,
            Consumer<Map<String, Serializable>> consumer) {
        updateWorkflow(workflowList, workflowId, wf -> {
            getTasks(wf).stream().filter(task -> task.get("uppgift_id").equals(taskId)).findFirst().ifPresent(consumer);
        });
    }
}