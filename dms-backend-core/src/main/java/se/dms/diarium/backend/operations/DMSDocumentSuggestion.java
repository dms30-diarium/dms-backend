package se.dms.diarium.backend.operations;

import static se.dms.diarium.backend.constants.DMSConstants.PROP_ARENDE_ARENDETYP;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_AR_KLASSIFICERINGSSTRUKTUR;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_CV_GILTIGFRAN;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_CV_GILTIGTILL;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_CV_KOD;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_DC_TITLE;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_KLASS_BEREDNINGSBESLUTSTYPER;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_KLASS_BESLUTSTYPER;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_KLASS_HANDLINGSTYPER;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_KLASS_KOD;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_KLASS_LAGRUM;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_KLASS_REGISTRERBAR;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_ARENDE;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_BEREDNINGSBESLUT;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_BESLUT;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_CHECKLISTA;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_HANDLING;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_HANDLINGSTYP;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_KLASS;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_KLASSIFICERINGSSTRUKTUR;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_KLASSTYP;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_LAGRUM;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_MYNDIGHET;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_ORGANISATIONSDEL;

import java.util.List;
import java.util.Optional;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.nuxeo.ecm.automation.OperationException;
import org.nuxeo.ecm.automation.core.annotations.Context;
import org.nuxeo.ecm.automation.core.annotations.Operation;
import org.nuxeo.ecm.automation.core.annotations.OperationMethod;
import org.nuxeo.ecm.automation.core.annotations.Param;
import org.nuxeo.ecm.automation.core.util.PageProviderHelper;
import org.nuxeo.ecm.automation.jaxrs.io.documents.PaginableDocumentModelListImpl;
import org.nuxeo.ecm.core.api.CoreSession;
import org.nuxeo.ecm.core.api.DocumentModel;
import org.nuxeo.ecm.core.api.DocumentModelList;
import org.nuxeo.ecm.core.api.IdRef;
import org.nuxeo.ecm.core.query.sql.NXQL;
import org.nuxeo.ecm.platform.query.api.PageProvider;
import org.nuxeo.ecm.platform.query.api.PageProviderDefinition;

import se.dms.diarium.backend.constants.DMSConstants;

@Operation(id = DMSDocumentSuggestion.ID, category = DMSConstants.DMS_OPERATION_CATEGORY_SUGGESTION, label = DMSDocumentSuggestion.LABEL, description = DMSDocumentSuggestion.DESCRIPTION, aliases = {
        "Document.DMSDocumentSuggestion" })
public class DMSDocumentSuggestion {

    public static final String ID = DMSConstants.DMS_OPERATION_CATEGORY_SUGGESTION + ".DocumentSuggestion";

    public static final String LABEL = "DMS Suggestion - Suggest Document";

    public static final String DESCRIPTION = "";

    private static final Log log = LogFactory.getLog(DMSDocumentSuggestion.class);

    @Context
    protected CoreSession session;

    @Param(name = "docType", required = false)
    protected String docType;

    @Param(name = "parentRef", required = false)
    protected String parentRef;

    @Param(name = "targetType", required = true)
    protected String targetType;

    @Param(name = "selectedKlass", required = false)
    protected String selectedKlass;

    @Param(name = "searchTerm", required = false)
    protected String searchTerm;

    @Param(name = "currentPageIndex", alias = "page", required = true, description = "Target listing page.")
    protected Integer currentPageIndex;

    @Param(name = "pageSize", required = true, description = "Entries number per page.")
    protected Integer pageSize;

