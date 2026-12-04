package com.rafaeldiaz.emisiontvt_ff.controller;

import com.rafaeldiaz.emisiontvt_ff.entity.Product;
import com.rafaeldiaz.emisiontvt_ff.entity.ProductService;
import com.rafaeldiaz.emisiontvt_ff.seo.SeoData;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@ControllerAdvice
public class SeoAdvice {

    private static final int META_DESC_MAX = 155;

    private final ProductService products;
    private final String siteBaseUrl;
    private final com.fasterxml.jackson.databind.ObjectMapper objectMapper;
    private static final org.slf4j.Logger log =
            org.slf4j.LoggerFactory.getLogger(SeoAdvice.class);

    public SeoAdvice(ProductService products,
                     @Value("${app.site.base-url:https://www.geopetrolitixai.pro}") String siteBaseUrl) {
        this.products = products;
        this.siteBaseUrl = siteBaseUrl.replaceAll("/+$", "");
        // Jackson 2.x: instanciado localmente (Spring Boot 4 no expone este bean).
        // ProductService ya hace exactamente lo mismo con YAMLFactory.
        this.objectMapper = new com.fasterxml.jackson.databind.ObjectMapper();
    }

    /** Thymeleaf expone esto como ${seo} en TODAS las vistas. */
    @ModelAttribute("seo")
    public SeoData seo(HttpServletRequest req) {
        String uri = extractUri(req);

        // ---- Detalle de producto (ES y EN) ----
        if (uri.startsWith("/soluciones/")) {
            String[] p = uri.split("/");
            if (p.length >= 4) {
                return products.findByEs(p[2], p[3])
                        .map(this::seoForProductEs)
                        .orElse(fallbackEs());
            }
        }
        if (uri.startsWith("/en/solutions/")) {
            String[] p = uri.split("/");
            if (p.length >= 5) {
                return products.findByEn(p[3], p[4])
                        .map(this::seoForProductEn)
                        .orElse(fallbackEn());
            }
        }

        // ---- Páginas estáticas ----
        return switch (uri) {
            case "/home" -> es(
                    "Geo Petro Litix AI | Soberanía Tecnológica con IA para Petróleo y Gas",
                    "Impulsamos la soberanía tecnológica del sector energético colombiano con soluciones de inteligencia artificial, análisis de datos y automatización para petróleo y gas. Girón, Santander.",
                    "/home", "/en/home");

            case "/en/home" -> en(
                    "Geo Petro Litix AI | Technological Sovereignty with AI for Oil & Gas",
                    "Driving technological sovereignty for Colombia's energy sector with artificial intelligence, data analytics and automation solutions for oil & gas. Girón, Santander.",
                    "/en/home", "/home");

            case "/soluciones" -> es(
                    "Soluciones de IA para Petróleo y Gas | Geo Petro Litix AI",
                    "Explora nuestro portafolio de soluciones de inteligencia artificial aplicadas a la industria petrolera: exploración, producción, mantenimiento predictivo y gestión de datos.",
                    "/soluciones", "/en/solutions");

            case "/en/solutions" -> en(
                    "AI Solutions for Oil & Gas | Geo Petro Litix AI",
                    "Explore our portfolio of AI solutions for the oil industry: exploration, production, predictive maintenance and data management.",
                    "/en/solutions", "/soluciones");

            case "/tecnologia" -> es(
                    "Tecnología e IA para la Industria Energética | Geo Petro Litix AI",
                    "Descubre la arquitectura tecnológica de Geo Petro Litix AI: modelos de IA, análisis de datos en tiempo real y automatización para el sector energético colombiano.",
                    "/tecnologia", "/en/technology");

            case "/en/technology" -> en(
                    "Technology & AI for the Energy Industry | Geo Petro Litix AI",
                    "Discover Geo Petro Litix AI's technological architecture: AI models, real-time data analytics and automation for Colombia's energy sector.",
                    "/en/technology", "/tecnologia");

            case "/entrenamiento" -> es(
                    "Entrenamiento en IA y Datos para Petróleo y Gas | Geo Petro Litix AI",
                    "Programas de entrenamiento y capacitación en inteligencia artificial y análisis de datos para profesionales del sector de petróleo y gas.",
                    "/entrenamiento", "/en/training");

            case "/en/training" -> en(
                    "AI & Data Training for Oil & Gas | Geo Petro Litix AI",
                    "Training programs in artificial intelligence and data analytics for oil & gas industry professionals.",
                    "/en/training", "/entrenamiento");

            case "/recursos" -> es(
                    "Recursos sobre IA y Datos para el Sector Energético | Geo Petro Litix AI",
                    "Recursos técnicos, guías y publicaciones sobre inteligencia artificial aplicada a la industria del petróleo y gas.",
                    "/recursos", "/en/resources");

            case "/en/resources" -> en(
                    "AI & Data Resources for the Energy Sector | Geo Petro Litix AI",
                    "Technical resources, guides and publications on artificial intelligence applied to the oil & gas industry.",
                    "/en/resources", "/recursos");

            case "/nosotros" -> es(
                    "Sobre Nosotros | Geo Petro Litix AI S.A.S.",
                    "Conoce a Geo Petro Litix AI S.A.S., empresa de base tecnológica en Girón, Santander, dedicada a la soberanía tecnológica del sector energético colombiano.",
                    "/nosotros", "/en/about");

            case "/en/about" -> en(
                    "About Us | Geo Petro Litix AI S.A.S.",
                    "Meet Geo Petro Litix AI S.A.S., a technology company based in Girón, Santander, committed to the technological sovereignty of Colombia's energy sector.",
                    "/en/about", "/nosotros");

            case "/contacto" -> es(
                    "Contacto | Geo Petro Litix AI S.A.S. - Girón, Santander",
                    "Contacta a Geo Petro Litix AI S.A.S. en Girón, Santander, Colombia. Agenda una consultoría sobre inteligencia artificial para tu operación petrolera.",
                    "/contacto", "/en/contact");

            case "/en/contact" -> en(
                    "Contact | Geo Petro Litix AI S.A.S. - Girón, Santander",
                    "Contact Geo Petro Litix AI S.A.S. in Girón, Santander, Colombia. Schedule a consultation on AI for your oil operations.",
                    "/en/contact", "/contacto");

            // ── Camino A ── Páginas sensibles: noindex + metadatos propios ──
            // Brochure ES y EN: contenido distinto a home, así que damos título
            // y descripción propios (para share social), pero noindex para que
            // Google no las promocione.
            case "/brochure" -> new SeoData(
                    "Brochure Corporativo | Geo Petro Litix AI",
                    "Descarga el brochure corporativo de Geo Petro Litix AI con nuestro portafolio de soluciones de IA para petróleo y gas.",
                    abs("/brochure"),
                    altsOf("es", abs("/brochure"),
                            "en", abs("/brochure-en"),
                            "x-default", abs("/brochure")),
                    "es_CO", "noindex,follow");

            case "/brochure-en" -> new SeoData(
                    "Corporate Brochure | Geo Petro Litix AI",
                    "Download Geo Petro Litix AI's corporate brochure with our portfolio of AI solutions for oil & gas.",
                    abs("/brochure-en"),
                    altsOf("es", abs("/brochure"),
                            "en", abs("/brochure-en"),
                            "x-default", abs("/brochure")),
                    "en_US", "noindex,follow");

            // Páginas solo-ES: noindex + canonical self + metadatos propios.
            case "/inversionistas" -> esOnlyNoIndex(
                    "Inversionistas | Geo Petro Litix AI S.A.S.",
                    "Información para inversionistas de Geo Petro Litix AI S.A.S.: emisiones, prospecto, estructura de capital y oportunidades.",
                    "/inversionistas");

            case "/amigosyfamilia" -> esOnlyNoIndex(
                    "Amigos y Familia | Geo Petro Litix AI S.A.S.",
                    "Información exclusiva para amigos y familiares de Geo Petro Litix AI S.A.S. sobre nuestras emisiones de capital.",
                    "/amigosyfamilia");

            case "/primera_emision" -> esOnlyNoIndex(
                    "Primera Emisión | Geo Petro Litix AI S.A.S.",
                    "Detalles de la primera emisión de acciones de Geo Petro Litix AI S.A.S.",
                    "/primera_emision");

            case "/segunda_emision" -> esOnlyNoIndex(
                    "Segunda Emisión | Geo Petro Litix AI S.A.S.",
                    "Detalles de la segunda emisión de acciones de Geo Petro Litix AI S.A.S.",
                    "/segunda_emision");

            default -> uri.startsWith("/en/") ? fallbackEn() : fallbackEs();
        };
    }

