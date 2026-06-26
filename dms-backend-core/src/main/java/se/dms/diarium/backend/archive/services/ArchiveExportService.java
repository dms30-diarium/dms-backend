package se.dms.diarium.backend.archive.services;

import static se.dms.diarium.backend.constants.DMSConstants.PROP_ARKIVAR_AR;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_ARKIV_ARENDEUIDS;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_ARKIV_EXPORTPROFILID;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_ARKIV_EXPORTVAG;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_ARKIV_MYNDIGHET;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_ARKIV_NXQLQUERY;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_ARKIV_STATUS;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_ARKIV;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_ARKIVAR;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_ARKIVUTRYMME;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_MYNDIGHET;
import static javax.servlet.http.HttpServletResponse.SC_CONFLICT;
import static javax.servlet.http.HttpServletResponse.SC_NOT_FOUND;
import static org.nuxeo.ecm.platform.dublincore.constants.DublinCoreConstants.DUBLINCORE_TITLE_PROPERTY;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.nuxeo.ecm.core.api.Blob;
import org.nuxeo.ecm.core.api.CoreSession;
import org.nuxeo.ecm.core.api.DocumentModel;
import org.nuxeo.ecm.core.api.DocumentModelList;
import org.nuxeo.ecm.core.api.IdRef;
import org.nuxeo.ecm.core.api.NuxeoException;
import org.nuxeo.ecm.core.schema.DocumentType;
import org.nuxeo.ecm.core.schema.types.Field;
import org.nuxeo.ecm.core.schema.types.ListType;
import org.nuxeo.ecm.directory.Directory;
import org.nuxeo.ecm.directory.DirectoryEntryResolver;
import org.nuxeo.ecm.directory.Session;
import org.nuxeo.ecm.directory.api.DirectoryService;
import org.nuxeo.runtime.api.Framework;
import org.nuxeo.runtime.model.DefaultComponent;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import se.dms.diarium.backend.archive.model.ArchiveExportEntries;
import se.dms.diarium.backend.archive.model.ArchiveExportOptions;
import se.dms.diarium.backend.archive.model.ArchiveExportedArende;
import se.dms.diarium.backend.archive.model.ArchiveExportedFil;
import se.dms.diarium.backend.archive.model.ArchiveExportedFil.BlobInfo;
import se.dms.diarium.backend.archive.model.ArchiveExportedHandling;
import se.dms.diarium.backend.archive.model.ArchiveExportedMyndighet;

public class ArchiveExportService extends DefaultComponent {

    private static final Logger log = LogManager.getLogger(ArchiveExportService.class);

