package se.dms.diarium.backend.export.csv.marshallers;

import static se.dms.diarium.backend.export.csv.operations.CSVExport.FIELDS_CTX_DATA;
import static se.dms.diarium.backend.export.csv.operations.CSVExport.HEADERS_CTX_DATA;
import static org.nuxeo.ecm.core.io.registry.reflect.Instantiations.SINGLETON;
import static org.nuxeo.ecm.core.io.registry.reflect.Priorities.REFERENCE;
import static org.nuxeo.ecm.platform.csv.export.io.DocumentModelCSVHelper.getList;

import java.io.IOException;
import java.io.OutputStream;
import java.io.Serializable;
import java.util.Collections;
import java.util.List;

import org.apache.commons.csv.CSVPrinter;
import org.nuxeo.ecm.core.api.DocumentModel;
import org.nuxeo.ecm.core.api.model.Property;
import org.nuxeo.ecm.core.api.model.PropertyNotFoundException;
import org.nuxeo.ecm.core.api.model.impl.DocumentPartImpl;
import org.nuxeo.ecm.core.api.model.impl.PropertyFactory;
import org.nuxeo.ecm.core.io.marshallers.csv.AbstractCSVWriter;
import org.nuxeo.ecm.core.io.marshallers.csv.OutputStreamWithCSVWriter;
import org.nuxeo.ecm.core.io.registry.Writer;
import org.nuxeo.ecm.core.io.registry.reflect.Setup;
import org.nuxeo.ecm.core.schema.types.Field;
import org.nuxeo.ecm.platform.csv.export.io.DocumentModelCSVHelper;

@Setup(mode = SINGLETON, priority = REFERENCE)

public class CustomDocumentModelCSVWriter extends AbstractCSVWriter<DocumentModel> {

    public static List<String> PROPERTIES_KEYWORD = List.of("uuid", "path", "primaryType", "currentLifeCycleState",
            "parentId", "isVersion", "isProxy", "proxyTargetId", "versionVersionableId", "isTrashed", "versionLabel",
            "lockOwner", "lockCreated");

    public CustomDocumentModelCSVWriter() {
        super();
    }

    @Override
    protected void write(DocumentModel entity, CSVPrinter printer) throws IOException {
        for (String xpath : getList(ctx, FIELDS_CTX_DATA)) {
            if (PROPERTIES_KEYWORD.contains(xpath)) {
                writeSystemProperty(entity, xpath, printer);
            } else {
                Field field = schemaManager.getField(xpath);
                if (field != null) {
                    writeProperty(entity, xpath, printer);
                }
            }
        }
    }

    @Override
    protected void writeHeader(DocumentModel entity, CSVPrinter printer) throws IOException {
        List<String> labels = getList(ctx, HEADERS_CTX_DATA);
        if (labels == null || labels.isEmpty()) {
            labels = getList(ctx, FIELDS_CTX_DATA);
        }
        DocumentModelCSVHelper.printPropertiesHeader(Collections.emptyList(), labels, printer);
        printer.println();
    }

    protected void writeSystemProperty(DocumentModel doc, String keyword, CSVPrinter printer) throws IOException {
        Serializable value = switch (keyword) {
        case "uuid" -> doc.getId();
        case "path" -> doc.getPathAsString();
        case "primaryType" -> doc.getType();
        case "currentLifeCycleState" -> doc.getRef() != null ? doc.getCurrentLifeCycleState() : null;
        case "parentId" -> doc.getParentRef() != null ? doc.getParentRef().toString() : null;
        case "isVersion" -> doc.isVersion();
        case "isProxy" -> doc.isProxy();
        case "proxyTargetId" -> doc.isProxy() ? doc.getSourceId() : null;
        case "versionVersionableId" -> doc.isVersion() || doc.isProxy() ? doc.getVersionSeriesId() : null;
        case "isTrashed" -> doc.getRef() != null && doc.isTrashed();
        case "versionLabel" -> doc.getVersionLabel();
        case "lockOwner" -> doc.getLockInfo().getOwner();
        case "lockCreated" -> doc.getLockInfo().getCreated();
        default -> throw new IllegalArgumentException("Unknown xpath " + keyword);
        };

        printer.print(value);
    }

    protected void writeProperty(DocumentModel entity, String xpath, CSVPrinter printer) throws IOException {
        Writer<Property> propertyWriter = registry.getWriter(ctx, Property.class, TEXT_CSV_TYPE);
        Property property;
        try {
            property = entity.getProperty(xpath);
        } catch (PropertyNotFoundException e) {
            // probably mixed content, create a mock
            Field field = schemaManager.getField(xpath);
            property = PropertyFactory.createProperty(new DocumentPartImpl(field.getDeclaringType().getSchema()), field,
                    Property.NONE);
        }
        try (OutputStream out = new OutputStreamWithCSVWriter(printer)) {
            propertyWriter.write(property, Property.class, Property.class, TEXT_CSV_TYPE, out);
        }
    }
}