    /**
     * JSON-LD Service para páginas de detalle de producto.
     * Devuelve null en el resto de páginas → el &lt;script&gt; no se renderiza.
     */
    @ModelAttribute("serviceJsonLd")
    public String serviceJsonLd(HttpServletRequest req) {
        try {
            String uri = extractUri(req);
            if (uri.startsWith("/soluciones/")) {
                String[] p = uri.split("/");
                if (p.length >= 4) {
                    return products.findByEs(p[2], p[3])
                            .map(this::buildServiceJsonLdEs)
                            .orElse(null);
                }
            }
            if (uri.startsWith("/en/solutions/")) {
                String[] p = uri.split("/");
                if (p.length >= 5) {
                    return products.findByEn(p[3], p[4])
                            .map(this::buildServiceJsonLdEn)
                            .orElse(null);
                }
            }
        } catch (Exception e) {
            log.warn("serviceJsonLd failed for {}", req.getRequestURI(), e);
        }
        return null;
    }
    /**
     * JSON-LD BreadcrumbList para páginas de detalle de producto.
     * Refleja la jerarquía visual: Soluciones > {Categoría} > {Producto}.
     * Devuelve null fuera de páginas de producto → el <script> no se renderiza.
     */
    @ModelAttribute("breadcrumbJsonLd")
    public String breadcrumbJsonLd(HttpServletRequest req) {
        try {
            String uri = extractUri(req);
            if (uri.startsWith("/soluciones/")) {
                String[] p = uri.split("/");
                if (p.length >= 4) {
                    return products.findByEs(p[2], p[3])
                            .map(this::buildBreadcrumbJsonLdEs)
                            .orElse(null);
                }
            }
            if (uri.startsWith("/en/solutions/")) {
                String[] p = uri.split("/");
                if (p.length >= 5) {
                    return products.findByEn(p[3], p[4])
                            .map(this::buildBreadcrumbJsonLdEn)
                            .orElse(null);
                }
            }
        } catch (Exception e) {
            log.warn("breadcrumbJsonLd failed for {}", req.getRequestURI(), e);
        }
        return null;
    }

