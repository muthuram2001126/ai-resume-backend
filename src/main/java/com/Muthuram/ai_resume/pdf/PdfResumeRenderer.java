package com.Muthuram.ai_resume.pdf;


import com.Muthuram.ai_resume.model.*;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.kernel.pdf.canvas.draw.SolidLine;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.Style;
import com.itextpdf.layout.borders.Border;
import com.itextpdf.layout.element.*;
import com.itextpdf.layout.property.HorizontalAlignment;
import com.itextpdf.layout.property.TabAlignment;
import com.itextpdf.layout.property.TextAlignment;
import com.itextpdf.layout.property.UnitValue;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

@Component
public class PdfResumeRenderer {

    // tweakable metrics to resemble your sample
    private static final float MARGIN_LEFT = 36;  // 0.5"
    private static final float MARGIN_RIGHT = 36;
    private static final float MARGIN_TOP = 36;
    private static final float MARGIN_BOTTOM = 36;

    public void render(ResumeContent rc, Path output) throws IOException {
        try (PdfWriter writer = new PdfWriter(output.toString());
             PdfDocument pdf = new PdfDocument(writer);
             Document doc = new Document(pdf, PageSize.LETTER)) {

            doc.setMargins(MARGIN_TOP, MARGIN_RIGHT, MARGIN_BOTTOM, MARGIN_LEFT);

            // Styles
            Style headerName = new Style()
                    .setBold().setFontSize(18).setTextAlignment(TextAlignment.CENTER);
            Style headerInfo = new Style()
                    .setFontSize(9).setTextAlignment(TextAlignment.CENTER);

            Style sectionTitle = new Style()
                    .setBold().setFontSize(12).setTextAlignment(TextAlignment.LEFT);
            SolidLine rule = new SolidLine(1f);

            Style bulletStyle = new Style().setFontSize(10);
            Style normal = new Style().setFontSize(10);

            // ==== Header (centered) ====
            addHeader(doc, rc.getHeader(), headerName, headerInfo);

            // ==== Summary ====
            addSectionTitle(doc, "Summary", sectionTitle, rule);
            doc.add(new Paragraph(rc.getSummary()).addStyle(normal).setMarginTop(2).setMarginBottom(6));

            // ==== Education ====
            addSectionTitle(doc, "Education", sectionTitle, rule);
            for (EducationItem e : safe(rc.getEducation())) {
                Paragraph p = new Paragraph()
                        .add(new Text(bold(e.getInstitution())).setBold())
                        .add(tabFill())
                        .add(new Text(e.getPeriod()).setItalic().setFontSize(9));
                doc.add(p.setMarginBottom(0));

                String line2 = joinNonBlank(e.getDegree(),
                        formatLabelValue(e.getGradeLabel(), e.getGradeValue()),
                        e.getLocation());
                if (!line2.isBlank()) {
                    doc.add(new Paragraph(line2).setFontSize(9).setMarginTop(0).setMarginBottom(6));
                }
            }

            // ==== Technical Skills ====
            addSectionTitle(doc, "Technical Skills", sectionTitle, rule);
            for (SkillBlock s : safe(rc.getSkills())) {
                String text = bold(s.getTitle()) + ": " + String.join(", ", safe(s.getItems()));
                doc.add(new Paragraph(text).setFontSize(10).setMarginBottom(2));
            }
            doc.add(new Paragraph("").setMarginBottom(4));

            // ==== Experience ====
            addSectionTitle(doc, "Experience", sectionTitle, rule);
            for (ExperienceItem ex : safe(rc.getExperience())) {
                Paragraph heading = new Paragraph()
                        .add(new Text(bold(ex.getCompany())).setBold())
                        .add(tabFill())
                        .add(new Text(ex.getPeriod()).setItalic().setFontSize(9));
                doc.add(heading.setMarginBottom(0));
                String roleLoc = joinNonBlank(ex.getRole(), ex.getLocation());
                if (!roleLoc.isBlank()) {
                    doc.add(new Paragraph(roleLoc).setFontSize(9).setItalic().setMarginTop(0));
                }
                com.itextpdf.layout.element.List bl = new com.itextpdf.layout.element.List()
                        .setSymbolIndent(8).setListSymbol("• ").setMarginTop(2).setMarginBottom(6);
                for (String b : safe(ex.getBullets())) {
//                    bl.add(new ListItem().add(new Paragraph(b).addStyle(bulletStyle).setMarginBottom(0)));
                    Paragraph para = new Paragraph(b)
                            .addStyle(bulletStyle)
                            .setMarginBottom(0);
                    ListItem item = new ListItem();
                    item.add(para);   // ✅ add Paragraph, which IS a valid IBlockElement
                    bl.add(item);
                }
                doc.add(bl);
            }

            // ==== Projects ====
            if (rc.getProjects() != null && !rc.getProjects().isEmpty()) {
                addSectionTitle(doc, "Projects", sectionTitle, rule);
                for (ProjectItem pr : rc.getProjects()) {
                    Paragraph heading = new Paragraph()
                            .add(new Text(pr.getName()).setBold());
                    if (pr.getLink() != null && !pr.getLink().isBlank()) {
                        heading.add(new Text("  ").setFontSize(6));
                        heading.add(new Link(pr.getLink(), com.itextpdf.kernel.pdf.action.PdfAction.createURI(pr.getLink()))
                                .setFontSize(9));
                    }
                    doc.add(heading.setMarginBottom(0));
                    com.itextpdf.layout.element.List bl = new com.itextpdf.layout.element.List()
                            .setSymbolIndent(8).setListSymbol("• ").setMarginTop(2).setMarginBottom(6);
                    for (String b : safe(pr.getBullets())) {
//                        bl.add(new ListItem(new Paragraph(b).addStyle(bulletStyle).setMarginBottom(0)));
                        Paragraph para = new Paragraph(b)
                                .addStyle(bulletStyle)
                                .setMarginBottom(0);
                        ListItem item = new ListItem();
                        item.add(para);   // ✅ add Paragraph, which IS a valid IBlockElement
                        bl.add(item);
                    }
                    doc.add(bl);
                }
            }

            // ==== Achievements ====
            if (rc.getAchievements() != null && !rc.getAchievements().isEmpty()) {
                addSectionTitle(doc, "Achievements", sectionTitle, rule);
                com.itextpdf.layout.element.List bl = new com.itextpdf.layout.element.List()
                        .setSymbolIndent(8).setListSymbol("• ").setMarginTop(2).setMarginBottom(6);
                for (String a : rc.getAchievements()) {
//                    bl.add(new ListItem(new Paragraph(a).addStyle(bulletStyle).setMarginBottom(0)));
                    Paragraph para = new Paragraph(a)
                            .addStyle(bulletStyle)
                            .setMarginBottom(0);
                    ListItem item = new ListItem();
                    item.add(para);   // ✅ add Paragraph, which IS a valid IBlockElement
                    bl.add(item);
                }
                doc.add(bl);
            }

            // ==== Certifications ====
            if (rc.getCertifications() != null && !rc.getCertifications().isEmpty()) {
                addSectionTitle(doc, "Certifications", sectionTitle, rule);
                com.itextpdf.layout.element.List bl = new com.itextpdf.layout.element.List()
                        .setSymbolIndent(8).setListSymbol("• ").setMarginTop(2).setMarginBottom(2);
                for (String c : rc.getCertifications()) {
//                    bl.add(new ListItem()
//                            .add(new Paragraph(c).addStyle(bulletStyle).setMarginBottom(0)));
                    Paragraph para = new Paragraph(c)
                            .addStyle(bulletStyle)
                            .setMarginBottom(0);
                    ListItem item = new ListItem();
                    item.add(para);   // ✅ add Paragraph, which IS a valid IBlockElement
                    bl.add(item);
                }
                doc.add(bl);
            }
        }
    }

