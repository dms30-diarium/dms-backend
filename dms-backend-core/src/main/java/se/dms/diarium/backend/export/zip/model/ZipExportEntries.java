package se.dms.diarium.backend.export.zip.model;

import java.util.Arrays;
import java.util.List;

import org.apache.commons.lang3.StringUtils;

public record ZipExportEntries(String myndighetUid, String arendeUids, String handlingUids, String filUids) {

    public List<String> getArendeUidsAsList() {
        return StringUtils.isBlank(arendeUids) ? List.of()
                : Arrays.stream(arendeUids.split(",")).map(String::trim).filter(StringUtils::isNotBlank).toList();
    }

    public List<String> getHandlingUidsAsList() {
        return StringUtils.isBlank(handlingUids) ? List.of()
                : Arrays.stream(handlingUids.split(",")).map(String::trim).filter(StringUtils::isNotBlank).toList();
    }

    public List<String> getFilUidsAsList() {
        return StringUtils.isBlank(filUids) ? List.of()
                : Arrays.stream(filUids.split(",")).map(String::trim).filter(StringUtils::isNotBlank).toList();
    }

}