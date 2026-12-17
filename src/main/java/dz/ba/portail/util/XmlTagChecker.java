package dz.ba.portail.util;

import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;



public class XmlTagChecker {
	private static final Logger LOGGER = LoggerFactory.getLogger(XmlTagChecker.class);
	
    public static class LevenshteinResult {
        public final int distance;
        public final List<String> edits;

        public LevenshteinResult(int distance, List<String> edits) {
            this.distance = distance;
            this.edits = edits;
        }
    }

    public static class TagWarning {
        public final String tagName;
        public final String tagValue;
        public final String suggestion;

        public TagWarning(String tagName, String tagValue, String suggestion) {
            this.tagName = tagName;
            this.tagValue = tagValue;
            this.suggestion = suggestion;
        }

        @Override
        public String toString() {
             String base = "Balise inconnue <" + tagName + "> avec valeur : \"" + tagValue + "\""; 
             return (suggestion != null) ? base + " — Suggestion : " + suggestion : base;
			/*
			 * boolean isExplanationInValue = tagValue != null && tagValue.startsWith("<");
			 * String base = isExplanationInValue ? "Balise <" + tagName + "> : " + tagValue
			 * : "Balise inconnue <" + tagName + "> avec valeur : \"" + tagValue + "\"";
			 * 
			 * return (suggestion != null) ? base + " — Suggestion : " + suggestion : base;
			 */
        	
			/*
			 * boolean hasSuggestion = suggestion != null && !suggestion.trim().isEmpty();
			 * boolean isExplanationInValue = tagValue != null && tagValue.startsWith("⚠️");
			 * 
			 * String base; if (!hasSuggestion) { // No suggestion → treat as unknown tag
			 * base = "Balise inconnue <" + tagName + "> avec valeur : \"" + tagValue +
			 * "\""; } else { base = isExplanationInValue ? "Balise <" + tagName + "> : " +
			 * tagValue : "Balise <" + tagName + "> avec valeur : \"" + tagValue + "\""; }
			 * 
			 * return hasSuggestion ? base + " — Suggestion : " + suggestion : base;
			 */
        	

        }
    }

    public static class AttributeWarning {
        public final String tagName;
        public final String attributeName;
        public final String suggestion;

        public AttributeWarning(String tagName, String attributeName, String suggestion) {
            this.tagName = tagName;
            this.attributeName = attributeName;
            this.suggestion = suggestion;
        }

        @Override
        public String toString() {
            String base = "Attribut inconnu \"" + attributeName + "\" dans la balise <" + tagName + ">";
            return (suggestion != null) ? base + " — Suggestion : " + suggestion : base;
        }
    }
    
    public static class MissingTagWarning {
        public final String tag;
        public final String suggestion;

        public MissingTagWarning(String tag, String suggestion) {
            this.tag = tag;
            this.suggestion = suggestion;
        }

        @Override
        public String toString() {
            return "Balise absente ou mal placée <" + tag + "> — Suggestion : " + suggestion;
        }
    }

    public static class MissingAttributeWarning {
        public final String tag;
        public final String attribute;
        public final int lineNumber;
        public final String lineSnippet;

        public MissingAttributeWarning(String tag, String attribute, int lineNumber, String lineSnippet) {
            this.tag = tag;
            this.attribute = attribute;
            this.lineNumber = lineNumber;
            this.lineSnippet = lineSnippet;
        }

        private String getCaretHint() {
            int caretPos = lineSnippet.indexOf(' ');
            if (caretPos < 0) caretPos = lineSnippet.length(); // fallback to end of tag
            StringBuilder caretLine = new StringBuilder();
            for (int i = 0; i < caretPos; i++) caretLine.append(' ');
            caretLine.append("^ Expected attribute here: ").append(attribute);
            return caretLine.toString();
        }

        @Override
        public String toString() {
            return "Tag '" + tag + "' is missing required attribute '" + attribute + "' at line " + lineNumber + ":\n"
                 + " --> " + lineSnippet.trim() + "\n"
                 + "     " + getCaretHint();
        }
    }
    
    public static class TagFormatWarning {
        public final String tagName;
        public final String tagValue;
        public final String issue;

        public TagFormatWarning(String tagName, String tagValue, String issue) {
            this.tagName = tagName;
            this.tagValue = tagValue;
            this.issue = issue;
        }
    }



    public static class XmlCheckResult {
        public final List<TagWarning> tagWarnings;
        public final List<AttributeWarning> attributeWarnings;
        public final List<MissingTagWarning> missingTagWarnings;
        public final List<MissingAttributeWarning> missingAttributeWarnings;
        public final List<TagFormatWarning> tagFormatWarning;

        public XmlCheckResult(List<TagWarning> tagWarnings,
                List<AttributeWarning> attributeWarnings,
                List<MissingTagWarning> missingTagWarnings,
                List<MissingAttributeWarning> missingAttributeWarnings,
                List<TagFormatWarning> tagFormatWarning) {
				this.tagWarnings = tagWarnings;
				this.attributeWarnings = attributeWarnings;
				this.missingTagWarnings = missingTagWarnings;
				this.missingAttributeWarnings = missingAttributeWarnings;
				this.tagFormatWarning=tagFormatWarning;
				}
    }

