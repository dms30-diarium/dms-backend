package se.dms.diarium.backend.template.services;

import static se.dms.diarium.backend.constants.DMSConstants.PROP_FILE_CONTENT;
import static java.nio.charset.StandardCharsets.UTF_8;

import java.io.IOException;
import java.io.InputStream;
import java.io.StringReader;
import java.io.StringWriter;
import java.util.Map;

import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.nuxeo.ecm.automation.OperationException;
import org.nuxeo.ecm.core.api.Blob;
import org.nuxeo.ecm.core.api.DocumentModel;
import org.nuxeo.ecm.core.api.NuxeoException;
import org.nuxeo.ecm.platform.rendering.fm.FreemarkerEngine;
import org.nuxeo.runtime.api.Framework;
import org.nuxeo.runtime.model.DefaultComponent;
import org.nuxeo.template.api.TemplateProcessor;
import org.nuxeo.template.api.TemplateProcessorService;
import org.nuxeo.template.api.adapters.TemplateBasedDocument;
import org.nuxeo.template.api.adapters.TemplateSourceDocument;

import freemarker.template.Template;
import freemarker.template.TemplateException;

public class TemplateService extends DefaultComponent {
    private static final Logger log = LogManager.getLogger(TemplateService.class);

    public String renderHTML(String content, Map<String, Object> map)
            throws IOException, OperationException, TemplateException {
        var engine = new FreemarkerEngine();
        var reader = new StringReader(content);
        var template = new Template("@inline", reader, engine.getConfiguration(), "UTF-8");
        var writer = new StringWriter();
        var env = template.createProcessingEnvironment(map, writer, engine.getObjectWrapper());
        env.process();
        return writer.toString();
    }

    public String getTemplateString(DocumentModel template) throws NuxeoException, IOException {
        Blob blob = (Blob) template.getPropertyValue(PROP_FILE_CONTENT);

        try (InputStream in = blob.getStream()) {
            return IOUtils.toString(in, UTF_8);
        }
    }

    public Blob render(DocumentModel doc, DocumentModel template) throws IOException, NuxeoException {
        String templateName = (String) template.getPropertyValue("tmpl:templateName");

        TemplateProcessorService tps = Framework.getService(TemplateProcessorService.class);
        TemplateProcessor processor = tps.getProcessor(getTemplateType(template));

        TemplateBasedDocument renderable = tps.makeTemplateBasedDocument(doc, template, true)
                                              .getAdapter(TemplateBasedDocument.class);

        if (processor != null) {
            return processor.renderTemplate(renderable, templateName);
        } else {
            throw new NuxeoException("Can't get template processor");
        }
    }

    public String getTemplateType(DocumentModel template) {
        TemplateSourceDocument source = template.getAdapter(TemplateSourceDocument.class);
        if (source != null) {
            return source.getTemplateType();
        }
        return null;
    }

}