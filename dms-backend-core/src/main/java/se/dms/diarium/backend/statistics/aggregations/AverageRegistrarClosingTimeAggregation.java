package se.dms.diarium.backend.statistics.aggregations;

import static se.dms.diarium.backend.constants.DMSConstants.LF_STATE_ARENDE_STANGT;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_ARENDE_ARENDETAVSLUTATDATUM;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_ARENDE_ARENDETREGISTRERATDATUM;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_ARENDE_HANDLAGGNINGAVSLUTADDATUM;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_ARENDE;

import java.time.LocalDate;
import java.util.Collections;

import org.json.JSONObject;
import org.nuxeo.ecm.core.api.CoreSession;
import org.opensearch.index.query.BoolQueryBuilder;
import org.opensearch.index.query.QueryBuilders;
import org.opensearch.script.Script;
import org.opensearch.script.ScriptType;
import org.opensearch.search.aggregations.Aggregation;
import org.opensearch.search.aggregations.AggregationBuilder;
import org.opensearch.search.aggregations.AggregationBuilders;
import org.opensearch.search.aggregations.metrics.AvgAggregationBuilder;

public class AverageRegistrarClosingTimeAggregation extends AbstractAggregation {

    public static final String NAME = "genomsnittlig_arendetid";

    public static AggregationBuilder build(LocalDate startDate, LocalDate endDate) {
        BoolQueryBuilder query = QueryBuilders.boolQuery()
                                              .must(QueryBuilders.termQuery("ecm:primaryType", TYPE_ARENDE))
                                              .must(QueryBuilders.termQuery("ecm:currentLifeCycleState",
                                                      LF_STATE_ARENDE_STANGT))
                                              .must(QueryBuilders.existsQuery(PROP_ARENDE_ARENDETAVSLUTATDATUM))
                                              .must(QueryBuilders.existsQuery(PROP_ARENDE_ARENDETREGISTRERATDATUM));

        if (startDate != null && endDate != null) {
            query.must(QueryBuilders.rangeQuery(PROP_ARENDE_ARENDETAVSLUTATDATUM)
                                    .gte(startDate.toString())
                                    .lte(endDate.toString()));
        }

        String scriptIdOrCode = "(doc['" + PROP_ARENDE_HANDLAGGNINGAVSLUTADDATUM
                + "'].value.toInstant().toEpochMilli() - doc['" + PROP_ARENDE_ARENDETREGISTRERATDATUM
                + "'].value.toInstant().toEpochMilli()) / (1000.0 * 60 * 60 * 24)";
        Script script = new Script(ScriptType.INLINE, "painless", scriptIdOrCode, Collections.emptyMap());

        AvgAggregationBuilder avg = AggregationBuilders.avg("avg").script(script);

        return AggregationBuilders.filter(NAME, query).subAggregation(avg);
    }

    public static JSONObject parse(CoreSession session, Aggregation agg) {
        JSONObject obj = new JSONObject();
        obj.put(NAME, getAverage(agg));
        return obj;
    }

}