    public XmlCheckResult checkUnknownTagsAndAttributes(String rawXml, Set<String> expectedTags, Map<String, Set<String>> expectedAttributesPerTag,Integer ageMineur) {
       
    	List<MissingAttributeWarning> missingAttributeWarnings = new ArrayList<>();
    	List<TagWarning> tagWarnings = new ArrayList<>();
        List<AttributeWarning> attributeWarnings = new ArrayList<>();
        List<MissingTagWarning> missingTagWarnings = new ArrayList<>();
        List<TagFormatWarning> tagFormatWarnings=new ArrayList<>();
        
    try {
    		
    	
    	Set<String> foundTags = extractAllTags(rawXml);
        
        Set<String> alreadyMatchedTags = new HashSet<>();
        
        
        Set<String> baseExpectedTags = new LinkedHashSet<>(expectedTags);
        Set<String> baseBenefValueCheckTags = new LinkedHashSet<>(Arrays.asList(
        	  "DateOctroiChange", "NomBeneficiaire","PrenomBeneficiaire", "NumeroPassport", "DateNaissanceBeneficiaire","CodeMoyenTransport", "MoyenTransport", "CodePostFrontalier","DesignationPosteFrontalier", "DateAllez", "DateRetour", "CodePaysVisiter",
			  "PaysVisiter", "Monnaie", "Montant", "ContreValeur", "Cours"//,"Tuteur","NINTuteur", "NomTuteur", "PrenomTuteur"
        	));
        Set<String> tuteurTags = new LinkedHashSet<>(Arrays.asList(
          	  "Tuteur", "NINTuteur","NomTuteur", "PrenomTuteur"));


     // Try to calculate age (safe parsing)
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
        
        
        
        
        //Integer age = null;
           // removed 12/6/25 System.err.println("found tag: ");
           // removed 12/6/25 foundTags.forEach(System.err::println);
           
        // removed 22/6/25 LOGGER.info("found tag: ");       foundTags.forEach(tag -> LOGGER.info(tag));
        
        // Tag validation
        for (String tag : baseExpectedTags ) {
			  //System.err.println("tag: "+tag);
        	
			  if (baseBenefValueCheckTags.contains(tag)) continue; // Skip tags handled inside <Beneficiaires>
			  if (tuteurTags.contains(tag)) continue; // Skip tags handled inside <Beneficiaires>
				/*
				 * if (age == null && isTuteurTag(tag)) {
				 * System.out.println("Skipping Tuteur tag due to unknown age: " + tag);
				 * continue; }
				 */

			  String value = extractTagValue(rawXml, tag);
			  //System.err.println("value: "+value);
        	if (!foundTags.contains(tag)) {        	    
        		LOGGER.info("tag not found: {}", tag);  //  removed 12/6/25   System.err.println("tag not founded: "+tag);
        	    // Vérification de la casse (si la balise existe avec une casse différente)
        	    Optional<String> caseInsensitiveMatch = foundTags.stream()// removed 4/5/25 baseExpectedTags.stream()
        	            .filter(expected -> expected.equalsIgnoreCase(tag))
        	            .findFirst();

        	    if (caseInsensitiveMatch.isPresent()) {
        	    	alreadyMatchedTags.add(tag);
        	    	//LOGGER.info("tag not found, but case-insensitive match found, added: {}", tag);  // System.err.println("tag not founded, but casse ,added: "+tag);
        	    	String expectedTag = caseInsensitiveMatch.get();
        	        List<String> caseDiffs = computeCaseDifferences(tag, expectedTag);
        	        String suggestion = "<" + expectedTag + ">, erreurs de casse : " + String.join("; ", caseDiffs);
        	        // LOGGER.info("Suggestion de casse incorrecte : {}", suggestion);
        	        tagWarnings.add(new TagWarning(tag, value, suggestion));
        	    } else {
        	        // Si la balise est inconnue
        	    //	LOGGER.info("tag not found, suggesting closest match for: {}", tag);  // System.err.println("tag not founded suggest close: "+tag);
        	        String suggestion = suggestClosestWithDetails(tag, baseExpectedTags, alreadyMatchedTags);
        	        LOGGER.info("suggestion closest match: {}", suggestion); // System.err.println("suggest: "+suggestion);
        	        if (suggestion != null) {
        	            tagWarnings.add(new TagWarning(tag, value, suggestion));
        	        }
        	    }
        	}else {
        		// LOGGER.info("tag found, added: {}", tag);  // System.err.println("tag founded, added: "+tag);
        		if(tag.equals("DateArrete")) {
        		//	LOGGER.info("tag equal DateArrete, checking DateArrete");  //System.err.println("date arreter");
        			String DateArrete = extractTagValue(rawXml, "DateArrete");

                    // Validate DateArrete
                       if (!isValidDate(DateArrete, formatter)) {
                       	tagFormatWarnings.add(new TagFormatWarning("DateArrete", DateArrete, "Format de date invalide (attendu : jj/MM/aaaa)"));
                       	LOGGER.info("DateArrete: " + DateArrete + ", Format de date invalide (attendu : jj/MM/aaaa)");                                           
                       }
        		}
        		
        		alreadyMatchedTags.add(tag);
        		//System.err.println("founded, value: "+value);
        		// 🔍 Add this block to check for empty/null values for known tags
        		
        		// removed 23/4/25 if (!skipEmptyValueCheckTags.contains(tag)) {
	        		
        			if (value == null || value.trim().isEmpty()) {
	                    String message = "Balise <" + tag + "> a une valeur vide ou manquante.";
	                    LOGGER.info("Value Check: {}", message);
	                    tagFormatWarnings.add(new TagFormatWarning(tag, value, message));
	                }
        		//}
        	}
        }
        
       // System.err.println("before missing");
        //  NEW: Check for missing tags
        for (String expected : baseExpectedTags) {
           // System.err.println("inside for missing: "+expected);
        	if (!foundTags.contains(expected)) {
                // removed 4/5/25 missingTagWarnings.add(new MissingTagWarning(expected));
        		String suggestion = "Ajouter la balise <" + expected + ">";
        		LOGGER.info("checking missing Check: {}", suggestion);
        	    missingTagWarnings.add(new MissingTagWarning(expected, suggestion));
            }
        }
        
        
        /* BENEFICIAIRE                    added 23/4/25 */
        
        Map<String, Map<String, String>> allBeneficiaires = extractBeneficiairesBlocksWithWarnings(rawXml, missingTagWarnings);
        //Set<String> baseExpectedTags = new HashSet<>(expectedTags);
        Set<String> skipEmpty = new HashSet<>(Arrays.asList("DateOctroiChange", "DateNaissanceBeneficiaire", "DateAllez","DateRetour" ));
       
        //removed 4/5/25                 alreadyMatchedTags = new HashSet<>();
        
        for (Map.Entry<String, Map<String, String>> entry : allBeneficiaires.entrySet()) {
        	alreadyMatchedTags =new LinkedHashSet<>();
        	//System.err.println("already match: "+alreadyMatchedTags.size());
        	Set<String> benefValueCheckTags = new LinkedHashSet<>(baseBenefValueCheckTags); // <--- create fresh copy here
        	String nin = entry.getKey();
        	LOGGER.info("beneficiaire NIN: {}", nin);  //System.err.println("benf nin: "+nin);
            Map<String, String> tags = entry.getValue();

            String dateNaissance = null;// removed 5/5/25 tags.get("DateNaissanceBeneficiaire");
           
            //String dateOctroi = tags.get("DateOctroiChange");
           
            String dateAllez = null;// removed 5/5/25 tags.get("DateAllez");
            
           // String dateRetour = tags.get("DateRetour");
            //System.err.println("benef date retour: "+dateRetour);
            Integer age = null;
            boolean isBirthValid = true; // removed 5/5/25 isValidDate(dateNaissance, formatter);
            
            //boolean isOctroiValid = isValidDate(dateOctroi, formatter);
           
            boolean isAllezValid = true; // removed 5/5/25 isValidDate(dateAllez, formatter);
           
           // boolean isRetourValid = isValidDate(dateRetour, formatter);
           
			/*
			 * if (!isAllezValid) { tagFormatWarnings.add(new TagFormatWarning("DateAllez",
			 * dateAllez, "Format de date invalide (jj/MM/aaaa) pour NIN " + nin)); } if
			 * (!isRetourValid) { tagFormatWarnings.add(new TagFormatWarning("DateRetour",
			 * dateRetour, "Format de date invalide (jj/MM/aaaa) pour NIN " + nin)); } if
			 * (!isBirthValid) { tagFormatWarnings.add(new
			 * TagFormatWarning("DateNaissanceBeneficiaire", dateNaissance,
			 * "Format de date invalide (jj/MM/aaaa) pour NIN " + nin)); } if
			 * (!isOctroiValid) { tagFormatWarnings.add(new
			 * TagFormatWarning("DateOctroiChange", dateOctroi,
			 * "Format de date invalide (jj/MM/aaaa) pour NIN " + nin)); }
			 * 
			 * if (isBirthValid && isOctroiValid) { Optional<Integer> optionalAge =
			 * calculateAge(dateNaissance, dateOctroi); if (optionalAge.isPresent()) { age =
			 * optionalAge.get(); if (age < ageMineur) {
			 * //benefValueCheckTags.add("Tuteur"); benefValueCheckTags.add("NINTuteur");
			 * benefValueCheckTags.add("NomTuteur");
			 * benefValueCheckTags.add("PrenomTuteur");
			 * benefValueCheckTags.addAll(tuteurTags); // <--- add tuteur tags only for this
			 * minor } } }
			 */
           // System.err.println("age: "+age);
         // Extract tag names found for this specific beneficiaire
            Set<String> foundTagsInBlock = tags.keySet();
          //  LOGGER.info("found tag count in block: {}", foundTagsInBlock.size());  // System.err.println("found tag size in block: "+foundTagsInBlock.size());
            for (String tag : foundTagsInBlock ) {
                String value = tags.get(tag);
           //     LOGGER.info("benef tag: {} | value: {}", tag, value);  // System.err.println("benef tag: "+tag+" benef value: "+value);
           
      // if (tuteurTags.contains(tag)) continue;
				
              if ((age == null || age > ageMineur) && isTuteurTag(tag)) {
            //	  LOGGER.info("Skipping Tuteur tag due to unknown or invalid age for TAG: {}", tag); // System.out.println("Skipping Tuteur tag due to unknown age: " + tag);
				    continue;
				}
				
                if (!benefValueCheckTags.contains(tag)) {
                    Optional<String> caseInsensitiveMatch = benefValueCheckTags.stream()
                        .filter(expected -> expected.equalsIgnoreCase(tag))
                        .findFirst();

                    if (caseInsensitiveMatch.isPresent()) {
                        
                    	alreadyMatchedTags.add(tag);
                        String expectedTag = caseInsensitiveMatch.get();
                 //       LOGGER.info("benef tag found (case mismatch): {}", expectedTag); //System.err.println("benef case exist: "+expectedTag);
                        List<String> caseDiffs = computeCaseDifferences(tag, expectedTag);
                        String suggestion = "<" + expectedTag + ">, erreurs de casse : " + String.join("; ", caseDiffs);
                        LOGGER.info("(case mismatch) Suggestion : {}", suggestion);
                        tagWarnings.add(new TagWarning(tag, value, "Pour NIN " + nin + " — " + suggestion));
                    } else {
                    	
                    	//System.err.println("before suggest benef already tag list: ");
                    	//alreadyMatchedTags.forEach(System.out::println);
                    	String suggestion = suggestClosestWithDetails(tag, benefValueCheckTags, alreadyMatchedTags);
                    	LOGGER.info("no case match, suggestion: {}", suggestion);  //System.err.println("benef case not exist , suggestio : "+suggestion);
                    	tagWarnings.add(new TagWarning(tag, value, "Pour NIN " + nin + " — " + suggestion));
                    }
                } else {
                    alreadyMatchedTags.add(tag);
                    /* traitement date */
                    if(tag.equals("DateOctroiChange")) {
                    //	LOGGER.info("checking DateOctroiChange"); //System.err.println("date octroi");
            			//String DateArrete = extractTagValue(rawXml, "DateArrete");                       
                           if (!isValidDate(value, formatter)) {
                           	tagFormatWarnings.add(new TagFormatWarning("DateOctroiChange", value, "Format de date invalide (attendu : jj/MM/aaaa)"));
                           	LOGGER.info("DateOctroiChange: format invalide détecté pour la valeur '{}'", value);
                           }
            		}
                    if(tag.equals("DateNaissanceBeneficiaire")) {
                    	//LOGGER.info("checking DateNaissanceBeneficiaire"); //System.err.println("date Naissan");
            			dateNaissance=value;
            			 isBirthValid = isValidDate(value, formatter);
            			//String DateArrete = extractTagValue(rawXml, "DateArrete");                       
                           if (!isBirthValid) {
                           	tagFormatWarnings.add(new TagFormatWarning("DateNaissanceBeneficiaire", value, "Format de date invalide (attendu : jj/MM/aaaa)"));
                           	LOGGER.info("DateNaissanceBeneficiaire: format invalide détecté pour la valeur '{}'", value);
                           }
            		}
                    if(tag.equals("DateAllez")) {
                    	//LOGGER.info("checking DateAllez"); //System.err.println("date aller");
            			//String DateArrete = extractTagValue(rawXml, "DateArrete");  
            			dateAllez=value;
            			isAllezValid = isValidDate(value, formatter);
                           if (!isAllezValid) {
                           	tagFormatWarnings.add(new TagFormatWarning("DateAllez", value, "Format de date invalide (attendu : jj/MM/aaaa)"));
                           	LOGGER.info("DateAllez: format invalide détecté pour la valeur '{}'", value);
                           }
            		}
                    if(tag.equals("DateRetour")) {
                    //	LOGGER.info("checking DateRetour"); //System.err.println("date retour");
            			//String DateArrete = extractTagValue(rawXml, "DateArrete");                       
                           if (!isValidDate(value, formatter)) {
                           	tagFormatWarnings.add(new TagFormatWarning("DateRetour", value, "Format de date invalide (attendu : jj/MM/aaaa)"));
                           	LOGGER.info("DateRetour: format invalide détecté pour la valeur '{}'", value);
                           }
            		}
                  //  LOGGER.info("benef tag found: {} | value: {}", tag, value);  //System.err.println("benef tag founded : "+tag+" value: "+value);
                    if (!skipEmpty.contains(tag)) {
                    	//System.err.println("benef tag founded not contain dates: "+tag+ " value: "+value);
                    	if (value == null || value.trim().isEmpty()) {
                    		 //System.err.println("benef tag founded null or empty value : "+value);
                    		String message = "Balise <" + tag + "> a une valeur vide ou manquante pour NIN " + nin;
                    		LOGGER.info("benef tag founded null or empty value: {}", message);
	                        tagFormatWarnings.add(new TagFormatWarning(tag, value, message));
	                    }
                    }
                }
            
            } /* end Benef x */

            if (isBirthValid && isAllezValid) {
                Optional<Integer> optionalAge = calculateAge(dateNaissance, dateAllez);
                if (optionalAge.isPresent()) {
                    age = optionalAge.get();
                   // LOGGER.info("AGE calculated  of beneficaire NIN is : {}, {}", age,nin);
                    LOGGER.info("benef NIN: {} | age calculated: {} | Mineur age: {}", nin, age,ageMineur);
                    if (age < ageMineur) {
                    	//benefValueCheckTags.add("Tuteur");	benefValueCheckTags.add("NINTuteur"); 	benefValueCheckTags.add("NomTuteur"); 	benefValueCheckTags.add("PrenomTuteur");
                    	LOGGER.info("age is under age mineur, TAG Tuteur will be added to be handled");
                    	benefValueCheckTags.addAll(tuteurTags); // <--- add tuteur tags only for this minor
                    }
                }
            }
            // Now check for missing tags in the expected list
            for (String expected :benefValueCheckTags ) {   // modified 28/4/25 permutation entre foundTagsInBlock et benefValueCheckTags --> it was: for (String expected : benefValueCheckTags) {
            	//System.err.println("benef missing expected: "+expected);
            	if (!foundTagsInBlock .contains(expected)) {
            		//System.err.println("benef missing not contain texpected: "+expected);
            		// removed 4/5/25 missingTagWarnings.add(new MissingTagWarning(expected + " (pour NIN " + nin + ")"));
            		String tagName = expected + " (pour NIN " + nin + ")";
            	    String suggestion = "Ajouter la balise <" + expected + "> pour le NIN " + nin;
            	    LOGGER.info("benef TAG missing: {}", suggestion);
            	    missingTagWarnings.add(new MissingTagWarning(tagName, suggestion));
                }
            }

        
    		
    		  if (foundTagsInBlock.contains("Tuteur") && age != null && age < ageMineur) {
    		      checkTuteurValues(tags, tagWarnings,nin);//rawXml, tagWarnings); 
    		  }
    		 
            
        }

        
        
        
        
       
     // If <Tuteur> tag is present, check its values (even if age is not valid)
		/*
		 * if (foundTags.contains("Tuteur") && age != null && age < ageMineur) {
		 * checkTuteurValues(rawXml, tagWarnings); }
		 */

        // Attribute validation
        
        //Pattern tagWithAttrsPattern = Pattern.compile("<\\s*([a-zA-Z0-9_]+)(\\s+[^>/]+)?\\s*/?>", Pattern.CASE_INSENSITIVE);
		/*
		 * Matcher matcher = tagWithAttrsPattern.matcher(rawXml);
		 * 
		 * while (matcher.find()) { String tagName = matcher.group(1); String attrs =
		 * matcher.group(2);
		 * 
		 * if (attrs != null && !attrs.trim().isEmpty()) { Set<String> allowedAttrs =
		 * expectedAttributesPerTag.getOrDefault(tagName, Collections.emptySet());
		 * 
		 * Matcher attrMatcher = Pattern.compile("([a-zA-Z0-9_]+)\\s*=").matcher(attrs);
		 * while (attrMatcher.find()) { String attrName = attrMatcher.group(1); boolean
		 * isAllowed = allowedAttrs.stream().anyMatch(expected ->
		 * expected.equalsIgnoreCase(attrName)); if (!isAllowed) { String suggestion =
		 * suggestClosestWithDetails(attrName, allowedAttrs); attributeWarnings.add(new
		 * AttributeWarning(tagName, attrName, suggestion)); } } } }
		 */
        //Map<String, Set<String>> foundAttributesPerTag = new HashMap<>();
     // Declare correctly
		
		/*
		 * List<Map.Entry<String, Set<String>>> entries = new
		 * ArrayList<>(expectedAttributesPerTag.entrySet()); for (int i = 0; i <
		 * entries.size(); i++) { Map.Entry<String, Set<String>> entry = entries.get(i);
		 * String key = entry.getKey(); Set<String> value = entry.getValue();
		 * System.out.println("Clé before attr : " + key + ", Valeurs before attr : " +
		 * value); }
		 */
		 
        Map<String, List<Set<String>>> foundAttributesPerTag = new HashMap<>();
        Map<String, List<Integer>> tagLineMap = new HashMap<>();
        Map<String, List<String>> tagLineSnippetMap = new HashMap<>();

        String[] lines = rawXml.split("\n");
        int lineNumber = 0;
        
        Pattern tagWithAttrsPattern = Pattern.compile("<\\s*([a-zA-Z0-9_]+)(\\s+[^>/]+)?\\s*/?>", Pattern.CASE_INSENSITIVE);
        //  removed 21/4/25 Matcher matcher = tagWithAttrsPattern.matcher(rawXml);

        for (String line : lines) {
            lineNumber++;
            Matcher matcher = tagWithAttrsPattern.matcher(line);
            //System.err.println("line: "+line);
        while (matcher.find()) {
            String tagName = matcher.group(1);
            String attrs = matcher.group(2);
            Set<String> foundAttrs = new HashSet<>();  // added 20/4/25 for missing attr
           // LOGGER.info("Attribute  TagName: {} | value: {}", tagName, attrs); 
            //System.err.println("attr tag name: "+tagName+" attr: "+attrs);
            if (attrs != null && !attrs.trim().isEmpty()) {
                Set<String> allowedAttrs = expectedAttributesPerTag.getOrDefault(tagName, Collections.emptySet());

                Matcher attrMatcher = Pattern.compile("([a-zA-Z0-9_]+)\\s*=").matcher(attrs);
                while (attrMatcher.find()) {
                    String attrName = attrMatcher.group(1);
                    //System.err.println("attr name: "+attrName);
                    foundAttrs.add(attrName);  // added 20/4/25 for missing attr
                    if (allowedAttrs.contains(attrName)) {
                    	//System.err.println("attri perfect match: "+attrName);
                    	alreadyMatchedTags.add(attrName);
                    	//LOGGER.info("Attribute perfect match: {} ",attrName);
                    	continue; // exact match → OK
                    }

                    Optional<String> caseInsensitiveMatch = allowedAttrs.stream()
                            .filter(expected -> expected.equalsIgnoreCase(attrName))
                            .findFirst();

                    if (caseInsensitiveMatch.isPresent()) {
                    	alreadyMatchedTags.add(attrName);
                    	//System.err.println("attr case sensitive match: "+attrName);
                    	String expectedAttr = caseInsensitiveMatch.get();
                        List<String> caseDiffs = computeCaseDifferences(attrName, expectedAttr);
                        String suggestion = expectedAttr + ", erreurs de casse : " + String.join("; ", caseDiffs);
                        LOGGER.info("Attribute (case match): {}", suggestion);
                        attributeWarnings.add(new AttributeWarning(tagName, attrName, suggestion));
                    } else {
                        String suggestion = suggestClosestWithDetails(attrName, allowedAttrs,alreadyMatchedTags);
                        LOGGER.info("Attribute (case mismatch): {}", suggestion);
                        attributeWarnings.add(new AttributeWarning(tagName, attrName, suggestion));
                    }
                }
            }
            // Save found attributes for this tag
        //  removed 21/4/25  if (!foundAttrs.isEmpty()) {
                //foundAttributesPerTag.put(tagName, foundAttrs);
            	foundAttributesPerTag.computeIfAbsent(tagName, k -> new ArrayList<>()).add(foundAttrs);
            	tagLineMap.computeIfAbsent(tagName, k -> new ArrayList<>()).add(lineNumber);
                tagLineSnippetMap.computeIfAbsent(tagName, k -> new ArrayList<>()).add(line.trim());
        }

        // removed 21/4/25    }
        }
        
    // removed  29/4/25    List<MissingAttributeWarning> missingAttributeWarnings = new ArrayList<>();
                
        for (Map.Entry<String, Set<String>> entry : expectedAttributesPerTag.entrySet()) {
            String tag = entry.getKey();
            Set<String> expectedAttrs = entry.getValue();
            List<Set<String>> tagInstances = foundAttributesPerTag.getOrDefault(tag, Collections.emptyList());
            List<Integer> lines1 = tagLineMap.getOrDefault(tag, Collections.emptyList());
            List<String> snippets = tagLineSnippetMap.getOrDefault(tag, Collections.emptyList());

            for (int i = 0; i < tagInstances.size(); i++) {
                Set<String> attrs = tagInstances.get(i);
                int ln = (i < lines1.size()) ? lines1.get(i) : -1;
                String snippet = (i < snippets.size()) ? snippets.get(i) : "";

                for (String expectedAttr : expectedAttrs) {
                    if (!attrs.contains(expectedAttr)) {
                        missingAttributeWarnings.add(new MissingAttributeWarning(
                                tag + " (instance #" + (i + 1) + ")",
                                expectedAttr,
                                ln,
                                snippet
                        ));
                    }
                }
            }
        }



        return new XmlCheckResult(tagWarnings, attributeWarnings, missingTagWarnings,missingAttributeWarnings,tagFormatWarnings);
        
    }catch (Exception e) {
        // Log the full error (you can use LOGGER if you prefer)
        
    	//System.err.println("⚠️ Erreur lors de la vérification des balises XML : " + e.getMessage());
        //e.printStackTrace();

        // Return a fallback result with the error embedded (optional)
        //List<TagWarning> fallbackTagWarnings = new ArrayList<>();
       // fallbackTagWarnings.add(new TagWarning("Exception", "", "Erreur interne lors de l’analyse : " + e.getClass().getSimpleName() + " - " + e.getMessage()));
        LOGGER.error("Exception occured, lors de la vérification des TAGS XML : {}", e.getMessage(), e);
     // If any list has data, return it
        if (!tagWarnings.isEmpty()
            || !attributeWarnings.isEmpty()
            || !missingTagWarnings.isEmpty()
            || !missingAttributeWarnings.isEmpty()
            || !tagFormatWarnings.isEmpty()) {

            return new XmlCheckResult(
                tagWarnings,
                attributeWarnings,
                missingTagWarnings,
                missingAttributeWarnings,
                tagFormatWarnings
            );
        }

        // Otherwise return a fully empty result
        return new XmlCheckResult(
            Collections.emptyList(),
            Collections.emptyList(),
            Collections.emptyList(),
            Collections.emptyList(),
            Collections.emptyList()
        );
    }
    }