    @OperationMethod
    public DocumentModelList run() throws OperationException {
        QueryBuilder qb = switch (targetType) {
        case TYPE_ARENDE -> buildArendeQuery();
        case TYPE_HANDLING -> buildHandlingQuery();
        case TYPE_KLASSIFICERINGSSTRUKTUR -> buildKlassificeringsstrukturQuery();
        case TYPE_KLASS -> buildKlassQuery();
        case TYPE_KLASSTYP -> buildKlasstypQuery();
        case TYPE_HANDLINGSTYP -> buildHandlingstypQuery();
        case TYPE_BEREDNINGSBESLUT -> buildBeredningsbeslutQuery();
        case TYPE_ORGANISATIONSDEL -> buildOrganisationsdelQuery();
        case TYPE_LAGRUM -> buildLagrumQuery();
        case TYPE_BESLUT -> buildBeslutQuery();
        case TYPE_CHECKLISTA -> buildChecklistaQuery();
        case TYPE_MYNDIGHET -> buildMyndighetQuery();

        default -> throw new IllegalStateException("Unexpected targetType: " + targetType);
        };

        log.debug(qb.toString());
        return query(qb.toString());
    }

    private DocumentModelList query(String nxqlQuery) throws OperationException {
        PageProviderDefinition def = PageProviderHelper.getQueryPageProviderDefinition(nxqlQuery);

        Long targetPage = currentPageIndex != null ? currentPageIndex.longValue() : null;
        Long targetPageSize = pageSize != null ? pageSize.longValue() : null;

        PageProvider<DocumentModel> pp = (PageProvider<DocumentModel>) PageProviderHelper.getPageProvider(session, def,
                null, null, null, targetPageSize, targetPage);
        PaginableDocumentModelListImpl res = new PaginableDocumentModelListImpl(pp);
        if (res.hasError()) {
            throw new OperationException(res.getErrorMessage());
        }
        return res;
    }

    // Query builders for type
    private QueryBuilder buildArendeQuery() {
        return new QueryBuilder(session, targetType, searchTerm).sameMyndighet(parentRef);
    }

    private QueryBuilder buildHandlingQuery() {
        return new QueryBuilder(session, targetType, searchTerm).sameMyndighet(parentRef);
    }

    private QueryBuilder buildKlassificeringsstrukturQuery() {
        return new QueryBuilder(session, targetType, searchTerm).sameMyndighet(parentRef);
    }

    private QueryBuilder buildKlassQuery() {
        QueryBuilder qb = new QueryBuilder(session, targetType, searchTerm);

        if (docType.equals(TYPE_ARENDE)) {
            qb.ancestorsFromProperty(parentRef, PROP_AR_KLASSIFICERINGSSTRUKTUR);
        } else {
            qb.sameMyndighet(parentRef);
        }
        qb.query.append(" AND ").append(PROP_KLASS_REGISTRERBAR).append(" = 1");

        qb.orderBy(PROP_KLASS_KOD);

        return qb;
    }

    private QueryBuilder buildKlasstypQuery() {
        return new QueryBuilder(session, targetType, searchTerm).sameMyndighet(parentRef)
                                                                .dateRange()
                                                                .orderBy(PROP_CV_KOD);
    }

    private QueryBuilder buildHandlingstypQuery() {
        QueryBuilder qb = new QueryBuilder(session, targetType, searchTerm);

        if (docType.equals(TYPE_HANDLING)) {
            qb.uuidsFromProperty(parentRef, PROP_ARENDE_ARENDETYP, PROP_KLASS_HANDLINGSTYPER);
        } else {
            qb.sameMyndighet(parentRef);
        }

        return qb;
    }

    private QueryBuilder buildBeredningsbeslutQuery() {
        QueryBuilder qb = new QueryBuilder(session, targetType, searchTerm);

        if (docType.equals(TYPE_ARENDE)) {
            qb.uuidsFromProperty(selectedKlass, PROP_KLASS_BEREDNINGSBESLUTSTYPER);
        } else {
            qb.sameMyndighet(parentRef);
        }

        qb.dateRange().orderBy(PROP_CV_KOD);
        return qb;
    }

    private QueryBuilder buildOrganisationsdelQuery() {
        return new QueryBuilder(session, targetType, searchTerm).sameMyndighet(parentRef);
    }

    private QueryBuilder buildLagrumQuery() {
        QueryBuilder qb = new QueryBuilder(session, targetType, searchTerm);

        if (docType.equals(TYPE_ARENDE)) {
            qb.uuidsFromProperty(selectedKlass, PROP_KLASS_LAGRUM);
        } else if (docType.equals(TYPE_HANDLING)) {
            qb.uuidsFromProperty(parentRef, PROP_ARENDE_ARENDETYP, PROP_KLASS_LAGRUM);
        } else {
            qb.sameMyndighet(parentRef);
        }

        qb.dateRange().orderBy(PROP_CV_KOD);

        return qb;
    }