    // ------------------------------------------------------------------
    // Detalle de producto
    // ------------------------------------------------------------------

    private SeoData seoForProductEs(Product p) {
        Product.Content c = p.es();

        String title = p.name() + " | " + p.domainLabelEs() + " | Geo Petro Litix AI";

        String description = firstNonBlank(
                c != null ? c.tagline() : null,
                c != null ? truncate(c.intro(), META_DESC_MAX) : null,
                "Solución de IA para " + p.domainLabelEs()
                        + " desarrollada por Geo Petro Litix AI S.A.S. en Girón, Santander."
        );

        String esPath = "/soluciones/" + p.domain() + "/" + p.slugEs();
        String enPath = "/en/solutions/" + p.domainEn() + "/" + p.slugEn();

        Map<String, String> alts = new LinkedHashMap<>();
        alts.put("es", abs(esPath));
        alts.put("en", abs(enPath));
        alts.put("x-default", abs(esPath));

        String ogImage = resolveHeroImage(p);

        return new SeoData(title, description, abs(esPath), alts,
                "es_CO", "index,follow", ogImage, "article");
    }

    private SeoData seoForProductEn(Product p) {
        Product.Content c = p.en();

        String title = p.name() + " | " + p.domainLabelEn() + " | Geo Petro Litix AI";

        String description = firstNonBlank(
                c != null ? c.tagline() : null,
                c != null ? truncate(c.intro(), META_DESC_MAX) : null,
                "AI solution for " + p.domainLabelEn()
                        + " developed by Geo Petro Litix AI S.A.S. in Girón, Santander."
        );

        String esPath = "/soluciones/" + p.domain() + "/" + p.slugEs();
        String enPath = "/en/solutions/" + p.domainEn() + "/" + p.slugEn();

        Map<String, String> alts = new LinkedHashMap<>();
        alts.put("es", abs(esPath));
        alts.put("en", abs(enPath));
        alts.put("x-default", abs(esPath));

        String ogImage = resolveHeroImage(p);

        return new SeoData(title, description, abs(enPath), alts,
                "en_US", "index,follow", ogImage, "article");
    }

