package se.dms.diarium.backend.loader.services;

import static se.dms.diarium.backend.constants.DMSConstants.DEFAULT_ARENDEFASER_NAME;
import static se.dms.diarium.backend.constants.DMSConstants.DEFAULT_BEREDNINGSBESLUTSTYPER_NAME;
import static se.dms.diarium.backend.constants.DMSConstants.DEFAULT_BESLUTSTYPER_NAME;
import static se.dms.diarium.backend.constants.DMSConstants.DEFAULT_CHECKLISTOR_NAME;
import static se.dms.diarium.backend.constants.DMSConstants.DEFAULT_HANDLAGGNINGSSTATUSAR_NAME;
import static se.dms.diarium.backend.constants.DMSConstants.DEFAULT_HANDLINGSTYPER_NAME;
import static se.dms.diarium.backend.constants.DMSConstants.DEFAULT_INFORMATIONFORVALTNING_NAME;
import static se.dms.diarium.backend.constants.DMSConstants.DEFAULT_KLASSIFICERINGSSTRUKTURER_NAME;
import static se.dms.diarium.backend.constants.DMSConstants.DEFAULT_KLASSTYPER_NAME;
import static se.dms.diarium.backend.constants.DMSConstants.DEFAULT_LAGRUMSBESKRIVNINGAR_NAME;
import static se.dms.diarium.backend.constants.DMSConstants.DEFAULT_ORGANISATION_NAME;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_CHECKLISTA_CHECKLISTEPUNKT;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_CHECKLISTA_CHECKLISTEPUNKT_KLAR;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_CHECKLISTA_CHECKLISTEPUNKT_NAMN;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_CHECKLISTA_CHECKLISTEPUNKT_NOTERING;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_CV_GILTIGFRAN;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_CV_GILTIGTILL;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_CV_KOD;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_CV_KODNAMN;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_CV_KORTNAMN;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_CV_NAMN;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_CV_SORTERING;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_HANDLINGSTYP_ARKIVERINGSREGEL;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_HANDLINGSTYP_ARKIVIERINGSTID;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_HANDLINGSTYP_AUTOMATISKGALLRING;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_HANDLINGSTYP_BEVARANDEKOMMENTAR;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_HANDLINGSTYP_DIARIEFORING;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_HANDLINGSTYP_GALLRINGSBESLUT;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_HANDLINGSTYP_GALLRINGSKOMMENTAR;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_HANDLINGSTYP_GALLRINGSTID;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_HANDLINGSTYP_HANDLINGSNAMN;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_HANDLINGSTYP_HANDLINGSTYP;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_HANDLINGSTYP_KOMMENTAR;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_HANDLINGSTYP_SAKERHETSSKYDDSKLASSIFICERING;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_HANDLINGSTYP_SEKRETESS;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_KLASSIFICERINGSSTRUKTUR_AGARE;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_KLASSIFICERINGSSTRUKTUR_GILTIGFRAN;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_KLASSIFICERINGSSTRUKTUR_GILTIGTILL;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_KLASSIFICERINGSSTRUKTUR_SYFTE;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_KLASSIFICERINGSSTRUKTUR_VERSION;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_KLASS_ANSVARIGORGANISATORISKENHET;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_KLASS_ARENDEMENING;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_KLASS_BEREDNINGSBESLUTSTYPER;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_KLASS_BESLUTSTYPER;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_KLASS_BEVARASGALLRAS;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_KLASS_CHECKLISTA;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_KLASS_FORDELNINGSPRINCIP;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_KLASS_GALLRINGSFORESKRIFT;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_KLASS_HANDLINGSTYPER;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_KLASS_KLASSTYP;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_KLASS_KOD;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_KLASS_LAGRUM;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_KLASS_NAMN;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_KLASS_PAJKLISTAN;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_KLASS_REGISTRERBAR;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_KLASS_RIKTNING;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_KLASS_SAKERHETSSKYDDSKLASSIFICERING;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_KLASS_SEKRETESS;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_ORGANISATIONSDEL_ANSVARIG;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_ORGANISATIONSDEL_ANVANDARE;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_ORGANISATIONSDEL_KOD;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_ORGANISATIONSDEL_NAMN;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_ARENDEFAS;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_BEREDNINGSBESLUT;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_BESLUT;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_CHECKLISTA;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_HANDLAGGNINGSSTATUS;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_HANDLINGSTYP;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_INFORMATIONSFORVALTNING;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_KLASS;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_KLASSIFICERINGSSTRUKTUR;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_KLASSTYP;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_LAGRUM;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_ORGANISATION;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_ORGANISATIONSDEL;
import static se.dms.diarium.backend.constants.DMSConstants.VOC_ARKIVERINGSREGEL;
import static se.dms.diarium.backend.constants.DMSConstants.VOC_SAKERHETSSKYDDSKLASSIFICERING;
import static se.dms.diarium.backend.constants.DMSConstants.VOC_SEKRETESS;
import static org.nuxeo.ecm.core.query.sql.NXQL.ECM_PRIMARYTYPE;
import static org.nuxeo.ecm.platform.dublincore.constants.DublinCoreConstants.DUBLINCORE_DESCRIPTION_PROPERTY;
import static org.nuxeo.ecm.platform.dublincore.constants.DublinCoreConstants.DUBLINCORE_TITLE_PROPERTY;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.nuxeo.ecm.core.api.Blob;
import org.nuxeo.ecm.core.api.CoreSession;
import org.nuxeo.ecm.core.api.DocumentModel;
import org.nuxeo.ecm.core.api.DocumentModelList;
import org.nuxeo.ecm.core.api.NuxeoException;
import org.nuxeo.ecm.core.api.pathsegment.PathSegmentService;
import org.nuxeo.ecm.directory.Session;
import org.nuxeo.ecm.directory.api.DirectoryService;
import org.nuxeo.ecm.platform.usermanager.UserManager;
import org.nuxeo.runtime.api.Framework;
import org.nuxeo.runtime.model.DefaultComponent;

