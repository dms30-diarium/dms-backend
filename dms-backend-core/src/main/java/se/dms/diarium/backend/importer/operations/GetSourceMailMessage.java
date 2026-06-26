package se.dms.diarium.backend.importer.operations;

import static se.dms.diarium.backend.constants.DMSConstants.PROP_IMPORT_REFERENSER;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_MAILMESSAGE;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.nuxeo.ecm.automation.core.annotations.Context;
import org.nuxeo.ecm.automation.core.annotations.Operation;
import org.nuxeo.ecm.automation.core.annotations.OperationMethod;
import org.nuxeo.ecm.core.api.CoreSession;
import org.nuxeo.ecm.core.api.DocumentModel;
import org.nuxeo.ecm.core.api.DocumentModelList;
import org.nuxeo.ecm.core.query.sql.NXQL;
import org.nuxeo.elasticsearch.api.ElasticSearchService;
import org.nuxeo.elasticsearch.query.NxQueryBuilder;
import org.nuxeo.runtime.api.Framework;

import se.dms.diarium.backend.constants.DMSConstants;

@Operation(id = GetSourceMailMessage.ID, category = DMSConstants.DMS_OPERATION_CATEGORY_MAIL, label = GetSourceMailMessage.LABEL, description = GetSourceMailMessage.DESCRIPTION)
public class GetSourceMailMessage {

    private static final Log LOGGER = LogFactory.getLog(GetSourceMailMessage.class);

    public static final String ID = DMSConstants.DMS_OPERATION_CATEGORY_MAIL + ".GetSourceMailMessage";

    public static final String LABEL = "DMS Mail - Get Source Mail Message";

    public static final String DESCRIPTION = "";

    @Context
    protected CoreSession session;

    @OperationMethod()
    public DocumentModel run(DocumentModel doc) {
        ElasticSearchService ess = Framework.getService(ElasticSearchService.class);
        DocumentModelList results = ess.query(buildQuery(doc));
        return results.isEmpty() ? null : results.get(0);
    }

    private NxQueryBuilder buildQuery(DocumentModel doc) {
        StringBuilder sbQuery = new StringBuilder();

        sbQuery.append("SELECT * FROM ")
               .append(TYPE_MAILMESSAGE)
               .append(" WHERE ")
               .append(PROP_IMPORT_REFERENSER)
               .append("/*/arende = ")
               .append(NXQL.escapeString(doc.getId()))
               .append(" OR ")
               .append(PROP_IMPORT_REFERENSER)
               .append("/*/handling = ")
               .append(NXQL.escapeString(doc.getId()))
               .append(" OR ")
               .append(PROP_IMPORT_REFERENSER)
               .append("/*/filer/*/fil = ")
               .append(NXQL.escapeString(doc.getId()));
        return new NxQueryBuilder(session).nxql(sbQuery.toString()).limit(50);
    }

}