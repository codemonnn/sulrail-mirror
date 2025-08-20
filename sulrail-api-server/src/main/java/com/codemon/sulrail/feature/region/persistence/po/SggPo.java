package com.codemon.sulrail.feature.region.persistence.po;

public record SggPo(
        String code,
        String sdName,
        String sggName
) {
    public SggPo(String code, String sdName, String sggName) {
        this.code = code;
        this.sdName = sdName;
        this.sggName = sggName.isBlank() ? null : sggName;
    }
}
