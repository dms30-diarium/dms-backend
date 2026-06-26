package se.dms.diarium.backend.export.csv.marshallers;

import static se.dms.diarium.backend.export.csv.operations.CSVExport.REPOSITORY_CTX_DATA;
import static org.nuxeo.ecm.core.io.registry.reflect.Instantiations.SINGLETON;
import static org.nuxeo.ecm.core.io.registry.reflect.Priorities.REFERENCE;

import java.io.IOException;

import org.apache.commons.csv.CSVPrinter;
import org.nuxeo.ecm.core.api.CoreInstance;
import org.nuxeo.ecm.core.api.CoreSession;
import org.nuxeo.ecm.core.api.DocumentModel;
import org.nuxeo.ecm.core.api.IdRef;
import org.nuxeo.ecm.core.api.model.Property;
import org.nuxeo.ecm.core.api.model.impl.primitives.BlobProperty.ScalarMemberProperty;
import org.nuxeo.ecm.core.io.registry.reflect.Setup;
import org.nuxeo.ecm.core.schema.types.SimpleTypeImpl;
import org.nuxeo.ecm.core.schema.types.Type;
import org.nuxeo.ecm.core.schema.types.primitives.DateType;
import org.nuxeo.ecm.core.schema.types.primitives.StringType;
import org.nuxeo.ecm.directory.Directory;
import org.nuxeo.ecm.directory.Session;
import org.nuxeo.ecm.platform.csv.export.io.DocumentModelCSVHelper;
import org.nuxeo.ecm.platform.csv.export.io.DocumentPropertyCSVWriter;
import org.nuxeo.ecm.platform.usermanager.UserManager;
import org.nuxeo.runtime.api.Framework;

@Setup(mode = SINGLETON, priority = REFERENCE)
public class CustomDocumentPropertyCSVWriter extends DocumentPropertyCSVWriter {

    public CustomDocumentPropertyCSVWriter() {
        super();
    }

    @Override
    protected void write(Property property, CSVPrinter printer) throws IOException {
        if (property == null) {
            printer.print(null);
        } else if (property.isScalar()) {
            if (property instanceof ScalarMemberProperty && property.getParent().getValue() == null) {
                printer.print(null);
                return;
            }
            writeScalarProperty(property, printer);
        } else if (property.isList()) {
            writeListProperty(property, printer);
        } else {
            writeUnsupported(property.getType(), printer);
        }
    }

    @Override
    protected void writeScalarProperty(Property property, CSVPrinter printer) throws IOException {
        Object value = property.getValue();
        Type type = property.getType();

        if (value == null) {
            printer.print(null);
        } else if (type instanceof StringType || type instanceof DateType) {
            String valueAsString = type.encode(value);
            valueAsString = sanitize(valueAsString);
            printer.print(valueAsString);
        } else if (type instanceof SimpleTypeImpl) {
            switch (type.getObjectResolver().getName()) {
            case "documentResolver" -> writeDocumentTitle((String) value, printer);
            case "directoryResolver" -> writeDirectoryLabel(type, (String) value, printer);
            case "userManagerResolver" -> writeUser((String) value, printer);
            default -> printer.print((String) value);
            }
        } else {
            writeUnsupported(type, printer);
        }
    }

    public void writeDocumentTitle(String value, CSVPrinter printer) throws IOException {
        CoreSession session = CoreInstance.getCoreSession(ctx.getParameter(REPOSITORY_CTX_DATA));
        IdRef ref = new IdRef((String) value);
        if (session.exists(ref)) {
            DocumentModel doc = session.getDocument(ref);
            printer.print(doc.getTitle() + " (" + value + ")");
        } else {
            printer.print((String) value);
        }
    }

    public void writeDirectoryLabel(Type type, String value, CSVPrinter printer) throws IOException {
        Directory vocabulary = DocumentModelCSVHelper.getVocabulary(type);
        try (Session session = vocabulary.getSession()) {
            String lang = (String) this.ctx.getParameter("lang");
            printer.print(this.getTranslatedValue(session, vocabulary.getSchema(), lang, (String) value) + " (" + value
                    + ")");
        }
    }

    public void writeUser(String value, CSVPrinter printer) throws IOException {
        UserManager userManager = Framework.getService(UserManager.class);
        DocumentModel user = userManager.getUserModel((String) value);
        if (user != null) {
            String firstName = user.getPropertyValue("user:firstName").toString();
            String lastName = user.getPropertyValue("user:lastName").toString();

            if (firstName != null && lastName != null) {
                printer.print(firstName + " " + lastName);
            } else {
                printer.print(value);
            }
        } else {
            printer.print((String) value);
        }
    }

}