    /**
     * @param session
     * @param archiveExportEntries
     * @return
     * @throws IOException
     */
    public DocumentModel initArchiveExport(CoreSession session, ArchiveExportEntries archiveExportEntries)
            throws IOException {

        // Agency domain
        DocumentModel myndighetDomain = null;
        // Archive domain
        DocumentModel arkivutrymmeFolder = null;
        // Archive folder per year
        DocumentModel arkivArMappFolder = null;
        // archive object to create
        DocumentModel arkivDocument;
        // Current date
        LocalDateTime locaDateTimeNow = LocalDateTime.now();
        int currentYear = LocalDateTime.now().getYear();

        // Fetch myndighet domain
        myndighetDomain = session.getDocument(new IdRef(archiveExportEntries.myndighetUid()));

        if (myndighetDomain == null || !TYPE_MYNDIGHET.equals(myndighetDomain.getDocumentType().getName())) {
            throw new NuxeoException(
                    TYPE_MYNDIGHET + " domain is not available/found with id " + archiveExportEntries.myndighetUid(),
                    SC_NOT_FOUND);
        }

        // Fetch folder to store in
        DocumentModelList arkivutrymmeFolderList = session.getChildren(myndighetDomain.getRef(), TYPE_ARKIVUTRYMME);

        if (arkivutrymmeFolderList == null || arkivutrymmeFolderList.size() == 0 || arkivutrymmeFolderList.size() > 1) {
            throw new NuxeoException(TYPE_ARKIVUTRYMME + " folder not found for domain " + myndighetDomain.getTitle(),
                    SC_NOT_FOUND);
        }
        if (arkivutrymmeFolderList.size() > 1) {
            throw new NuxeoException("Multiple " + TYPE_ARKIVUTRYMME
                    + " folders are available (should be unique) for domain " + myndighetDomain.getTitle(),
                    SC_CONFLICT);
        }

        // Fetch first and unique entry for Arkivutrymme
        arkivutrymmeFolder = arkivutrymmeFolderList.get(0);

        // Check if year folder is found or create it if necessary
        DocumentModelList arkivArMappFolderList = session.getChildren(arkivutrymmeFolder.getRef(), TYPE_ARKIVAR);

        if (arkivArMappFolderList != null && arkivArMappFolderList.size() > 0) {
            // At least one folder for a year, now checking if the year is the expected one
            // (current year)
            for (DocumentModel tmpArkivArMappFolder : arkivArMappFolderList) {
                int tmpYear = ((Long) tmpArkivArMappFolder.getProperty(PROP_ARKIVAR_AR).getValue()).intValue();
                if (currentYear == tmpYear) {
                    arkivArMappFolder = tmpArkivArMappFolder;
                    break;
                }
            }
        }

        // Check if arkivArMappFolder s not been found has not been found (null) so
        // created it
        if (arkivArMappFolder == null) {
            // Archive folder for the current year not found, create folder per current year
            arkivArMappFolder = session.createDocumentModel(arkivutrymmeFolder.getPathAsString(),
                    String.valueOf(LocalDateTime.now().getYear()), TYPE_ARKIVAR);
            arkivArMappFolder.setPropertyValue(DUBLINCORE_TITLE_PROPERTY,
                    String.valueOf(LocalDateTime.now().getYear()));
            arkivArMappFolder.setPropertyValue(PROP_ARKIVAR_AR, locaDateTimeNow.getYear());
            arkivArMappFolder = session.createDocument(arkivArMappFolder);
        }

        // List of arende UIDs
        List<String> arendeUidsList = null;
        // Check list of selected Arende UIDS
        if (StringUtils.isNotBlank(archiveExportEntries.arendeUids())) {
            arendeUidsList = Arrays.asList(archiveExportEntries.arendeUids().split(","));
        }

        // ExportPath
        String rootExportPathAsString = Framework.getProperty("dms.archive.export.path", "/tmp/archive-export");
        String randomValue = UUID.randomUUID().toString();
        Path exportPath = Path.of(rootExportPathAsString + File.separator + randomValue);
        Files.createDirectories(exportPath);

        // Build the document
        String arkivDocumentTitle = "ArkivExport_"
                + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
        arkivDocument = session.createDocumentModel(arkivArMappFolder.getPathAsString(), arkivDocumentTitle,
                TYPE_ARKIV);
        arkivDocument.setPropertyValue(DUBLINCORE_TITLE_PROPERTY, arkivDocumentTitle);
        arkivDocument.setPropertyValue(PROP_ARKIV_EXPORTVAG, exportPath.toFile().getAbsolutePath());
        arkivDocument.setPropertyValue(PROP_ARKIV_ARENDEUIDS, (Serializable) arendeUidsList);
        arkivDocument.setPropertyValue(PROP_ARKIV_MYNDIGHET, myndighetDomain.getId());
        arkivDocument.setPropertyValue(PROP_ARKIV_NXQLQUERY, archiveExportEntries.nxqlQuery());
        arkivDocument.setPropertyValue(PROP_ARKIV_EXPORTPROFILID, archiveExportEntries.exportProfileId());
        arkivDocument.setPropertyValue(PROP_ARKIV_STATUS, "initialiserad");
        return session.createDocument(arkivDocument);
    }

