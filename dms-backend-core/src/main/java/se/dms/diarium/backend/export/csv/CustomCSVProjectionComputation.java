package se.dms.diarium.backend.export.csv;

import static se.dms.diarium.backend.export.csv.operations.CSVExport.FIELDS_CTX_DATA;
import static se.dms.diarium.backend.export.csv.operations.CSVExport.HEADERS_CTX_DATA;
import static java.nio.charset.StandardCharsets.UTF_8;
import static org.nuxeo.ecm.core.io.marshallers.csv.AbstractCSVWriter.TEXT_CSV_TYPE;

import java.io.IOException;
import java.io.Serializable;
import java.util.List;
import java.util.Map;

import org.apache.commons.csv.CSVFormat;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.nuxeo.ecm.core.api.CoreSession;
import org.nuxeo.ecm.core.api.DocumentModelList;
import org.nuxeo.ecm.core.bulk.BulkCodecs;
import org.nuxeo.ecm.core.bulk.action.computation.AbstractBulkComputation;
import org.nuxeo.ecm.core.bulk.message.BulkCommand;
import org.nuxeo.ecm.core.bulk.message.BulkStatus;
import org.nuxeo.ecm.core.bulk.message.DataBucket;
import org.nuxeo.ecm.core.io.marshallers.csv.OutputStreamWithCSVWriter;
import org.nuxeo.ecm.core.io.registry.MarshallerRegistry;
import org.nuxeo.ecm.core.io.registry.Writer;
import org.nuxeo.ecm.core.io.registry.context.RenderingContext;
import org.nuxeo.lib.stream.computation.ComputationContext;
import org.nuxeo.lib.stream.computation.Record;
import org.nuxeo.runtime.api.Framework;

public class CustomCSVProjectionComputation extends AbstractBulkComputation {

    private static final Logger log = LogManager.getLogger(CustomCSVProjectionComputation.class);

    public static final String PARAM_XPATHS = "xpaths";

    protected OutputStreamWithCSVWriter out;

    protected RenderingContext renderingCtx;

    public CustomCSVProjectionComputation() {
        super(CustomCSVExportAction.ACTION_FULL_NAME, 2);
    }

    @Override
    public void startBucket(String bucketKey) {
        out = new OutputStreamWithCSVWriter();
        BulkCommand command = getCurrentCommand();
        renderingCtx = RenderingContext.CtxBuilder.get();
        renderingCtx.setParameterValues("headers", command.getParams().get(HEADERS_CTX_DATA));
        renderingCtx.setParameterValues("fields", command.getParams().get(FIELDS_CTX_DATA));
        renderingCtx.setParameterValues("newlineReplacement", " ");
    }

    @Override
    protected void compute(CoreSession session, List<String> ids, Map<String, Serializable> properties) {
        DocumentModelList docs = loadDocuments(session, ids);
        MarshallerRegistry registry = Framework.getService(MarshallerRegistry.class);
        Writer<DocumentModelList> writer = registry.getWriter(renderingCtx, DocumentModelList.class, TEXT_CSV_TYPE);
        try {
            writer.write(docs, DocumentModelList.class, null, TEXT_CSV_TYPE, out);
        } catch (IOException e) {
            log.error("Unable to write documents", e);
        }
    }

    @Override
    public void endBucket(ComputationContext context, BulkStatus delta) {
        String commandId = delta.getId();
        // Extract header from data
        String csv = out.toString();
        String recordSeparator = CSVFormat.DEFAULT.getRecordSeparator();
        String header = getHeader(csv, recordSeparator);
        String data = getData(csv, recordSeparator);
        DataBucket dataBucket = new DataBucket(commandId, delta.getProcessed(), data.getBytes(UTF_8),
                header.getBytes(UTF_8), new byte[0]);
        Record record = Record.of(commandId, BulkCodecs.getDataBucketCodec().encode(dataBucket));
        context.produceRecord(OUTPUT_2, record);
        out = null;
        // send processing stats
        delta.setProcessed(0);
        updateStatus(context, delta);
    }

    protected String getHeader(String csv, String recordSeparator) {
        return csv.substring(0, csv.indexOf(recordSeparator) + recordSeparator.length());
    }

    protected String getData(String csv, String recordSeparator) {
        return csv.substring(csv.indexOf(recordSeparator) + recordSeparator.length());
    }
}