import se.dms.diarium.backend.constants.DMSConstants;

public class CSVLoaderService extends DefaultComponent {

    private static final Logger log = LogManager.getLogger(CSVLoaderService.class);

    private static final String ANCESTOR_TITLE = "ANCESTOR_TITLE";

    private String[] cvCSVColumns = new String[] { ECM_PRIMARYTYPE, DUBLINCORE_TITLE_PROPERTY,
            DUBLINCORE_DESCRIPTION_PROPERTY, PROP_CV_KODNAMN, PROP_CV_NAMN, PROP_CV_KOD, PROP_CV_GILTIGFRAN,
            PROP_CV_GILTIGTILL, PROP_CV_KORTNAMN, PROP_CV_SORTERING };

    private String[] checkListaCSVColumns = new String[] { ECM_PRIMARYTYPE, DUBLINCORE_TITLE_PROPERTY,
            DUBLINCORE_DESCRIPTION_PROPERTY,
            PROP_CHECKLISTA_CHECKLISTEPUNKT + "/" + PROP_CHECKLISTA_CHECKLISTEPUNKT_KLAR,
            PROP_CHECKLISTA_CHECKLISTEPUNKT + "/" + PROP_CHECKLISTA_CHECKLISTEPUNKT_NAMN,
            PROP_CHECKLISTA_CHECKLISTEPUNKT + "/" + PROP_CHECKLISTA_CHECKLISTEPUNKT_NOTERING };

    private String[] handlingstypCSVColumns = new String[] { ECM_PRIMARYTYPE, DUBLINCORE_TITLE_PROPERTY,
            DUBLINCORE_DESCRIPTION_PROPERTY, PROP_HANDLINGSTYP_HANDLINGSTYP, PROP_HANDLINGSTYP_HANDLINGSNAMN,
            PROP_HANDLINGSTYP_AUTOMATISKGALLRING, PROP_HANDLINGSTYP_GALLRINGSKOMMENTAR,
            PROP_HANDLINGSTYP_BEVARANDEKOMMENTAR, PROP_HANDLINGSTYP_SEKRETESS, PROP_HANDLINGSTYP_KOMMENTAR,
            PROP_HANDLINGSTYP_ARKIVERINGSREGEL, PROP_HANDLINGSTYP_ARKIVIERINGSTID, PROP_HANDLINGSTYP_GALLRINGSBESLUT,
            PROP_HANDLINGSTYP_GALLRINGSTID, PROP_HANDLINGSTYP_DIARIEFORING,
            PROP_HANDLINGSTYP_SAKERHETSSKYDDSKLASSIFICERING };

