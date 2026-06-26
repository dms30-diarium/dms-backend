package se.dms.diarium.backend.archive.model;

import java.util.Arrays;
import java.util.List;

import org.apache.commons.lang3.StringUtils;

public record ArchiveExportEntries(String myndighetUid, String arendeUids, String exportProfileId, String nxqlQuery) {

    public List<String> getArendeUidsAsList() {
        return StringUtils.isBlank(arendeUids) ? List.of()
                : Arrays.stream(arendeUids.split(",")).map(String::trim).filter(StringUtils::isNotBlank).toList();
    }

}