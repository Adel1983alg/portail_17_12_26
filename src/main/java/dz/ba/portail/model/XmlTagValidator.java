package dz.ba.portail.model;



import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class XmlTagValidator {

    private final Map<String, String> expectedTagsMap;

    // Constructor to initialize the tag mappings
    public XmlTagValidator(Map<String, String> expectedTagsMap) {
        this.expectedTagsMap = expectedTagsMap;
    }

    // Method to validate and fix XML tags
    public XmlTagValidationResult validateAndFixXmlTags(String rawXml) {
        String fixedXml = rawXml;
        List<String> warnings = new ArrayList<>();

        // Iterate over the tag mappings and check for wrong tags
        for (Map.Entry<String, String> entry : expectedTagsMap.entrySet()) {
            String wrongTag = entry.getKey();
            String correctTag = entry.getValue();

            // Patterns for case-insensitive open and close tags
            Pattern openTagPattern = Pattern.compile("<\\s*" + wrongTag + "\\s*>", Pattern.CASE_INSENSITIVE);
            Pattern closeTagPattern = Pattern.compile("<\\s*/\\s*" + wrongTag + "\\s*>", Pattern.CASE_INSENSITIVE);

            Matcher openMatcher = openTagPattern.matcher(fixedXml);
            Matcher closeMatcher = closeTagPattern.matcher(fixedXml);

            // If a wrong tag is found, add a warning
            if (openMatcher.find() || closeMatcher.find()) {
                warnings.add("Tag <" + wrongTag + "> should be <" + correctTag + ">");
            }

            // Replace incorrect tags in XML with the correct tags
            fixedXml = fixedXml.replaceAll("(?i)<\\s*" + wrongTag + "\\s*>", "<" + correctTag + ">");
            fixedXml = fixedXml.replaceAll("(?i)<\\s*/\\s*" + wrongTag + "\\s*>", "</" + correctTag + ">");
        }

        // Return the result containing fixed XML and warnings
        return new XmlTagValidationResult(fixedXml, warnings);
    }

    // Result class to hold the fixed XML and warnings
    public static class XmlTagValidationResult {
        private String fixedXml;
        private List<String> warnings;

        // Constructor to initialize fixed XML and warnings
        public XmlTagValidationResult(String fixedXml, List<String> warnings) {
            this.fixedXml = fixedXml;
            this.warnings = warnings;
        }

        public String getFixedXml() {
            return fixedXml;
        }

        public List<String> getWarnings() {
            return warnings;
        }

        public boolean hasWarnings() {
            return !warnings.isEmpty();
        }

        @Override
        public String toString() {
            return "XmlTagValidationResult{" +
                    "fixedXml (trimmed)=" + (fixedXml != null ? fixedXml.substring(0, Math.min(100, fixedXml.length())) + "..." : null) +
                    ", warnings=" + warnings +
                    '}';
        }
    }
}