    private String[] klassificeringsstrukturCSVColumns = new String[] { ECM_PRIMARYTYPE, DUBLINCORE_TITLE_PROPERTY,
            DUBLINCORE_DESCRIPTION_PROPERTY, PROP_KLASSIFICERINGSSTRUKTUR_AGARE,
            PROP_KLASSIFICERINGSSTRUKTUR_GILTIGFRAN, PROP_KLASSIFICERINGSSTRUKTUR_GILTIGTILL,
            PROP_KLASSIFICERINGSSTRUKTUR_SYFTE, PROP_KLASSIFICERINGSSTRUKTUR_VERSION };

    private String[] klassCSVColumns = new String[] { ECM_PRIMARYTYPE, ANCESTOR_TITLE, DUBLINCORE_TITLE_PROPERTY,
            DUBLINCORE_DESCRIPTION_PROPERTY, PROP_KLASS_ANSVARIGORGANISATORISKENHET, PROP_KLASS_ARENDEMENING,
            PROP_KLASS_BEREDNINGSBESLUTSTYPER, PROP_KLASS_BESLUTSTYPER, PROP_KLASS_BEVARASGALLRAS,
            PROP_KLASS_CHECKLISTA, PROP_KLASS_FORDELNINGSPRINCIP, PROP_KLASS_GALLRINGSFORESKRIFT,
            PROP_KLASS_HANDLINGSTYPER, PROP_KLASS_KLASSTYP, PROP_KLASS_KOD, PROP_KLASS_LAGRUM, PROP_KLASS_NAMN,
            PROP_KLASS_PAJKLISTAN, PROP_KLASS_REGISTRERBAR, PROP_KLASS_RIKTNING,
            PROP_KLASS_SAKERHETSSKYDDSKLASSIFICERING, PROP_KLASS_SEKRETESS };

    private String[] organisationCSVColumns = new String[] { ECM_PRIMARYTYPE, ANCESTOR_TITLE, DUBLINCORE_TITLE_PROPERTY,
            DUBLINCORE_DESCRIPTION_PROPERTY, DMSConstants.PROP_ORGANISATIONSDEL_KORTNAMN,
            PROP_ORGANISATIONSDEL_ANSVARIG, PROP_ORGANISATIONSDEL_ANVANDARE, PROP_ORGANISATIONSDEL_NAMN,
            PROP_ORGANISATIONSDEL_KOD };

    private String primaryType;

    private DocumentModel myndighet;

    private boolean doUpdate;

    private CoreSession session;

    public void initializeCSVService(CoreSession session, String primaryType, DocumentModel myndighet,
            boolean doUpdate) {
        this.session = session;
        this.primaryType = primaryType;
        this.myndighet = myndighet;
        this.doUpdate = doUpdate;
    }

    public void runImport(Blob csvBlob) throws IOException {

        List<CSVRecord> csvRecordList = parseCsv(csvBlob);

        // validateHeaders(csvRecordList);

        Map<String, List<CSVRecord>> groupedRecords = groupRecords(csvRecordList);

        createOrUpdateDocument(groupedRecords);

        session.save();
    }

    /**
     * @param csvBlob
     * @return
     * @throws IOException
     */
    private List<CSVRecord> parseCsv(Blob csvBlob) throws IOException {
        try (Reader reader = new InputStreamReader(csvBlob.getStream(), StandardCharsets.UTF_8);
                CSVParser parser = CSVFormat.DEFAULT.withFirstRecordAsHeader()
                                                    .withIgnoreEmptyLines()
                                                    .withTrim()
                                                    .parse(reader)) {

            return parser.getRecords();
        }
    }

