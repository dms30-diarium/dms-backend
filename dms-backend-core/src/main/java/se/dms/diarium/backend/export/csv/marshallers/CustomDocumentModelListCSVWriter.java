package se.dms.diarium.backend.export.csv.marshallers;

import static se.dms.diarium.backend.export.csv.operations.CSVExport.FIELDS_CTX_DATA;
import static se.dms.diarium.backend.export.csv.operations.CSVExport.HEADERS_CTX_DATA;
import static org.nuxeo.ecm.core.io.registry.reflect.Instantiations.SINGLETON;
import static org.nuxeo.ecm.core.io.registry.reflect.Priorities.REFERENCE;
import static org.nuxeo.ecm.platform.csv.export.io.DocumentModelCSVHelper.getList;

import java.io.IOException;
import java.io.OutputStream;
import java.util.List;

import org.apache.commons.csv.CSVPrinter;
import org.nuxeo.ecm.core.api.DocumentModel;
import org.nuxeo.ecm.core.io.marshallers.csv.AbstractCSVWriter;
import org.nuxeo.ecm.core.io.marshallers.csv.OutputStreamWithCSVWriter;
import org.nuxeo.ecm.core.io.registry.Writer;
import org.nuxeo.ecm.core.io.registry.reflect.Setup;

@Setup(mode = SINGLETON, priority = REFERENCE)
public class CustomDocumentModelListCSVWriter extends AbstractCSVWriter<List<DocumentModel>> {

    public CustomDocumentModelListCSVWriter() {
        super();
    }

    @Override
    protected void write(List<DocumentModel> entity, CSVPrinter printer) throws IOException {
        Writer<DocumentModel> writer = registry.getWriter(ctx, DocumentModel.class, TEXT_CSV_TYPE);
        for (DocumentModel doc : entity) {
            try (OutputStream out = new OutputStreamWithCSVWriter(printer)) {
                writer.write(doc, DocumentModel.class, DocumentModel.class, TEXT_CSV_TYPE, out);
            }
            printer.println();
        }
    }

    @Override
    protected void writeHeader(List<DocumentModel> entity, CSVPrinter printer) throws IOException {
        List<String> labels = getList(ctx, HEADERS_CTX_DATA);
        if (labels == null || labels.isEmpty()) {
            labels = getList(ctx, FIELDS_CTX_DATA);
        }

        for (String label : labels) {
            printer.print(label);
        }
        printer.println();
    }

}