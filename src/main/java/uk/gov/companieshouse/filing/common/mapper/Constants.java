package uk.gov.companieshouse.filing.common.mapper;

public final class Constants {

    private Constants() {
    }

    /* Dissolution */
    public static final String DISSOLUTION_DESCRIPTION = "strike off and dissolve";
    public static final String DISSOLUTION_KIND_DS01 = "ds01";
    public static final String DISSOLUTION_KIND_LLDS01 = "llds01";
    public static final String DISSOLUTION_KIND = "dissolution";
    public static final String DS01 = DISSOLUTION_KIND + "#" + DISSOLUTION_KIND_DS01;
    public static final String LLDS01 = DISSOLUTION_KIND + "#" + DISSOLUTION_KIND_LLDS01;

}
