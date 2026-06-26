package se.dms.diarium.backend.statistics.aggregations;

import static se.dms.diarium.backend.constants.DMSConstants.LF_STATE_ARENDE_STANGT;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_ARENDE_ANSVARIGORGANISATORISKENHET;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_ARENDE_ARENDETAVSLUTATDATUM;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_ARENDE_ARENDETYP;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_ARENDE;

import java.time.LocalDate;

import org.json.JSONObject;
import org.nuxeo.ecm.core.api.CoreSession;
import org.opensearch.index.query.BoolQueryBuilder;
import org.opensearch.index.query.QueryBuilders;
import org.opensearch.search.aggregations.Aggregation;
import org.opensearch.search.aggregations.AggregationBuilder;
import org.opensearch.search.aggregations.AggregationBuilders;
import org.opensearch.search.aggregations.bucket.filter.ParsedFilter;
import org.opensearch.search.aggregations.bucket.terms.TermsAggregationBuilder;

public class TotalClosedArendeAggregation extends AbstractAggregation {

    public static final String NAME = "stangda_arenden";

    public static AggregationBuilder build(LocalDate startDate, LocalDate endDate) {
        BoolQueryBuilder query = QueryBuilders.boolQuery()
                                              .must(QueryBuilders.termQuery("ecm:primaryType", TYPE_ARENDE))
                                              .must(QueryBuilders.termQuery("ecm:currentLifeCycleState",
                                                      LF_STATE_ARENDE_STANGT));

        if (startDate != null && endDate != null) {
            query.must(QueryBuilders.rangeQuery(PROP_ARENDE_ARENDETAVSLUTATDATUM)
                                    .gte(startDate.toString())
                                    .lte(endDate.toString()));
        }

        TermsAggregationBuilder typTerms = AggregationBuilders.terms("arendetyp").field(PROP_ARENDE_ARENDETYP);
        TermsAggregationBuilder organisatoriskEnhetTerms = AggregationBuilders.terms(
                "ansvarig_organisatorisk_enhet").field(PROP_ARENDE_ANSVARIGORGANISATORISKENHET);

        return AggregationBuilders.filter(NAME, query)
                                  .subAggregation(typTerms)
                                  .subAggregation(organisatoriskEnhetTerms);
    }

    public static JSONObject parse(CoreSession session, Aggregation agg) {
        JSONObject result = new JSONObject();

        JSONObject obj = new JSONObject();
        obj.put("totalt", getDocCount(agg));
        obj.put("arendetyp", getDocumentTerms(session, ((ParsedFilter) agg).getAggregations().get("arendetyp")));
        obj.put("ansvarig_organisatorisk_enhet",
                getDocumentTerms(session, ((ParsedFilter) agg).getAggregations().get("ansvarig_organisatorisk_enhet")));

        result.put(NAME, obj);
        return result;
    }
}
