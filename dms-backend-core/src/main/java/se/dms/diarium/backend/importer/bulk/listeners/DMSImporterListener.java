package se.dms.diarium.backend.importer.bulk.listeners;

import org.nuxeo.ecm.core.api.CoreInstance;
import org.nuxeo.ecm.core.api.CoreSession;
import org.nuxeo.ecm.core.api.repository.RepositoryManager;
import org.nuxeo.ecm.core.event.Event;
import org.nuxeo.ecm.core.event.EventListener;
import org.nuxeo.runtime.api.Framework;

import se.dms.diarium.backend.importer.bulk.services.DMSImporterService;

public class DMSImporterListener implements EventListener {

    @Override
    public void handleEvent(Event event) {
        RepositoryManager repositoryManager = Framework.getService(RepositoryManager.class);
        String repositoryName = repositoryManager.getDefaultRepositoryName();

        Framework.doPrivileged(() -> {
            CoreSession session = CoreInstance.getCoreSession(repositoryName);
            try {
                DMSImporterService importerService = Framework.getService(DMSImporterService.class);
                importerService.startAllImporters(session);
            } finally {
                session.close();
            }
        });

    }
}
