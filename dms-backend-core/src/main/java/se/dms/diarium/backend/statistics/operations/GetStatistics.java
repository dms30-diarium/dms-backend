package se.dms.diarium.backend.statistics.operations;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.json.JSONObject;
import org.nuxeo.ecm.automation.core.annotations.Context;
import org.nuxeo.ecm.automation.core.annotations.Operation;
import org.nuxeo.ecm.automation.core.annotations.OperationMethod;
import org.nuxeo.ecm.automation.core.annotations.Param;
import org.nuxeo.ecm.core.api.CoreSession;
import org.nuxeo.ecm.core.api.impl.blob.StringBlob;
import org.nuxeo.runtime.api.Framework;

import se.dms.diarium.backend.constants.DMSConstants;
import se.dms.diarium.backend.statistics.aggregations.AverageClosingTimeAggregation;
import se.dms.diarium.backend.statistics.aggregations.AverageRegistrarClosingTimeAggregation;
import se.dms.diarium.backend.statistics.aggregations.TotalArendeNumberAggregation;
import se.dms.diarium.backend.statistics.aggregations.TotalClosedArendeAggregation;
import se.dms.diarium.backend.statistics.aggregations.TotalEstablishedHandlingAggregation;
import se.dms.diarium.backend.statistics.aggregations.TotalIncommingHandlingAggregation;
import se.dms.diarium.backend.statistics.service.StatisticsService;

@Operation(id = GetStatistics.ID, category = DMSConstants.DMS_OPERATION_CATEGORY_STATISTICS, label = GetStatistics.LABEL, description = GetStatistics.DESCRIPTION, aliases = {
        "DMS.GetStatistics" })
public class GetStatistics {

    private static final Log LOGGER = LogFactory.getLog(GetStatistics.class);

    public static final String ID = DMSConstants.DMS_OPERATION_CATEGORY_STATISTICS + ".GetStatistics";

    public static final String LABEL = "DMS Statistics - Get Statistics";

    public static final String DESCRIPTION = "Run export of statistics";

    @Context
    protected CoreSession session;

    @Param(name = "klass", required = false)
    protected String klass;

    @Param(name = "organisationsdel", required = false)
    protected String organisationsdel;

    @Param(name = "month", required = false)
    protected Integer month = -1;

    @Param(name = "year", required = false)
    protected Integer year = -1;

    @Param(name = "aggregations", required = false, description = "Comma separated list of aggregations. Keep empty for all")
    protected String aggregations = String.join(",", TotalArendeNumberAggregation.NAME,
            TotalClosedArendeAggregation.NAME, TotalIncommingHandlingAggregation.NAME,
            TotalEstablishedHandlingAggregation.NAME, AverageClosingTimeAggregation.NAME,
            AverageRegistrarClosingTimeAggregation.NAME);

    @OperationMethod()
    public StringBlob run() {

        StatisticsService service = Framework.getService(StatisticsService.class);
        JSONObject result = service.getStatistics(session, klass, organisationsdel, month, year, aggregations);
        return new StringBlob(result.toString(), "application/json");
    }
}