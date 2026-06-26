package se.dms.diarium.backend.importer.bulk.services;

import static se.dms.diarium.backend.constants.DMSConstants.PROP_IMPORTORSMAPP_AKTIV;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_IMPORTORSMAPP_KALLVAG;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_IMPORTFIL;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_IMPORTMAPP;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.nuxeo.ecm.core.api.CoreSession;
import org.nuxeo.ecm.core.api.DocumentModel;
import org.nuxeo.ecm.core.api.DocumentModelList;
import org.nuxeo.ecm.core.api.NuxeoException;
import org.nuxeo.ecm.platform.importer.service.DefaultImporterService;
import org.nuxeo.ecm.platform.importer.source.FileSourceNode;
import org.nuxeo.elasticsearch.api.ElasticSearchService;
import org.nuxeo.elasticsearch.query.NxQueryBuilder;
import org.nuxeo.runtime.api.Framework;
import org.nuxeo.runtime.model.DefaultComponent;

import se.dms.diarium.backend.importer.bulk.factories.DMSDocumentModelFactory;

public class DMSImporterService extends DefaultComponent {

    public void startAllImporters(CoreSession session) {
        ElasticSearchService es = Framework.getService(ElasticSearchService.class);
        DocumentModelList importFolders = es.query(new NxQueryBuilder(session).nxql(buildQuery()).limit(1000));

        importFolders.forEach(this::startImporter);
    }

    public void startImporter(DocumentModel targetFolder) {
        String sourceFolderPath = (String) targetFolder.getPropertyValue(PROP_IMPORTORSMAPP_KALLVAG);

        if (sourceFolderPath == null) {
            throw new NuxeoException("Source folder path is null");
        }

        Path sourcePath = Paths.get(sourceFolderPath);
        if (!Files.exists(sourcePath)) {
            throw new NuxeoException("Source folder does not exist: " + sourcePath);
        }

        int nbThreads = Integer.parseInt(Framework.getProperty("dms_importer.threads_number", "5"));
        int transactionSize = Integer.parseInt(Framework.getProperty("dms_importer.transaction_size", "10"));

        DefaultImporterService importerService = Framework.getService(DefaultImporterService.class);
        importerService.setSourceNodeClass(FileSourceNode.class);
        importerService.setDocModelFactoryClass(DMSDocumentModelFactory.class);
        importerService.setLeafDocType(TYPE_IMPORTFIL);
        importerService.setFolderishDocType(TYPE_IMPORTMAPP);
        importerService.setEnablePerfLogging(false);

        importerService.importDocuments(targetFolder.getPathAsString(), sourceFolderPath, true, transactionSize,
                nbThreads);
    }

    private String buildQuery() {
        StringBuilder sb = new StringBuilder();
        sb.append("SELECT * FROM ")
          .append(TYPE_IMPORTMAPP)
          .append(" WHERE ")
          .append(PROP_IMPORTORSMAPP_AKTIV)
          .append(" = 1 AND ecm:isTrashed = 0");
        return sb.toString();
    }
}
