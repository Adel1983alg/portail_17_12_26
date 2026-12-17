package dz.ba.portail.service;

import java.awt.Color;
import java.io.FileOutputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import dz.ba.portail.dto.RemboursementResult;
import dz.ba.portail.model.BeneficiaireRembourse;
import dz.ba.portail.model.Files;
import dz.ba.portail.model.RemboursementBenefPartial;
import dz.ba.portail.repo.BeneficiaireRembourseRepository;
import dz.ba.portail.repo.RemboursementBenefPartialRepository;

@Service
public class RemboursementPDFService {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(RemboursementPDFService.class);

    @Autowired private BeneficiaireRembourseRepository     beneficiaireRembourseRepository;
    @Autowired private RemboursementBenefPartialRepository remboursementBenefPartialRepository;
    @Autowired private MailService                         mailService;

    // ── Couleurs iText2 (java.awt.Color) ────────────────────────────────────
    private static final Color C_HEADER      = new Color(44,  62,  80);
    private static final Color C_CONFIRME    = new Color(39,  174, 96);
    private static final Color C_NON_TROUVE  = new Color(192, 57,  43);
    private static final Color C_PARTIEL     = new Color(211, 130, 19);
    private static final Color C_DOUBLON     = new Color(142, 68,  173);
    private static final Color C_SUSPECT     = new Color(231, 76,  60);
    private static final Color C_ROW_EVEN    = new Color(245, 247, 249);
    private static final Color C_WHITE       = Color.WHITE;

    // ── Fonts iText2 ─────────────────────────────────────────────────────────
    // Font(int family, float size, int style, Color color)
    private static Font fTitle() {
        return new Font(Font.HELVETICA, 13, Font.BOLD,   C_WHITE);
    }
    private static Font fSection() {
        return new Font(Font.HELVETICA, 10, Font.BOLD,   C_WHITE);
    }
    private static Font fColHdr() {
        return new Font(Font.HELVETICA,  7, Font.BOLD,   C_WHITE);
    }
    private static Font fCell() {
        return new Font(Font.HELVETICA,  7, Font.NORMAL, Color.BLACK);
    }
    private static Font fInfoL() {
        return new Font(Font.HELVETICA,  8, Font.BOLD,   Color.DARK_GRAY);
    }
    private static Font fInfoV() {
        return new Font(Font.HELVETICA,  9, Font.NORMAL, Color.BLACK);
    }
    private static Font fItalic() {
        return new Font(Font.HELVETICA,  8, Font.ITALIC, Color.GRAY);
    }
    private static Font fScoreFort() {
        return new Font(Font.HELVETICA,  7, Font.BOLD, C_PARTIEL);
    }
    private static Font fScoreMoyen() {
        return new Font(Font.HELVETICA,  7, Font.BOLD, C_NON_TROUVE);
    }
    private static Font fSuspect() {
        return new Font(Font.HELVETICA,  7, Font.BOLD, C_SUSPECT);
    }

