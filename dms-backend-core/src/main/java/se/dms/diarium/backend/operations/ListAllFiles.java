package se.dms.diarium.backend.operations;

import static se.dms.diarium.backend.constants.DMSConstants.PROP_FILE_CONTENT;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_ARENDE;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_FIL;
import static se.dms.diarium.backend.constants.DMSConstants.TYPE_HANDLING;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.json.JSONArray;
import org.json.JSONObject;
import org.nuxeo.ecm.automation.core.annotations.Context;
import org.nuxeo.ecm.automation.core.annotations.Operation;
import org.nuxeo.ecm.automation.core.annotations.OperationMethod;
import org.nuxeo.ecm.core.api.Blob;
import org.nuxeo.ecm.core.api.CoreSession;
import org.nuxeo.ecm.core.api.DocumentModel;
import org.nuxeo.ecm.core.api.DocumentModelList;
import org.nuxeo.ecm.core.api.impl.DocumentModelListImpl;
import org.nuxeo.ecm.core.api.impl.blob.StringBlob;

import se.dms.diarium.backend.constants.DMSConstants;

@Operation(id = ListAllFiles.ID, category = DMSConstants.DMS_OPERATION_CATEGORY, label = ListAllFiles.LABEL, description = ListAllFiles.DESCRIPTION)
public class ListAllFiles {

    private static final Log LOGGER = LogFactory.getLog(ListAllFiles.class);

    public static final String ID = DMSConstants.DMS_OPERATION_CATEGORY + ".ListAllFiles";

    public static final String LABEL = "DMS - List All Files";

    public static final String DESCRIPTION = "";

    @Context
    protected CoreSession session;

    @OperationMethod()
    public StringBlob run(DocumentModel doc) {
        JSONArray files;

        if (doc.getType().equals(TYPE_ARENDE)) {
            DocumentModelList handlingar = session.getChildren(doc.getRef(), TYPE_HANDLING);
            files = getAllFiles(handlingar);
        } else {
            DocumentModelList handlingar = new DocumentModelListImpl();
            handlingar.add(doc);
            files = getAllFiles(handlingar);
        }

        return new StringBlob(files.toString(), "application/json");
    }

    private JSONArray getAllFiles(DocumentModelList handlingar) {
        JSONArray files = new JSONArray();

        handlingar.forEach(handling -> {
            JSONObject handlingJson = new JSONObject();
            handlingJson.put("id", handling.getId());
            handlingJson.put("title", handling.getTitle());

            JSONArray filerArray = new JSONArray();

            // Get Filer
            DocumentModelList filer = session.getChildren(handling.getRef(), TYPE_FIL);
            filer.stream().forEach(fil -> {

                JSONObject filJson = new JSONObject();
                filJson.put("id", fil.getId());
                filJson.put("title", fil.getTitle());

                Blob mainBlob = (Blob) fil.getPropertyValue(PROP_FILE_CONTENT);
                if (mainBlob != null) {
                    filJson.put("digest", mainBlob.getDigest());
                    filJson.put("length", mainBlob.getLength());
                    filJson.put("mimetype", mainBlob.getMimeType());
                    filJson.put("filename", mainBlob.getFilename());
                    filJson.put("digestAlgorith", mainBlob.getDigestAlgorithm());
                }

                filerArray.put(filJson);
            });

            handlingJson.put("filer", filerArray);
            files.put(handlingJson);
        });

        return files;
    }
}