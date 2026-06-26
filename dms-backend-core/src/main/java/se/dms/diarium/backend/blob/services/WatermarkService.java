package se.dms.diarium.backend.blob.services;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.nuxeo.ecm.core.api.Blob;
import org.nuxeo.ecm.platform.pdf.service.PDFTransformationService;
import org.nuxeo.ecm.platform.pdf.service.watermark.WatermarkProperties;
import org.nuxeo.runtime.api.Framework;
import org.nuxeo.runtime.model.DefaultComponent;

public class WatermarkService extends DefaultComponent {
    private static final Logger log = LogManager.getLogger(WatermarkService.class);

    public Blob addWatermarkToBlob(Blob blob, String watermarkMessage, String mode) {
        // apply watermark to file content
        WatermarkProperties watermarkProperties;
        PDFTransformationService pdfTransformationService = Framework.getService(PDFTransformationService.class);
        return pdfTransformationService.applyTextWatermark(blob, watermarkMessage,
                watermarkMode(mode, pdfTransformationService));
    }

    private WatermarkProperties watermarkMode(String mode, PDFTransformationService pdfTransformationService) {

        WatermarkProperties watermarkProperties;

        watermarkProperties = pdfTransformationService.getDefaultProperties();
        switch (mode) {
        case "middleRed":
            // color
            watermarkProperties.setHex255Color("#FF0000");

            // Font Size
            watermarkProperties.setFontSize(24);

            // Diagonal and Middle Positioning
            watermarkProperties.setxPosition(0.5f); // 50% of the document width (center)
            watermarkProperties.setyPosition(0.5f); // 50% of the document height (center)
            watermarkProperties.setRelativeCoordinates(true); // Important to use relative coordinates

            // 4. Diagonal (Rotation)
            watermarkProperties.setRotation(45); // Rotate 45 degrees. Adjust as needed.

            // 5. Transparency (Alpha Color)
            watermarkProperties.setAlphaColor(0.5f);

            watermarkProperties.setFontFamily("Helvetica");
            watermarkProperties.setInvertX(false);
            watermarkProperties.setInvertY(false);
            watermarkProperties.setScale(1.0f);
            break;
        case "sideBlack":
            watermarkProperties.setxPosition(0.95f);
            watermarkProperties.setyPosition(0.5f);
            watermarkProperties.setRelativeCoordinates(true);
            watermarkProperties.setHex255Color("#000000");
            watermarkProperties.setFontSize(10);
            watermarkProperties.setFontFamily("Helvetica");
            watermarkProperties.setRotation(90);
            watermarkProperties.setAlphaColor(1.0f);
            watermarkProperties.setInvertX(false);
            watermarkProperties.setInvertY(false);
            watermarkProperties.setScale(1.0f);
            break;
        }

        return watermarkProperties;

    }
}