    /**
     * @param csvRecordList
     */
    private void validateHeaders(List<CSVRecord> csvRecordList) {
        if (csvRecordList.isEmpty()) {
            throw new NuxeoException("CSV file is empty or do not have appropriate headers");
        }
        CSVRecord first = csvRecordList.get(0);

        for (String col : getCSVHeaders()) {
            if (!first.isMapped(col)) {
                throw new NuxeoException("Missing column '" + col + "' into the CSV file. Import rollback done");
            }
        }
    }

    private Map<String, List<CSVRecord>> groupRecords(List<CSVRecord> csvRecordList) {
        Map<String, List<CSVRecord>> groupedRecords = new LinkedHashMap<>();
        for (CSVRecord csvRecord : csvRecordList) {
            long lineNumber = csvRecord.getRecordNumber() + 1; // Avoid header

            String title = csvRecord.get(DUBLINCORE_TITLE_PROPERTY);
            if (!primaryType.equals(csvRecord.get(ECM_PRIMARYTYPE))) {
                throw new NuxeoException("Document '" + title + "' with primaryType " + csvRecord.get(ECM_PRIMARYTYPE)
                        + " does not match provided primaryType " + primaryType + ", rollback done");
            }

            groupedRecords.computeIfAbsent(title, k -> new ArrayList<>()).add(csvRecord);
        }
        return groupedRecords;
    }

    private void createOrUpdateDocument(Map<String, List<CSVRecord>> groupedCSVRecords) {

        Map<String, DocumentModel> ancestorDocuments = new HashMap<String, DocumentModel>();

        for (String title : groupedCSVRecords.keySet()) {

            List<CSVRecord> csvRecordList = groupedCSVRecords.get(title);
            if (isVardeforradCV()) {
                if (csvRecordList.size() != 1) {
                    throw new NuxeoException("Record with title " + title + "has been defined twice");
                }
            }
            CSVRecord csvRecord = csvRecordList.get(0);
            String primaryType = csvRecord.get(ECM_PRIMARYTYPE);
            DocumentModel existing = findByTitle(myndighet, primaryType, title);

            if (existing != null) {
                if (!doUpdate) {
                    throw new NuxeoException("Document '" + title + "' already exists (doUpdate=false), rollback done");
                }

                setCustomProperties(primaryType, existing, csvRecordList);
                DocumentModel updatedDocument = session.saveDocument(existing);
                if (isOrganisationdel()) {
                    ancestorDocuments.put(title, updatedDocument);
                }

            } else {
                DocumentModel ancestor = null;
                if (isKlass()) {
                    // Check KlassificeringStruktur folder from its title defined in CSV column
                    String ancestorTitle = csvRecord.get(ANCESTOR_TITLE);
                    if (StringUtils.isNotBlank(ancestorTitle)) {
                        ancestor = findByTitle(myndighet, TYPE_KLASSIFICERINGSSTRUKTUR, ancestorTitle);
                    }
                    if (ancestor == null) {
                        throw new NuxeoException("Unable to find an ancestor as KlassificeringStruktur for primaryType "
                                + primaryType + " with title " + ancestorTitle + ", rollback");
                    }
                } else if (isOrganisationdel()) {
                    String ancestorTitle = csvRecord.get(ANCESTOR_TITLE);
                    if (StringUtils.isNotBlank(ancestorTitle)) {
                        // Check Organisationdel folder from its title defined in CSV column
                        ancestor = findByTitle(myndighet, TYPE_ORGANISATIONSDEL, ancestorTitle);
                        if (ancestor == null) {
                            ancestor = ancestorDocuments.get(ancestorTitle);
                        }
                    } else {
                        // Check Organisation default folder (no defined ancestor in CSV)
                        ancestor = findByTitle(myndighet, TYPE_ORGANISATION, DEFAULT_ORGANISATION_NAME);
                    }
                    if (ancestor == null) {
                        throw new NuxeoException(
                                "Unable to find an ancestor as Organisation or Organisationdel for primaryType "
                                        + primaryType + " with title " + ancestorTitle + ", rollback");
                    }
                } else {
                    // Check Informationsforvaltning default folder (no defined ancestor in CSV)
                    DocumentModel informationsforvaltning = findByTitle(myndighet, TYPE_INFORMATIONSFORVALTNING,
                            DEFAULT_INFORMATIONFORVALTNING_NAME);

                    ancestor = getAncestor(informationsforvaltning, primaryType, null, null);
                }
                if (ancestor == null) {
                    throw new NuxeoException(
                            "Unable to find an ancestor for primaryType " + primaryType + ", rollback");
                }

                DocumentModel doc = session.createDocumentModel(ancestor.getPathAsString(),
                        Framework.getService(PathSegmentService.class).generatePathSegment(title), primaryType);

                setCustomProperties(primaryType, doc, csvRecordList);

                DocumentModel createdDocument = session.createDocument(doc);
                if (isOrganisationdel()) {
                    ancestorDocuments.put(title, createdDocument);
                }
            }
        }
    }

