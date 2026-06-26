package se.dms.diarium.backend.statistics.service;

import static se.dms.diarium.backend.constants.DMSConstants.PROP_ARENDE_ANSVARIGORGANISATORISKENHET;
import static se.dms.diarium.backend.constants.DMSConstants.PROP_ARENDE_ARENDETYP;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.json.JSONObject;
import org.nuxeo.ecm.core.api.CoreSession;
import org.nuxeo.elasticsearch.api.ESClient;
import org.nuxeo.elasticsearch.api.ElasticSearchAdmin;
import org.nuxeo.runtime.api.Framework;
import org.nuxeo.runtime.model.DefaultComponent;
import org.opensearch.action.search.SearchRequest;
import org.opensearch.action.search.SearchResponse;
import org.opensearch.index.query.BoolQueryBuilder;
import org.opensearch.index.query.QueryBuilders;
import org.opensearch.search.aggregations.Aggregation;
import org.opensearch.search.aggregations.AggregationBuilder;
import org.opensearch.search.aggregations.Aggregations;
import org.opensearch.search.builder.SearchSourceBuilder;

import se.dms.diarium.backend.statistics.aggregations.AverageClosingTimeAggregation;
import se.dms.diarium.backend.statistics.aggregations.AverageRegistrarClosingTimeAggregation;
import se.dms.diarium.backend.statistics.aggregations.TotalArendeNumberAggregation;
import se.dms.diarium.backend.statistics.aggregations.TotalClosedArendeAggregation;
import se.dms.diarium.backend.statistics.aggregations.TotalEstablishedHandlingAggregation;
import se.dms.diarium.backend.statistics.aggregations.TotalIncommingHandlingAggregation;

public class StatisticsService extends DefaultComponent {
    private static final Log LOGGER = LogFactory.getLog(StatisticsService.class);

    public LocalDate startDate;

    public LocalDate endDate;

    public JSONObject getStatistics(CoreSession session, String klass, String oraganisationsdel, Integer month,
            Integer year, String aggregations) {
        SearchSourceBuilder searchSourceBuilder = getBaseSearchSourceBuilder(klass, oraganisationsdel);
        computeDateRange(month, year);
        addAggregations(searchSourceBuilder, aggregations);
        SearchResponse response = search(searchSourceBuilder);
        return parseAggregations(session, response.getAggregations());
    }

    public SearchSourceBuilder getBaseSearchSourceBuilder(String klass, String oraganisationsdel) {
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        searchSourceBuilder.size(0);

        if (klass != null || oraganisationsdel != null) {
            BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();

            if (klass != null) {
                boolQueryBuilder.must(QueryBuilders.termsQuery(PROP_ARENDE_ARENDETYP, klass));
            }
            if (oraganisationsdel != null) {
                boolQueryBuilder.must(
                        QueryBuilders.termsQuery(PROP_ARENDE_ANSVARIGORGANISATORISKENHET, oraganisationsdel));
            }

            searchSourceBuilder.query(boolQueryBuilder);
        }

        return searchSourceBuilder;
    }

    public void computeDateRange(Integer month, Integer year) {
        if (year != null && year != -1) {
            startDate = LocalDate.of(year, 1, 1);
            endDate = LocalDate.of(year + 1, 1, 1);

            if (month != null && month != -1) {
                startDate = LocalDate.of(year, month, 1);
                endDate = LocalDate.of(year, month + 1, 1);
            }
        } else {
            startDate = null;
            endDate = null;
        }
    }

    public void addAggregations(SearchSourceBuilder searchSourceBuilder, String aggregations) {
        List<String> aggregationNames = Arrays.asList(aggregations.split(","));
        aggregationNames.stream()
                        .map(String::trim)
                        .map(this::getAggregationBuilder)
                        .forEach(searchSourceBuilder::aggregation);
    }

    private AggregationBuilder getAggregationBuilder(String name) {
        return switch (name) {
        case TotalArendeNumberAggregation.NAME -> TotalArendeNumberAggregation.build(startDate, endDate);
        case TotalClosedArendeAggregation.NAME -> TotalClosedArendeAggregation.build(startDate, endDate);
        case TotalIncommingHandlingAggregation.NAME -> TotalIncommingHandlingAggregation.build(startDate, endDate);
        case TotalEstablishedHandlingAggregation.NAME -> TotalEstablishedHandlingAggregation.build(startDate, endDate);
        case AverageClosingTimeAggregation.NAME -> AverageClosingTimeAggregation.build(startDate, endDate);
        case AverageRegistrarClosingTimeAggregation.NAME -> AverageRegistrarClosingTimeAggregation.build(startDate,
                endDate);
        default -> throw new IllegalArgumentException("Unknown aggregation: " + name);
        };
    }

    private SearchResponse search(SearchSourceBuilder searchSourceBuilder) {
        SearchRequest searchRequest = new SearchRequest();
        searchRequest.source(searchSourceBuilder);

        ElasticSearchAdmin esa = Framework.getService(ElasticSearchAdmin.class);
        ESClient client = esa.getClient();

        return client.search(searchRequest);
    }

    private JSONObject parseAggregations(CoreSession session, Aggregations aggregations) {
        JSONObject result = new JSONObject();
        aggregations.asList()
                    .stream()
                    .map(agg -> this.parseAggregation(session, agg))
                    .filter(Objects::nonNull)
                    .forEach(obj -> {
                        String key = obj.keys().next();
                        result.put(key, obj.get(key));
                    });
        return result;
    }

    private JSONObject parseAggregation(CoreSession session, Aggregation agg) {
        return switch (agg.getName()) {
        case TotalArendeNumberAggregation.NAME -> TotalArendeNumberAggregation.parse(session, agg);
        case TotalClosedArendeAggregation.NAME -> TotalClosedArendeAggregation.parse(session, agg);
        case TotalIncommingHandlingAggregation.NAME -> TotalIncommingHandlingAggregation.parse(session, agg);
        case TotalEstablishedHandlingAggregation.NAME -> TotalEstablishedHandlingAggregation.parse(session, agg);
        case AverageClosingTimeAggregation.NAME -> AverageClosingTimeAggregation.parse(session, agg);
        case AverageRegistrarClosingTimeAggregation.NAME -> AverageRegistrarClosingTimeAggregation.parse(session, agg);
        default -> throw new IllegalArgumentException("Unknown aggregation: " + name);
        };
    }

}