    // ---------- helpers ----------

    private void addHeader(Document doc, Header h, Style nameStyle, Style infoStyle) {
        if (h == null) return;
        doc.add(new Paragraph(nullSafe(h.getName())).addStyle(nameStyle).setMarginBottom(2));

        // one-line contact row separated by middot •
        String info = joinWithSep(" • ",
                nullSafe(h.getPhone()),
                mailLink(h.getEmail()),
                urlLabel("LinkedIn", h.getLinkedin()),
                urlLabel("GitHub", h.getGithub()),
                urlLabel("Website", h.getWebsite()),
                prefix("Location: ", h.getLocation())
        );
        Paragraph p = new Paragraph(info).addStyle(infoStyle);
        p.setTextAlignment(TextAlignment.CENTER);
        doc.add(p);

        // tiny spacing
        LineSeparator ls = new LineSeparator(new SolidLine(0.5f));
        ls.setWidth(UnitValue.createPercentValue(100)).setHorizontalAlignment(HorizontalAlignment.CENTER)
                .setMarginTop(6).setMarginBottom(8);
        doc.add(ls);
    }

    private void addSectionTitle(Document doc, String title, Style style, SolidLine rule) {
        Paragraph p = new Paragraph(title).addStyle(style).setMarginBottom(2).setMarginTop(8);
        doc.add(p);
        LineSeparator ls = new LineSeparator(rule);
        ls.setWidth(UnitValue.createPercentValue(100)).setMarginBottom(4).setBorder(Border.NO_BORDER)
                .setStrokeColor(ColorConstants.BLACK);
        doc.add(ls);
    }

    private static String bold(String s) { return s == null ? "" : s; }
    private static String nullSafe(String s) { return s == null ? "" : s; }

    private static String joinWithSep(String sep, String... parts) {
        StringBuilder sb = new StringBuilder();
        for (String p : parts) {
            if (p != null && !p.isBlank()) {
                if (!sb.isEmpty()) sb.append(sep);
                sb.append(p);
            }
        }
        return sb.toString();
    }

    private static String joinNonBlank(String... parts) {
        return joinWithSep("  |  ", parts);
    }

    private static String formatLabelValue(String label, String value) {
        if (label == null || label.isBlank() || value == null || value.isBlank()) return "";
        return label + ": " + value;
    }

    private static Tab tabFill() {
        TabStop ts = new TabStop(520, TabAlignment.RIGHT);
        Paragraph dummy = new Paragraph().addTabStops(ts);
        return new Tab();
    }

    private static <T> List<T> safe(List<T> list) { return list == null ? java.util.List.of() : list; }

    private static String prefix(String pfx, String val) {
        return (val == null || val.isBlank()) ? "" : pfx + val;
    }

    private static String mailLink(String email) {
        if (email == null || email.isBlank()) return "";
        return email; // keep plain for ATS; clickable links can confuse some parsers
    }

    private static String urlLabel(String label, String url) {
        if (url == null || url.isBlank()) return "";
        return label + ": " + url;
    }
}
