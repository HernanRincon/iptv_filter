package iptv_filter.model.fetcher;

/**
 * Reference IPTV-org playlist URLs organized by category, region, and language.
 */
public final class ReferencePlaylistCatalog {

    // Por región e idioma (prioritarios para evitar canales en otros idiomas)
    public static final String COLOMBIA_M3U = "https://iptv-org.github.io/iptv/countries/co.m3u";
    public static final String LATAM_M3U = "https://iptv-org.github.io/iptv/regions/latam.m3u";
    public static final String SPANISH_M3U = "https://iptv-org.github.io/iptv/languages/spa.m3u";

    // Por categoría
    public static final String SPORTS_M3U = "https://iptv-org.github.io/iptv/categories/sports.m3u";
    public static final String GENERAL_M3U = "https://iptv-org.github.io/iptv/categories/general.m3u";
    public static final String ENTERTAINMENT_M3U = "https://iptv-org.github.io/iptv/categories/entertainment.m3u";
    public static final String MOVIES_M3U = "https://iptv-org.github.io/iptv/categories/movies.m3u";
    public static final String SERIES_M3U = "https://iptv-org.github.io/iptv/categories/series.m3u";
    public static final String KIDS_M3U = "https://iptv-org.github.io/iptv/categories/kids.m3u";
    public static final String ANIMATION_M3U = "https://iptv-org.github.io/iptv/categories/animation.m3u";
    public static final String NEWS_M3U = "https://iptv-org.github.io/iptv/categories/news.m3u";
    public static final String DOCUMENTARY_M3U = "https://iptv-org.github.io/iptv/categories/documentary.m3u";

    private ReferencePlaylistCatalog() {
    }
}