    private Set<String> extractAllTags(String xml) {
        // removed 21/4/25 Set<String> tags = new HashSet<>();
    	Set<String> tags = new LinkedHashSet<>(); //  maintains order of appearance
        Pattern pattern = Pattern.compile("<\\s*/?\\s*([a-zA-Z0-9_]+)([^>]*)/?>", Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(xml);
        while (matcher.find()) {
            tags.add(matcher.group(1));
        }
        return tags;
    }

    private String extractTagValue(String xml, String tagName) {
        String escapedTag = Pattern.quote(tagName);

        // Self-closing check
        Pattern selfClosingPattern = Pattern.compile("<\\s*" + escapedTag + "(\\s[^>]*)?\\s*/>", Pattern.CASE_INSENSITIVE);
        Matcher selfClosingMatcher = selfClosingPattern.matcher(xml);
        if (selfClosingMatcher.find()) {
            return "<self-closing>";
        }

        // Open/close tag with possible attributes
        Pattern openClosePattern = Pattern.compile(
            "<\\s*" + escapedTag + "(\\s[^>]*)?>\\s*(.*?)\\s*<\\s*/\\s*" + escapedTag + "\\s*>", Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
        Matcher matcher = openClosePattern.matcher(xml);
        if (matcher.find()) {
            return matcher.group(2).trim();
        }

        return "";
    }

    private String extractTagValue1(String xml, String tagName) {
        String escapedTag = Pattern.quote(tagName);

        Pattern selfClosingPattern = Pattern.compile("<\\s*" + escapedTag + "(\\s[^>]*)?\\s*/>", Pattern.CASE_INSENSITIVE);
        Matcher selfClosingMatcher = selfClosingPattern.matcher(xml);
        if (selfClosingMatcher.find()) {
            return "<self-closing>";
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

	/*    without  trace for miniscule / majuscule
	 * 
	 * private String suggestClosestWithDetails(String input, Set<String> knownSet)
	 * { LevenshteinResult best = null; String closest = null;
	 * 
	 * for (String known : knownSet) { LevenshteinResult result =
	 * levenshteinWithTrace(input.toLowerCase(), known.toLowerCase()); if (best ==
	 * null || result.distance < best.distance) { best = result; closest = known; }
	 * }
	 * 
	 * if (best != null && best.distance <= 2) { return "<" + closest +
	 * ">, différences : " + String.join("; ", best.edits); } return null; }
	 */
    
    private String suggestClosestWithDetails(String input, Set<String> knownSet, Set<String> alreadyMatchedTags) {
        LevenshteinResult best = null;
        String closest = null;
        int bestScore = Integer.MAX_VALUE;

        // Extract meaningful words from input (e.g., "DesignationPays" -> "designation", "pays")
        //Set<String> inputWords = new HashSet<>(Arrays.asList(splitCamelCase(input).toLowerCase().split(" "))); // addded 16:30 17/4/25  and removed  20/4/25
       // **** removed 22/6/25  System.err.println("before in, input: "+input);
       // String in1="CodeDeclaration";
        //List<String> in=splitTagWords_1(in1);
        //ystem.err.println("in: "+in.size()); in.forEach(System.out::println);
        //System.err.println("after in");
        Set<String> inputWords = new HashSet<>(splitTagWords(input));  //added 20/4/25
     // **** removed 22/6/25  System.err.println("input word list:");  inputWords.forEach(System.out::println);
     // **** removed 22/6/25   System.err.println("suggest known list:");
        // removed 24/6/25 knownSet.forEach(System.out::println);
        for (String known : knownSet) {
        	// **** removed 22/6/25   System.err.println("suggest close tag : "+input);
        	LevenshteinResult result = levenshteinWithTrace(input, known); // removed 30/4/25 input.toLowerCase(), known.toLowerCase());
        	// **** removed 22/6/25   System.out.println("Comparing " + input + " ↔ " + known + " => distance: " + result.distance);
            
			/* removed 16:30
			 * 
			 * if (best == null || result.distance < best.distance) { best = result; closest
			 * = known; }
			 */
            int score = result.distance;

            // Keyword bonus: shared words
            // Set<String> knownWords = new HashSet<>(Arrays.asList(splitCamelCase(known).toLowerCase().split(" ")));  removed 20/4/25
            Set<String> knownWords = new HashSet<>(splitTagWords(known)); // removed 5/5/25 .toLowerCase()));
            knownWords.retainAll(inputWords);
         // **** removed 22/6/25  System.err.println("new known word list:");  knownWords.forEach(System.out::println);
            Set<String> sharedWords = new HashSet<>(knownWords);
            sharedWords.retainAll(inputWords);
         // **** removed 22/6/25  System.err.println("sharedWords list:");  sharedWords.forEach(System.out::println);
            //System.out.println("known words between '" + known + "' and '" + input + "': " + knownWords);
            
           // System.out.println("Shared words between '" + known + "' and '" + input + "': " + sharedWords);
           
            // removed 17h score -= knownWords.size(); // reward more shared words
            
            // Boost shared words penalty if overlap is significant    added 17h
            if (knownWords.size() > 2) {
               // score -= knownWords.size() * 2; // Increase the impact of shared words
            }

            if (sharedWords.size() > 2) {
                score -= sharedWords.size() * 2; // strong impact
            } else if (sharedWords.size() > 0) {
                score -= sharedWords.size(); // lighter reward
            }

            // Dynamic prefix bonus  added 17h 
            int prefixLen = commonPrefixLength(input.toLowerCase(), known.toLowerCase());
            if (prefixLen >= 3) {
              // removed  4/5/25  int prefixBonus = Math.min(3, prefixLen);
               // score -= prefixBonus;
                //System.out.println("Prefix match: " + prefixLen + " characters, reducing score by " + prefixBonus);
            }
            if (prefixLen >= 5) {
                score -= prefixLen * 2; // Strong reward for long prefix
            } else if (prefixLen >= 3) {
                score -= prefixLen; // Moderate reward
            }

            // Prefix match bonus  removed 17h
			/*
			 * if (input.toLowerCase().startsWith(known.toLowerCase().substring(0,
			 * Math.min(4, known.length())))) { score -= 2; // Increase the weight of prefix
			 * match removed 17 h score -= 1; System.out.println("Prefix match: '" + input +
			 * "' starts with '" + known.substring(0, Math.min(4, known.length())) +
			 * "' => reducing score by 1"); }
			 */

            if (score < bestScore) {
                bestScore = score;
                best = result;
                closest = known;
                //System.out.println("New best match: " + closest + " with score: " + bestScore);
            }
        }
        int maxAllowedDistance = Math.max(2, input.length() / 2); // removed 4/5/25  3);  // For exampl
        //if (best != null && best.distance <= maxAllowedDistance) {  removed 16:30
     // **** removed 22/6/25 System.err.println("Best score: "+bestScore+ " - max allowed: "+maxAllowedDistance);
        if (best != null && bestScore <= maxAllowedDistance) {
            // If the difference is only in the case
        	// **** removed 22/6/25	System.err.println("best is not null and bestScore <= max Allowed");
        	// **** removed 22/6/25	System.err.println("input: "+input+ " - closest: "+closest);
        	if (input.equalsIgnoreCase(closest) && best.edits.isEmpty()) {
                // Likely the tag is *missing*, not malformed
        		// **** removed 22/6/25   System.err.println("Tag likely missing entirely — no edit difference.");
                return null; // so it won't be added as TagWarning but handled by missingTagWarnings
            }
        	
        	if (input.equalsIgnoreCase(closest) && !input.equals(closest)) {
        		// **** removed 22/6/25  System.err.println("diff is only in the case");
            	StringBuilder caseDiff = new StringBuilder();
                for (int i = 0; i < Math.min(input.length(), closest.length()); i++) {
                    char inChar = input.charAt(i);
                    char correctChar = closest.charAt(i);
                    if (Character.toLowerCase(inChar) == Character.toLowerCase(correctChar) && inChar != correctChar) {
                        caseDiff.append("position ")
                                .append(i)
                                .append(" ('")
                                .append(inChar)
                                .append("' → '")
                                .append(correctChar)
                                .append("'), ");
                    }
                }

                if (caseDiff.length() > 2) {
                    caseDiff.setLength(caseDiff.length() - 2); // Remove trailing comma
                }
alreadyMatchedTags.add(closest);
                // If case error is found, return formatted message
//**** removed 22/6/25System.err.println("case founded");
                return "*" + closest + "*, erreurs de casse : " + caseDiff;
            }
alreadyMatchedTags.add(closest);
            // If it's something other than case differences
//**** removed 22/6/25System.err.println("other then case, closest: "+closest+" best.edit: "+best.edits);
            return "*" + closest + "*, différences : " + String.join("; ", best.edits);
        }
      //  return null;
        
     // ↓ This is new ↓
     //   List<String> inputWords = splitTagWords(input);
     // **** removed 22/6/25 System.err.println("after BEST");
        // Find tags that share at least one word
        final String finalClosest = closest;
     // **** removed 22/6/25   System.err.println("in fallback suggest finalClosest: "+finalClosest);
        // Fallback suggestions using shared or contained words
        List<String> fallbackSuggestions = knownSet.stream()
        	    .filter(tag -> !tag.equalsIgnoreCase(finalClosest)) // Avoid duplicate main suggestion
        	    .filter(tag -> alreadyMatchedTags == null || !alreadyMatchedTags.contains(tag))
        	    .filter(tag -> {
        	        String lowerTag = tag.toLowerCase();
        	        return inputWords.stream().anyMatch(word ->
        	            lowerTag.contains(word) || word.contains(lowerTag) ||
        	            lowerTag.endsWith(word) || lowerTag.startsWith(word)
        	        );
        	    })
        	    .collect(Collectors.toList());
     // **** removed 22/6/25  System.err.println("fallback size: "+fallbackSuggestions.size());
        if (!fallbackSuggestions.isEmpty()) {
        	// **** removed 22/6/25       System.err.println("fallback not empty: ");
            // removed 24/6/25 fallbackSuggestions.forEach(System.out::println);
        	return "Suggestions proches : " + fallbackSuggestions;
        }
     // **** removed 22/6/25   System.err.println("after fallback is empty, aucune suggestion for tag inout: "+input);
        // ↓ If truly nothing useful was found
        return "*Aucune suggestion disponible pour* : " + input;

    }



    private LevenshteinResult levenshteinWithTrace(String a, String b) {
        int[][] dp = new int[a.length() + 1][b.length() + 1];
        List<String> edits = new ArrayList<>();

        for (int i = 0; i <= a.length(); i++) dp[i][0] = i;
        for (int j = 0; j <= b.length(); j++) dp[0][j] = j;

        for (int i = 1; i <= a.length(); i++) {
            for (int j = 1; j <= b.length(); j++) {
               if (Character.toLowerCase(a.charAt(i - 1)) == Character.toLowerCase(b.charAt(j - 1))) {  // removed 30/4/25 if (a.charAt(i - 1) == b.charAt(j - 1)) {
                    dp[i][j] = dp[i - 1][j - 1];
                } else {
                    dp[i][j] = 1 + Math.min(
                            dp[i - 1][j - 1],
                            Math.min(dp[i - 1][j], dp[i][j - 1])
                    );
                }
            }
        }

        int i = a.length(), j = b.length();
        while (i > 0 || j > 0) {
            if (i > 0 && j > 0 &&  // removed 30/4/25 a.charAt(i - 1) == b.charAt(j - 1)) {
            		Character.toLowerCase(a.charAt(i - 1)) == Character.toLowerCase(b.charAt(j - 1))) {
            		i--; j--;
            } else if (i > 0 && j > 0 && dp[i][j] == dp[i - 1][j - 1] + 1) {
                edits.add("remplacer '" + a.charAt(i - 1) + "' par '" + b.charAt(j - 1) + "' à la position " + i); // removed 30/4/25 (i - 1));
                i--; j--;
            } else if (i > 0 && dp[i][j] == dp[i - 1][j] + 1) {
                edits.add("supprimer '" + a.charAt(i - 1) + "' à la position " + i);  // removed 30/4/25 (i - 1));
                i--;
            } else if (j > 0 && dp[i][j] == dp[i][j - 1] + 1) {
                edits.add("ajouter '" + b.charAt(j - 1) + "' à la position " + (i+1));  // added +1 30/4/25
                j--;
            }
        }

        Collections.reverse(edits);
        
        // ---------------- Grouping edits ----------------
      
        List<String> grouped = groupLevenshteinEdits(edits);
        return new LevenshteinResult(dp[a.length()][b.length()], grouped);
        // removed 5/5/25 return new LevenshteinResult(dp[a.length()][b.length()], edits);
    }
    
    private List<String> groupLevenshteinEdits(List<String> rawEdits) {
        List<String> groupedEdits = new ArrayList<>();
        int k = 0;

        while (k < rawEdits.size()) {
            String edit = rawEdits.get(k);

            if (edit.startsWith("ajouter '")) {
                int pos = Integer.parseInt(edit.substring(edit.lastIndexOf("à la position ") + 14).replace(";", "").trim());
                StringBuilder chars = new StringBuilder();
                while (k < rawEdits.size() && rawEdits.get(k).startsWith("ajouter '")) {
                    int currentPos = Integer.parseInt(rawEdits.get(k).substring(rawEdits.get(k).lastIndexOf("à la position ") + 14).replace(";", "").trim());
                    if (currentPos != pos) break;
                    chars.append(rawEdits.get(k).charAt(9));
                    k++;
                }
                groupedEdits.add("ajouter '" + chars + "' à la position " + pos + ";");

            } else if (edit.startsWith("supprimer '")) {
                int pos = Integer.parseInt(edit.substring(edit.lastIndexOf("à la position ") + 14).replace(";", "").trim());
                StringBuilder chars = new StringBuilder();
                chars.append(edit.charAt(11));
                k++;
                while (k < rawEdits.size() && rawEdits.get(k).startsWith("supprimer '")) {
                    int nextPos = Integer.parseInt(rawEdits.get(k).substring(rawEdits.get(k).lastIndexOf("à la position ") + 14).replace(";", "").trim());
                    if (nextPos != pos - chars.length()) break;
                    chars.append(rawEdits.get(k).charAt(11));
                    k++;
                }
                groupedEdits.add("supprimer '" + chars + "' à partir de la position " + (pos - chars.length() + 1) + ";");

            } else if (edit.startsWith("remplacer '")) {
                int pos = Integer.parseInt(edit.substring(edit.lastIndexOf("à la position ") + 14).replace(";", "").trim());
                StringBuilder from = new StringBuilder();
                StringBuilder to = new StringBuilder();
                from.append(edit.charAt(11));
                to.append(edit.charAt(edit.indexOf("par '") + 5));
                k++;
                while (k < rawEdits.size() && rawEdits.get(k).startsWith("remplacer '")) {
                    int nextPos = Integer.parseInt(rawEdits.get(k).substring(rawEdits.get(k).lastIndexOf("à la position ") + 14).replace(";", "").trim());
                    if (nextPos != pos - from.length() + 1) break;
                    from.append(rawEdits.get(k).charAt(11));
                    to.append(rawEdits.get(k).charAt(rawEdits.get(k).indexOf("par '") + 5));
                    k++;
                }
                groupedEdits.add("remplacer '" + from + "' par '" + to + "' à partir de la position " + (pos - from.length() + 1) + ";");

            } else {
                groupedEdits.add(edit);
                k++;
            }
        }

        return groupedEdits;
    }

    
    private List<String> computeCaseDifferences(String actual, String expected) {
        List<String> diffs = new ArrayList<>();
        int minLength = Math.min(actual.length(), expected.length());

        for (int i = 0; i < minLength; i++) {
            char c1 = actual.charAt(i);
            char c2 = expected.charAt(i);
            if (Character.toLowerCase(c1) == Character.toLowerCase(c2) && c1 != c2) {
                diffs.add("position " + (i + 1) + " ('" + c1 + "' → '" + c2 + "')");
            }
        }

        return diffs;
    }
    
    private String splitCamelCase(String s) {
        return s.replaceAll("([a-z])([A-Z])", "$1 $2");  
    	
    }

    private int commonPrefixLength(String a, String b) {
        int len = Math.min(a.length(), b.length());
        for (int i = 0; i < len; i++) {
            if (a.charAt(i) != b.charAt(i)) return i;
        }
        return len;
    }
    
    private List<String> splitIntoWords(String input) {
        // Split on uppercase boundaries, underscores, hyphens, etc.
        return Arrays.asList(input
            .replaceAll("([a-z])([A-Z])", "$1 $2")
            .replaceAll("[^a-zA-Z0-9]", " ")
            .toLowerCase()
            .split("\\s+"));
    }
    
    private List<String> splitTagWords(String input) {
		/*  removed  4/5/25 
		 * String spaced = input.replaceAll("([a-z])([A-Z])", "$1 $2"); // camelCase
		 * spaced = spaced.replaceAll("[-_.]", " "); // control delimiters return
		 * Arrays.asList(spaced.toLowerCase().split("\\s+"));
		 */
    	 return Arrays.stream(input.split("(?<!^)(?=[A-Z])|[-_.\\s]+"))
                 .map(String::toLowerCase)
                 .collect(Collectors.toList());
    }
    
    private List<String> splitTagWords_1(String tag) {
        if (tag == null || tag.isEmpty()) return Collections.emptyList();

        // Split CamelCase: "CodeDeclaration" → ["Code", "Declaration"]
        List<String> words = new ArrayList<>();
        Matcher m = Pattern.compile("[A-Z]?[a-z]+|[A-Z]+(?![a-z])").matcher(tag);
        
        while (m.find()) {
            words.add(m.group().toLowerCase()); // normalize to lower
        }
        return words;
    }



    private void checkTuteurValuesFromXML(String rawXml, List<TagWarning> tagWarnings) {
        String tuteurContent = extractTagContent(rawXml, "Tuteur");

        if (tuteurContent == null || tuteurContent.trim().isEmpty()) {
            tagWarnings.add(new TagWarning("Tuteur", "", "La balise <Tuteur> est vide"));
            return;
        }

        Map<String, String> subValues = new LinkedHashMap<>();
        subValues.put("NINTuteur", extractTagValue(tuteurContent, "NINTuteur"));
        subValues.put("NomTuteur", extractTagValue(tuteurContent, "NomTuteur"));
        subValues.put("PrenomTuteur", extractTagValue(tuteurContent, "PrenomTuteur"));

        for (Map.Entry<String, String> entry : subValues.entrySet()) {
            String field = entry.getKey();  System.err.println("in tuteur field : "+field);
            String value = entry.getValue(); System.err.println("in tuteur value: "+value);
            if (value == null || value.trim().isEmpty()) {
                tagWarnings.add(new TagWarning(field, "", "Valeur manquante ou vide dans <Tuteur>"));
            }
        }
    }
    
    private void checkTuteurValues(Map<String, String> tags, List<TagWarning> tagWarnings,String nin) {
        //String tuteurContent = extractTagContent(tags, "Tuteur");
    	String tuteurContent = tags.get("Tuteur");
    	
        if (tuteurContent == null || tuteurContent.trim().isEmpty()) {
            tagWarnings.add(new TagWarning("Tuteur", "", "La balise <Tuteur> est vide"));
            LOGGER.info("Check TAGs, Tuteur TAG content est vide");
            return;
        }

        Map<String, String> subValues = new LinkedHashMap<>();
        subValues.put("NINTuteur", extractTagValue(tuteurContent, "NINTuteur"));
        subValues.put("NomTuteur", extractTagValue(tuteurContent, "NomTuteur"));
        subValues.put("PrenomTuteur", extractTagValue(tuteurContent, "PrenomTuteur"));

        for (Map.Entry<String, String> entry : subValues.entrySet()) {
            String field = entry.getKey();  //System.err.println("in tuteur field : "+field);
            String value = entry.getValue(); //System.err.println("in tuteur value: "+value);
            if (value == null || value.trim().isEmpty()) {
                // removed 29/4/25 tagWarnings.add(new TagWarning(field, "", "Valeur manquante ou vide dans <Tuteur> ou "))
            	//String message = " Pour NIN " + nin + " — Valeur manquante ou vide, ou la balise <" + field + "> n'est pas reconnue dans <Tuteur>";
            	String message = "Pour NIN " + nin + " — La balise <" + field + "> est absente, mal orthographiée ou sa valeur est vide dans <Tuteur>";
            	LOGGER.info("Chceck TAG Tuteur, {} ",message);
                tagWarnings.add(new TagWarning(field, "", message));
            }
        }
    }
    
    private String extractTagContent(String xml, String tagName) {
        Pattern pattern = Pattern.compile(
            "<" + tagName + "[^>]*?>(.*?)</" + tagName + ">", Pattern.DOTALL | Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(xml);
        if (matcher.find()) {
            return matcher.group(1).trim();
        }
        return null;
    }
    
    private Optional<Integer> calculateAge(String birthDateStr, String referenceDateStr) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/uuuu")
            .withResolverStyle(ResolverStyle.STRICT);
        
        try {
            if (birthDateStr == null || referenceDateStr == null) { 
            	LOGGER.info("calculate age TAGS Birth date: {} | Date Allez: {} ", birthDateStr,referenceDateStr);
            	return Optional.empty();
            }

            LocalDate birthDate = LocalDate.parse(birthDateStr, formatter);
            LocalDate referenceDate = LocalDate.parse(referenceDateStr, formatter);

            return Optional.of(Period.between(birthDate, referenceDate).getYears());
        } catch (DateTimeParseException e) {
            LOGGER.info("check TAGs, claculate age ERROR for date : "+ birthDateStr+", with error: "+e.getMessage()); //System.err.println("Erreur de parsing de date : " + e.getMessage());
            return Optional.empty();
        }
    }
    
    private boolean isValidDate(String dateStr, DateTimeFormatter formatter) {
        if (dateStr == null || dateStr.trim().isEmpty()) return false;
        try {
            LocalDate.parse(dateStr, formatter);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    private boolean isTuteurTag(String tag) {
        return "Tuteur".equalsIgnoreCase(tag)
            || "NINTuteur".equalsIgnoreCase(tag)
            || "NomTuteur".equalsIgnoreCase(tag)
            || "PrenomTuteur".equalsIgnoreCase(tag);
    }
    
    
    private Map<String, Map<String, String>> extractBeneficiairesBlocksWithWarnings(String rawXml, List<MissingTagWarning> missingTagWarnings){ // removed 4/5/25 ,List<TagWarning> tagWarnings) {
        Map<String, Map<String, String>> beneficiaireMap = new LinkedHashMap<>();

        Pattern detailsPattern = Pattern.compile("<Details>(.*?)</Details>", Pattern.DOTALL | Pattern.CASE_INSENSITIVE);
        Matcher detailsMatcher = detailsPattern.matcher(rawXml);
        int index = 1;

        while (detailsMatcher.find()) {
            String detailsContent = detailsMatcher.group(1);

            // 1. Look for Beneficiaires directly under <Details> (without Agence)
            Pattern benefDirectPattern = Pattern.compile("<Beneficiaires\\b[^>]*>.*?</Beneficiaires>", Pattern.DOTALL | Pattern.CASE_INSENSITIVE);
            Matcher benefDirectMatcher = benefDirectPattern.matcher(detailsContent);

            Pattern agencePattern = Pattern.compile("<Agence\\b[^>]*>", Pattern.CASE_INSENSITIVE);
            Matcher agenceMatcher = agencePattern.matcher(detailsContent);

            if (benefDirectMatcher.find() && !agenceMatcher.find()) {
               // removed 4/5/25  tagWarnings.add(new TagWarning("Beneficiaires", "", "⚠️ Balise <Beneficiaires> trouvée directement sous <Details> sans <Agence>."));
            	String matchedTag = benefDirectMatcher.group(); // full <Beneficiaires>...</Beneficiaires> tag
                String truncatedValue = matchedTag.length() > 50 ? matchedTag.substring(0, 50) + "..." : matchedTag;

				/*
				 * tagWarnings.add(new TagWarning( "Beneficiaires", "⚠️ balise déplacée: " +
				 * truncatedValue,
				 * "⚠️ Balise <Beneficiaires> trouvée directement sous <Details> sans <Agence>."
				 * ));
				 */
                missingTagWarnings.add(new MissingTagWarning(
                	    "Beneficiaires",
                	    "Balise <Beneficiaires> trouvée directement sous <Details> sans <Agence>. Elle devrait être incluse dans une balise <Agence>."
                	    
                	));
                LOGGER.info("Balise <Beneficiaires> trouvée directement sous <Details> sans <Agence>. Elle devrait être incluse dans une balise <Agence>.");

            }

         

            // 2. Match all Beneficiaires (whether in Agence or not)
         // 2. Match all Beneficiaires (whether in Agence or not)
            Pattern benefPattern = Pattern.compile("<Beneficiaires\\s+([^>]+)>(.*?)</Beneficiaires>", Pattern.DOTALL | Pattern.CASE_INSENSITIVE);
            Matcher allMatches = benefPattern.matcher(detailsContent);

            while (allMatches.find()) {
                String attrs = allMatches.group(1);
                String content = allMatches.group(2);

                String nin = "Beneficiaire_" + (index++);
                Matcher attrMatch = Pattern.compile("NINBeneficiaire\\s*=\\s*\"([^\"]+)\"").matcher(attrs);
                if (attrMatch.find()) {
                    nin = attrMatch.group(1).trim();
                }

                Map<String, String> tagValues = extractTagValuesFromBlock(content);
               // removed tagValues.put("NINBeneficiaire", nin);
                beneficiaireMap.put(nin, tagValues);
            }
        }

        return beneficiaireMap;
    }
    
    private Map<String, String> extractTagValuesFromBlock(String xmlBlock) {
        Map<String, String> tags = new LinkedHashMap<>();
        Pattern tagPattern = Pattern.compile("<(\\w+)>(.*?)</\\1>", Pattern.DOTALL);
        Matcher matcher = tagPattern.matcher(xmlBlock);
//System.err.println("before while ");
        while (matcher.find()) {
            String tag = matcher.group(1).trim();
            String value = matcher.group(2).trim();
            //System.err.println("after while tag: "+tag+" value: "+value);
            //System.err.println("after while : "+tag);
            // removed 29/4/25 tags.put(tag, value);
            // Check if value contains nested tags  added 29/4/25
            Map<String, String> subTags = extractTagValuesFromBlock(value);
            if (!subTags.isEmpty()) {
                tags.put(tag, value);     // Keep raw Tuteur
                tags.putAll(subTags);     // Add NINTuteur, etc.
            } else {
                tags.put(tag, value);
            }
        }
        
        // 2. Match self-closing tags (e.g., <NomTuteur/>)
        Pattern selfClosingPattern = Pattern.compile("<(\\w+)(\\s[^>]*)?\\s*/>", Pattern.DOTALL);
        Matcher selfClosingMatcher = selfClosingPattern.matcher(xmlBlock);

        while (selfClosingMatcher.find()) {
            String tag = selfClosingMatcher.group(1).trim();
            if (!tags.containsKey(tag)) {  // Avoid overwriting if already parsed
                tags.put(tag, "");
            }
        }

        return tags;
    }




}