    private DocumentModel findByTitle(DocumentModel ancestorFolder, String primaryType, String title) {
        String nxql = "SELECT * FROM " + primaryType + " WHERE ecm:ancestorId = '" + ancestorFolder.getId() + "'"
                + " AND dc:title = " + escapeNxql(title) + " AND ecm:isProxy = 0" + " AND ecm:isVersion = 0"
                + " AND ecm:isTrashed = 0";

        DocumentModelList results = session.query(nxql);

        if (results.size() > 1) {
            throw new NuxeoException("Error, " + results.size() + " found documents with title '" + title + "' (type "
                    + primaryType + "), rollback");
        }
        return results.isEmpty() ? null : results.get(0);
    }

    private String[] getCSVHeaders() {
        if (isVardeforradCV()) {
            return cvCSVColumns;
        }
        if (isCheckLista()) {
            return checkListaCSVColumns;
        }
        if (isHandlingstyp()) {
            return handlingstypCSVColumns;
        }
        if (isKlassificeringsstruktur()) {
            return klassificeringsstrukturCSVColumns;
        }
        if (isKlass()) {
            return klassCSVColumns;
        }
        if (isOrganisationdel()) {
            return organisationCSVColumns;
        }
        return null;
    }

    private DocumentModel getAncestor(DocumentModel rootFolder, String primaryType, DocumentModel parentFolder,
            String folderName) {

        switch (primaryType) {
        case TYPE_BEREDNINGSBESLUT -> {
            return session.getChild(rootFolder.getRef(),
                    Framework.getService(PathSegmentService.class)
                             .generatePathSegment(DEFAULT_BEREDNINGSBESLUTSTYPER_NAME));
        }
        case TYPE_BESLUT -> {
            return session.getChild(rootFolder.getRef(),
                    Framework.getService(PathSegmentService.class).generatePathSegment(DEFAULT_BESLUTSTYPER_NAME));
        }
        case TYPE_LAGRUM -> {
            return session.getChild(rootFolder.getRef(),
                    Framework.getService(PathSegmentService.class)
                             .generatePathSegment(DEFAULT_LAGRUMSBESKRIVNINGAR_NAME));
        }
        case TYPE_HANDLAGGNINGSSTATUS -> {
            return session.getChild(rootFolder.getRef(),
                    Framework.getService(PathSegmentService.class)
                             .generatePathSegment(DEFAULT_HANDLAGGNINGSSTATUSAR_NAME));
        }
        case TYPE_KLASSTYP -> {
            return session.getChild(rootFolder.getRef(),
                    Framework.getService(PathSegmentService.class).generatePathSegment(DEFAULT_KLASSTYPER_NAME));
        }
        case TYPE_ARENDEFAS -> {
            return session.getChild(rootFolder.getRef(),
                    Framework.getService(PathSegmentService.class).generatePathSegment(DEFAULT_ARENDEFASER_NAME));
        }
        case TYPE_CHECKLISTA -> {
            return session.getChild(rootFolder.getRef(),
                    Framework.getService(PathSegmentService.class).generatePathSegment(DEFAULT_CHECKLISTOR_NAME));
        }
        case TYPE_HANDLINGSTYP -> {
            return session.getChild(rootFolder.getRef(),
                    Framework.getService(PathSegmentService.class).generatePathSegment(DEFAULT_HANDLINGSTYPER_NAME));
        }
        case TYPE_KLASSIFICERINGSSTRUKTUR -> {
            return session.getChild(rootFolder.getRef(),
                    Framework.getService(PathSegmentService.class)
                             .generatePathSegment(DEFAULT_KLASSIFICERINGSSTRUKTURER_NAME));
        }
        case TYPE_ORGANISATIONSDEL -> {
            return session.getChild(myndighet.getRef(), DEFAULT_ORGANISATION_NAME);
        }
        case TYPE_KLASS -> {
            return session.getChild(parentFolder.getRef(),
                    Framework.getService(PathSegmentService.class).generatePathSegment(folderName));
        }
        default -> {
            return null;
        }

        }
    }