    private QueryBuilder buildBeslutQuery() {
        QueryBuilder qb = new QueryBuilder(session, targetType, searchTerm);

        if (docType.equals(TYPE_ARENDE)) {
            qb.uuidsFromProperty(selectedKlass, PROP_KLASS_BESLUTSTYPER);
        } else {
            qb.sameMyndighet(parentRef);
        }

        qb.dateRange().orderBy(PROP_CV_KOD);
        return qb;
    }

    private QueryBuilder buildChecklistaQuery() {
        return new QueryBuilder(session, targetType, searchTerm).sameMyndighet(parentRef);
    }

    private QueryBuilder buildMyndighetQuery() {
        return new QueryBuilder(session, targetType, searchTerm).orderBy(PROP_DC_TITLE);
    }

    // Helper Class
    private static class QueryBuilder {
        public final StringBuilder query;

        private final CoreSession session;

        public QueryBuilder(CoreSession session, String targetType, String searchTerm) {
            this.session = session;
            query = new StringBuilder().append("SELECT * FROM ")
                                       .append(targetType)
                                       .append(" WHERE ecm:mixinType != 'HiddenInNavigation'")
                                       .append(" AND ecm:isVersion = 0")
                                       .append(" AND ecm:isTrashed = 0");

            if (searchTerm != null) {
                query.append(" AND ")
                     .append(PROP_DC_TITLE)
                     .append(" ILIKE '%")
                     .append(NXQL.escapeStringInner(searchTerm))
                     .append("%'");
            }
        }

        public QueryBuilder sameMyndighet(String parentRef) {
            if (session.exists(new IdRef(parentRef))) {
                List<DocumentModel> ancestors = session.getParentDocuments(new IdRef(parentRef));
                Optional<DocumentModel> myndighet = ancestors.stream()
                                                             .filter(doc -> doc.getType().equals(TYPE_MYNDIGHET))
                                                             .findFirst();
                if (myndighet.isPresent()) {
                    query.append(" AND ecm:ancestorId = '").append(myndighet.get().getId()).append("'");
                }
            }
            return this;
        }

        public QueryBuilder ancestorsFromProperty(String parentRef, String xpath) {
            DocumentModel doc = session.getDocument(new IdRef(parentRef));
            String propertyValue = (String) doc.getPropertyValue(xpath);
            if (propertyValue != null) {
                query.append(" AND ecm:ancestorId = '").append(propertyValue).append("'");
            }
            return this;
        }

        public QueryBuilder orderBy(String xpath) {
            query.append(" ORDER BY ").append(xpath);
            return this;
        }

        public QueryBuilder uuidsFromProperty(String parentRef, String xpath) {
            DocumentModel doc = session.getDocument(new IdRef(parentRef));
            String[] ids = (String[]) doc.getPropertyValue(xpath);
            query.append(" AND ecm:uuid IN ('").append(String.join("','", ids)).append("')");
            return this;
        }

        public QueryBuilder uuidsFromProperty(String parentRef, String parentXpath, String xpath) {
            DocumentModel doc = session.getDocument(new IdRef(parentRef));
            String propertyValue = (String) doc.getPropertyValue(parentXpath);

            return uuidsFromProperty(propertyValue, xpath);
        }

        public QueryBuilder dateRange() {
            query.append(" AND ")
                 .append(PROP_CV_GILTIGFRAN)
                 .append(" <= NOW() AND (")
                 .append(PROP_CV_GILTIGTILL)
                 .append(" >= NOW() OR ")
                 .append(PROP_CV_GILTIGTILL)
                 .append(" IS NULL)");
            return this;
        }

        public QueryBuilder append(String clause) {
            query.append(clause);
            return this;
        }

        @Override
        public String toString() {
            return query.toString();
        }
    }

}
