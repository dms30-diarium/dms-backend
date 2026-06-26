package se.dms.diarium.backend.statistics.aggregations;

import static se.dms.diarium.backend.constants.DMSConstants.PROP_DC_CREATED;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_HANDLING_HANDLINGSRIKTNING;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_HANDLING;

import java.time.LocalDate;

import org.json.JSONObject;
import org.nuxeo.ecm.core.api.CoreSession;
import org.opensearch.index.query.BoolQueryBuilder;
import org.opensearch.index.query.QueryBuilders;
import org.opensearch.search.aggregations.Aggregation;
import org.opensearch.search.aggregations.AggregationBuilder;
import org.opensearch.search.aggregations.AggregationBuilders;

public class TotalEstablishedHandlingAggregation extends AbstractAggregation {

    public static final String NAME = "totalt_upprattade_handlingar";

    public static AggregationBuilder build(LocalDate startDate, LocalDate endDate) {
        BoolQueryBuilder query = QueryBuilders.boolQuery()
                                              .must(QueryBuilders.termQuery("ecm:primaryType", TYPE_HANDLING))
                                              .must(QueryBuilders.boolQuery()
                                                                 .should(QueryBuilders.termQuery(
                                                                         PROP_HANDLING_HANDLINGSRIKTNING, "utgaende"))
                                                                 .should(QueryBuilders.termQuery(
                                                                         PROP_HANDLING_HANDLINGSRIKTNING, "intern"))
                                                                 .minimumShouldMatch(1));

        if (startDate != null && endDate != null) {
            query.must(QueryBuilders.rangeQuery(PROP_DC_CREATED).gte(startDate.toString()).lte(endDate.toString()));
        }

        return AggregationBuilders.filter(NAME, query);
    }

    public static JSONObject parse(CoreSession session, Aggregation agg) {
        JSONObject obj = new JSONObject();
        obj.put(NAME, getDocCount(agg));
        return obj;
    }
}