    private DocumentModel setCustomProperties(String primaryType, DocumentModel doc, List<CSVRecord> csvRecordList) {

        String[] csvColumns = getCSVHeaders();
        // Specific case for Checklista (1 line = 1 entry on multivalued complex type)

        if (isVardeforradCV() || isHandlingstyp() || isKlassificeringsstruktur() || isKlass() || isOrganisationdel()) {

            CSVRecord csvRecord = csvRecordList.get(0);
            for (String col : csvColumns) {
                if (!ECM_PRIMARYTYPE.equals(col) && !ANCESTOR_TITLE.equals(col)) {
                    if (csvRecord.isSet(col) && csvRecord.get(col) != null && !csvRecord.get(col).isBlank()) {
                        String value = csvRecord.get(col);

                        String[] values = value.split(Pattern.quote("|"));
                        String[] updatedValues = new String[values.length];

                        if (isMultivalued(col)) {
                            for (int i = 0; i < values.length; i++) {
                                updatedValues[i] = values[i];
                                if (isValueRelatedToDocument(col, values[i])) {
                                    DocumentModel linkedDocument = getRelatedToDocument(col, values[i]);
                                    if (linkedDocument == null) {
                                        throw new NuxeoException("Line " + csvRecord.getRecordNumber()
                                                + " error property " + col + " with value " + values[i]
                                                + " is related to a non existing document title, rollback");
                                    }
                                    // Assign referenced document as metadata value instead of csv value
                                    updatedValues[i] = linkedDocument.getId();
                                }
                                if (!isValueInDirectory(col, values[i])) {
                                    throw new NuxeoException("Line " + csvRecord.getRecordNumber() + " error property "
                                            + col + " with value " + values[i]
                                            + " is not available in vocabulary, rollback");
                                }
                                if (!isValueAsUser(col, values[i])) {
                                    throw new NuxeoException("Line " + csvRecord.getRecordNumber() + " error property "
                                            + col + " with value " + values[i] + " is not available as user, rollback");
                                }
                            }
                            try {
                                doc.setPropertyValue(col, updatedValues);
                            } catch (Exception e) {
                                throw new NuxeoException(
                                        "Line " + csvRecord.getRecordNumber() + " error setting property " + col
                                                + " with value " + updatedValues + ", rollback.",
                                        e);
                            }

                        } else {
                            if (isValueRelatedToDocument(col, csvRecord.get(col))) {
                                DocumentModel linkedDocument = getRelatedToDocument(col, csvRecord.get(col));
                                if (linkedDocument == null) {
                                    throw new NuxeoException("Line " + csvRecord.getRecordNumber() + " error property "
                                            + col + " with value " + csvRecord.get(col)
                                            + " is related to a non existing document title, rollback");
                                }
                                // Assign referenced document as metadata value instead of csv value
                                value = linkedDocument.getId();
                            }
                            if (!isValueInDirectory(col, csvRecord.get(col))) {
                                throw new NuxeoException("Line " + csvRecord.getRecordNumber() + " error property "
                                        + col + " with value " + csvRecord.get(col)
                                        + " is not available in vocabulary, rollback");
                            }
                            if (!isValueAsUser(col, csvRecord.get(col))) {
                                throw new NuxeoException("Line " + csvRecord.getRecordNumber() + " error property "
                                        + col + " with value " + csvRecord.get(col)
                                        + " is not available as user, rollback");
                            }

                            try {
                                doc.setPropertyValue(col, value);
                            } catch (Exception e) {
                                throw new NuxeoException(
                                        "Line " + csvRecord.getRecordNumber() + " error setting property " + col
                                                + " with value " + csvRecord.get(col) + ", rollback.",
                                        e);
                            }

                        }

                    }
                }
            }

        } else if (isCheckLista()) {
            List<Map<String, Serializable>> checklistepunktList = new ArrayList<Map<String, Serializable>>();

            for (CSVRecord csvRecord : csvRecordList) {

                Map<String, Serializable> checklistepunkt = new HashMap<String, Serializable>();
                for (String col : csvColumns) {
                    if (!ECM_PRIMARYTYPE.equals(col) && !ANCESTOR_TITLE.equals(col)) {
                        try {
                            if (col.startsWith(PROP_CHECKLISTA_CHECKLISTEPUNKT + "/")) {

                                checklistepunkt.put(col.replaceAll(PROP_CHECKLISTA_CHECKLISTEPUNKT + "/", ""),
                                        csvRecord.get(col));
                            } else {
                                doc.setPropertyValue(col, csvRecord.get(col));
                            }
                        } catch (Exception e) {
                            throw new NuxeoException("Line " + csvRecord.getRecordNumber() + " error setting property "
                                    + col + " with value " + csvRecord.get(col) + ", rollback.", e);
                        }
                    }
                }
                checklistepunktList.add(checklistepunkt);
            }
            doc.setPropertyValue(PROP_CHECKLISTA_CHECKLISTEPUNKT, (Serializable) checklistepunktList);
        }

        return doc;

    }

