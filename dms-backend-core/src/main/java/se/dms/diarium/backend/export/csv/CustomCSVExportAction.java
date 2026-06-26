package se.dms.diarium.backend.export.csv;

import static org.nuxeo.ecm.core.bulk.BulkServiceImpl.PRODUCE_IMMEDIATE_OPTION;
import static org.nuxeo.ecm.core.bulk.BulkServiceImpl.STATUS_STREAM;
import static org.nuxeo.lib.stream.computation.AbstractComputation.INPUT_1;
import static org.nuxeo.lib.stream.computation.AbstractComputation.OUTPUT_1;
import static org.nuxeo.lib.stream.computation.AbstractComputation.OUTPUT_2;
import static org.nuxeo.lib.stream.computation.AbstractComputation.OUTPUT_3;

import java.util.Arrays;
import java.util.Map;

import org.nuxeo.ecm.core.bulk.action.computation.ExposeBlob;
import org.nuxeo.ecm.core.bulk.action.computation.MakeBlob;
import org.nuxeo.ecm.core.bulk.action.computation.SortBlob;
import org.nuxeo.ecm.core.bulk.action.computation.ZipBlob;
import org.nuxeo.lib.stream.computation.Topology;
import org.nuxeo.runtime.stream.StreamProcessorTopology;

public class CustomCSVExportAction implements StreamProcessorTopology {

    public static final String ACTION_NAME = "customCsvExport";

    public static final String ACTION_FULL_NAME = "bulk/" + ACTION_NAME;

    public static final String MAKE_BLOB_STREAM = "bulk/customMakeBlob";

    public static final String SORT_BLOB_STREAM = "bulk/customSortBlob";

    public static final String ZIP_BLOB_STREAM = "bulk/customZipBlob";

    public static final String EXPOSE_BLOB_STREAM = "bulk/customExposeBlob";

    @Override
    public Topology getTopology(Map<String, String> options) {
        boolean produceImmediate = getOptionAsBoolean(options, PRODUCE_IMMEDIATE_OPTION, true);
        return Topology.builder()
                       .addComputation(CustomCSVProjectionComputation::new,
                               Arrays.asList(INPUT_1 + ":" + ACTION_FULL_NAME, OUTPUT_1 + ":" + STATUS_STREAM,
                                       OUTPUT_2 + ":" + MAKE_BLOB_STREAM))
                       .addComputation(() -> new MakeBlob(produceImmediate),
                               Arrays.asList(INPUT_1 + ":" + MAKE_BLOB_STREAM, OUTPUT_1 + ":" + SORT_BLOB_STREAM,
                                       OUTPUT_2 + ":" + ZIP_BLOB_STREAM, OUTPUT_3 + ":" + EXPOSE_BLOB_STREAM))
                       .addComputation(SortBlob::new,
                               Arrays.asList(INPUT_1 + ":" + SORT_BLOB_STREAM, OUTPUT_1 + ":" + ZIP_BLOB_STREAM,
                                       OUTPUT_2 + ":" + EXPOSE_BLOB_STREAM))
                       .addComputation(ZipBlob::new,
                               Arrays.asList(INPUT_1 + ":" + ZIP_BLOB_STREAM, OUTPUT_1 + ":" + EXPOSE_BLOB_STREAM))
                       .addComputation(ExposeBlob::new,
                               Arrays.asList(INPUT_1 + ":" + EXPOSE_BLOB_STREAM, OUTPUT_1 + ":" + STATUS_STREAM))
                       .build();
    }

    public static boolean getOptionAsBoolean(Map<String, String> options, String option, boolean defaultValue) {
        String value = options.get(option);
        return value == null ? defaultValue : Boolean.valueOf(value);
    }

}
