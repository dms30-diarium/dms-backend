package se.dms.diarium.backend.export.zip.model;

public record ZipExportOptions(boolean exportOriginalContent, boolean exportPDFRenditionContent,
        boolean exportWatermarkedContent, boolean flatExport, boolean exportOriginalFilename,
        boolean exportConfidentialContent) {

}