    private boolean isVardeforradCV() {
        switch (primaryType) {
        case TYPE_BEREDNINGSBESLUT -> {
            return true;
        }
        case TYPE_BESLUT -> {
            return true;
        }
        case TYPE_LAGRUM -> {
            return true;
        }
        case TYPE_HANDLAGGNINGSSTATUS -> {
            return true;
        }
        case TYPE_KLASSTYP -> {
            return true;
        }
        case TYPE_ARENDEFAS -> {
            return true;
        }

        default -> {
            return false;
        }

        }

    }

    private boolean isCheckLista() {
        switch (primaryType) {
        case TYPE_CHECKLISTA -> {
            return true;
        }

        default -> {
            return false;
        }

        }
    }

    private boolean isHandlingstyp() {
        switch (primaryType) {
        case TYPE_HANDLINGSTYP -> {
            return true;
        }

        default -> {
            return false;
        }

        }
    }

    private boolean isKlassificeringsstruktur() {
        switch (primaryType) {
        case TYPE_KLASSIFICERINGSSTRUKTUR -> {
            return true;
        }

        default -> {
            return false;
        }

        }
    }

    private boolean isKlass() {
        switch (primaryType) {
        case TYPE_KLASS -> {
            return true;
        }

        default -> {
            return false;
        }

        }
    }

    private boolean isOrganisationdel() {
        switch (primaryType) {
        case TYPE_ORGANISATIONSDEL -> {
            return true;
        }

        default -> {
            return false;
        }

        }
    }

    private boolean isMultivalued(String metadata) {

        String[] multivaluedProps = new String[] { PROP_CHECKLISTA_CHECKLISTEPUNKT, PROP_KLASS_ARENDEMENING,
                PROP_KLASS_BEREDNINGSBESLUTSTYPER, PROP_KLASS_BESLUTSTYPER, PROP_KLASS_HANDLINGSTYPER,
                PROP_KLASS_LAGRUM, PROP_ORGANISATIONSDEL_ANVANDARE, PROP_HANDLINGSTYP_HANDLINGSNAMN };

        if (Arrays.asList(multivaluedProps).contains(metadata)) {
            return true;
        }
        return false;
    }

    private boolean isComplex(String metadata) {

        String[] complexProps = new String[] { PROP_CHECKLISTA_CHECKLISTEPUNKT };

        if (Arrays.asList(complexProps).contains(metadata)) {
            return true;
        }
        return false;
    }

