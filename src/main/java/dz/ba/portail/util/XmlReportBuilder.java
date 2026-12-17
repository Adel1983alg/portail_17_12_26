package dz.ba.portail.util;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.faces.application.FacesMessage;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import dz.ba.portail.model.Declaration;
import dz.ba.portail.model.Files;
import dz.ba.portail.model.TransactionDeclaration;
import dz.ba.portail.model.TransactionInfo;
import dz.ba.portail.repo.IEntiteTransaction;
import dz.ba.portail.util.XmlTagChecker.XmlCheckResult;

public class XmlReportBuilder {

	// Define this at the top of your class
	private static final ObjectMapper objectMapper = new ObjectMapper();

	// Then remove `ObjectMapper objectMapper = new ObjectMapper();` from inside the method.
    public static String buildEmailBody(XmlCheckResult result, String checkName) {
        StringBuilder emailBody = new StringBuilder();

        emailBody.append("=== Résultats de la validation XML ===\n\n");

        appendSection(emailBody, "→ Avertissements sur les balises :", result.tagWarnings);
        appendSection(emailBody, "→ Avertissements sur les attributs :", result.attributeWarnings);
        appendMissingTags(emailBody, result);
        appendMissingAttributes(emailBody, result);
        appendSection(emailBody, "→ Avertissements sur le format des balises :", result.tagFormatWarning);

        emailBody.append("\n");
        emailBody.append("Fichier : ").append(checkName).append("\n");
        emailBody.append("Date : ").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))).append("\n");

        return emailBody.toString();
    }

    private static void appendSection(StringBuilder sb, String title, List<?> warnings) {
        sb.append(title).append("\n");
        if (warnings.isEmpty()) {
            sb.append("  Aucun avertissement.\n");
        } else {
            warnings.forEach(w -> sb.append("  - ").append(w).append("\n"));
        }
        sb.append("\n");
    }

    private static void appendMissingTags(StringBuilder sb, XmlCheckResult result) {
        sb.append("→ Balises manquantes (").append(result.missingTagWarnings.size()).append(") :\n");
        if (result.missingTagWarnings.isEmpty()) {
            sb.append("  Aucune balise manquante.\n");
        } else {
            result.missingTagWarnings.forEach(w -> sb.append("  - ").append(w.tag).append("\n"));
        }
        sb.append("\n");
    }

    private static void appendMissingAttributes(StringBuilder sb, XmlCheckResult result) {
        sb.append("→ Attributs manquants (").append(result.missingAttributeWarnings.size()).append(") :\n");
        if (result.missingAttributeWarnings.isEmpty()) {
            sb.append("  Aucun attribut manquant.\n");
        } else {
            result.missingAttributeWarnings.forEach(w -> sb.append("  - ").append(w).append("\n"));
        }
        sb.append("\n");
    }
    
    
    
    public static String buildEmailHtmlBody(XmlCheckResult result, String checkName) {
        StringBuilder emailBody = new StringBuilder();

        emailBody.append("<html><body>");
        emailBody.append("<h3>✅ Résultats de la validation XML TAGS </h3>");

        // Chaque section utilise tes méthodes HTML existantes
        emailBody.append(formatTagWarningsAsHtml(result.tagWarnings));
        emailBody.append(formatAttributeWarningsAsHtml(result.attributeWarnings));
        emailBody.append(formatMissingTagWarningsAsHtml(result.missingTagWarnings));
        emailBody.append(formatMissingAttributeWarningsAsHtml(result.missingAttributeWarnings));
        emailBody.append(formatTagFormatWarningsAsHtml(result.tagFormatWarning));

        // Ajout d'infos sur le fichier
        emailBody.append("<hr>");
        emailBody.append("<p><strong>Fichier :</strong> ").append(escapeHtml(checkName)).append("</p>");
        emailBody.append("<p><strong>Date :</strong> ").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))).append("</p>");
       
        emailBody.append("\n");
        emailBody.append("Fichier : ").append(checkName).append("\n");
        emailBody.append("Date : ").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))).append("\n");

        emailBody.append("</body></html>");

        return emailBody.toString();
    }

    
    
    
    public static String buildHtmlReport(XmlCheckResult result) {
        return formatTagWarningsAsHtml(result.tagWarnings)
             + formatAttributeWarningsAsHtml(result.attributeWarnings)
             + formatMissingTagWarningsAsHtml(result.missingTagWarnings)
             + formatMissingAttributeWarningsAsHtml(result.missingAttributeWarnings)
             + formatTagFormatWarningsAsHtml(result.tagFormatWarning);
    }

    public static String formatTagWarningsAsHtml(List<XmlTagChecker.TagWarning> warnings) {
        if (warnings.isEmpty()) return "";
        StringBuilder sb = new StringBuilder("<ul>");
        for (XmlTagChecker.TagWarning warning : warnings) {
            String escapedTag = escapeHtml(warning.tagName);
            String escapedValue = escapeHtml(warning.tagValue);
            sb.append("<li>")
              .append("Balise inconnue : <b>&lt;").append(escapedTag).append("&gt;</b> ")
              .append("avec valeur : <code>").append(escapedValue).append("</code>");
            if (warning.suggestion != null) {
                sb.append("<br/><span style='color:black'>Suggestion : &lt;<b>")
                  .append(escapeHtml(warning.suggestion))
                  .append("</b>&gt;</span>");
            }
            sb.append("</li>");
        }
        sb.append("</ul>");
        return "<h4>⚠️ Balises XML non reconnues détectées :</h4>" +
               "<div style='max-height:250px; overflow-y:auto;'>" + sb.toString() + "</div>";
    }

    public static String formatTagFormatWarningsAsHtml(List<XmlTagChecker.TagFormatWarning> warnings) {
        if (warnings.isEmpty()) return "";
        StringBuilder sb = new StringBuilder("<ul>");
        for (XmlTagChecker.TagFormatWarning warning : warnings) {
            sb.append("<li>")
              .append("Balise <b>&lt;").append(escapeHtml(warning.tagName)).append("&gt;</b> ")
              .append("→ valeur : <code>").append(escapeHtml(warning.tagValue)).append("</code>")
              .append("<br/><span style='color:black'>Problème : <b>")
              .append(escapeHtml(warning.issue)).append("</b></span>")
              .append("</li>");
        }
        sb.append("</ul>");
        return "<h4>⚠️ Balises connues avec valeurs invalides :</h4>" +
               "<div style='max-height:250px; overflow-y:auto;'>" + sb.toString() + "</div>";
    }

    public static String formatAttributeWarningsAsHtml(List<XmlTagChecker.AttributeWarning> warnings) {
        if (warnings.isEmpty()) return "";
        StringBuilder sb = new StringBuilder("<ul>");
        for (XmlTagChecker.AttributeWarning warning : warnings) {
            sb.append("<li>")
              .append("Attribut inconnu : <b>")
              .append(escapeHtml(warning.attributeName))
              .append("</b> dans la balise <b>&lt;")
              .append(escapeHtml(warning.tagName))
              .append("&gt;</b>");
            if (warning.suggestion != null) {
                sb.append("<br/><span style='color:blue'>Suggestion : <b>")
                  .append(escapeHtml(warning.suggestion))
                  .append("</b></span>");
            }
            sb.append("</li>");
        }
        sb.append("</ul>");
        return "<h4>⚠️ Attributs XML non reconnus détectés :</h4>" +
               "<div style='max-height:250px; overflow-y:auto;'>" + sb.toString() + "</div>";
    }

    public static String formatMissingTagWarningsAsHtml(List<XmlTagChecker.MissingTagWarning> warnings) {
        if (warnings == null || warnings.isEmpty()) return "";
        StringBuilder sb = new StringBuilder("<ul>");
        for (XmlTagChecker.MissingTagWarning warning : warnings) {
            sb.append("<li style=\"color:black;\">")
              .append(escapeHtml(warning.toString()))
              .append("</li>");
        }
        sb.append("</ul>");
        return "<h4>❗ Balises XML manquantes détectées :</h4>" +
               "<div style='max-height:250px; overflow-y:auto;'>" + sb.toString() + "</div>";
    }

    public static String formatMissingAttributeWarningsAsHtml(List<XmlTagChecker.MissingAttributeWarning> warnings) {
        if (warnings == null || warnings.isEmpty()) return "";
        StringBuilder sb = new StringBuilder("<ul>");
        for (XmlTagChecker.MissingAttributeWarning warning : warnings) {
            sb.append("<li style=\"color:black;\">")
              .append("Balise <strong>").append(escapeHtml(warning.tag)).append("</strong> → ")
              .append("attribut <strong>").append(escapeHtml(warning.attribute)).append("</strong> manquant");
            if (warning.lineNumber > 0) {
                sb.append(" (ligne ").append(warning.lineNumber).append(")");
            }
            if (warning.lineSnippet != null && !warning.lineSnippet.trim().isEmpty()) {
                sb.append("<br><details><summary style=\"cursor:pointer;\">Afficher la ligne XML</summary>");
                sb.append("<pre style=\"font-size:90%; color:#444; background:#f4f4f4; padding:6px; border-radius:4px; margin-top:5px;\">")
                  .append(highlightMissingAttrInSnippet(warning.lineSnippet, warning.attribute, warning.tag))
                  .append("</pre></details>");
            }
            sb.append("</li>");
        }
        sb.append("</ul>");
        return "<h4>❗ Attributs XML manquants détectés :</h4>" +
               "<div style='max-height:250px; overflow-y:auto;'>" + sb.toString() + "</div>";
    }

    private static String escapeHtml(String input) {
        return input == null ? "" : input.replace("&", "&amp;")
										    .replace("<", "&lt;")
										    .replace(">", "&gt;")
										    .replace("\"", "&quot;")
										    .replace("'", "&#x27;");
    }

    private static String highlightMissingAttrInSnippet(String line, String missingAttr, String tagName) {
        String safe = escapeHtml(line).trim();
        String pattern = "&lt;" + tagName + "(\\s[^&]*?)?(/?)&gt;";
        Pattern regex = Pattern.compile(pattern, Pattern.CASE_INSENSITIVE);
        Matcher matcher = regex.matcher(safe);
        if (matcher.find()) {
            String attrs = matcher.group(1) != null ? matcher.group(1).trim() : "";
            String closingSlash = matcher.group(2) != null && matcher.group(2).equals("/") ? "/" : "";
            return "&lt;" + tagName +
                    (attrs.isEmpty() ? "" : " " + attrs) +
                    " <span style='color:red;font-weight:bold;'>" + missingAttr + "=\"...\"</span>" +
                    closingSlash + "&gt;";
        }
        return "&lt;" + tagName + " <span style='color:red;font-weight:bold;'>" + missingAttr + "=\"...\"</span>&gt;";
    }
    
    public static FacesMessage buildWarningReportMessage(XmlCheckResult result, String checkName) {
        return new FacesMessage(
            FacesMessage.SEVERITY_WARN,
            "⚠️ Alertes - Champs ou attributs incorrects ou manquants détectés",
            "<html>" +
                "<style>" +
                "#validationWarnings {" +
                    "max-height: 70vh;" +
                    "overflow-y: auto;" +
                    "padding: 10px;" +
                    "background-color: rgba(255, 255, 255, 0.35);" +
                    "border: 1px solid #002f5c;" +
                    "border-radius: 6px;" +
                    "margin-top: 10px;" +
                    "box-shadow: 0 6px 20px rgb(0, 0, 0);" +
                "}" +
                ".action-buttons { margin-top: 15px; }" +
                ".action-buttons button {" +
                    "padding: 8px 16px;" +
                    "margin-right: 10px;" +
                    "border: none;" +
                    "border-radius: 5px;" +
                    "cursor: pointer;" +
                    "font-size: 14px;" +
                    "transition: background-color 0.3s ease;" +
                "}" +
                ".copy-btn { background-color: #002f5c; color: white; }" +
                ".copy-btn:hover { background-color: #0056b3; }" +
                ".download-btn { background-color: #00a65a; color: white; }" +
                ".download-btn:hover { background-color: #1e7e34; }" +
                "</style>" +

                "<p>Des balises <strong>ou attributs</strong> XML inconnus, manquants ou comportant des valeurs invalides ont été détectés.</p>" +
                "<p>Veuillez vérifier le fichier avant de le téléverser ou contacter votre interlocuteur si nécessaire.</p>" +
                "<p>Si vous êtes certain(e) que ces balises peuvent être ignorées, vous pouvez poursuivre malgré cet avertissement.</p>" +
                "<hr/>" +
                "<div id='validationWarnings'>" +
                    formatTagWarningsAsHtml(result.tagWarnings) +
                    formatAttributeWarningsAsHtml(result.attributeWarnings) +
                    formatMissingTagWarningsAsHtml(result.missingTagWarnings) +
                    formatMissingAttributeWarningsAsHtml(result.missingAttributeWarnings) +
                    formatTagFormatWarningsAsHtml(result.tagFormatWarning) +
                "</div>" +

                "<div class='action-buttons'>" +
                    "<button class='copy-btn' aria-label='Copier les avertissements' onclick=\"copyValidationWarnings()\">📋 Copier les détails</button>" +
                    "<button class='download-btn' onclick=\"downloadValidationWarnings()\">📄 Télécharger les alertes en TXT</button>" +
                "</div>" +

                "<script>" +
                "function copyValidationWarnings() {" +
                    "var warningsDiv = document.getElementById('validationWarnings');" +
                    "if (warningsDiv) {" +
                        "var range = document.createRange();" +
                        "range.selectNodeContents(warningsDiv);" +
                        "var selection = window.getSelection();" +
                        "selection.removeAllRanges();" +
                        "selection.addRange(range);" +
                        "try { document.execCommand('copy'); alert('✅ Détails copiés dans le presse-papier !'); }" +
                        "catch (err) { alert('❌ Échec de la copie.'); }" +
                        "selection.removeAllRanges();" +
                    "}" +
                "}" +
                "function downloadValidationWarnings() {" +
                    "var warningsDiv = document.getElementById('validationWarnings');" +
                    "if (warningsDiv) {" +
                        "var text = warningsDiv.innerText || warningsDiv.textContent;" +
                        "var blob = new Blob([text], { type: 'text/plain;charset=utf-8' });" +
                        "var link = document.createElement('a');" +
                        "link.href = URL.createObjectURL(blob);" +
                        "var filename = '" + checkName + "_Erreurs_XML.txt';" +
                        "link.download = filename;" +
                        "document.body.appendChild(link);" +
                        "link.click();" +
                        "document.body.removeChild(link);" +
                    "}" +
                "}" +
                "</script>" +
            "</html>"
        );
    }

    
    public static FacesMessage buildFatalReportMessage(XmlCheckResult result) {
        return new FacesMessage(
            FacesMessage.SEVERITY_FATAL,
            "⛔ Fichier bloqué - Balises ou attributs incorrects ou manquants détectés",
            "<html>" +
                "<p>Le fichier contient des <strong>balises</strong> ou <strong>attributs</strong> XML inconnus ou incorrects.</p>" +
                "<p>Veuillez vérifier le fichier ou contacter votre interlocuteur, car ce fichier est <strong>bloqué</strong> en raison des problèmes suivants :</p>" +
                "<hr/>" +
                formatTagWarningsAsHtml(result.tagWarnings) +
                formatAttributeWarningsAsHtml(result.attributeWarnings) +
                formatMissingTagWarningsAsHtml(result.missingTagWarnings) +
                formatMissingAttributeWarningsAsHtml(result.missingAttributeWarnings) +
                formatTagFormatWarningsAsHtml(result.tagFormatWarning) +
            "</html>"
        );
    }
    
    public static FacesMessage buildErrorLevelReportMessage(List<String> businessErrors, List<String> lowErrors, String checkName) {
        StringBuilder html = new StringBuilder("<html>");

        html.append("<style>")
            .append("#errorLevelWarnings {")
            .append("max-height: 70vh;")
            .append("overflow-y: auto;")
            .append("color: black;")
            .append("padding: 10px;")
            .append("background-color: rgba(255, 255, 255, 0.35);")
            .append("border: 1px solid #d9534f;")
            .append("border-radius: 6px;")
            .append("margin-top: 10px;")
            .append("box-shadow: 0 6px 20px rgba(0,0,0,0.3);")
            .append("}")
            .append(".action-buttons { margin-top: 15px; }")
            .append(".action-buttons button {")
            .append("padding: 8px 16px;")
            .append("margin-right: 10px;")
            .append("border: none;")
            .append("border-radius: 5px;")
            .append("cursor: pointer;")
            .append("font-size: 14px;")
            .append("transition: background-color 0.3s ease;")
            .append("}")
            .append(".copy-btn { background-color: #002f5c; color: white; }")
            .append(".copy-btn:hover { background-color: #0056b3; }")
            .append(".download-btn { background-color: #d9534f; color: white; }")
            .append(".download-btn:hover { background-color: #c9302c; }")
            .append("</style>");

        html.append("<div id='errorLevelWarnings'>");

        if (!businessErrors.isEmpty()) {
            html.append("<p><strong>⛔ Erreurs critiques détectées :</strong></p>")
                .append("<p>Ces erreurs sont <strong>importantes</strong> et peuvent entraîner des incohérences dans les données.</p>")
                .append("<p>Veuillez les corriger avant de téléverser à nouveau le fichier ou contactez votre interlocuteur si besoin.</p>")
                .append("<p> <strong>Si vous êtes certain(e) que ces erreurs peuvent être ignorées, Vous pouvez fermer ce message et poursuivre le téléversement.</strong></p>")
                .append("<ul>");
            for (String error : businessErrors) {
                html.append("<li>").append(escapeHtml(error)).append("</li>");
            }
            html.append("</ul><hr/>");
        }

        if (!lowErrors.isEmpty()) {
            html.append("<p><strong>⚠️ Avertissements mineures détectées :</strong></p>")
                .append("<p>Ces erreurs sont <strong>mineures</strong> et ne compromettent pas les données, mais il est préférable de les corriger maintenant ou lors du prochain envoi.</p>")
                .append("<p>Si vous avez un doute, contactez votre interlocuteur.</p>")
                .append("<p> <strong>Si vous êtes certain(e) que ces erreurs peuvent être ignorées, Vous pouvez fermer ce message et poursuivre le téléversement.</strong></p>")
                .append("<ul>");
            for (String error : lowErrors) {
                html.append("<li>").append(escapeHtml(error)).append("</li>");
            }
            html.append("</ul>");
        }

        html.append("</div>");

        // Boutons d'action
        html.append("<div class='action-buttons'>")
            .append("<button class='copy-btn' onclick=\"copyValidationWarnings()\">📋 Copier les détails</button>")
            .append("<button class='download-btn' onclick=\"downloadValidationWarnings()\">📄 Télécharger les erreurs</button>")
            .append("</div>");

        // Scripts JS
        html.append("<script>")
            .append("function copyValidationWarnings() {")
            .append("var warningsDiv = document.getElementById('errorLevelWarnings');")
            .append("if (warningsDiv) {")
            .append("var range = document.createRange();")
            .append("range.selectNodeContents(warningsDiv);")
            .append("var selection = window.getSelection();")
            .append("selection.removeAllRanges();")
            .append("selection.addRange(range);")
            .append("try { document.execCommand('copy'); alert('✅ Détails copiés dans le presse-papier !'); }")
            .append("catch (err) { alert('❌ Échec de la copie.'); }")
            .append("selection.removeAllRanges();")
            .append("}")
            .append("}")
            .append("function downloadValidationWarnings() {")
            .append("var warningsDiv = document.getElementById('errorLevelWarnings');")
            .append("if (warningsDiv) {")
            .append("var text = warningsDiv.innerText || warningsDiv.textContent;")
            .append("var blob = new Blob([text], { type: 'text/plain;charset=utf-8' });")
            .append("var link = document.createElement('a');")
            .append("link.href = URL.createObjectURL(blob);")
            .append("link.download = '").append(checkName).append("_Erreurs_Logiques.txt';")
            .append("document.body.appendChild(link);")
            .append("link.click();")
            .append("document.body.removeChild(link);")
            .append("}")
            .append("}")
            .append("</script>");

        html.append("</html>");

        FacesMessage.Severity severity = !businessErrors.isEmpty() ? FacesMessage.SEVERITY_FATAL : FacesMessage.SEVERITY_WARN;

        return new FacesMessage(
            severity,
            !businessErrors.isEmpty() ? "⛔ Erreurs critiques détectées" : "⚠️ Avertissements mineurs détectés",
            html.toString()
        );
    }

    
    public static String buildEmailBodyForErrors(List<String> businessErrors, List<String> lowErrors, String checkName) {
        StringBuilder html = new StringBuilder();
        
        html.append("<html><body>");
        html.append("<h3>📄 Rapport d'analyse XML : ").append(checkName).append("</h3>");

        if (!businessErrors.isEmpty()) {
            html.append("<h4 style='color:red;'>⛔ Erreurs critiques détectées :</h4>");
            html.append("<p>Ces erreurs <strong>doivent être corrigées</strong> avant d'envoyer le fichier.</p>");
            html.append("<ul>");
            for (String error : businessErrors) {
                html.append("<li>").append(escapeHtml(error)).append("</li>");
            }
            html.append("</ul><hr/>");
        }

        if (!lowErrors.isEmpty()) {
            html.append("<h4 style='color:orange;'>⚠️ Avertissements mineures détectées :</h4>");
            html.append("<p>Ces erreurs sont mineures, mais il est recommandé de les corriger si possible.</p>");
            html.append("<ul>");
            for (String error : lowErrors) {
                html.append("<li>").append(escapeHtml(error)).append("</li>");
            }
            html.append("</ul>");
        }

        html.append("<p>Merci de vérifier le fichier ou de contacter votre interlocuteur.</p>");
        html.append("</body></html>");
        
        return html.toString();
    }

    
    
    
    public static String buildUploadNotificationBody(Files fuzzyFileSelected, Declaration dec) {

        // ✅ Guard — ne jamais planter si dec ou fuzzyFileSelected est null
        if (dec == null || fuzzyFileSelected == null) {
            return "<p>Notification de téléversement — données incomplètes.</p>";
        }

        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        DecimalFormat numberFormatter = new DecimalFormat("#,##0.00");
       // removed 05/06/26  ObjectMapper objectMapper = new ObjectMapper();

        // ✅ date — guard null
        String dateDecl = "";
        try {
            if (dec.getDateDeclaration() != null) {
                dateDecl = dec.getDateDeclaration().format(dateFormatter);
            }
        } catch (Exception e) {
            dateDecl = "";
        }

        // ✅ totalContreValeur — guard null
        String totalFormatted = "";
        try {
            if (dec.getTotalContreValeur() != null) {
                totalFormatted = numberFormatter.format(dec.getTotalContreValeur());
            }
        } catch (Exception e) {
            totalFormatted = "N/A";
        }

        // ✅ table montants — guard null + exception isolée
        StringBuilder montantRows = new StringBuilder();
        try {
            if (dec.getMontantByMonnaie() != null && !dec.getMontantByMonnaie().isEmpty()) {
                Map<String, BigDecimal> montantMap = objectMapper.readValue(
                    dec.getMontantByMonnaie(),
                    new TypeReference<LinkedHashMap<String, BigDecimal>>() {}
                );
                for (Map.Entry<String, BigDecimal> entry : montantMap.entrySet()) {
                    montantRows
                        .append("<tr style='border-bottom:0.5px solid #f0f0f0;'>")
                        .append("<td style='padding:9px 12px;'>")
                        .append(entry.getKey() != null ? entry.getKey() : "")
                        .append("</td>")
                        .append("<td style='padding:9px 12px;text-align:right;font-weight:bold;'>")
                        .append(entry.getValue() != null ? numberFormatter.format(entry.getValue()) : "0,00")
                        .append("</td>")
                        .append("</tr>");
                }
            }
        } catch (Exception e) {
            montantRows.append(
                "<tr><td colspan='2' style='padding:9px 12px;color:#A32D2D;'>"
                + "Erreur lecture montants</td></tr>"
            );
        }

        // ✅ filename guard
        String filename = fuzzyFileSelected.getFilesname() != null
            ? fuzzyFileSelected.getFilesname() : "N/A";

        // removed 05/06/26 return "<div style='font-family: Georgia, Palatino, 'Times New Roman', serif ;max-width:700px;margin:0 auto;'>"   // was Arial,sans-serif; or use 'Playfair Display',Georgia,serif,
        return "<div style='font-family: Georgia, Palatino, \"Times New Roman\", serif; max-width:700px; margin:0 auto;'>"
            // Header
            // removed 05/06/26 + "<div style='background:#042C53;padding:20px 24px;border-radius:8px 8px 0 0;"
            + "<div style='background:#F3EFE5;border-bottom:1px solid #e0e0e0;padding:20px 24px;border-radius:8px 8px 0 0;"  // used F3EFE5 and can be: #F7F2E8
            + "display:flex;align-items:center;gap:12px;'>"
            + "<img src='cid:BA' alt='BA' style='height:36px;width:auto;'/>"
            // removed 05/06/26 + "<span style='color:#E6F1FB;font-weight:bold;font-size:15px;'>"
            + "<span style='color:#123663; font-size:15px;'>"  // font-weight:bold; is also removed 05/06/26 
            + "Portail Banque d'Alg&eacute;rie &mdash; Notification de t&eacute;l&eacute;versement</span>"
            + "</div>"

            // Body
            + "<div style='padding:24px;border:1px solid #e0e0e0;border-top:none;"
            + "border-radius:0 0 8px 8px;background:#ffffff;'>"

            // Bandeau vert
            + "<div style='border-left:3px solid #1D9E75;padding:10px 16px;background:#E1F5EE;"
            + "border-radius:0 6px 6px 0;margin-bottom:20px;'>"
            + "<p style='margin:0;font-weight:bold;color:#085041;'>Fichier t&eacute;l&eacute;vers&eacute; avec succ&egrave;s</p>"
            + "<p style='margin:4px 0 0;font-size:12px;color:#0F6E56;'>" + filename + "</p>"
            + "</div>"

            + "<p style='margin:0 0 16px;font-size:13px;color:#666;'>"
            + "L'exploitation donnera lieu &eacute;ventuellement &agrave; une demande "
            + "de compl&eacute;ment ou de modification.</p>"

            // Section détails
            + "<p style='margin:0 0 8px;font-size:12px;font-weight:bold;color:#888;"
            + "text-transform:uppercase;letter-spacing:0.05em;'>D&eacute;tails de la d&eacute;claration</p>"
            + "<table style='width:100%;border-collapse:collapse;font-size:13px;margin-bottom:20px;'>"
            + buildRow("Identifiant d&eacute;claration", dec.getId() != null ? String.valueOf(dec.getId()) : "N/A")
            + buildRow("Date d&eacute;claration", dateDecl)
            + buildRow("Fichier original", dec.getFilename() != null ? dec.getFilename() : "N/A")
            + buildRow("Nombre de b&eacute;n&eacute;ficiaires", String.valueOf(dec.getNbrBeneficiaire()))
            + buildRowStyled("Total contre valeur",
                "<span style='color:#085041;font-weight:bold;'>" + totalFormatted + "</span>")
            + buildRow("Utilisateur", dec.getUsername() != null ? dec.getUsername() : "N/A")
            + buildRow("Banque", dec.getCodeBank() != null ? dec.getCodeBank() : "N/A")
            + "</table>"

            // Section montants
            + "<p style='margin:0 0 8px;font-size:12px;font-weight:bold;color:#888;"
            + "text-transform:uppercase;letter-spacing:0.05em;'>Montants par monnaie</p>"
            + "<table style='width:100%;border-collapse:collapse;font-size:13px;margin-bottom:20px;'>"
            + "<tr style='background:#f7f7f7;'>"
            + "<th style='padding:9px 12px;text-align:left;font-weight:500;color:#555;"
            + "border-bottom:1px solid #e0e0e0;'>Monnaie</th>"
            + "<th style='padding:9px 12px;text-align:right;font-weight:500;color:#555;"
            + "border-bottom:1px solid #e0e0e0;'>Montant</th>"
            + "</tr>"
            + montantRows.toString()
            + "</table>"

            // Footer
            + "<p style='margin:0;font-size:11px;color:#aaa;border-top:1px solid #f0f0f0;"
            + "padding-top:16px;'>Message g&eacute;n&eacute;r&eacute; automatiquement "
            + "&mdash; ne pas r&eacute;pondre.</p>"
            + "</div></div>";
    }
    
    
    private static String buildRow(String label, String value) {
        return "<tr style='border-bottom:0.5px solid #f0f0f0;'>"
            + "<td style='padding:9px 0;color:#888;width:45%;'>" + label + "</td>"
            + "<td style='padding:9px 0;font-weight:bold;'>" + (value != null ? value : "") + "</td>"
            + "</tr>";
    }

    private static String buildRowStyled(String label, String valueHtml) {
        return "<tr style='border-bottom:0.5px solid #f0f0f0;'>"
            + "<td style='padding:9px 0;color:#888;width:45%;'>" + label + "</td>"
            + "<td style='padding:9px 0;'>" + (valueHtml != null ? valueHtml : "") + "</td>"
            + "</tr>";
    }
    
    public static String buildUploadNotificationBody_old(Files fuzzyFileSelected, Declaration dec) {
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        DecimalFormat numberFormatter = new DecimalFormat("#,##0.00");
        // removed 05/06/26 ObjectMapper objectMapper = new ObjectMapper();

        String dateDecl = (dec.getDateDeclaration() != null) 
                ? dec.getDateDeclaration().format(dateFormatter) 
                : "";

        // Parse MontantByMonnaie JSON
        StringBuilder montantTable = new StringBuilder();
        montantTable.append("<table style='border-collapse:collapse; width:100%; font-family:Arial, sans-serif; font-size:14px;'>")
                    .append("<tr style='background-color:#f9f9f9;'>")
                    .append("<th style='border:1px solid #ccc; padding:6px;'>Monnaie</th>")
                    .append("<th style='border:1px solid #ccc; padding:6px;'>Montant</th>")
                    .append("</tr>");
        try {
            if (dec.getMontantByMonnaie() != null && !dec.getMontantByMonnaie().isEmpty()) {
                Map<String, BigDecimal> montantMap = objectMapper.readValue(
                    dec.getMontantByMonnaie(),
                    new TypeReference<LinkedHashMap<String, BigDecimal>>() {}
                );
                for (Map.Entry<String, BigDecimal> entry : montantMap.entrySet()) {
                    montantTable.append("<tr>")
                        .append("<td style='border:1px solid #ccc; padding:6px;'>").append(entry.getKey()).append("</td>")
                        .append("<td style='border:1px solid #ccc; padding:6px; text-align:right;'>")
                        .append(numberFormatter.format(entry.getValue()))
                        .append("</td>")
                        .append("</tr>");
                }
            }
        } catch (Exception e) {
            montantTable.append("<tr><td colspan='2'>Erreur lecture montant</td></tr>");
        }
        montantTable.append("</table>");

        return "<img src='cid:BA' alt='Banque of Algeria'/>" +
        "<h2>Le fichier : " + fuzzyFileSelected.getFilesname() + " a été téléversé avec succès.</h2>" +
        "<p>L'exploitation donnera lieu éventuellement à une demande de complément ou de modification.</p>" +

        "<h3>Détails de la déclaration</h3>" +
        "<table style='border-collapse:collapse; width:100%; font-family:Arial, sans-serif; font-size:14px;'>"
        + buildRow("ID", String.valueOf(dec.getId()))
        + buildRow("Date Déclaration", dateDecl)
        + buildRow("Fichier Original", dec.getFilename())
        + buildRow("Nombre de Bénéficiaires", String.valueOf(dec.getNbrBeneficiaire()))
        + buildRowStyled("Total Contre Valeur", 
                         "<span style='color:green; font-weight:bold;'>" + 
                         numberFormatter.format(dec.getTotalContreValeur()) + "</span>")
        + buildRow("Utilisateur", dec.getUsername())
        + buildRow("Banque", dec.getCodeBank())
        + "</table>" +

        "<h4>Montants par monnaie</h4>" +
        montantTable.toString();
}

	private static String buildRow_old(String label, String value) {
	    return "<tr>" +
	            "<td style='border:1px solid #ccc; padding:6px; font-weight:bold;'>" + label + "</td>" +
	            "<td style='border:1px solid #ccc; padding:6px;'>" + (value != null ? value : "") + "</td>" +
	           "</tr>";
	}
	
	private static String buildRowStyled_old(String label, String valueHtml) {
	    return "<tr>" +
	            "<td style='border:1px solid #ccc; padding:6px; font-weight:bold;'>" + label + "</td>" +
	            "<td style='border:1px solid #ccc; padding:6px;'>" + (valueHtml != null ? valueHtml : "") + "</td>" +
	           "</tr>";
	}
	
	public static String buildTransactionUploadNotificationBody(Files uploadedFile, TransactionDeclaration dec) {

	    DateTimeFormatter dfDate = DateTimeFormatter.ofPattern("dd/MM/yyyy");
	    DateTimeFormatter dfDateTime = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
	    DecimalFormat moneyFormat = new DecimalFormat("#,##0.00");
		/*
		 * String dateArrete = ""; if (dec.getEntete() != null &&
		 * dec.getEntete().getDateArrete() != null) { dateArrete =
		 * dfDate.format(dec.getEntete().getDateArrete()); }
		 */
	    String dateDeclaration = dec.getDateDeclaration() != null ? dfDate.format(dec.getDateDeclaration()) : "";
	    String dateArrete = dec.getEntete().getDateArrete() != null ? dfDate.format(dec.getEntete().getDateArrete()) : "";
	    String dateUpload = dec.getDateTimeUpDeclaration() != null ? dfDateTime.format(dec.getDateTimeUpDeclaration()) : "";

	    // Montants par monnaie
	    String montantByMonnaieHtml = buildMontantByMonnaieTable(dec.getMontantByMonnaie());

	    return "<img src='cid:BA' alt='Bank of Algeria'/>" +

	           "<h2>Le fichier : <b>" + uploadedFile.getFilesname() + "</b> a été téléversé avec succès.</h2>" +
	           "<p>Les informations ci-dessous résument les données de la déclaration.</p>" +

	           "<h3>Détails de la déclaration</h3>" +
	           "<table style='border-collapse:collapse; width:100%; font-family:Arial; font-size:14px;'>"

	           + buildRow("ID", dec.getId())
	           + buildRow("Code Banque", dec.getCodeBank())
	          // + buildRow("Code Déclaration", dec.getCodeDeclaration())
	           + buildRow("Date Déclaration", dateDeclaration)
	           + buildRow("Date Arrêté", dateArrete)
	           + buildRow("Date Téléversement", dateUpload)
	           + buildRow("Etablissement Déclarant", dec.getCodeBank())//getEtablissementDeclarant())
	          // + buildRow("Monnaie", dec.//getMonnaie())
	           + buildRow("Nombre de Transactions", dec.getNbrTransaction())
	           + buildRow("Valeur Totale", moneyFormat.format(dec.getTotalValeur()))
	           + buildRow("Nom Fichier Original", dec.getFilename())
	         //  + buildRow("Nom Fichier Généré", dec.getNewFilename())
	         //  + buildRow("Hash", dec.getHashCode())
	           + buildRow("Utilisateur", dec.getUsername())
	           + buildRow("Statut Import", dec.getStatutImport())

	           + "</table>" +

	           "<h3>Montants par Monnaie</h3>" +
	           montantByMonnaieHtml;
	}
	
	private static String buildRow(String label, Object val) {
	    return "<tr>"
	         + "<td style='border:1px solid #ccc; padding:6px; background:#f7f7f7; width:30%;'><b>"
	         + label
	         + "</b></td>"
	         + "<td style='border:1px solid #ccc; padding:6px;'>"
	         + (val != null ? val.toString() : "-")
	         + "</td></tr>";
	}
	
	private static String buildMontantByMonnaieTable(String json) {
	    if (json == null || json.isEmpty()) {
	        return "<p>Aucun montant disponible.</p>";
	    }

	    StringBuilder html = new StringBuilder();
	    DecimalFormat moneyFmt = new DecimalFormat("#,##0.00");
	    // removed 05/26/26 ObjectMapper mapper = new ObjectMapper();

	    html.append("<table style='border-collapse:collapse; width:100%; font-family:Arial; font-size:14px;'>")
	        .append("<tr style='background:#f0f0f0;'>")
	        .append("<th style='border:1px solid #ccc; padding:6px;'>Monnaie</th>")
	        .append("<th style='border:1px solid #ccc; padding:6px;'>Montant</th>")
	        .append("</tr>");

	    try {
	        Map<String, BigDecimal> montantMap =
	        		objectMapper.readValue(json, new TypeReference<Map<String, BigDecimal>>() {});

	       
                for (Map.Entry<String, BigDecimal> entry : montantMap.entrySet()) {
                    html.append("<tr>")
                        .append("<td style='border:1px solid #ccc; padding:6px;'>").append(entry.getKey()).append("</td>")
                        .append("<td style='border:1px solid #ccc; padding:6px; text-align:right;'>")
                        .append(moneyFmt.format(entry.getValue()))
                        .append("</td>")
                        .append("</tr>");
                }
	    } catch (Exception e) {
	        html.append("<tr><td colspan='2'>Erreur lors de la lecture des montants</td></tr>");
	    }

	    html.append("</table>");
	    return html.toString();
	}






}

