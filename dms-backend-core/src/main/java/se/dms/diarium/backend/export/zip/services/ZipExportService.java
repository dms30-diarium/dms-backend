package se.dms.diarium.backend.export.zip.services;

import static se.dms.diarium.backend.constants.DMSConstants.PROP_ARENDE_ARENDENUMMER;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_EXPORTAR_AR;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_EXPORT_ARENDEUIDS;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_EXPORT_EXPORTALTERNATIV;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_EXPORT_EXPORTALTERNATIV_EXPORTERAINNEHALLMEDVATTENSTAMPEL;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_EXPORT_EXPORTALTERNATIV_EXPORTERAKONFIDENTIELLTINNEHALL;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_EXPORT_EXPORTALTERNATIV_EXPORTERAORIGINALFILNAMN;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_EXPORT_EXPORTALTERNATIV_EXPORTERAORIGINALINNEHALL;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_EXPORT_EXPORTALTERNATIV_EXPORTERAPDFVERSIONENSINNEHALL;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_EXPORT_EXPORTALTERNATIV_PLATTEXPORT;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_EXPORT_EXPORTVAG;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_EXPORT_EXPORTZIP;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_EXPORT_STATUS;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_FILE_CONTENT;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_HANDLING_ARENDENUMMER;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_HANDLING_HANDLINGSNUMMER;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_HANDLING_HANDLINGSRIKTNING;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_HANDLING_INKOMMENDATUM;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_HANDLING_UPPRATTADDATUM;
import static se.dms.diarium.backend.constants.DMSConstants.SCHEMA_FIL;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_EXPORT;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_EXPORTAR;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_EXPORTUTRYMME;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_MYNDIGHET;
import static javax.servlet.http.HttpServletResponse.SC_CONFLICT;
import static javax.servlet.http.HttpServletResponse.SC_NOT_FOUND;
import static org.nuxeo.ecm.platform.dublincore.constants.DublinCoreConstants.DUBLINCORE_TITLE_PROPERTY;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.Serializable;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Collections;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.nuxeo.ecm.core.api.Blob;
import org.nuxeo.ecm.core.api.CoreSession;
import org.nuxeo.ecm.core.api.DocumentModel;
import org.nuxeo.ecm.core.api.DocumentModelList;
import org.nuxeo.ecm.core.api.IdRef;
import org.nuxeo.ecm.core.api.NuxeoException;
import org.nuxeo.ecm.core.api.blobholder.SimpleBlobHolder;
import org.nuxeo.ecm.core.api.impl.blob.FileBlob;
import org.nuxeo.ecm.core.convert.api.ConversionService;
import org.nuxeo.ecm.platform.mimetype.interfaces.MimetypeRegistry;
import org.nuxeo.runtime.api.Framework;
import org.nuxeo.runtime.model.DefaultComponent;

import se.dms.diarium.backend.blob.services.BlobService;
import se.dms.diarium.backend.export.zip.model.ZipExportEntries;
import se.dms.diarium.backend.export.zip.model.ZipExportOptions;

public class ZipExportService extends DefaultComponent {
    private static final Logger log = LogManager.getLogger(ZipExportService.class);

