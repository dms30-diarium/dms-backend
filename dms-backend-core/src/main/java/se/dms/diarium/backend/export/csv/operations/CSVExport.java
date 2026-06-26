package se.dms.diarium.backend.export.csv.operations;

import static org.nuxeo.ecm.webengine.servlet.WebConst.SC_BAD_REQUEST;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.nuxeo.ecm.automation.core.annotations.Context;
import org.nuxeo.ecm.automation.core.annotations.Operation;
import org.nuxeo.ecm.automation.core.annotations.OperationMethod;
import org.nuxeo.ecm.automation.core.annotations.Param;
import org.nuxeo.ecm.automation.core.util.PageProviderHelper;
import org.nuxeo.ecm.automation.core.util.Properties;
import org.nuxeo.ecm.automation.core.util.StringList;
import org.nuxeo.ecm.core.api.CoreSession;
import org.nuxeo.ecm.core.api.NuxeoException;
import org.nuxeo.ecm.core.bulk.BulkService;
import org.nuxeo.ecm.core.bulk.message.BulkCommand;
import org.nuxeo.ecm.core.bulk.message.BulkStatus;
import org.nuxeo.ecm.core.query.sql.NXQL;
import org.nuxeo.ecm.platform.query.api.PageProvider;
import org.nuxeo.ecm.platform.query.api.PageProviderDefinition;
import org.nuxeo.ecm.platform.query.api.PageProviderService;
import org.nuxeo.runtime.api.Framework;

import se.dms.diarium.backend.constants.DMSConstants;

@Operation(id = CSVExport.ID, category = DMSConstants.DMS_OPERATION_CATEGORY_EXPORT, label = CSVExport.LABEL, description = CSVExport.DESCRIPTION, aliases = {
        "Export.CSVExport" })
public class CSVExport {
    private static final Logger log = LogManager.getLogger(CSVExport.class);

    public static final String ID = DMSConstants.DMS_OPERATION_CATEGORY_EXPORT + ".CSVExport";

    public static final String LABEL = "DMS Export - CSV Export";

    public static final String DESCRIPTION = "";

    public static final String FIELDS_CTX_DATA = "fields";

    public static final String HEADERS_CTX_DATA = "headers";

    public static final String REPOSITORY_CTX_DATA = "repository";

    @Context
    protected CoreSession session;

    @Context
    protected BulkService service;

    @Param(name = "providerName", required = false)
    protected String providerName;

    @Param(name = "documentIds", required = false)
    protected StringList documentIds;

    @Param(name = PageProviderService.NAMED_PARAMETERS, required = false, description = "Named parameters to pass to the page provider to fill in query variables.")
    protected Properties namedParameters;

    @Param(name = "headers", required = false)
    protected StringList headers;

    @Param(name = "fields", required = false)
    protected StringList fields;

    @Param(name = "repositoryName", required = false)
    protected String repositoryName;

    @Param(name = "bucketSize", required = false)
    protected int bucketSize;

    @Param(name = "batchSize", required = false)
    protected int batchSize;

    @OperationMethod(asyncService = BulkService.class)
    public BulkStatus run() {
        PageProvider<?> provider = buildProvider();

        String query = PageProviderHelper.buildQueryStringWithAggregates(provider);

        String scroller = Framework.getService(PageProviderService.class).getPageProviderType(provider).toString();
        BulkCommand.Builder builder = new BulkCommand.Builder("customCsvExport", query,
                session.getPrincipal().getName()).scroller(scroller);

        Map<String, Serializable> params = new HashMap<>();
        params.put(HEADERS_CTX_DATA, headers);
        params.put(FIELDS_CTX_DATA, fields);
        builder.params(params);

        if (repositoryName != null) {
            builder.repository(repositoryName);
            params.put(REPOSITORY_CTX_DATA, repositoryName);
        } else {
            builder.repository(session.getRepositoryName());
            params.put(REPOSITORY_CTX_DATA, session.getRepositoryName());
        }

        String commandId;
        try {
            BulkCommand command = builder.build();
            log.debug("Submitting Bulk Command: {}", command);
            commandId = service.submit(command);
        } catch (IllegalArgumentException e) {
            throw new NuxeoException(e.getMessage(), e, SC_BAD_REQUEST);
        }
        BulkStatus status = service.getStatus(commandId);
        log.debug("Status: {}", status);
        return status;
    }

    private PageProvider<?> buildProvider() {
        PageProviderDefinition def = documentIds != null && !documentIds.isEmpty()
                ? PageProviderHelper.getQueryPageProviderDefinition(buildIdsQuery())
                : PageProviderHelper.getPageProviderDefinition(providerName);

        return PageProviderHelper.getPageProvider(session, def, namedParameters);
    }

    private String buildIdsQuery() {
        String escapedIds = documentIds.stream().map(NXQL::escapeString).collect(Collectors.joining(","));
        return "SELECT * FROM Document WHERE ecm:uuid IN (" + escapedIds + ")";
    }

}