    /**
     * @param session
     * @param arkivExportDocumentId
     * @return
     * @throws IOException
     */
    public DocumentModel runArchiveExport(CoreSession session, String arkivExportDocumentId) throws IOException {

        // Arkiv document
        DocumentModel arkivDocument = session.getDocument(new IdRef(arkivExportDocumentId));

        // Possible export options, to be refined
        ArchiveExportOptions options = ArchiveExportOptions.defaults();

        // List of arende UIDs
        String[] arendeUids = (String[]) arkivDocument.getPropertyValue(PROP_ARKIV_ARENDEUIDS);
        List<String> arendeUidslist = arendeUids != null ? Arrays.asList(arendeUids) : List.of();

        // NXQL query
        String nxqlQuery = (String) arkivDocument.getPropertyValue(PROP_ARKIV_NXQLQUERY);

        // ExportPath from Export document property
        String rootExportPathAsString = Framework.getProperty("dms.archive.export.path", "/tmp/archive-export");
        String exportPathAsString = (String) arkivDocument.getPropertyValue(PROP_ARKIV_EXPORTVAG);
        Path exportPath = Path.of(exportPathAsString);

        // Case this property as empty/null (should not occur but if manually modified)
        boolean emptyExportPath = false;
        if (StringUtils.isBlank(exportPathAsString)) {
            // ExportPath
            String randomValue = UUID.randomUUID().toString();
            exportPath = Path.of(rootExportPathAsString + File.separator + randomValue);
            Files.createDirectories(exportPath);
            emptyExportPath = true;
        }

        // List of exported cases
        List<ArchiveExportedArende> exportedArendeList = new ArrayList<>();

        for (String arendeUid : arendeUidslist) {
            try {
                DocumentModel caseDoc = session.getDocument(new IdRef(arendeUid));
                ArchiveExportedArende exported = exportSingleCase(session, caseDoc, exportPath, options);
                exportedArendeList.add(exported);
                log.info("Exported case {} ({}) → {}", arendeUid, caseDoc.getTitle(), exported.getExportDirectory());
            } catch (Exception e) {
                log.error("Failed to export case {}", arendeUid, e);
                ArchiveExportedArende failed = new ArchiveExportedArende();
                failed.setUid(arendeUid);
                failed.addWarning("Export failed: " + e.getMessage());
                exportedArendeList.add(failed);
            }
        }

        writeJson(exportPath.resolve("full.json"), exportedArendeList);
        // Update status
        if (emptyExportPath) {
            arkivDocument.setPropertyValue(PROP_ARKIV_EXPORTVAG, exportPath.toFile().getAbsolutePath());
        }
        arkivDocument.setPropertyValue(PROP_ARKIV_STATUS, "exported");
        arkivDocument = session.saveDocument(arkivDocument);
        return arkivDocument;
    }

    private ArchiveExportedArende exportSingleCase(CoreSession session, DocumentModel caseDoc, Path exportRoot,
            ArchiveExportOptions options) throws IOException {

        Map<String, Object> caseDocMyndighetProperties;

        ArchiveExportedArende exportedCase = new ArchiveExportedArende();
        exportedCase.setRepository(caseDoc.getRepositoryName());
        exportedCase.setUid(caseDoc.getId());
        exportedCase.setNuxeoPath(caseDoc.getPathAsString());
        exportedCase.setDocumentType(caseDoc.getType());
        exportedCase.setExportedAt(Date.from(Instant.now()));

        // Collect all properties
        Map<String, Object> properties = collectProperties(caseDoc);
        exportedCase.setProperties(properties);

        // Create directory: exportRoot/{uid}/
        String safeName = sanitizeFilename(caseDoc.getId());
        Path caseDir = exportRoot.resolve(safeName);
        Files.createDirectories(caseDir);
        exportedCase.setExportDirectory(caseDir);

        // Retrieve information for Myndighet
        List<DocumentModel> caseDocParents = session.getParentDocuments(caseDoc.getRef());

        for (DocumentModel caseDocParent : caseDocParents) {
            if (TYPE_MYNDIGHET.equals(caseDocParent.getDocumentType().getName())) {

                ArchiveExportedMyndighet exportedMyndighet = new ArchiveExportedMyndighet();
                caseDocMyndighetProperties = collectProperties(caseDocParent);
                exportedMyndighet.setProperties(caseDocMyndighetProperties);

                writeJson(caseDir.resolve("myndighet.json"), exportedMyndighet);
            }
        }

        // Write metadata
        if (options.isIncludeJson()) {
            writeJson(caseDir.resolve("arende.json"), exportedCase);
        }
        if (options.isIncludeDcXml()) {
            // writeDcXml(metaDir.resolve("arende.xml"), caseDoc, properties);
        }

        // Export handling as child documents
        List<ArchiveExportedHandling> childDocs = exportChildHandlings(session, caseDoc, caseDir, options, 0);
        // exportedCase.setDocuments(childDocs);
        exportedCase.setHandlingar(childDocs);

        return exportedCase;
    }

