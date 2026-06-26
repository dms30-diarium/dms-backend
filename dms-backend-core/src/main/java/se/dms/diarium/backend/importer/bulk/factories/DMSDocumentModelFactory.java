package se.dms.diarium.backend.importer.bulk.factories;

import static se.dms.diarium.backend.constants.DMSConstants.PROP_DC_TITLE;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_FILE_CONTENT;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_IMPORTORSMAPP_FELKATALOGENSSOKVAG;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_IMPORTORSMAPP_SOKVAG;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_IMPORTFIL;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.nuxeo.ecm.core.api.CoreSession;
import org.nuxeo.ecm.core.api.DocumentModel;
import org.nuxeo.ecm.core.api.NuxeoException;
import org.nuxeo.ecm.core.api.PathRef;
import org.nuxeo.ecm.core.api.impl.blob.FileBlob;
import org.nuxeo.ecm.platform.importer.factories.DefaultDocumentModelFactory;
import org.nuxeo.ecm.platform.importer.source.SourceNode;

public class DMSDocumentModelFactory extends DefaultDocumentModelFactory {
    private static final Log LOGGER = LogFactory.getLog(DMSDocumentModelFactory.class);

    public DMSDocumentModelFactory() {
    }

    public DMSDocumentModelFactory(String folderishType, String leafType) {
    }

    public DocumentModel createLeafNode(CoreSession session, DocumentModel parent, SourceNode node) {
        DocumentModel doc = null;
        try {
            File file = new File(node.getSourcePath());

            String filename = file.getName();

            if (session.exists(new PathRef(parent.getPathAsString() + "/" + filename))) {
                throw new NuxeoException("File already exists: " + filename);
            } else {
                doc = session.createDocumentModel(parent.getPathAsString(), filename, TYPE_IMPORTFIL);
                doc.setPropertyValue(PROP_DC_TITLE, filename);
                doc.setPropertyValue(PROP_FILE_CONTENT, new FileBlob(file));
                doc = session.createDocument(doc);

                String successFolderPathStr = (String) parent.getPropertyValue(PROP_IMPORTORSMAPP_SOKVAG);
                if (successFolderPathStr != null) {
                    Path successFolderPath = Paths.get(successFolderPathStr);
                    if (Files.exists(successFolderPath)) {
                        Files.move(Paths.get(node.getSourcePath()), Path.of(successFolderPathStr, node.getName()));
                    }
                }
            }

        } catch (Exception e) {
            try {
                String errorFolderPathStr = (String) parent.getPropertyValue(PROP_IMPORTORSMAPP_FELKATALOGENSSOKVAG);
                if (errorFolderPathStr != null) {
                    Path errorFolderPath = Paths.get(errorFolderPathStr);
                    if (Files.exists(errorFolderPath)) {
                        Files.move(Paths.get(node.getSourcePath()), Path.of(errorFolderPathStr, node.getName()));
                    }
                }
            } catch (Exception e2) {
                LOGGER.error(e2.getMessage(), e2);
            }

            LOGGER.error(e);
        }

        return doc;
    }
}
