package se.dms.diarium.backend.template.operations;

import static se.dms.diarium.backend.constants.DMSConstants.TYPE_MYNDIGHET;

import java.util.List;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.nuxeo.ecm.automation.core.annotations.Context;
import org.nuxeo.ecm.automation.core.annotations.Operation;
import org.nuxeo.ecm.automation.core.annotations.OperationMethod;
import org.nuxeo.ecm.automation.core.annotations.Param;
import org.nuxeo.ecm.core.api.CoreSession;
import org.nuxeo.ecm.core.api.DocumentModel;
import org.nuxeo.ecm.core.api.DocumentModelList;
import org.nuxeo.elasticsearch.api.ElasticSearchService;
import org.nuxeo.elasticsearch.query.NxQueryBuilder;
import org.nuxeo.runtime.api.Framework;

import se.dms.diarium.backend.constants.DMSConstants;

@Operation(id = FilterTemplatesByType.ID, category = DMSConstants.DMS_OPERATION_CATEGORY_TEMPLATE, label = FilterTemplatesByType.LABEL, description = FilterTemplatesByType.DESCRIPTION, aliases = {
        "DMS.TR.FilterTemplatesByType" })
public class FilterTemplatesByType {

    private static final Log LOGGER = LogFactory.getLog(FilterTemplatesByType.class);

    public static final String ID = DMSConstants.DMS_OPERATION_CATEGORY_TEMPLATE + ".FilterTemplatesByType";

    public static final String LABEL = "DMS Template - Filter Templates By Type";

    public static final String DESCRIPTION = "";

    @Context
    protected CoreSession session;

    @Param(name = "docType")
    protected String docType = "Utkast";

    @OperationMethod()
    public DocumentModelList run(DocumentModel document) {
        List<DocumentModel> ancestors = session.getParentDocuments(document.getParentRef());
        DocumentModel myndighet = ancestors.stream()
                                           .filter(doc -> doc.getType().equals(TYPE_MYNDIGHET))
                                           .findFirst()
                                           .orElse(null);

        String query = "SELECT * FROM Utkastmall" + " WHERE ecm:isTrashed = 0"
                + " AND tmpl:applicableTypes IN ( \"all\", \"" + docType + "\")" + " AND ecm:isVersion = 0";

        if (myndighet != null) {
            query += " AND ecm:ancestorId = '" + myndighet.getId() + "'";
        }

        ElasticSearchService ess = Framework.getService(ElasticSearchService.class);
        return ess.query(new NxQueryBuilder(session).nxql(query).limit(1000));
    }

}