    private List<ArchiveExportedHandling> exportChildHandlings(CoreSession session, DocumentModel parentDoc,
            Path parentDir, ArchiveExportOptions options, int currentDepth) throws IOException {
        if (options.getMaxDepth() >= 0 && currentDepth >= options.getMaxDepth()) {
            return Collections.emptyList();
        }

        Path docsDir = parentDir.resolve("documents");
        Files.createDirectories(docsDir);

        List<ArchiveExportedHandling> results = new ArrayList<>();
        DocumentModelList children = session.getChildren(parentDoc.getRef());

        for (DocumentModel child : children) {
            // Skip trashed
            if (options.isSkipTrashed() && child.isTrashed())
                continue;

            // Filter by document type if configured
            if (!options.getIncludedDocumentTypes().isEmpty()
                    && !options.getIncludedDocumentTypes().contains(child.getType())) {
                continue;
            }

            try {
                ArchiveExportedHandling exportedHandling = exportSingleHandling(session, child, docsDir, options,
                        currentDepth);
                results.add(exportedHandling);
            } catch (Exception e) {
                log.warn("Failed to export child document {} ({}): {}", child.getId(), child.getTitle(),
                        e.getMessage());
            }
        }
        return results;
    }

    private ArchiveExportedHandling exportSingleHandling(CoreSession session, DocumentModel doc, Path parentDocsDir,
            ArchiveExportOptions options, int depth) throws IOException {
        ArchiveExportedHandling exported = new ArchiveExportedHandling();
        exported.setRepository(doc.getRepositoryName());
        exported.setUid(doc.getId());
        exported.setDocumentType(doc.getType());
        exported.setNuxeoPath(doc.getPathAsString());
        exported.setExportedAt(Date.from(Instant.now()));

        Map<String, Object> props = collectProperties(doc);
        exported.setProperties(props);

        // Create directory: documents/{uid}/
        String safeName = sanitizeFilename(doc.getId());
        Path docDir = parentDocsDir.resolve(safeName);
        Files.createDirectories(docDir);
        exported.setExportDirectory(docDir);

        // Metadata
        if (options.isIncludeJson()) {
            writeJson(docDir.resolve("handling.json"), props);
        }
        if (options.isIncludeDcXml()) {
            // writeDcXml(metaDir.resolve("handling.xml"), doc, props);
        }

        // Export handling as child documents
        List<ArchiveExportedFil> childDocs = exportChildDocuments(session, doc, docDir, options, 0);
        exported.setFiler(childDocs);

        return exported;
    }

    private List<ArchiveExportedFil> exportChildDocuments(CoreSession session, DocumentModel parentDoc, Path parentDir,
            ArchiveExportOptions options, int currentDepth) throws IOException {
        if (options.getMaxDepth() >= 0 && currentDepth >= options.getMaxDepth()) {
            return Collections.emptyList();
        }

        Path docsDir = parentDir.resolve("documents");
        Files.createDirectories(docsDir);

        List<ArchiveExportedFil> results = new ArrayList<>();
        DocumentModelList children = session.getChildren(parentDoc.getRef());

        for (DocumentModel child : children) {
            // Skip trashed
            if (options.isSkipTrashed() && child.isTrashed())
                continue;

            // Filter by document type if configured
            if (!options.getIncludedDocumentTypes().isEmpty()
                    && !options.getIncludedDocumentTypes().contains(child.getType())) {
                continue;
            }

            try {
                ArchiveExportedFil exportedDoc = exportSingleDocument(session, child, docsDir, options, currentDepth);
                results.add(exportedDoc);
            } catch (Exception e) {
                log.warn("Failed to export child document {} ({}): {}", child.getId(), child.getTitle(),
                        e.getMessage());
            }
        }
        return results;
    }

    private ArchiveExportedFil exportSingleDocument(CoreSession session, DocumentModel doc, Path parentDocsDir,
            ArchiveExportOptions options, int depth) throws IOException {
        ArchiveExportedFil exported = new ArchiveExportedFil();
        exported.setRepository(doc.getRepositoryName());
        exported.setUid(doc.getId());
        exported.setDocumentType(doc.getType());
        exported.setNuxeoPath(doc.getPathAsString());
        exported.setExportedAt(Date.from(Instant.now()));

        Map<String, Object> props = collectProperties(doc);
        exported.setProperties(props);

        // Create directory: documents/{uid}/
        String safeName = sanitizeFilename(doc.getId());
        Path docDir = parentDocsDir.resolve(safeName);
        Files.createDirectories(docDir);
        exported.setExportDirectory(docDir);

        // Metadata
        if (options.isIncludeJson()) {
            writeJson(docDir.resolve("filer.json"), props);
        }
        if (options.isIncludeDcXml()) {
            // writeDcXml(metaDir.resolve("filer.xml"), doc, props);
        }

        // Blobs
        if (options.isIncludeBlobs()) {
            exportBlobs(doc, docDir, exported);
        }

        return exported;
    }

