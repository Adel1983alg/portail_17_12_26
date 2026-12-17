package dz.ba.portail.model;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class XmlTagChecker_without_suggestion_details {

    public static List<String> getUnknownTags(String rawXml, Set<String> validTags) {
        Set<String> foundTags = extractXmlTags(rawXml);
        List<String> warnings = new ArrayList<>();

        for (String tag : foundTags) {
            if (!validTags.contains(tag)) {
                warnings.add("Tag <" + tag + "> is unknown.");
            }
        }

        return warnings;
    }

    private static Set<String> extractXmlTags(String xml) {
        Set<String> tags = new HashSet<>();
        Matcher matcher = Pattern.compile("</?([a-zA-Z0-9_\\-]+)[^>]*>").matcher(xml);
        while (matcher.find()) {
            tags.add(matcher.group(1));
        }
        return tags;
    }
    
    
    public static class TagWarning {
        public final String tagName;
        public final String tagValue;
        public final String message;

        public TagWarning(String tagName, String tagValue, String message) {
            this.tagName = tagName;
            this.tagValue = tagValue;
            this.message = message;
        }

		/*
		 * @Override public String toString() { return "Balises inconnues <" + tagName +
		 * "> with value: \"" + tagValue + "\""; }
		 */
        @Override
        public String toString() {
            return message;
        }
        
        
    }
    
   

    public static class AttributeWarning {
        public final String tagName;
        public final String attributeName;
        public final String message;

        public AttributeWarning(String tagName, String attributeName, String message) {
            this.tagName = tagName;
            this.attributeName = attributeName;
            this.message = message;
        }

        @Override
        public String toString() {
            return message;
        }

		/*  old without suggestion
		 * 
		 * public AttributeWarning(String tagName, String attributeName) { this.tagName
		 * = tagName; this.attributeName = attributeName; }
		 * 
		 * @Override public String toString() { return "Attribut inconnu \"" +
		 * attributeName + "\" in tag <" + tagName + ">"; }
		 */
    }
    
    public static class LevenshteinResult {
        public final int distance;
        public final List<String> edits;

        public LevenshteinResult(int distance, List<String> edits) {
            this.distance = distance;
            this.edits = edits;
        }
    }


    public static class XmlCheckResult {
        public final List<TagWarning> tagWarnings;
        public final List<AttributeWarning> attributeWarnings;

        public XmlCheckResult(List<TagWarning> tagWarnings, List<AttributeWarning> attributeWarnings) {
            this.tagWarnings = tagWarnings;
            this.attributeWarnings = attributeWarnings;
        }
    }

    public XmlCheckResult checkUnknownTagsAndAttributes(String rawXml, Set<String> expectedTags, Map<String, Set<String>> expectedAttributesPerTag) {
        Set<String> foundTags = extractAllTags(rawXml);
        List<TagWarning> tagWarnings = new ArrayList<>();
        List<AttributeWarning> attributeWarnings = new ArrayList<>();

        // Tag validation
		/*  old without suggestion
		 * for (String tag : foundTags) { boolean isKnown =
		 * expectedTags.stream().anyMatch(expected -> expected.equalsIgnoreCase(tag));
		 * if (!isKnown) { String value = extractTagValue(rawXml, tag);
		 * tagWarnings.add(new TagWarning(tag, value)); } }
		 */
        
        // Tag validation with suggestion
        for (String tag : foundTags) {
            boolean isKnown = expectedTags.stream().anyMatch(expected -> expected.equalsIgnoreCase(tag));
            if (!isKnown) {
                String value = extractTagValue(rawXml, tag);
                String suggestion = suggestClosest(tag, expectedTags);
                String message = suggestion != null
                        ? String.format("Balise inconnue <%s> avec valeur : \"%s\". Voulez-vous dire <%s> ?", tag, value, suggestion)
                        : String.format("Balise inconnue <%s> avec valeur : \"%s\"", tag, value);
                tagWarnings.add(new TagWarning(tag, value, message));
            }
        }

     // Attribute validation with suggestions
        Pattern tagWithAttrsPattern = Pattern.compile("<\\s*([a-zA-Z0-9_]+)(\\s+[^>/]+)?\\s*/?>", Pattern.CASE_INSENSITIVE);
        Matcher matcher = tagWithAttrsPattern.matcher(rawXml);

        while (matcher.find()) {
            String tagName = matcher.group(1);
            String attrs = matcher.group(2);

            if (attrs != null && !attrs.trim().isEmpty()) {
                Set<String> allowedAttrs = expectedAttributesPerTag.getOrDefault(tagName, Collections.emptySet());

                Matcher attrMatcher = Pattern.compile("([a-zA-Z0-9_]+)\\s*=").matcher(attrs);
                while (attrMatcher.find()) {
                    String attrName = attrMatcher.group(1);
                    boolean isAllowed = allowedAttrs.stream().anyMatch(expected -> expected.equalsIgnoreCase(attrName));
                    if (!isAllowed) {
                        String suggestion = suggestClosest(attrName, allowedAttrs);
                        String message = suggestion != null
                                ? String.format("Attribut inconnu \"%s\" dans la balise <%s>. Voulez-vous dire \"%s\" ?", attrName, tagName, suggestion)
                                : String.format("Attribut inconnu \"%s\" dans la balise <%s>", attrName, tagName);
                        attributeWarnings.add(new AttributeWarning(tagName, attrName, message));
                    }
                }
            }
        }

        return new XmlCheckResult(tagWarnings, attributeWarnings);
    }

    private Set<String> extractAllTags(String xml) {
        Set<String> tags = new HashSet<>();
        Pattern pattern = Pattern.compile("<\\s*/?\\s*([a-zA-Z0-9_]+)([^>]*)/?>", Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(xml);
        while (matcher.find()) {
            tags.add(matcher.group(1));
        }
        return tags;
    }

    private String extractTagValue(String xml, String tagName) {
        String escapedTag = Pattern.quote(tagName);

        Pattern selfClosingPattern = Pattern.compile("<\\s*" + escapedTag + "(\\s[^>]*)?\\s*/>", Pattern.CASE_INSENSITIVE);
        Matcher selfClosingMatcher = selfClosingPattern.matcher(xml);
        if (selfClosingMatcher.find()) {
            return "<auto-fermée>";
        }

        Pattern openClosePattern = Pattern.compile(
                "<\\s*" + escapedTag + "\\s*>(.*?)<\\s*/\\s*" + escapedTag + "\\s*>",
                Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
        Matcher matcher = openClosePattern.matcher(xml);
        if (matcher.find()) {
            return matcher.group(1).trim();
        }

        return "";
    }
    
    private String suggestClosest(String inputTag, Set<String> knownTags) {
        int minDistance = Integer.MAX_VALUE;
        String suggestion = null;

        for (String known : knownTags) {
            int distance = levenshteinDistance(inputTag.toLowerCase(), known.toLowerCase());
            if (distance < minDistance) {
                minDistance = distance;
                suggestion = known;
            }
        }

        return (minDistance <= 2) ? suggestion : null; // Adjust threshold as needed
    }

    private int levenshteinDistance(String a, String b) {
        int[] costs = new int[b.length() + 1];
        for (int j = 0; j < costs.length; j++) costs[j] = j;

        for (int i = 1; i <= a.length(); i++) {
            costs[0] = i;
            int nw = i - 1;
            for (int j = 1; j <= b.length(); j++) {
                int cj = Math.min(1 + Math.min(costs[j], costs[j - 1]),
                        a.charAt(i - 1) == b.charAt(j - 1) ? nw : nw + 1);
                nw = costs[j];
                costs[j] = cj;
            }
        }
        return costs[b.length()];
    }
    
    private String suggestClosestTagWithDetails(String inputTag, Set<String> knownTags) {
        LevenshteinResult best = null;
        String suggestion = null;

        for (String known : knownTags) {
            LevenshteinResult result = levenshteinWithTrace(inputTag.toLowerCase(), known.toLowerCase());
            if (best == null || result.distance < best.distance) {
                best = result;
                suggestion = known;
            }
        }

        if (best != null && best.distance <= 2) {
            return "Did you mean <" + suggestion + ">? Differences: " + String.join(", ", best.edits);
        }

        return null;
    }

    private LevenshteinResult levenshteinWithTrace(String a, String b) {
        int[][] dp = new int[a.length() + 1][b.length() + 1];
        List<String> edits = new ArrayList<>();

        for (int i = 0; i <= a.length(); i++) dp[i][0] = i;
        for (int j = 0; j <= b.length(); j++) dp[0][j] = j;

        for (int i = 1; i <= a.length(); i++) {
            for (int j = 1; j <= b.length(); j++) {
                if (a.charAt(i - 1) == b.charAt(j - 1)) {
                    dp[i][j] = dp[i - 1][j - 1];
                } else {
                    dp[i][j] = 1 + Math.min(
                            dp[i - 1][j - 1], // substitution
                            Math.min(dp[i - 1][j], // deletion
                                     dp[i][j - 1]) // insertion
                    );
                }
            }
        }

        // Backtrack to find edits
        int i = a.length(), j = b.length();
        while (i > 0 || j > 0) {
            if (i > 0 && j > 0 && a.charAt(i - 1) == b.charAt(j - 1)) {
                i--; j--;
            } else if (i > 0 && j > 0 && dp[i][j] == dp[i - 1][j - 1] + 1) {
                edits.add("Substitute '" + a.charAt(i - 1) + "' → '" + b.charAt(j - 1) + "' at position " + (i - 1));
                i--; j--;
            } else if (i > 0 && dp[i][j] == dp[i - 1][j] + 1) {
                edits.add("Delete '" + a.charAt(i - 1) + "' at position " + (i - 1));
                i--;
            } else if (j > 0 && dp[i][j] == dp[i][j - 1] + 1) {
                edits.add("Insert '" + b.charAt(j - 1) + "' at position " + i);
                j--;
            }
        }

        Collections.reverse(edits);
        return new LevenshteinResult(dp[a.length()][b.length()], edits);
    }


    
    
}