    /**
     * @param session
     * @param zipExportOptions
     * @return
     * @throws IOException
     */
    public DocumentModel initZipExport(CoreSession session, ZipExportEntries zipExportEntries,
            ZipExportOptions zipExportOptions) throws IOException {

        // Agency domain
        DocumentModel myndighetDomain = null;
        // Export domain
        DocumentModel exportutrymmeFolder = null;
        // Export folder per year
        DocumentModel exportArMappFolder = null;
        // Export object to create
        DocumentModel exportDocument;
        // Current date
        LocalDateTime locaDateTimeNow = LocalDateTime.now();
        int currentYear = LocalDateTime.now().getYear();

        // Fetch myndighet domain
        myndighetDomain = session.getDocument(new IdRef(zipExportEntries.myndighetUid()));

        if (myndighetDomain == null || !TYPE_MYNDIGHET.equals(myndighetDomain.getDocumentType().getName())) {
            throw new NuxeoException(
                    TYPE_MYNDIGHET + " domain is not available/found with id " + zipExportEntries.myndighetUid(),
                    SC_NOT_FOUND);
        }

        // Fetch folder to store in
        DocumentModelList exportutrymmeFolderList = session.getChildren(myndighetDomain.getRef(), TYPE_EXPORTUTRYMME);

        if (exportutrymmeFolderList == null || exportutrymmeFolderList.size() == 0
                || exportutrymmeFolderList.size() > 1) {
            throw new NuxeoException(TYPE_EXPORTUTRYMME + " folder not found for domain " + myndighetDomain.getTitle(),
                    SC_NOT_FOUND);
        }
        if (exportutrymmeFolderList.size() > 1) {
            throw new NuxeoException("Multiple " + TYPE_EXPORTUTRYMME
                    + " folders are available (should be unique) for domain " + myndighetDomain.getTitle(),
                    SC_CONFLICT);
        }

        // Fetch first and unique entry for Exportutrymme
        exportutrymmeFolder = exportutrymmeFolderList.get(0);

        // Check if year folder is found or create it if necessary
        DocumentModelList exportArMappFolderList = session.getChildren(exportutrymmeFolder.getRef(), TYPE_EXPORTAR);

        if (exportArMappFolderList != null && exportArMappFolderList.size() > 0) {
            // At least one folder for a year, now checking if the year is the expected one
            // (current year)
            for (DocumentModel tmpExportArMappFolder : exportArMappFolderList) {
                int tmpYear = ((Long) tmpExportArMappFolder.getProperty(PROP_EXPORTAR_AR).getValue()).intValue();
                if (currentYear == tmpYear) {
                    exportArMappFolder = tmpExportArMappFolder;
                    break;
                }
            }
        }

        // Check if arkivArMappFolder s not been found has not been found (null) so
        // created it
        if (exportArMappFolder == null) {
            // Archive folder for the current year not found, create folder per current year
            exportArMappFolder = session.createDocumentModel(exportutrymmeFolder.getPathAsString(),
                    String.valueOf(LocalDateTime.now().getYear()), TYPE_EXPORTAR);
            exportArMappFolder.setPropertyValue(DUBLINCORE_TITLE_PROPERTY,
                    String.valueOf(LocalDateTime.now().getYear()));
            exportArMappFolder.setPropertyValue(PROP_EXPORTAR_AR, locaDateTimeNow.getYear());
            exportArMappFolder = session.createDocument(exportArMappFolder);
        }

        // List of arende UIDs
        List<String> arendeUidsList = zipExportEntries.getArendeUidsAsList();

        // List of handling UIDs
        List<String> handlingUidsList = zipExportEntries.getHandlingUidsAsList();

        // List of fil UIDs
        List<String> filUidsList = zipExportEntries.getFilUidsAsList();

        // Build the document
        String exportDocumentTitle = "ZipExport_"
                + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));

        // ExportPath
        String rootExportPathAsString = Framework.getProperty("dms.zip.export.path", "/tmp/zip-export");
        String randomValue = UUID.randomUUID().toString();
        Path exportPath = Path.of(rootExportPathAsString + File.separator + randomValue);
        Files.createDirectories(exportPath);

        exportDocument = session.createDocumentModel(exportArMappFolder.getPathAsString(), exportDocumentTitle,
                TYPE_EXPORT);
        exportDocument.setPropertyValue(DUBLINCORE_TITLE_PROPERTY, exportDocumentTitle);
        exportDocument.setPropertyValue(PROP_EXPORT_EXPORTVAG, exportPath.toFile().getAbsolutePath());
        exportDocument.setPropertyValue(PROP_EXPORT_ARENDEUIDS, (Serializable) arendeUidsList);

        Map<String, Object> exportOptions = new HashMap<>();
        exportOptions.put(PROP_EXPORT_EXPORTALTERNATIV_EXPORTERAORIGINALINNEHALL,
                zipExportOptions.exportOriginalContent());
        exportOptions.put(PROP_EXPORT_EXPORTALTERNATIV_EXPORTERAORIGINALFILNAMN,
                zipExportOptions.exportOriginalFilename());
        exportOptions.put(PROP_EXPORT_EXPORTALTERNATIV_EXPORTERAPDFVERSIONENSINNEHALL,
                zipExportOptions.exportPDFRenditionContent());
        exportOptions.put(PROP_EXPORT_EXPORTALTERNATIV_EXPORTERAINNEHALLMEDVATTENSTAMPEL,
                zipExportOptions.exportWatermarkedContent());
        exportOptions.put(PROP_EXPORT_EXPORTALTERNATIV_PLATTEXPORT, zipExportOptions.flatExport());
        exportOptions.put(PROP_EXPORT_EXPORTALTERNATIV_EXPORTERAKONFIDENTIELLTINNEHALL,
                zipExportOptions.exportConfidentialContent());

        exportDocument.setPropertyValue(PROP_EXPORT_EXPORTALTERNATIV, (Serializable) exportOptions);

        // exportDocument.setPropertyValue(PROP_EXPORT_STATUS, "initilized");
        return session.createDocument(exportDocument);
    }

    /**
     * @param session
     * @param exportExportDocumentId
     * @return
     * @throws IOException
     */
    public DocumentModel runZipExport(CoreSession session, String exportExportDocumentId) throws IOException {

        // Zip export document
        DocumentModel exportDocument = session.getDocument(new IdRef(exportExportDocumentId));

        // List of arende UIDs
        String[] arendeUids = (String[]) exportDocument.getPropertyValue(PROP_EXPORT_ARENDEUIDS);
        List<String> arendeUidsList = arendeUids != null ? Arrays.asList(arendeUids) : List.of();

        // Document title
        String exportDocumentTitle = (String) exportDocument.getTitle();

        // Export options
        Map<String, Object> exportOptions = (Map<String, Object>) exportDocument.getPropertyValue(
                PROP_EXPORT_EXPORTALTERNATIV);

        Boolean exportOriginalContent = (Boolean) exportOptions.get(
                PROP_EXPORT_EXPORTALTERNATIV_EXPORTERAORIGINALINNEHALL);
        Boolean exportOriginalFilename = (Boolean) exportOptions.get(
                PROP_EXPORT_EXPORTALTERNATIV_EXPORTERAORIGINALFILNAMN);
        Boolean exportPDFRenditionContent = (Boolean) exportOptions.get(
                PROP_EXPORT_EXPORTALTERNATIV_EXPORTERAPDFVERSIONENSINNEHALL);
        Boolean exportWatermarkedContent = (Boolean) exportOptions.get(
                PROP_EXPORT_EXPORTALTERNATIV_EXPORTERAINNEHALLMEDVATTENSTAMPEL);
        Boolean flatExport = (Boolean) exportOptions.get(PROP_EXPORT_EXPORTALTERNATIV_PLATTEXPORT);
        Boolean exportConfidentialContent = (Boolean) exportOptions.get(
                PROP_EXPORT_EXPORTALTERNATIV_EXPORTERAKONFIDENTIELLTINNEHALL);

        // ExportPath from Export document property
        String rootExportPathAsString = Framework.getProperty("dms.zip.export.path", "/tmp/zip-export");
        String exportPathAsString = (String) exportDocument.getPropertyValue(PROP_EXPORT_EXPORTVAG);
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

        // Retrieve information for Myndighet
        List<DocumentModel> exportParents = session.getParentDocuments(exportDocument.getRef());

        String myndighetUid = null;
        for (DocumentModel exportParent : exportParents) {
            if (TYPE_MYNDIGHET.equals(exportParent.getDocumentType().getName())) {
                myndighetUid = exportParent.getId();
                break;
            }
        }

        ZipExportEntries zipExportEntries = new ZipExportEntries(myndighetUid, String.join(",", arendeUids), null,
                null);

        ZipExportOptions zipExportOptions = new ZipExportOptions(
                exportOriginalContent != null ? exportOriginalContent : false,
                exportPDFRenditionContent != null ? exportPDFRenditionContent : false,
                exportWatermarkedContent != null ? exportWatermarkedContent : false,
                flatExport != null ? flatExport : false,
                exportOriginalFilename != null ? exportOriginalFilename : false,
                exportConfidentialContent != null ? exportConfidentialContent : false);

        // List of exported cases
        for (String arendeUid : arendeUidsList) {
            try {
                DocumentModel caseDoc = session.getDocument(new IdRef(arendeUid));
                exportSingleCase(session, caseDoc, exportPath, zipExportOptions);
                log.info("Exported case {} ({}) → {}", arendeUid, caseDoc.getTitle(), exportPath.toString());
            } catch (Exception e) {
                log.error("Failed to export case {}", arendeUid, e);
            }
        }

        Path finalExportZip = Path.of(rootExportPathAsString + File.separator + exportDocumentTitle + ".zip");

        zipDirectory(exportPath, finalExportZip);

        // Update contentZIP and status
        exportDocument.setPropertyValue(PROP_EXPORT_EXPORTZIP, new FileBlob(finalExportZip.toFile()));
        if (emptyExportPath) {
            exportDocument.setPropertyValue(PROP_EXPORT_EXPORTVAG, exportPath.toFile().getAbsolutePath());
        }
        exportDocument.setPropertyValue(PROP_EXPORT_STATUS, "exporterad");
        exportDocument = session.saveDocument(exportDocument);
        return exportDocument;
    }

    /**
     * @param session
     * @param zipExportOptions
     * @return
     * @throws IOException
     */
    public Blob downloadZipExport(CoreSession session, ZipExportEntries zipExportEntries,
            ZipExportOptions zipExportOptions) throws IOException {
        // List of arende UIDs
        List<String> arendeUidsList = zipExportEntries.getArendeUidsAsList();

        // List of handling UIDs
        List<String> handlingUidsList = zipExportEntries.getHandlingUidsAsList();

        // List of fil UIDs
        List<String> filUidsList = zipExportEntries.getFilUidsAsList();

        // ExportPath
        String exportPathAsString = Framework.getProperty("dms.zip.download.path", "/tmp/zip-download");
        String randomValue = UUID.randomUUID().toString();
        Path exportPath = Path.of(exportPathAsString + File.separator + randomValue);
        Files.createDirectories(exportPath);

        // List of exported cases (arendeUidsList from zipExportOptions cannot be null)
        arendeUidsList.forEach(arendeUid -> {
            try {
                DocumentModel caseDoc = session.getDocument(new IdRef(arendeUid));
                exportSingleCase(session, caseDoc, exportPath, zipExportOptions);
                log.info("Exported case {} ({}) → {}", arendeUid, caseDoc.getTitle(), exportPath);
            } catch (Exception e) {
                log.error("Failed to export case {}", arendeUid, e);
            }
        });

        // List of exported handlingar (handlingUidsList from zipExportOptions cannot be
        // null)
        handlingUidsList.forEach(handlingUid -> {
            try {
                DocumentModel handlingDoc = session.getDocument(new IdRef(handlingUid));
                exportSingleHandling(session, handlingDoc, exportPath, 0, zipExportOptions);
                log.info("Exported handling {} ({}) → {}", handlingUid, handlingDoc.getTitle(), exportPath.toString());
            } catch (Exception e) {
                log.error("Failed to export handling {}", handlingUid, e);
            }
        });

        BlobService blobService = Framework.getService(BlobService.class);
        Map<String, List<String>> sortedIds = blobService.sortIdsByHandling(session, filUidsList);

        sortedIds.forEach((handlingId, sortedFilUids) -> {
            DocumentModel handlingDoc = session.getDocument(new IdRef(handlingId));
            // List of exported filer (sortedFilUids from zipExportOptions cannot be
            // null)
            sortedFilUids.forEach(filUid -> {
                try {
                    DocumentModel filDoc = session.getDocument(new IdRef(filUid));
                    exportSingleFil(session, filDoc, exportPath, 0, handlingDoc, -1, zipExportOptions);
                    log.info("Exported file {} ({}) → {}", filUid, filDoc.getTitle(), exportPath.toString());
                } catch (Exception e) {
                    log.error("Failed to export file {}", filUid, e);
                }
            });
        });

        String exportDocumentTitle = "ZipDownload_"
                + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));

        Path finalExportZip = Path.of(exportPathAsString + File.separator + exportDocumentTitle + ".zip");

        zipDirectory(exportPath, finalExportZip);

        return new FileBlob(finalExportZip.toFile());
    }

    /**************************************/

    // ── Private helpers ───────────────────────────────────────────────────

    private void zipDirectory(Path sourceDir, Path zipFile) throws IOException {
        try (ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(zipFile.toFile()))) {
            Files.walk(sourceDir).filter(path -> !Files.isDirectory(path)).forEach(path -> {
                ZipEntry zipEntry = new ZipEntry(sourceDir.relativize(path).toString());
                try {
                    zos.putNextEntry(zipEntry);
                    Files.copy(path, zos);
                    zos.closeEntry();
                } catch (IOException e) {
                    throw new UncheckedIOException(e);
                }
            });
        }
    }

    private void exportSingleCase(CoreSession session, DocumentModel caseDoc, Path exportRoot,
            ZipExportOptions zipExportOptions) throws IOException {

        Map<String, Object> caseDocMyndighetProperties;

        String arendeNummer = (String) caseDoc.getPropertyValue(PROP_ARENDE_ARENDENUMMER);

        if (zipExportOptions.flatExport()) {
            // Export handling as child documents
            exportChildHandlingar(session, caseDoc, exportRoot, 0, zipExportOptions);
        } else {
            // Create directory: exportRoot/{uid}/
            String safeName = sanitizeFilename(caseDoc.getId());
            Path caseDir = exportRoot.resolve(safeName);
            Files.createDirectories(caseDir);
            // Export handling as child documents
            exportChildHandlingar(session, caseDoc, caseDir, 0, zipExportOptions);
        }
    }

    private void exportChildHandlingar(CoreSession session, DocumentModel parentDoc, Path parentDir, int currentDepth,
            ZipExportOptions zipExportOptions) throws IOException {

        // Path docsDir = parentDir.resolve("documents");
        // Files.createDirectories(docsDir);
        //
        // List<ExportedHandling> results = new ArrayList<>();
        DocumentModelList children = session.getChildren(parentDoc.getRef());

        for (DocumentModel child : children) {
            try {
                exportSingleHandling(session, child, parentDir, currentDepth, zipExportOptions);
            } catch (Exception e) {
                log.warn("Failed to export child document {} ({}): {}", child.getId(), child.getTitle(),
                        e.getMessage());
            }
        }
    }

    private void exportSingleHandling(CoreSession session, DocumentModel handlingDoc, Path parentDocsDir, int depth,
            ZipExportOptions zipExportOptions) throws IOException {

        String arendeNummer = (String) handlingDoc.getPropertyValue(PROP_HANDLING_ARENDENUMMER);
        String handlingNummer = (String) handlingDoc.getPropertyValue(PROP_HANDLING_HANDLINGSNUMMER);
        String handlingsRiktning = (String) handlingDoc.getPropertyValue(PROP_HANDLING_HANDLINGSRIKTNING);
        GregorianCalendar handlingInkommenDatum = (GregorianCalendar) handlingDoc.getPropertyValue(
                PROP_HANDLING_INKOMMENDATUM);
        GregorianCalendar handlingUpprattadDatum = (GregorianCalendar) handlingDoc.getPropertyValue(
                PROP_HANDLING_UPPRATTADDATUM);

        // "inkommande"
        // "intern" || "utgaende"

        // Create directory: documents/{uid}/
        // String safeName = sanitizeFilename(doc.getId());
        // Path docDir = parentDocsDir.resolve(safeName);
        // Files.createDirectories(docDir);

        BlobService blobService = Framework.getService(BlobService.class);
        // Check confidential handling or not
        boolean confidentialHandling = blobService.isConfidential(handlingDoc);
        if (!confidentialHandling || (confidentialHandling && zipExportOptions.exportConfidentialContent())) {
            if (zipExportOptions.flatExport()) {
                // Export handling as child documents
                exportChildFiler(session, handlingDoc, parentDocsDir, 0, zipExportOptions);
            } else {
                Path handlingDir = parentDocsDir.resolve(handlingNummer);
                Files.createDirectories(handlingDir);

                // Export handling as child documents
                exportChildFiler(session, handlingDoc, handlingDir, 0, zipExportOptions);
            }
        }
    }

    private void exportChildFiler(CoreSession session, DocumentModel handlingDoc, Path parentDir, int currentDepth,
            ZipExportOptions zipExportOptions) throws IOException {

        DocumentModelList children = session.getChildren(handlingDoc.getRef());

        String arendeNummer = (String) handlingDoc.getPropertyValue(PROP_HANDLING_ARENDENUMMER);
        String handlingNummer = (String) handlingDoc.getPropertyValue(PROP_HANDLING_HANDLINGSNUMMER);
        String handlingsRiktning = (String) handlingDoc.getPropertyValue(PROP_HANDLING_HANDLINGSRIKTNING);
        GregorianCalendar handlingInkommenDatum = (GregorianCalendar) handlingDoc.getPropertyValue(
                PROP_HANDLING_INKOMMENDATUM);
        GregorianCalendar handlingUpprattadDatum = (GregorianCalendar) handlingDoc.getPropertyValue(
                PROP_HANDLING_UPPRATTADDATUM);
        // "inkommande"
        // "intern" || "utgaende"

        int filNummer = 1;
        for (DocumentModel child : children) {
            try {
                exportSingleFil(session, child, parentDir, currentDepth, handlingDoc, filNummer, zipExportOptions);
                filNummer++;
            } catch (Exception e) {
                log.warn("Failed to export child document {} ({}): {}", child.getId(), child.getTitle(),
                        e.getMessage());
            }
        }
    }

    private void exportSingleFil(CoreSession session, DocumentModel filDoc, Path parentDocsDir, int depth,
            DocumentModel handlingDoc, int filNummer, ZipExportOptions zipExportOptions) throws IOException {

        // String filNummer = (String) filDoc.getPropertyValue(PROP_FIL_FILNUMMER); //
        // TODO ?
        BlobService blobService = Framework.getService(BlobService.class);
        // Check confidential handling or not
        boolean confidentialHandling = blobService.isConfidential(handlingDoc);
        if (!confidentialHandling || (confidentialHandling && zipExportOptions.exportConfidentialContent())) {
            exportBlobs(filDoc, parentDocsDir, handlingDoc, filNummer, zipExportOptions);
        }
    }

    private void exportBlobs(DocumentModel doc, Path docDir, DocumentModel handlingDoc, int filNummer,
            ZipExportOptions zipExportOptions) throws IOException {

        String arendeNummer = (String) handlingDoc.getPropertyValue(PROP_HANDLING_ARENDENUMMER);
        String handlingNummer = (String) handlingDoc.getPropertyValue(PROP_HANDLING_HANDLINGSNUMMER);
        String handlingsRiktning = (String) handlingDoc.getPropertyValue(PROP_HANDLING_HANDLINGSRIKTNING);
        GregorianCalendar handlingInkommenDatum = (GregorianCalendar) handlingDoc.getPropertyValue(
                PROP_HANDLING_INKOMMENDATUM);
        GregorianCalendar handlingUpprattadDatum = (GregorianCalendar) handlingDoc.getPropertyValue(
                PROP_HANDLING_UPPRATTADDATUM);

        // Primary blob: file:content
        if (doc.hasSchema("file")) {
            // Fetch main blob (used for original content export and PDF rendition) only if
            // required
            if (zipExportOptions.exportOriginalContent() || zipExportOptions.exportPDFRenditionContent()) {
                Blob mainBlob = (Blob) doc.getPropertyValue(PROP_FILE_CONTENT);
                if (mainBlob != null) {
                    try {
                        // Export main blob
                        if (zipExportOptions.exportOriginalContent()) {
                            String finalFilename = "Content_"
                                    + buildZipExportFilename(doc, mainBlob, filNummer, handlingDoc, zipExportOptions);

                            Path dest = docDir.resolve(finalFilename);
                            try (OutputStream out = Files.newOutputStream(dest)) {
                                mainBlob.transferTo(out);
                            }
                        }
                    } catch (Exception e) {
                        log.error("Could not export main blob for {}: {}", doc.getId(), e);
                    }

                    try {
                        // Export rendition PDF from main blob
                        if (zipExportOptions.exportPDFRenditionContent()) {
                            ConversionService conversionService = Framework.getService(ConversionService.class);
                            Blob pdfBlob = conversionService.convertToMimeType(MimetypeRegistry.PDF_MIMETYPE,
                                    new SimpleBlobHolder(mainBlob), Collections.emptyMap()).getBlob();

                            String finalFilename = "Rendition_"
                                    + buildZipExportFilename(doc, pdfBlob, filNummer, handlingDoc, zipExportOptions);

                            Path dest = docDir.resolve(finalFilename);
                            try (OutputStream out = Files.newOutputStream(dest)) {
                                pdfBlob.transferTo(out);
                            }
                        }
                    } catch (Exception e) {
                        log.error("Could not export PDF rendition from main blob for {}: {}", doc.getId(), e);
                    }
                } else {
                    log.info("No main blob for {}", doc.getId());
                }
            }
        }

        // Watermarked content
        if (doc.hasSchema(SCHEMA_FIL)) {
            // Fetch Watermarked blob only if required
            if (zipExportOptions.exportWatermarkedContent()) {
                Blob watermarkedContentBlob = (Blob) doc.getPropertyValue("fil:watermarkedContent");
                if (watermarkedContentBlob != null) {
                    try {
                        // Export main blob
                        String finalFilename = "Watermark_" + buildZipExportFilename(doc, watermarkedContentBlob,
                                filNummer, handlingDoc, zipExportOptions);

                        Path dest = docDir.resolve(finalFilename);
                        try (OutputStream out = Files.newOutputStream(dest)) {
                            watermarkedContentBlob.transferTo(out);
                        }
                    } catch (Exception e) {
                        log.warn("Could not export watermarked blob for {}: {}", doc.getId(), e.getMessage());
                    }
                } else {
                    log.info("No watermarked blob for {}", doc.getId());
                }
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

                            String finalFilename = sanitizeFilename("Attachment_" + i + "_" + arendeNummer + "_"
                                    + handlingNummer + "_" + filNummer + "_" + filename);

                            Path dest = docDir.resolve(finalFilename);
                            try (OutputStream out = Files.newOutputStream(dest)) {
                                blob.transferTo(out);
                            }
                        }
                    }
                }
            } catch (Exception e) {
                log.warn("Could not export attached files for {}: {}", doc.getId(), e.getMessage());
            }
        }
    }

    private String sanitizeFilename(String name) {
        // return name.replaceAll("[^a-zA-Z0-9._\\-]", "_");
        return name;
    }

    private String buildZipExportFilename(DocumentModel filDoc, Blob filBlob, int filNummer, DocumentModel handlingDoc,
            ZipExportOptions zipExportOptions) {
        String arendeNummer = (String) handlingDoc.getPropertyValue(PROP_HANDLING_ARENDENUMMER);
        String handlingNummer = (String) handlingDoc.getPropertyValue(PROP_HANDLING_HANDLINGSNUMMER);
        String handlingsRiktning = (String) handlingDoc.getPropertyValue(PROP_HANDLING_HANDLINGSRIKTNING);
        GregorianCalendar handlingInkommenDatum = (GregorianCalendar) handlingDoc.getPropertyValue(
                PROP_HANDLING_INKOMMENDATUM);
        GregorianCalendar handlingUpprattadDatum = (GregorianCalendar) handlingDoc.getPropertyValue(
                PROP_HANDLING_UPPRATTADDATUM);

        String filename = sanitizeFilename(filBlob.getFilename() != null ? filBlob.getFilename() : filDoc.getId());
        if (MimetypeRegistry.PDF_MIMETYPE.equals(filBlob.getMimeType())) {
            if (filename != null && !(filename.toLowerCase()).endsWith(".pdf")) {
                filename = filename + ".pdf";
            }
        }
        // Remove the original filename
        if (!zipExportOptions.exportOriginalContent()) {
            filename = "";
        }

        String dateAsStringFilename = null;

        // String finalFilNummer = String.format("%05d", filNummer);
        String finalFilNummer = filNummer >= 0 ? String.valueOf(filNummer) : "";

        // "inkommande"
        // "intern" || "utgaende"
        if ("inkommande".equals(handlingsRiktning)) {
            dateAsStringFilename = handlingInkommenDatum != null
                    ? handlingInkommenDatum.toInstant()
                                           .atZone(ZoneOffset.UTC)
                                           .format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                    : "";
        } else if ("intern".equals(handlingsRiktning) || "utgaende".equals(handlingsRiktning)) {

            dateAsStringFilename = handlingUpprattadDatum != null
                    ? handlingUpprattadDatum.toInstant()
                                            .atZone(ZoneOffset.UTC)
                                            .format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                    : "";
        }

        String finalFilename = String.join("_",
                Stream.of(arendeNummer, handlingNummer, finalFilNummer, dateAsStringFilename, filename)
                      .filter(Objects::nonNull)
                      .filter(s -> !s.isBlank())
                      .toList());

        return sanitizeFilename(finalFilename);
    }

}