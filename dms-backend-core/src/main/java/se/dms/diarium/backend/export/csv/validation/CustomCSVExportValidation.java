package se.dms.diarium.backend.export.csv.validation;

import static se.dms.diarium.backend.export.csv.marshallers.CustomDocumentModelCSVWriter.PROPERTIES_KEYWORD;
import static se.dms.diarium.backend.export.csv.operations.CSVExport.FIELDS_CTX_DATA;
import static se.dms.diarium.backend.export.csv.operations.CSVExport.HEADERS_CTX_DATA;
import static se.dms.diarium.backend.export.csv.operations.CSVExport.REPOSITORY_CTX_DATA;
import static org.nuxeo.ecm.core.bulk.action.computation.SortBlob.SORT_PARAMETER;

import java.io.Serializable;
import java.util.Arrays;
import java.util.List;

import org.nuxeo.ecm.core.bulk.AbstractBulkActionValidation;
import org.nuxeo.ecm.core.bulk.message.BulkCommand;
import org.nuxeo.ecm.core.schema.SchemaManager;
import org.nuxeo.runtime.api.Framework;

public class CustomCSVExportValidation extends AbstractBulkActionValidation {

    @Override
    protected List<String> getParametersToValidate() {
        return Arrays.asList(SORT_PARAMETER, HEADERS_CTX_DATA, FIELDS_CTX_DATA, REPOSITORY_CTX_DATA);
    }

    @Override
    protected void validateCommand(BulkCommand command) throws IllegalArgumentException {

        // Check sort and zip parameters
        validateBoolean(SORT_PARAMETER, command);

        // Check xpaths parameter and if they exists
        validateList(FIELDS_CTX_DATA, command);
        List<?> xpaths = command.getParam(FIELDS_CTX_DATA);
        if (xpaths != null) {
            for (Object xpath : xpaths) {
                validateXpath(FIELDS_CTX_DATA, (Serializable) xpath, command);
            }
        }
    }

    @Override
    protected void validateXpath(String param, Serializable value, BulkCommand command) {
        validateStringValue(param, value, command);
        String xpath = (String) value;
        if (Framework.getService(SchemaManager.class).getField(xpath) == null && !PROPERTIES_KEYWORD.contains(xpath)) {
            throw new IllegalArgumentException("Unknown xpath " + xpath + " in command: " + command);
        }
    }
}