    private boolean isValueInDirectory(String metadata, String value) {
        String directoryName = null;
        if (PROP_HANDLINGSTYP_ARKIVERINGSREGEL.equals(metadata)) {
            directoryName = VOC_ARKIVERINGSREGEL;
        } else if (PROP_HANDLINGSTYP_SAKERHETSSKYDDSKLASSIFICERING.equals(metadata)) {
            directoryName = VOC_SAKERHETSSKYDDSKLASSIFICERING;
        } else if (PROP_HANDLINGSTYP_SEKRETESS.equals(metadata)) {
            directoryName = VOC_SEKRETESS;
        }

        // gallringsforeskrift => Lagrum

        if (directoryName == null) {
            // Metadata not related to a vocabulary, true by default
            return true;
        }
        DirectoryService ds = Framework.getService(DirectoryService.class);
        try (Session session = ds.open(directoryName)) {
            DocumentModel entry = session.getEntry(value);
            return entry != null;
        }
    }

    private boolean isValueAsUser(String metadata, String value) {

        String[] valueAsUserProps = new String[] { PROP_ORGANISATIONSDEL_ANSVARIG, PROP_ORGANISATIONSDEL_ANVANDARE };

        if (!Arrays.asList(valueAsUserProps).contains(metadata)) {
            return true;
        }
        UserManager userManager = Framework.getService(UserManager.class);
        return userManager.getPrincipal(value) != null;
    }

    private boolean isValueRelatedToDocument(String metadata, String value) {

        String[] availableProps = new String[] { PROP_HANDLINGSTYP_GALLRINGSBESLUT,
                PROP_KLASS_ANSVARIGORGANISATORISKENHET, PROP_KLASS_BEREDNINGSBESLUTSTYPER, PROP_KLASS_BESLUTSTYPER,
                PROP_KLASS_CHECKLISTA, PROP_KLASS_GALLRINGSFORESKRIFT, PROP_KLASS_HANDLINGSTYPER, PROP_KLASS_KLASSTYP,
                PROP_KLASS_LAGRUM };

        if (Arrays.asList(availableProps).contains(metadata)) {
            return true;
        }

        // Metadata not related to a document, false by default
        return false;
    }

    private DocumentModel getRelatedToDocument(String metadata, String value) {

        if (PROP_HANDLINGSTYP_GALLRINGSBESLUT.equals(metadata)) {
            return findByTitle(myndighet, TYPE_BESLUT, value);
        }

        if (PROP_KLASS_ANSVARIGORGANISATORISKENHET.equals(metadata)) {
            return findByTitle(myndighet, TYPE_ORGANISATIONSDEL, value); // TODO Confirm the type
        }
        if (PROP_KLASS_BEREDNINGSBESLUTSTYPER.equals(metadata)) {
            return findByTitle(myndighet, TYPE_BEREDNINGSBESLUT, value);
        }
        if (PROP_KLASS_BESLUTSTYPER.equals(metadata)) {
            return findByTitle(myndighet, TYPE_BESLUT, value);
        }

        if (PROP_KLASS_CHECKLISTA.equals(metadata)) {
            return findByTitle(myndighet, TYPE_CHECKLISTA, value);
        }
        if (PROP_KLASS_GALLRINGSFORESKRIFT.equals(metadata)) {
            return findByTitle(myndighet, TYPE_LAGRUM, value); // TODO Confirm the type
        }
        if (PROP_KLASS_HANDLINGSTYPER.equals(metadata)) {
            return findByTitle(myndighet, TYPE_HANDLINGSTYP, value);
        }
        if (PROP_KLASS_KLASSTYP.equals(metadata)) {
            return findByTitle(myndighet, TYPE_KLASSTYP, value);
        }
        if (PROP_KLASS_LAGRUM.equals(metadata)) {
            return findByTitle(myndighet, TYPE_LAGRUM, value);
        }

        // Metadata not related to a document, so null result
        return null;
    }

    private static String escapeNxql(String value) {
        return "'" + value.replace("'", "\\'") + "'";
    }
}
