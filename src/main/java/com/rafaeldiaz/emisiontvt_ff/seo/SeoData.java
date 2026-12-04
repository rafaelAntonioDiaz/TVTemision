package com.rafaeldiaz.emisiontvt_ff.seo;

import java.util.Map;

/**
 * @param title        <title> y og:title
 * @param description  meta description y og:description
 * @param canonicalUrl URL canónica absoluta
 * @param alternates   mapa hreflang -> URL absoluta (incluye "x-default")
 * @param ogLocale     ej. "es_CO", "en_US"
 * @param robots       ej. "index,follow" o "noindex,follow"
 * @param ogImage      URL absoluta de imagen para social share (puede ser null → usa default)
 * @param ogType       "website" o "article" (para productos)
 */
public record SeoData(
        String title,
        String description,
        String canonicalUrl,
        Map<String, String> alternates,
        String ogLocale,
        String robots,
        String ogImage,
        String ogType
) {
    /** Ctor de conveniencia sin ogImage (usa null → plantilla cae al logo por defecto). */
    public SeoData(String title, String description, String canonicalUrl,
                   Map<String, String> alternates, String ogLocale, String robots) {
        this(title, description, canonicalUrl, alternates, ogLocale, robots, null, "website");
    }
}