    // ─────────────────────────────────────────────────────────────────────────
    /**
     * Point d'entrée : génère le PDF puis envoie l'email (@Async via mailService).
     * Synchrone côté PDF (< 3s pour 500 bénéficiaires).
     */
    public String generateAndSend(RemboursementResult result, String destPath,String xmlFileName,String mail, String email_address, String email_address_to_1,Files fuzzyFileSelected,	String currentUser, String emailUser,String org_abreviation) {
        String pdfName = null;
        try {
            pdfName = generatePdf(result, destPath, xmlFileName);
        } catch (Exception e) {
            LOGGER.error("RALC PDF exception: {}", e.getMessage(), e);
        }
        try {
            sendEmail(result, pdfName != null ? destPath + pdfName : null,  mail,  email_address,  email_address_to_1, fuzzyFileSelected,	 currentUser,  emailUser, org_abreviation);
        } catch (Exception e) {
            LOGGER.error("RALC email exception: {}", e.getMessage(), e);
        }
        return pdfName;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // PDF
    // ─────────────────────────────────────────────────────────────────────────
    private String generatePdf(RemboursementResult result, String destPath,String xmlFileName) throws Exception {

        Long numUpload = result.getNumUpload();

        // Recharge depuis DB pour liste consolidée et triée
        List<BeneficiaireRembourse> confirmes =
                beneficiaireRembourseRepository.findByNumUpload(numUpload)
                        .stream()
                        .filter(r -> "CONFIRME".equals(r.getStatusRemboursement()))
                        .sorted(Comparator.comparing(BeneficiaireRembourse::getNomBeneficiaire,
                                Comparator.nullsLast(Comparator.naturalOrder())))
                        .collect(Collectors.toList());

        List<RemboursementBenefPartial> allPartials =
                remboursementBenefPartialRepository.findByNumUpload(numUpload);

        List<RemboursementBenefPartial> partiels = allPartials.stream()
                .filter(r -> "PARTIEL".equals(r.getStatusRemboursement()))
                .collect(Collectors.toList());
        List<RemboursementBenefPartial> nonTrouves = allPartials.stream()
                .filter(r -> "NON_TROUVE".equals(r.getStatusRemboursement()))
                .collect(Collectors.toList());
        List<RemboursementBenefPartial> doublons = allPartials.stream()
                .filter(r -> "DOUBLON".equals(r.getStatusRemboursement()))
                .collect(Collectors.toList());
        List<RemboursementBenefPartial> suspects = allPartials.stream()
                .filter(r -> r.getSuspicionFlag() != null)
                .collect(Collectors.toList());

        String annee   = confirmes.isEmpty()
                ? (allPartials.isEmpty() ? "" : nvl(allPartials.get(0).getAnneeAllocation()))
                : nvl(confirmes.get(0).getAnneeAllocation());

        //String pdfName = "REMB_ALC_" + result.getCodeOrg()+ "_" + numUpload + "_" + LocalDate.now() + ".pdf";
        String baseName = xmlFileName;

        if (baseName.toLowerCase().endsWith(".xml")) {
            baseName = baseName.substring(0, baseName.length() - 4);
        }

        String pdfName = baseName + "_DEC.pdf";
        String fullPath = destPath + pdfName;

        // ── iText2 : Document A4 paysage ─────────────────────────────────────
        Document doc = new Document(PageSize.A4.rotate(), 20, 20, 28, 28);
        PdfWriter.getInstance(doc, new FileOutputStream(fullPath));
        doc.open();

        // ── En-tête ──────────────────────────────────────────────────────────
        addHeader(doc, result.getCodeOrg(), numUpload, annee, result.getTotalXml(),
                confirmes.size(), nonTrouves.size(), partiels.size(),
                doublons.size(), suspects.size());

        // ── SECTION 1 : Confirmés ─────────────────────────────────────────────
        addSectionTitle(doc,
                "  BENEFICIAIRES REMBOURSES CONFIRMES  (" + confirmes.size() + ")",
                C_CONFIRME);
        if (confirmes.isEmpty()) {
            doc.add(new Paragraph("   Aucun remboursement confirmé.", fItalic()));
        } else {
            addConfirmesTable(doc, confirmes);
        }

        // ── SECTION 2 : Non trouvés ───────────────────────────────────────────
        doc.add(new Paragraph(" "));
        addSectionTitle(doc,
                "  BENEFICIAIRES NON TROUVES  (" + nonTrouves.size() + ")",
                C_NON_TROUVE);
        if (nonTrouves.isEmpty()) {
            doc.add(new Paragraph("   Aucun bénéficiaire non trouvé.", fItalic()));
        } else {
            addPartialTable(doc, nonTrouves, C_NON_TROUVE);
        }

        // ── SECTION 3 : Partiels ──────────────────────────────────────────────
        if (!partiels.isEmpty()) {
            doc.add(new Paragraph(" "));
            addSectionTitle(doc,
                    "  CORRESPONDANCES PARTIELLES - NON REMBOURSES  (" + partiels.size() + ")",
                    C_PARTIEL);
            addPartialTable(doc, partiels, C_PARTIEL);
        }

        // ── SECTION 4 : Suspects (PASSPORT_MISMATCH etc.) ────────────────────
        if (!suspects.isEmpty()) {
            doc.add(new Paragraph(" "));
            addSectionTitle(doc,
                    "  ALERTES FRAUDE / ANOMALIES  (" + suspects.size() + ")",
                    C_SUSPECT);
            addSuspectTable(doc, suspects);
        }

        // ── SECTION 5 : Doublons ──────────────────────────────────────────────
        if (!doublons.isEmpty()) {
            doc.add(new Paragraph(" "));
            addSectionTitle(doc,
                    "  DOUBLONS DETECTES  (" + doublons.size() + ")",
                    C_DOUBLON);
            addPartialTable(doc, doublons, C_DOUBLON);
        }

        doc.close();
        LOGGER.info("RALC PDF généré: {}", fullPath);
        return pdfName;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Blocs PDF internes
    // ─────────────────────────────────────────────────────────────────────────

    private void addHeader(Document doc, String codeOrg, Long numUpload,
            String annee, int total, int conf, int nt, int part, int dbl, int susp)
            throws DocumentException {

        // Bandeau titre
        PdfPTable tTitre = new PdfPTable(1);
        tTitre.setWidthPercentage(100);
        PdfPCell cTitre = new PdfPCell(
                new Phrase("RAPPORT DE REMBOURSEMENT DES ALLOCATIONS TOURISTIQUES", fTitle()));
        cTitre.setBackgroundColor(C_HEADER);
        cTitre.setHorizontalAlignment(Element.ALIGN_CENTER);
        cTitre.setPadding(10);
        cTitre.setBorderColor(C_HEADER);
        tTitre.addCell(cTitre);
        doc.add(tTitre);
        doc.add(new Paragraph(" "));

        // Infos
        PdfPTable tInfo = new PdfPTable(4);
        tInfo.setWidthPercentage(70);
        tInfo.setHorizontalAlignment(Element.ALIGN_LEFT);
        addInfoCell(tInfo, "Banque",       codeOrg != null ? codeOrg : "—");
        addInfoCell(tInfo, "Date",         LocalDate.now().toString());
        addInfoCell(tInfo, "Réf. Upload",  String.valueOf(numUpload));
        addInfoCell(tInfo, "Année ALC",    annee.isEmpty() ? "—" : annee);
        doc.add(tInfo);
        doc.add(new Paragraph(" "));

        // Stats (6 cases)
        PdfPTable tStats = new PdfPTable(6);
        tStats.setWidthPercentage(100);
        addStatCell(tStats, "Total traité",       String.valueOf(total), C_HEADER);
        addStatCell(tStats, "Confirmés",           String.valueOf(conf),  C_CONFIRME);
        addStatCell(tStats, "Non trouvés",         String.valueOf(nt),    C_NON_TROUVE);
        addStatCell(tStats, "Partiels",            String.valueOf(part),  C_PARTIEL);
        addStatCell(tStats, "Alertes fraude",      String.valueOf(susp),  C_SUSPECT);
        addStatCell(tStats, "Doublons",            String.valueOf(dbl),   C_DOUBLON);
        doc.add(tStats);
        doc.add(new Paragraph(" "));
    }

    private void addSectionTitle(Document doc, String title, Color color)
            throws DocumentException {
        PdfPTable t = new PdfPTable(1);
        t.setWidthPercentage(100);
        t.setSpacingBefore(6);
        PdfPCell c = new PdfPCell(new Phrase(title, fSection()));
        c.setBackgroundColor(color);
        c.setPadding(6);
        c.setBorderColor(color);
        t.addCell(c);
        doc.add(t);
    }

    /** Table pour les CONFIRMES (depuis BENEFICIAIRE_REMBOURSE) */
    private void addConfirmesTable(Document doc, List<BeneficiaireRembourse> list)
            throws DocumentException {

        String[] hdrs = {"NIN", "N° Passport", "Nom", "Prénom",
                "Dt. Naissance", "Dt. Octroi", "Agence",
                "Montant", "Monnaie", "Clé match"};
        float[] widths = {11, 9, 10, 10, 8, 8, 7, 8, 6, 6};

        PdfPTable t = buildTable(widths);
        for (String h : hdrs) addHdrCell(t, h, C_CONFIRME);

        boolean even = false;
        for (BeneficiaireRembourse r : list) {
            Color bg = even ? C_ROW_EVEN : C_WHITE; even = !even;
            addCell(t, r.getNinBeneficiaire(),                       bg);
            addCell(t, r.getNumeroPassport(),                        bg);
            addCell(t, r.getNomBeneficiaire(),                       bg);
            addCell(t, r.getPrenomBeneficiaire(),                    bg);
            addCell(t, fmtDate(r.getDateNaissanceBeneficiaire()),    bg);
            addCell(t, fmtDate(r.getDateOctroiChange()),             bg);
            addCell(t, r.getCodeAgenceUse(),                         bg);
            addCell(t, fmtNum(r.getMontant()),                       bg);
            addCell(t, r.getMonnaie(),                               bg);
            addCell(t, r.getLookupKey(),                             bg);
        }
        doc.add(t);
    }

    /** Table pour NON_TROUVE, PARTIEL, DOUBLON (depuis REMBOURSEMENT_BENEF_PARTIAL) */
    private void addPartialTable(Document doc, List<RemboursementBenefPartial> list,
            Color headerColor) throws DocumentException {

        String[] hdrs = {
            "NIN (XML)", "Passport (XML)", "Nom (XML)", "Prénom (XML)",
            "Dt.Naiss (XML)", "Dt.Octroi (XML)",
            "NIN (DB)", "Nom (DB)", "Passport (DB)",
            "Dt.Naiss (DB)", "Dt.Octroi (DB)",
            "Score", "Champs diff."
        };
        float[] widths = {8, 7, 8, 8, 7, 7,   7, 8, 7, 7, 7,   5, 14};

        PdfPTable t = buildTable(widths);
        for (String h : hdrs) addHdrCell(t, h, headerColor);

        boolean even = false;
        for (RemboursementBenefPartial r : list) {
            Color bg = even ? C_ROW_EVEN : C_WHITE; even = !even;
            // XML
            addCell(t, r.getNinBeneficiaire(),                    bg);
            addCell(t, r.getNumeroPassport(),                     bg);
            addCell(t, r.getNomBeneficiaire(),                    bg);
            addCell(t, r.getPrenomBeneficiaire(),                 bg);
            addCell(t, fmtDate(r.getDateNaissanceBeneficiaire()), bg);
            addCell(t, fmtDate(r.getDateOctroiChange()),          bg);
            // DB candidat
            addCell(t, r.getDbNin(),                              bg);
            addCell(t, r.getDbNom(),                              bg);
            addCell(t, r.getDbPassport(),                         bg);
            addCell(t, fmtDate(r.getDbDateNaissance()),           bg);
            addCell(t, fmtDate(r.getDbDateOctroi()),              bg);
            // Score
            int score = r.getMatchScore() != null ? r.getMatchScore() : 0;
            Font fScore = score >= 67 ? fScoreFort() : fScoreMoyen();
            PdfPCell cScore = new PdfPCell(
                    new Phrase(score + "% " + nvl(r.getMatchLevel()), fScore));
            cScore.setBackgroundColor(bg);
            cScore.setPadding(3);
            t.addCell(cScore);
            // Champs différents
            addCell(t, r.getUnmatchedFields(), bg);
        }
        doc.add(t);
    }

    /** Table dédiée aux alertes fraude avec mise en évidence du flag */
    private void addSuspectTable(Document doc, List<RemboursementBenefPartial> list)
            throws DocumentException {

        String[] hdrs = {
            "FLAG", "NIN (XML)", "Passport (XML)", "Nom", "Prénom", "Dt.Naiss (XML)",
            "NIN (DB)", "Passport (DB)", "Nom (DB)",
            "Score", "Champs diff."
        };
        float[] widths = {10, 9, 8, 9, 9, 7,   9, 8, 9,   5, 17};

        PdfPTable t = buildTable(widths);
        for (String h : hdrs) addHdrCell(t, h, C_SUSPECT);

        boolean even = false;
        for (RemboursementBenefPartial r : list) {
            Color bg = even ? new Color(255, 245, 245) : C_WHITE; even = !even;
            // Cellule FLAG en rouge gras
            PdfPCell cFlag = new PdfPCell(new Phrase(nvl(r.getSuspicionFlag()), fSuspect()));
            cFlag.setBackgroundColor(bg);
            cFlag.setPadding(3);
            t.addCell(cFlag);

            addCell(t, r.getNinBeneficiaire(),                    bg);
            addCell(t, r.getNumeroPassport(),                     bg);
            addCell(t, r.getNomBeneficiaire(),                    bg);
            addCell(t, r.getPrenomBeneficiaire(),                 bg);
            addCell(t, fmtDate(r.getDateNaissanceBeneficiaire()), bg);
            addCell(t, r.getDbNin(),                              bg);
            addCell(t, r.getDbPassport(),                         bg);
            addCell(t, r.getDbNom(),                              bg);

            int score = r.getMatchScore() != null ? r.getMatchScore() : 0;
            Font fScore = score >= 67 ? fScoreFort() : fScoreMoyen();
            PdfPCell cScore = new PdfPCell(
                    new Phrase(score + "%", fScore));
            cScore.setBackgroundColor(bg);
            cScore.setPadding(3);
            t.addCell(cScore);

            addCell(t, r.getUnmatchedFields(), bg);
        }
        doc.add(t);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // EMAIL
    // ─────────────────────────────────────────────────────────────────────────
    private void sendEmail(RemboursementResult result, String pdfPath,String mail, String email_address, String email_address_to_1,Files fuzzyFileSelected,	String currentUser, String emailUser,String org_abreviation) {
        Long numUpload = result.getNumUpload();

        List<BeneficiaireRembourse> confirmes =
                beneficiaireRembourseRepository.findByNumUpload(numUpload)
                        .stream().filter(r -> "CONFIRME".equals(r.getStatusRemboursement()))
                        .collect(Collectors.toList());
        List<RemboursementBenefPartial> allPartials =
                remboursementBenefPartialRepository.findByNumUpload(numUpload);

        long nbPart   = allPartials.stream().filter(r -> "PARTIEL".equals(r.getStatusRemboursement())).count();
        long nbNT     = allPartials.stream().filter(r -> "NON_TROUVE".equals(r.getStatusRemboursement())).count();
        long nbDbl    = allPartials.stream().filter(r -> "DOUBLON".equals(r.getStatusRemboursement())).count();
        long nbSusp   = allPartials.stream().filter(r -> r.getSuspicionFlag() != null).count();

        StringBuilder html = new StringBuilder(8192);
        html.append("<html><body style='font-family:Arial,sans-serif;font-size:13px'>");
        html.append("<h2 style='color:#2c3e50'>Rapport de Remboursement — Allocations Touristiques</h2>");

        // Infos
        html.append("<table style='border-collapse:collapse;margin-bottom:10px'>");
        emailRow(html, "Banque",      result.getCodeOrg());
        emailRow(html, "Date",        LocalDate.now().toString());
        emailRow(html, "Réf. Upload", String.valueOf(numUpload));
        html.append("</table><hr/>");

        // Stats
        html.append("<table style='border-collapse:collapse;margin:8px 0'>");
        emailStat(html, "Total traité",   result.getTotalXml(),    "#2c3e50");
        emailStat(html, "Confirmés",      confirmes.size(),        "#27ae60");
        emailStat(html, "Non trouvés",    (int) nbNT,              "#c0392b");
        emailStat(html, "Partiels",       (int) nbPart,            "#d3801c");
        emailStat(html, "Alertes fraude", (int) nbSusp,            "#e74c3c");
        emailStat(html, "Doublons",       (int) nbDbl,             "#8e44ad");
        html.append("</table><hr/>");

        // Tableaux HTML
        emailConfirmesTable(html, confirmes);

        emailPartialHtmlTable(html,
                allPartials.stream().filter(r -> "NON_TROUVE".equals(r.getStatusRemboursement()))
                        .collect(Collectors.toList()),
                "Bénéficiaires Non Trouvés", "#c0392b");

        if (nbPart > 0) {
            emailPartialHtmlTable(html,
                    allPartials.stream().filter(r -> "PARTIEL".equals(r.getStatusRemboursement()))
                            .collect(Collectors.toList()),
                    "Correspondances Partielles — Non Remboursés", "#d3801c");
        }
        if (nbSusp > 0) {
            emailSuspectHtmlTable(html,
                    allPartials.stream().filter(r -> r.getSuspicionFlag() != null)
                            .collect(Collectors.toList()));
        }
        if (nbDbl > 0) {
            emailPartialHtmlTable(html,
                    allPartials.stream().filter(r -> "DOUBLON".equals(r.getStatusRemboursement()))
                            .collect(Collectors.toList()),
                    "Doublons Détectés", "#8e44ad");
        }

        html.append("<p style='color:gray;font-size:11px;margin-top:20px'>")
            .append("Document généré automatiquement par le Portail BA.")
            //.append(pdfPath != null ? " Voir PDF en pièce jointe." : "")
            .append(pdfPath != null ? " Le document PDF peut être téléchargé à tout moment depuis l'historique des téléversements du Portail BA." : "")
            .append("</p></body></html>");

        String subject = String.format(
                "Remboursement ALC — %s — %s | Conf:%d NT:%d Part:%d Susp:%d",
                result.getCodeOrg(), LocalDate.now(),
                confirmes.size(), (int) nbNT, (int) nbPart, (int) nbSusp);

        // Appel mailService existant (@Async via mailExecutor)
       // mailService.sendRemboursementReport(result.getCodeOrg(), subject, html.toString(), pdfPath);
        mailService.sendEmailNotificationAsync(mail, email_address, email_address_to_1, fuzzyFileSelected,	currentUser, emailUser, org_abreviation,html.toString(), subject, "n", "uf", null);
    }

    private void emailConfirmesTable(StringBuilder sb, List<BeneficiaireRembourse> list) {
        sb.append("<h3 style='color:#27ae60'>Bénéficiaires Remboursés Confirmés (")
          .append(list.size()).append(")</h3>");
        if (list.isEmpty()) { sb.append("<i>Aucun</i><br/>"); return; }
        sb.append("<table border='1' cellpadding='4' cellspacing='0' "
                + "style='border-collapse:collapse;font-size:11px;width:100%'>");
        sb.append("<tr style='background:#27ae60;color:white'>")
          .append("<th>NIN</th><th>N° Passport</th><th>Nom</th><th>Prénom</th>")
          .append("<th>Dt. Naissance</th><th>Dt. Octroi</th>")
          .append("<th>Agence</th><th>Montant</th><th>Monnaie</th><th>Clé</th></tr>");
        boolean ev = false;
        for (BeneficiaireRembourse r : list) {
            String bg = ev ? "#f0fff4" : "#ffffff"; ev = !ev;
            sb.append("<tr style='background:").append(bg).append("'>")
              .append(td(r.getNinBeneficiaire()))
              .append(td(r.getNumeroPassport()))
              .append(td(r.getNomBeneficiaire()))
              .append(td(r.getPrenomBeneficiaire()))
              .append(td(fmtDate(r.getDateNaissanceBeneficiaire())))
              .append(td(fmtDate(r.getDateOctroiChange())))
              .append(td(r.getCodeAgenceUse()))
              .append(td(fmtNum(r.getMontant())))
              .append(td(r.getMonnaie()))
              .append(td(r.getLookupKey()))
              .append("</tr>");
        }
        sb.append("</table><br/>");
    }

    private void emailPartialHtmlTable(StringBuilder sb,
            List<RemboursementBenefPartial> list, String titre, String color) {
        sb.append("<h3 style='color:").append(color).append("'>")
          .append(titre).append(" (").append(list.size()).append(")</h3>");
        if (list.isEmpty()) { sb.append("<i>Aucun</i><br/>"); return; }
        sb.append("<table border='1' cellpadding='4' cellspacing='0' "
                + "style='border-collapse:collapse;font-size:11px;width:100%'>");
        sb.append("<tr style='background:").append(color).append(";color:white'>")
          .append("<th>NIN XML</th><th>Pass XML</th><th>Nom XML</th><th>Prénom XML</th>")
          .append("<th>Dt.Naiss XML</th>")
          .append("<th>NIN DB</th><th>Nom DB</th><th>Pass DB</th>")
          .append("<th>Score</th><th>Champs diff.</th></tr>");
        boolean ev = false;
        for (RemboursementBenefPartial r : list) {
            String bg = ev ? "#fafafa" : "#ffffff"; ev = !ev;
            int score = r.getMatchScore() != null ? r.getMatchScore() : 0;
            String sc = score >= 67
                    ? "<td style='color:#d3801c;font-weight:bold'>" + score + "%</td>"
                    : "<td style='color:#c0392b;font-weight:bold'>" + score + "%</td>";
            sb.append("<tr style='background:").append(bg).append("'>")
              .append(td(r.getNinBeneficiaire()))
              .append(td(r.getNumeroPassport()))
              .append(td(r.getNomBeneficiaire()))
              .append(td(r.getPrenomBeneficiaire()))
              .append(td(fmtDate(r.getDateNaissanceBeneficiaire())))
              .append(td(r.getDbNin()))
              .append(td(r.getDbNom()))
              .append(td(r.getDbPassport()))
              .append(sc)
              .append(td(r.getUnmatchedFields()))
              .append("</tr>");
        }
        sb.append("</table><br/>");
    }

    private void emailSuspectHtmlTable(StringBuilder sb,
            List<RemboursementBenefPartial> list) {
        sb.append("<h3 style='color:#e74c3c'>ALERTES FRAUDE / ANOMALIES (")
          .append(list.size()).append(")</h3>");
        sb.append("<table border='1' cellpadding='4' cellspacing='0' "
                + "style='border-collapse:collapse;font-size:11px;width:100%'>");
        sb.append("<tr style='background:#e74c3c;color:white'>")
          .append("<th>FLAG</th><th>NIN XML</th><th>Pass XML</th>")
          .append("<th>Nom</th><th>Prénom</th><th>Dt.Naiss</th>")
          .append("<th>NIN DB</th><th>Pass DB</th><th>Nom DB</th>")
          .append("<th>Score</th><th>Champs diff.</th></tr>");
        boolean ev = false;
        for (RemboursementBenefPartial r : list) {
            String bg = ev ? "#fff5f5" : "#ffffff"; ev = !ev;
            int score = r.getMatchScore() != null ? r.getMatchScore() : 0;
            sb.append("<tr style='background:").append(bg).append("'>")
              .append("<td style='color:#e74c3c;font-weight:bold'>")
              .append(nvl(r.getSuspicionFlag())).append("</td>")
              .append(td(r.getNinBeneficiaire()))
              .append(td(r.getNumeroPassport()))
              .append(td(r.getNomBeneficiaire()))
              .append(td(r.getPrenomBeneficiaire()))
              .append(td(fmtDate(r.getDateNaissanceBeneficiaire())))
              .append(td(r.getDbNin()))
              .append(td(r.getDbPassport()))
              .append(td(r.getDbNom()))
              .append("<td style='font-weight:bold'>").append(score).append("%</td>")
              .append(td(r.getUnmatchedFields()))
              .append("</tr>");
        }
        sb.append("</table><br/>");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Helpers iText2
    // ─────────────────────────────────────────────────────────────────────────
    private PdfPTable buildTable(float[] widths) throws DocumentException {
        PdfPTable t = new PdfPTable(widths.length);
        t.setWidthPercentage(100);
        t.setWidths(widths);
        t.setSpacingBefore(4);
        return t;
    }

    private void addHdrCell(PdfPTable t, String label, Color color) {
        PdfPCell c = new PdfPCell(new Phrase(label, fColHdr()));
        c.setBackgroundColor(color);
        c.setHorizontalAlignment(Element.ALIGN_CENTER);
        c.setPadding(4);
        t.addCell(c);
    }

    private void addCell(PdfPTable t, String value, Color bg) {
        PdfPCell c = new PdfPCell(new Phrase(value != null ? value : "", fCell()));
        c.setBackgroundColor(bg);
        c.setPadding(3);
        t.addCell(c);
    }

    private void addInfoCell(PdfPTable t, String label, String value) {
        PdfPCell c = new PdfPCell();
        c.addElement(new Phrase(label + ": ", fInfoL()));
        c.addElement(new Phrase(value, fInfoV()));
        c.setPadding(4);
        c.setBorder(Rectangle.NO_BORDER);
        t.addCell(c);
    }

    private void addStatCell(PdfPTable t, String label, String value, Color color) {
        Font fLbl = new Font(Font.HELVETICA, 8, Font.NORMAL, C_WHITE);
        Font fVal = new Font(Font.HELVETICA, 13, Font.BOLD,   C_WHITE);
        PdfPCell c = new PdfPCell();
        c.addElement(new Phrase(label + "\n", fLbl));
        c.addElement(new Phrase(value, fVal));
        c.setBackgroundColor(color);
        c.setHorizontalAlignment(Element.ALIGN_CENTER);
        c.setPadding(8);
        c.setBorderColor(C_WHITE);
        t.addCell(c);
    }

    // Helpers email
    private void emailRow(StringBuilder sb, String lbl, String val) {
        sb.append("<tr><td style='padding:3px 10px;font-weight:bold'>")
          .append(lbl).append(" :</td><td>").append(nvl(val)).append("</td></tr>");
    }
    private void emailStat(StringBuilder sb, String lbl, int val, String color) {
        sb.append("<tr><td style='padding:4px 12px;color:").append(color)
          .append(";font-weight:bold'>").append(lbl).append("</td>")
          .append("<td style='font-size:15px;font-weight:bold;color:").append(color)
          .append("'>").append(val).append("</td></tr>");
    }
    private String td(String v)           { return "<td>" + nvl(v) + "</td>"; }
    private String nvl(String v)          { return v != null ? v : ""; }
    private String fmtDate(LocalDate d)   { return d != null ? d.toString() : ""; }
    private String fmtNum(BigDecimal b)   { return b != null ? b.toPlainString() : ""; }
}