    private void exportBlobs(DocumentModel doc, Path docDir, ArchiveExportedFil exported) throws IOException {
        Path contentDir = docDir.resolve("content");
        Files.createDirectories(contentDir);

        BlobInfo mainBlobInfo = exported.new BlobInfo();
        List<BlobInfo> filesBlobInfoList = new ArrayList<BlobInfo>();

        // Primary blob: file:content
        if (doc.hasSchema("file")) {
            try {
                Blob mainBlob = (Blob) doc.getPropertyValue("file:content");
                if (mainBlob != null) {
                    String filename = sanitizeFilename(
                            mainBlob.getFilename() != null ? mainBlob.getFilename() : doc.getId());
                    Path dest = contentDir.resolve(filename);
                    try (OutputStream out = Files.newOutputStream(dest)) {
                        mainBlob.transferTo(out);
                    }

                    mainBlobInfo.setDigest(mainBlob.getDigest());
                    mainBlobInfo.setDigestAlgorithm(mainBlob.getDigestAlgorithm());
                    mainBlobInfo.setFilename(filename);
                    mainBlobInfo.setMimeType(
                            mainBlob.getMimeType() != null ? mainBlob.getMimeType() : "application/octet-stream");
                    mainBlobInfo.setPath(dest);
                    mainBlobInfo.setSize(mainBlob.getLength());

                    exported.setMainBlob(mainBlobInfo);

                    log.debug("Exported blob: {}", dest);
                }
            } catch (Exception e) {
                log.warn("Could not export main blob for {}: {}", doc.getId(), e.getMessage());
            }
        }

        // Additional blobs: files:files
        if (doc.hasSchema("files")) {
            try {
                @SuppressWarnings("unchecked")
                List<Map<String, Serializable>> filesList = (List<Map<String, Serializable>>) doc.getPropertyValue(
                        "files:files");
                if (filesList != null) {
                    for (int i = 0; i < filesList.size(); i++) {
                        Map<String, Serializable> fileEntry = filesList.get(i);
                        Blob blob = (Blob) fileEntry.get("file");
                        if (blob != null) {
                            String rawName = blob.getFilename();
                            String filename = sanitizeFilename(
                                    rawName != null ? rawName : doc.getId() + "_attachment_" + i);
                            Path dest = contentDir.resolve(filename);
                            try (OutputStream out = Files.newOutputStream(dest)) {
                                blob.transferTo(out);
                            }

                            BlobInfo addBlobInfo = exported.new BlobInfo();
                            addBlobInfo.setDigest(blob.getDigest());
                            addBlobInfo.setDigestAlgorithm(blob.getDigestAlgorithm());
                            addBlobInfo.setFilename(filename);
                            addBlobInfo.setMimeType(
                                    blob.getMimeType() != null ? blob.getMimeType() : "application/octet-stream");
                            addBlobInfo.setPath(dest);
                            addBlobInfo.setSize(blob.getLength());

                            filesBlobInfoList.add(addBlobInfo);
                        }
                    }
                }
            } catch (Exception e) {
                log.warn("Could not export attached files for {}: {}", doc.getId(), e.getMessage());
            }
        }
    }

    // ── Metadata serialisation ────────────────────────────────────────────