    private String resolveHeroImage(Product p) {
        if (!p.hasHero() || !p.hasImages()) return null;
        return siteBaseUrl + "/images/" + p.imageFolder() + "/" + p.heroImage();
    }

    // ------------------------------------------------------------------
    // Helpers de construcción de SeoData
    // ------------------------------------------------------------------

    private SeoData es(String title, String desc, String esPath, String enPath) {
        Map<String, String> alts = new LinkedHashMap<>();
        alts.put("es", abs(esPath));
        alts.put("en", abs(enPath));
        alts.put("x-default", abs(esPath));
        return new SeoData(title, desc, abs(esPath), alts, "es_CO", "index,follow");
    }

    private SeoData en(String title, String desc, String enPath, String esPath) {
        Map<String, String> alts = new LinkedHashMap<>();
        alts.put("es", abs(esPath));
        alts.put("en", abs(enPath));
        alts.put("x-default", abs(esPath));
        return new SeoData(title, desc, abs(enPath), alts, "en_US", "index,follow");
    }

    /**
     * Página que solo existe en ES y NO queremos indexar (Camino A).
     * canonical self + x-default self + noindex,follow.
     */
    private SeoData esOnlyNoIndex(String title, String desc, String esPath) {
        Map<String, String> alts = new LinkedHashMap<>();
        alts.put("es", abs(esPath));
        alts.put("x-default", abs(esPath));
        return new SeoData(title, desc, abs(esPath), alts, "es_CO", "noindex,follow");
    }

    private SeoData fallbackEs() {
        return es(
                "Geo Petro Litix AI | Soberanía Tecnológica con IA para Petróleo y Gas",
                "Soluciones de inteligencia artificial para el sector de petróleo y gas en Colombia. Girón, Santander.",
                "/home", "/en/home");
    }

    private SeoData fallbackEn() {
        return en(
                "Geo Petro Litix AI | Technological Sovereignty with AI for Oil & Gas",
                "AI solutions for the oil & gas sector in Colombia. Girón, Santander.",
                "/en/home", "/home");
    }

    // ------------------------------------------------------------------
    // Helpers genéricos
    // ------------------------------------------------------------------

    /** Construye un Map ordenado desde pares clave-valor (orden estable para hreflang). */
    private Map<String, String> altsOf(String... kv) {
        if (kv.length % 2 != 0) {
            throw new IllegalArgumentException("altsOf requires even number of args");
        }
        Map<String, String> m = new LinkedHashMap<>();
        for (int i = 0; i < kv.length; i += 2) {
            m.put(kv[i], kv[i + 1]);
        }
        return m;
    }

    private String extractUri(HttpServletRequest req) {
        String uri = req.getRequestURI();
        String ctx = req.getContextPath();
        if (ctx != null && !ctx.isEmpty() && uri.startsWith(ctx)) {
            uri = uri.substring(ctx.length());
        }
        return uri;
    }

    private String abs(String path) {
        if (path == null || path.isEmpty()) return siteBaseUrl;
        return siteBaseUrl + (path.startsWith("/") ? path : "/" + path);
    }

    private String firstNonBlank(String... values) {
        for (String v : values) {
            if (v != null && !v.isBlank()) return v.trim();
        }
        return "";
    }

