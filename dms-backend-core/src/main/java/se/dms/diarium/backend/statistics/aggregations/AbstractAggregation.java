package se.dms.diarium.backend.statistics.aggregations;

import java.time.LocalDate;

import org.json.JSONArray;
import org.json.JSONObject;
import org.nuxeo.ecm.core.api.CoreSession;
import org.nuxeo.ecm.core.api.DocumentModel;
import org.nuxeo.ecm.core.api.IdRef;
import org.nuxeo.ecm.core.api.NuxeoException;
import org.opensearch.search.aggregations.Aggregation;
import org.opensearch.search.aggregations.AggregationBuilder;
import org.opensearch.search.aggregations.bucket.filter.ParsedFilter;
import org.opensearch.search.aggregations.bucket.terms.ParsedStringTerms;
import org.opensearch.search.aggregations.metrics.Avg;

public class AbstractAggregation {

    public static final String NAME = "AbstractAggregation";

    public static AggregationBuilder build(LocalDate startDate, LocalDate endDate) {
        throw new NuxeoException("Not implemented in abstract class");
    }

    public static JSONObject parse(CoreSession session, Aggregation agg) {
        throw new NuxeoException("Not implemented in abstract class");
    }

    // Default parsing methods
    public static long getDocCount(Aggregation aggregation) {
        if (aggregation != null) {
            return ((ParsedFilter) aggregation).getDocCount();
        }
        return -1;
    }

    public static double getAverage(Aggregation aggregation) {
        if (aggregation != null) {
            Avg avg = ((ParsedFilter) aggregation).getAggregations().get("avg");
            if (avg != null && !Double.isInfinite(avg.getValue())) {
                return avg.getValue();
            }
        }
        return -1;
    }

    public static JSONArray getDocumentTerms(CoreSession session, ParsedStringTerms terms) {
        JSONArray result = new JSONArray();

        if (terms != null) {
            terms.getBuckets().forEach(bucket -> {
                String id = bucket.getKeyAsString();
                if (session.exists(new IdRef(id))) {
                    DocumentModel doc = session.getDocument(new IdRef(id));
                    JSONObject obj = new JSONObject();
                    obj.put("key", doc.getTitle());
                    obj.put("doc_count", bucket.getDocCount());
                    result.put(obj);
                }
            });
        }

        return result;
    }
}
