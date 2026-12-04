package com.rafaeldiaz.emisiontvt_ff.controller;

import com.rafaeldiaz.emisiontvt_ff.entity.Product;
import com.rafaeldiaz.emisiontvt_ff.entity.ProductService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.LinkedHashMap;
import java.util.Map;

@Controller
public class SitemapController {

    private final ProductService products;
    private final String baseUrl;

    public SitemapController(ProductService products,
                             @Value("${app.site.base-url:https://www.geopetrolitixai.pro}") String baseUrl) {
        this.products = products;
        this.baseUrl = baseUrl.replaceAll("/+$", "");
    }

    @GetMapping(value = "/sitemap.xml", produces = "application/xml;charset=UTF-8")
    public ResponseEntity<String> sitemap() {
        StringBuilder xml = new StringBuilder(4096);
        xml.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        xml.append("<urlset xmlns=\"http://www.sitemaps.org/schemas/sitemap/0.9\"\n");
        xml.append("        xmlns:xhtml=\"http://www.w3.org/1999/xhtml\">\n");

        // ---------- Páginas bilingües estáticas ----------
        appendBilingual(xml, "/home", "/en/home", "1.0");
        appendBilingual(xml, "/soluciones", "/en/solutions", "0.9");
        appendBilingual(xml, "/tecnologia", "/en/technology", "0.8");
        appendBilingual(xml, "/entrenamiento", "/en/training", "0.7");
        appendBilingual(xml, "/recursos", "/en/resources", "0.7");
        appendBilingual(xml, "/nosotros", "/en/about", "0.7");
        appendBilingual(xml, "/contacto", "/en/contact", "0.9");



        // ---------- Productos (ES + EN con hreflang) ----------
        for (Product p : products.all()) {
            appendBilingual(
                    xml,
                    "/soluciones/" + p.domain() + "/" + p.slugEs(),
                    "/en/solutions/" + p.domainEn() + "/" + p.slugEn(),
                    "0.8"
            );
        }

        xml.append("</urlset>\n");
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("application/xml;charset=UTF-8"))
                .body(xml.toString());
    }

    /** Par ES/EN: emite dos <url>, cada una con el set completo de hreflang. */
    private void appendBilingual(StringBuilder xml, String esPath, String enPath, String priority) {
        Map<String, String> alts = new LinkedHashMap<>();
        alts.put("es", baseUrl + esPath);
        alts.put("en", baseUrl + enPath);
        alts.put("x-default", baseUrl + esPath);

        appendUrl(xml, baseUrl + esPath, alts, priority);
        appendUrl(xml, baseUrl + enPath, alts, priority);
    }
    

    private void appendUrl(StringBuilder xml,
                           String loc,
                           Map<String, String> alternates,
                           String priority) {
        xml.append("  <url>\n");
        xml.append("    <loc>").append(escapeXml(loc)).append("</loc>\n");
        for (Map.Entry<String, String> alt : alternates.entrySet()) {
            xml.append("    <xhtml:link rel=\"alternate\" hreflang=\"")
                    .append(alt.getKey()).append("\" href=\"")
                    .append(escapeXml(alt.getValue())).append("\"/>\n");
        }
        xml.append("    <changefreq>monthly</changefreq>\n");
        xml.append("    <priority>").append(priority).append("</priority>\n");
        xml.append("  </url>\n");
    }

    /** Escapa &, <, >, ", ' en URLs por si algún slug trae caracteres especiales. */
    private String escapeXml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }
}