    private String truncate(String text, int max) {
        if (text == null) return null;
        String t = text.trim().replaceAll("\\s+", " ");
        if (t.length() <= max) return t;
        int cut = t.lastIndexOf(' ', max - 1);
        if (cut < max / 2) cut = max - 1;
        return t.substring(0, cut).trim() + "…";
    }

    // ------------------------------------------------------------------
    // JSON-LD Service (por producto)
    // ------------------------------------------------------------------

    private String buildServiceJsonLdEs(Product p) {
        Product.Content c = p.es();
        String description = firstNonBlank(
                c != null ? c.tagline() : null,
                c != null ? truncate(c.intro(), 300) : null,
                p.domainLabelEs()
        );
        return toJson(buildServiceMap(
                p.name() + " — " + p.domainLabelEs(),
                "Inteligencia Artificial para " + p.domainLabelEs(),
                description,
                abs("/soluciones/" + p.domain() + "/" + p.slugEs()),
                resolveHeroImage(p)
        ));
    }

    private String buildServiceJsonLdEn(Product p) {
        Product.Content c = p.en();
        String description = firstNonBlank(
                c != null ? c.tagline() : null,
                c != null ? truncate(c.intro(), 300) : null,
                p.domainLabelEn()
        );
        return toJson(buildServiceMap(
                p.name() + " — " + p.domainLabelEn(),
                "Artificial Intelligence for " + p.domainLabelEn(),
                description,
                abs("/en/solutions/" + p.domainEn() + "/" + p.slugEn()),
                resolveHeroImage(p)
        ));
    }

    private Map<String, Object> buildServiceMap(String name,
                                                String serviceType,
                                                String description,
                                                String url,
                                                String image) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("@context", "https://schema.org");
        m.put("@type", "Service");
        m.put("name", name);
        m.put("serviceType", serviceType);
        m.put("description", description);
        m.put("provider", Map.of(
                "@type", "Organization",
                "name", "Geo Petro Litix AI S.A.S.",
                "url", siteBaseUrl,
                "logo", siteBaseUrl + "/images/logoGeoPetroLitixAI.webp"
        ));
        m.put("areaServed", Map.of("@type", "Country", "name", "Colombia"));
        m.put("url", url);
        if (image != null) m.put("image", image);
        return m;
    }

    private String toJson(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (Exception e) {
            log.warn("JSON-LD serialization failed", e);
            return null;
        }
    }
    // ------------------------------------------------------------------
// JSON-LD BreadcrumbList (por producto, 3 niveles)
// ------------------------------------------------------------------

    private String buildBreadcrumbJsonLdEs(Product p) {
        List<Map<String, Object>> items = new ArrayList<>(3);
        items.add(Map.of(
                "@type", "ListItem",
                "position", 1,
                "name", "Soluciones",
                "item", abs("/soluciones")
        ));
        items.add(Map.of(
                "@type", "ListItem",
                "position", 2,
                "name", p.domainLabelEs(),
                "item", abs("/soluciones#" + p.domain())
        ));
        // Último nivel: sin "item" (así lo recomienda Google para el nivel actual)
        items.add(Map.of(
                "@type", "ListItem",
                "position", 3,
                "name", p.name()
        ));
        return toJson(Map.of(
                "@context", "https://schema.org",
                "@type", "BreadcrumbList",
                "itemListElement", items
        ));
    }

    private String buildBreadcrumbJsonLdEn(Product p) {
        List<Map<String, Object>> items = new ArrayList<>(3);
        items.add(Map.of(
                "@type", "ListItem",
                "position", 1,
                "name", "Solutions",
                "item", abs("/en/solutions")
        ));
        items.add(Map.of(
                "@type", "ListItem",
                "position", 2,
                "name", p.domainLabelEn(),
                "item", abs("/en/solutions#" + p.domainEn())
        ));
        items.add(Map.of(
                "@type", "ListItem",
                "position", 3,
                "name", p.name()
        ));
        return toJson(Map.of(
                "@context", "https://schema.org",
                "@type", "BreadcrumbList",
                "itemListElement", items
        ));
    }
}