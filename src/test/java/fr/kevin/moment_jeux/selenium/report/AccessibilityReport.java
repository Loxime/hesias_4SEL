package fr.kevin.moment_jeux.selenium.report;

import com.deque.html.axecore.results.Rule;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** A public-safe report: never includes page HTML, node selectors or user input. */
public final class AccessibilityReport {
    private AccessibilityReport() {
    }

    public record Finding(String id, String help, String impact, int elements) {
        public static Finding from(Rule rule) {
            return new Finding(rule.getId(), rule.getHelp(), rule.getImpact(), rule.getNodes().size());
        }
    }

    public record Page(String name, int passed, List<Finding> violations, List<Finding> incomplete) {
    }

    public static void write(Path directory, List<Page> pages, int expectedPages) throws IOException {
        Files.createDirectories(directory);
        Files.writeString(directory.resolve("index.html"), render(pages, expectedPages), StandardCharsets.UTF_8);
    }

    static String render(List<Page> pages, int expectedPages) {
        int violations = pages.stream().mapToInt(page -> page.violations().size()).sum();
        int incomplete = pages.stream().mapToInt(page -> page.incomplete().size()).sum();
        StringBuilder html = new StringBuilder("""
                <!doctype html><html lang="fr"><head><meta charset="utf-8">
                <meta name="viewport" content="width=device-width, initial-scale=1">
                <title>Audit axe-core — Moment Jeux</title>
                <style>
                :root{color-scheme:light dark;font-family:system-ui,sans-serif;line-height:1.55}
                body{max-width:70rem;margin:auto;padding:2rem 1rem}h1{margin-bottom:.2rem}
                .lead{max-width:60rem}.stats{display:flex;flex-wrap:wrap;gap:.8rem;margin:1.5rem 0}
                .stat,details{border:1px solid #8888;border-radius:.6rem;padding:1rem}
                .stat strong{display:block;font-size:1.5rem}details{margin:.8rem 0}
                summary{cursor:pointer;font-weight:700}li{margin:.6rem 0}.muted{opacity:.8}
                .warning{border-left:.3rem solid #c47a00;padding-left:1rem}
                </style></head><body><main><h1>Audit axe-core</h1>
                <p class="lead">Résultats de l'audit Selenium de Moment Jeux. Les nombres correspondent aux règles, pas au nombre de personnes affectées.</p>
                """);
        html.append("<div class=\"stats\"><div class=\"stat\"><strong>")
                .append(pages.size()).append(" / ").append(expectedPages).append("</strong>États audités</div>")
                .append("<div class=\"stat\"><strong>").append(violations).append("</strong>Violations de règles</div>")
                .append("<div class=\"stat\"><strong>").append(incomplete).append("</strong>Règles à vérifier manuellement</div></div>");
        if (pages.size() != expectedPages) {
            html.append("<p class=\"warning\">Audit incomplet : tous les états prévus n'ont pas été analysés.</p>");
        }
        for (Page page : pages) {
            html.append("<details open><summary>").append(escape(page.name())).append(" — ")
                    .append(page.violations().size()).append(" violation(s)</summary><p>")
                    .append(page.passed()).append(" règles réussies · ")
                    .append(page.incomplete().size()).append(" à vérifier manuellement</p>");
            appendFindings(html, "Violations", page.violations());
            appendFindings(html, "Vérifications manuelles", page.incomplete());
            html.append("</details>");
        }
        html.append("<p class=\"muted\">Une analyse automatique ne remplace pas un audit manuel. Les données de page, sélecteurs et contenus saisis ne sont pas inclus.</p></main></body></html>");
        return html.toString();
    }

    private static void appendFindings(StringBuilder html, String title, List<Finding> findings) {
        if (findings.isEmpty()) return;
        html.append("<h2>").append(title).append("</h2><ul>");
        for (Finding finding : findings) {
            html.append("<li><strong>").append(escape(finding.id())).append("</strong> — ")
                    .append(escape(finding.help())).append(" <span class=\"muted\">(")
                    .append(escape(finding.impact())).append(", ").append(finding.elements())
                    .append(" élément(s))</span></li>");
        }
        html.append("</ul>");
    }

    private static String escape(String text) {
        if (text == null) return "non précisé";
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }
}