    private Map<String, Object> collectProperties(DocumentModel doc) {

        // Check for documentResolver and directoryResolver
        List<String> documentResolverList = new ArrayList<String>();
        Map<String, Directory> directoryResolverList = new HashMap<String, Directory>();

        DocumentType documentType = doc.getDocumentType();
        if (documentType != null) {

            Collection<Field> fieldCollection = documentType.getFields();
            DirectoryService directoryService = Framework.getService(DirectoryService.class);

            for (Field field : fieldCollection) {
                String logLine = "Field name=" + field.getName();

                if (field.getType() != null) {
                    logLine += " - type=" + field.getType().getName();
                } else {
                    logLine += " - type=NO_TYPE";
                }
                if (field.getDeclaringType() != null) {
                    logLine += " - declaringType=" + field.getDeclaringType().getSchemaName();
                } else {
                    logLine += " - declaringType=NO_DECLARING_TYPE_SCHEMA";
                }
                logLine += " - isListType=" + field.getType().isListType();
                logLine += " - superType=" + field.getType().getSuperType();

                if (field.getType().getObjectResolver() != null) {
                    logLine += " - objectResolver=" + field.getType().getObjectResolver().getName();
                } else {
                    logLine += " - objectResolver=NO_OBJECT_RESOLVER";
                }

                if (field.getType().isListType()) {
                    ListType lt = (ListType) field.getType();
                    logLine += " - ListType=" + lt.getField().getType().getName();
                    if (lt.getField().getType().getObjectResolver() != null) {
                        logLine += " - ListTypeResolver=" + lt.getField().getType().getObjectResolver().getName();
                    } else {
                        logLine += " - ListTypeResolver=NO_OBJECT_RESOLVER";
                    }
                }

                log.debug(logLine);
                if (field.getType().getObjectResolver() != null) {
                    if ("documentResolver".equals(field.getType().getObjectResolver().getName())) {
                        documentResolverList.add(field.getName().getPrefixedName());
                    }
                    if ("directoryResolver".equals(field.getType().getObjectResolver().getName())) {
                        DirectoryEntryResolver directoryEntryResolver = (DirectoryEntryResolver) field.getType()
                                                                                                      .getObjectResolver();
                        directoryResolverList.put(field.getName().getPrefixedName(),
                                directoryEntryResolver.getDirectory());
                    }
                }

                if (field.getType().isListType()) {
                    ListType lt = (ListType) field.getType();
                    if (lt.getField().getType().getObjectResolver() != null
                            && "documentResolver".equals(lt.getField().getType().getObjectResolver().getName())) {
                        documentResolverList.add(field.getName().getPrefixedName());
                    }
                }

            }
        }

        Map<String, Object> props = new LinkedHashMap<>();
        props.put("ecm:uuid", doc.getId());
        props.put("ecm:path", doc.getPathAsString());
        props.put("ecm:primaryType", doc.getType());
        props.put("ecm:isTrashed", doc.isTrashed());
        props.put("dc:title", doc.isTrashed());

        for (String schema : doc.getSchemas()) {
            for (Map.Entry<String, Object> e : doc.getProperties(schema).entrySet()) {
                String xpath = e.getKey();

                if (e.getValue() != null) {
                    if (documentResolverList.contains(xpath)) {
                        if (e.getValue() instanceof String[]) {
                            String[] ids = (String[]) e.getValue();
                            Object[] results = new Object[ids.length];
                            for (int i = 0; i < ids.length; i++) {
                                results[i] = collectProperties(
                                        doc.getCoreSession().getDocument(new IdRef(ids[i].toString())));
                            }
                            props.put(xpath, results);
                        } else {
                            props.put(xpath, collectProperties(
                                    doc.getCoreSession().getDocument(new IdRef(e.getValue().toString()))));
                        }
                    } else if (directoryResolverList.keySet().contains(xpath)) {
                        DocumentModel dirDoc;
                        try (Session session = directoryResolverList.get(xpath).getSession()) {
                            dirDoc = Framework.doPrivileged(() -> session.getEntry(e.getValue().toString()));
                        }
                        props.put(xpath, collectProperties(dirDoc));
                    } else {
                        props.put(xpath, serializeValue(e.getValue()));
                    }
                }
            }
        }
        return props;
    }

    private Object serializeValue(Object value) {
        if (value instanceof Calendar cal) {
            return cal.toInstant().toString();
        }
        if (value instanceof Blob) {
            // return "[BLOB]"; // never serialise raw blobs in metadata
            return ((Blob) value).getFilename();
        }
        return value;
    }

    private void writeJson(Path dest, Object data) throws IOException {
        ObjectMapper MAPPER = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);
        MAPPER.writeValue(dest.toFile(), data);
    }

    private String sanitizeFilename(String name) {
        return name.replaceAll("[^a-zA-Z0-9._\\-]", "_");
    }
}
