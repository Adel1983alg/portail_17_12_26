package dz.ba.portail.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import dz.ba.portail.model.Beneficiaire;
//import dz.ba.portail.model.Monnaie;
import dz.ba.portail.model.ValidationRuleEntity;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
// import java.util.stream.Collectors;

import org.slf4j.Logger;
//import org.slf4j.MDC;

@Service
public class ValidationService {

	private static final Logger LOGGER = LoggerFactory.getLogger(ValidationService.class);
    private final ValidationRuleService validationRuleService;
    
    private static final int STATUS_DESC_MAX_LENGTH = 2500; // Max column size
    //private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public ValidationService(ValidationRuleService validationRuleService) {
        this.validationRuleService = validationRuleService;
        
    }

    public void validateFields(Map<String, String> fieldValues, List<String> businessErrors, List<String> lowErrors, String org_abreviation, String userName, Beneficiaire beneficiaire,List<String>liCodeMon,BigDecimal coursVenteEUR) {
    	
    	for (Map.Entry<String, String> entry : fieldValues.entrySet()) {
            validateField(entry.getKey(), entry.getValue(), fieldValues, businessErrors, lowErrors, org_abreviation,  userName,beneficiaire,liCodeMon,coursVenteEUR);
        }
    }

    private void validateField(String fieldName, String fieldValue, Map<String, String> otherFields, 
                               List<String> businessErrors, List<String> lowErrors, String org_abreviation, String userName,Beneficiaire beneficiaire,List<String>liCodeMon, BigDecimal coursVenteEUR) {
    	// removed 04/06/26	    MDC.put("BankName", org_abreviation);       // added 11/6/25
    	// removed 04/06/26 	MDC.put("UserName", userName);              // added 11/6/25
		//System.err.println("validatio service, ORG: "+org_abreviation+", UserName: "+userName);
    	List<ValidationRuleEntity> rules = validationRuleService.getRulesForField(fieldName);
    	//List<ValidationRuleEntity> rules = validationRulesCache.getOrDefault(fieldName, Collections.emptyList());
        String ninBeneficiaire = otherFields.get("NINBeneficiaire"); // Get NIN for this Beneficiaire
//System.err.println("validation service validate field name: "+fieldName+" value: "+fieldValue+" NinBenef: "+ninBeneficiaire);
    //  removed 22/05/25 LOGGER.info("validation service validate field name: "+fieldName+" value: "+fieldValue+" NinBenef: "+ninBeneficiaire);

        for (ValidationRuleEntity ruleEntity : rules) {
            String level = ruleEntity.getValidationLevel();
            JsonNode ruleJson = parseJson(ruleEntity.getValidationRule());
           // System.err.println("validation service validate field level: "+level+" rule: "+ruleJson);
            if (ruleJson != null) {
                //  Validate Format
                if (ruleJson.has("format") && "dd/MM/yyyy".equals(ruleJson.get("format").asText())) {
                   // System.err.println("inside format validation service: "+"fieldname: "+fieldName+" fieldval: "+fieldValue);
                    //System.err.println("has format: "+!fieldName.toLowerCase().contains("date"));
                //  removed 22/05/25 LOGGER.info("inside format validation service, Has Format dd/MM/yyyy, fieldname: "+fieldName+" , fieldval: "+fieldValue);   
                    if (!fieldName.toLowerCase().contains("date")) { //  Ensure only date fields are checked
                    	//System.err.println(" not a date validation service validate field name: "+fieldName+" value: "+fieldValue+" NinBenef: "+ninBeneficiaire);
                    	return; // Skip validation for non-date fields like Montant
                    }                 
                    
                    //addError(level, fieldName + " doit être au format dd/MM/yyyy", businessErrors, lowErrors,ninBeneficiaire);
                    
                      parseDate(fieldValue, fieldName, businessErrors, lowErrors, level, ninBeneficiaire,beneficiaire);  // added 27/02/25
                    
                }

                //  Validate Length
             // Validate Length  modified 14/4/25 for null val
                if (ruleJson.has("length")) {
                    int expectedLength = ruleJson.get("length").asInt();
                    if (fieldValue == null || fieldValue.length() != expectedLength) {
                        addError(level,fieldName + " doit contenir exactement " + expectedLength + " caractères.",businessErrors, lowErrors, ninBeneficiaire);
                        LOGGER.info(level,fieldName + " doit contenir exactement " + expectedLength + " caractères.",businessErrors, lowErrors, ninBeneficiaire);
                        if ("H".equalsIgnoreCase(level)) {
                	        beneficiaire.setFieldColor(fieldName, "red");
                	        addStatus(beneficiaire, "METIER");
                            beneficiaire.setStatusBenefDesc(appendToStatusDesc(beneficiaire.getStatusBenefDesc(), "length"));
                            beneficiaire.setColorBenef(resolveColor(beneficiaire.getStatusBenef()));

                	    } else if ("L".equalsIgnoreCase(level)) {
                	        beneficiaire.setFieldColor(fieldName, "orange");
                	    }
                    }
                }
                // Check regex constraint  modified 14/4/25 for null val
                if (ruleJson.has("regex")) {
                    String regexPattern = ruleJson.get("regex").asText();
                    if (fieldValue == null || fieldValue.trim().isEmpty() || !fieldValue.matches(regexPattern)) {
                        addError(level, String.format("%s a un format invalide : %s", fieldName, fieldValue), businessErrors, lowErrors, ninBeneficiaire);
                        LOGGER.info(level, String.format("%s a un format invalide : %s", fieldName, fieldValue), businessErrors, lowErrors, ninBeneficiaire);
                        if ("H".equalsIgnoreCase(level)) {
                	        beneficiaire.setFieldColor(fieldName, "red");
                	        addStatus(beneficiaire, "METIER");
                            beneficiaire.setStatusBenefDesc(appendToStatusDesc(beneficiaire.getStatusBenefDesc(), "regex"));
                            beneficiaire.setColorBenef(resolveColor(beneficiaire.getStatusBenef()));

                	    } else if ("L".equalsIgnoreCase(level)) {
                	        beneficiaire.setFieldColor(fieldName, "orange");
                	    }
                    }
                }



                //  Validate Before/After
               //  Validate Date Relations (Only Call if Field is a Date)
               if (fieldName.toLowerCase().contains("date")) { //  Ensure only date fields are checked
                    validateDateRelations(fieldName, fieldValue, ruleJson, otherFields, level, businessErrors, lowErrors,ninBeneficiaire,beneficiaire);
               }
                //  Validate Conditional Montant Rule
               // removed 6/4/25  validateConditionalMontant(fieldName, fieldValue, ruleJson, otherFields, level, businessErrors, lowErrors,ninBeneficiaire);
               
            // Check if the field is either Montant or ContreValeur
               if ("Montant".equalsIgnoreCase(fieldName)) {
                   // Handle Montant validation logic
                   validateConditionalMontant_new(fieldValue, ruleJson, otherFields, level, businessErrors, lowErrors, ninBeneficiaire,beneficiaire,fieldName,liCodeMon,coursVenteEUR);
               } else if ("ContreValeur".equalsIgnoreCase(fieldName)) {
                   // Handle ContreValeur validation logic
                   validateContreValeur(fieldValue, ruleJson, otherFields, level, businessErrors, lowErrors, ninBeneficiaire,beneficiaire,fieldName);
               }

                //  Validate Numeric Constraints
                validateNumeric(fieldName, fieldValue, ruleJson, level, businessErrors, lowErrors,ninBeneficiaire,beneficiaire);

                //  Validate Tuteur Requirement
                // removed 18/03/25   *************   validateTuteurRequirement(fieldName, fieldValue, ruleJson, otherFields, level, businessErrors, lowErrors,ninBeneficiaire);
            }
        }
    }

    
    private void validateDateRelations(String fieldName, String fieldValue, JsonNode ruleJson, Map<String, String> otherFields, String level, 
                                       List<String> businessErrors, List<String> lowErrors, String ninBeneficiaire,Beneficiaire beneficiaire) {
    	//LocalDate current = parseDate(fieldValue);
    	//System.err.println("inside validate date relation: "+fieldName+" field val: "+fieldValue);
    	LocalDate current = parseDate(fieldValue, fieldName, businessErrors, lowErrors, level,ninBeneficiaire,beneficiaire);
    //  removed 22/05/25 LOGGER.info("Inside validate date relation, FieldName : "+fieldName+" , Field value: "+fieldValue+" , Json rule: "+ruleJson);
    	//System.err.println("inside validate date relation: "+fieldName+" field val: "+fieldValue+" current: "+current);
    	//System.err.println("inside validate date relation: "+fieldName+" field val: "+fieldValue+" json rule: "+ruleJson);
    	if (current == null) {
    		addError(level, String.format("La date %s est invalide ou absente, ce qui empêche la validation des règles qui en dépendent.", fieldName), businessErrors, lowErrors, ninBeneficiaire);
    		LOGGER.info(level, String.format("La date %s est invalide ou absente, ce qui empêche la validation des règles qui en dépendent, FieldName: ", fieldName+" NIN: "+ninBeneficiaire));
    		if ("H".equalsIgnoreCase(level)) {
    	        beneficiaire.setFieldColor(fieldName, "red");
    	        addStatus(beneficiaire, "METIER");
                beneficiaire.setStatusBenefDesc(appendToStatusDesc(beneficiaire.getStatusBenefDesc(), "Date"));
                beneficiaire.setColorBenef(resolveColor(beneficiaire.getStatusBenef()));
    	    } else if ("L".equalsIgnoreCase(level)) {
    	        beneficiaire.setFieldColor(fieldName, "orange");
    	    }
    		return; // Skip validation if the date is invalid
        }

        // Validate "equalTo" (Field must be exactly the same as another field)
        if (ruleJson.has("equalTo")) {
            String equalToField = ruleJson.get("equalTo").asText();
            String equalToValue = otherFields.get(equalToField);
//System.err.println("contain equal to, equalfield: "+equalToField+" equalValue: "+equalToValue);
        //  removed 22/05/25LOGGER.info("contain equalTo, equalToField: "+equalToField+" , equalToValue: "+equalToValue);
            if (equalToValue != null) {
               // LocalDate comparison = parseDate(equalToValue);
            	LocalDate comparison = parseDate(equalToValue, equalToField, businessErrors, lowErrors, level,ninBeneficiaire,beneficiaire);
            	//System.err.println("comparaison: "+comparison);
                if (comparison != null && !current.isEqual(comparison)) {
                    //System.err.println("not equal");
                	addError(level, String.format("%s (%s) doit être égal à %s (%s)", fieldName, fieldValue, equalToField, equalToValue), businessErrors, lowErrors,ninBeneficiaire);
                	LOGGER.info(level, String.format("%s (%s) doit être égal à %s (%s)", fieldName, fieldValue, equalToField, equalToValue)+" NIN: "+ninBeneficiaire);
                	if ("H".equalsIgnoreCase(level)) {
                        beneficiaire.setFieldColor(fieldName, "red");
                        addStatus(beneficiaire, "METIER");
                        beneficiaire.setStatusBenefDesc(appendToStatusDesc(beneficiaire.getStatusBenefDesc(), "equalTo"));
                        beneficiaire.setColorBenef(resolveColor(beneficiaire.getStatusBenef()));
                    } else if ("L".equalsIgnoreCase(level)) {
                        beneficiaire.setFieldColor(fieldName, "orange");
                    }
                }
            }
        }

        //Validate "notFuture" (Field must not be in the future)
        if (ruleJson.has("notFuture") && ruleJson.get("notFuture").asBoolean()) {
            if (current.isAfter(LocalDate.now())) {
                addError(level, String.format("%s (%s) ne peut pas être une date future",fieldName, fieldValue), businessErrors, lowErrors,ninBeneficiaire);
                LOGGER.info(level, String.format("%s (%s) ne peut pas être une date future",fieldName, fieldValue)+" NIN: "+ninBeneficiaire);
                if ("H".equalsIgnoreCase(level)) {
                    beneficiaire.setFieldColor(fieldName, "red");
                    addStatus(beneficiaire, "METIER");
                    beneficiaire.setStatusBenefDesc(appendToStatusDesc(beneficiaire.getStatusBenefDesc(), "notFuture"));
                    beneficiaire.setColorBenef(resolveColor(beneficiaire.getStatusBenef()));
                } else if ("L".equalsIgnoreCase(level)) {
                    beneficiaire.setFieldColor(fieldName, "orange");
                }
            }
        }

        // Validate "after" (Field must be after another field)
        if (ruleJson.has("after")) {
            String afterField = ruleJson.get("after").asText();
            String afterValue = otherFields.get(afterField);

            if (afterValue != null) {
                //LocalDate comparison = parseDate(afterValue);
            	LocalDate comparison = parseDate(afterValue, afterField, businessErrors, lowErrors, level,ninBeneficiaire,beneficiaire);
                if (comparison != null && !current.isAfter(comparison)) {
                    addError(level, String.format("%s (%s) doit être après %s (%s)",fieldName, fieldValue, afterField, afterValue), businessErrors, lowErrors,ninBeneficiaire);
                    LOGGER.info(level, String.format("%s (%s) doit être après %s (%s)",fieldName, fieldValue, afterField, afterValue)+" , NIN: "+ninBeneficiaire);
                    if ("H".equalsIgnoreCase(level)) {
                        beneficiaire.setFieldColor(fieldName, "red");
                        addStatus(beneficiaire, "METIER");
                        beneficiaire.setStatusBenefDesc(appendToStatusDesc(beneficiaire.getStatusBenefDesc(), "after"));
                        beneficiaire.setColorBenef(resolveColor(beneficiaire.getStatusBenef()));
                    } else if ("L".equalsIgnoreCase(level)) {
                        beneficiaire.setFieldColor(fieldName, "orange");
                    }
                }
            }
        }

        // Validate "before" (Field must be before multiple other fields)
        if (ruleJson.has("before")) {
            for (JsonNode beforeField : ruleJson.get("before")) {
                String beforeValue = otherFields.get(beforeField.asText());

                if (beforeValue != null) {
                    //LocalDate comparison = parseDate(beforeValue);
                	LocalDate comparison = parseDate(beforeValue, beforeField.asText(), businessErrors, lowErrors, level,ninBeneficiaire,beneficiaire);
                    if (comparison != null && !current.isBefore(comparison)) {
                        addError(level, String.format("%s (%s) doit être avant %s (%s)",fieldName, fieldValue, beforeField.asText(), beforeValue), businessErrors, lowErrors,ninBeneficiaire);
                        LOGGER.info(level, String.format("%s (%s) doit être avant %s (%s)",fieldName, fieldValue, beforeField.asText(), beforeValue)+" , NIN: "+ninBeneficiaire);
                        if ("H".equalsIgnoreCase(level)) {
                            beneficiaire.setFieldColor(fieldName, "red");
                            addStatus(beneficiaire, "METIER");
                            beneficiaire.setStatusBenefDesc(appendToStatusDesc(beneficiaire.getStatusBenefDesc(), "before"));
                            beneficiaire.setColorBenef(resolveColor(beneficiaire.getStatusBenef()));
                        } else if ("L".equalsIgnoreCase(level)) {
                            beneficiaire.setFieldColor(fieldName, "orange");
                        }
                    }
                }
            }
        }
        
     // Validate "minDaysAfter" (Ensures DateRetour is at least X days after DateAllez)
        if (ruleJson.has("minDaysAfter")) {
            JsonNode minDaysAfter = ruleJson.get("minDaysAfter");
         //  Guard: key renamed or missing in DB → skip cleanly
            if (!minDaysAfter.has("referenceField") || !minDaysAfter.has("days")) {
                LOGGER.error("minDaysAfter rule is missing 'referenceField' or 'days' — règle ignorée pour {}", fieldName);
            }else {
            
	            String afterField = minDaysAfter.get("referenceField").asText();
	            int minDays = minDaysAfter.get("days").asInt();
	            String afterValue = otherFields.get(afterField);
	            boolean includeStart = minDaysAfter.has("includeStart") && minDaysAfter.get("includeStart").asBoolean();
	            boolean includeEnd = minDaysAfter.has("includeEnd") && minDaysAfter.get("includeEnd").asBoolean();
	
	            if (afterValue != null) {
	                LocalDate comparison = parseDate(afterValue, afterField, businessErrors, lowErrors, level, ninBeneficiaire,beneficiaire);
	                if (comparison != null ) {  //  removed 25/7/25 && ChronoUnit.DAYS.between(comparison, current) < minDays) {
	                	long daysBetween = ChronoUnit.DAYS.between(comparison, current);
	
	                    if (includeStart) daysBetween += 1;
	                    if (includeEnd) daysBetween += 1;
	                    if (daysBetween < minDays) {
	                    	addError(level, String.format("%s (%s) doit être au moins %d jours après %s (%s)", fieldName, fieldValue, minDays, afterField, afterValue),businessErrors, lowErrors, ninBeneficiaire);
	                        LOGGER.info(level, String.format("%s (%s) doit être au moins %d jours après %s (%s)", fieldName, fieldValue, minDays, afterField, afterValue)+" , NIN: "+ninBeneficiaire);
	                        if ("H".equalsIgnoreCase(level)) {
	                            beneficiaire.setFieldColor(fieldName, "red");
	                            addStatus(beneficiaire, "METIER");
	                            beneficiaire.setStatusBenefDesc(appendToStatusDesc(beneficiaire.getStatusBenefDesc(), "minDayAfter"));
	                            beneficiaire.setColorBenef(resolveColor(beneficiaire.getStatusBenef()));
	                        } else if ("L".equalsIgnoreCase(level)) {
	                            beneficiaire.setFieldColor(fieldName, "orange");
	                        }
	                    }
	                	
	                }
	            }
            
            }
        }
        
     // --- "minBusinessDaysBefore" rule ---
        if (ruleJson.has("minBusinessDaysBefore")) {
            //System.err.println("contain min business");
        	JsonNode minDaysRule = ruleJson.get("minBusinessDaysBefore");

        	if (minDaysRule == null || !minDaysRule.has("referenceField")) {
                LOGGER.warn("minBusinessDaysBefore: 'referenceField' manquant pour le champ {}", fieldName);
            } else if (current == null) { // ✅ guard #1
                LOGGER.warn("minBusinessDaysBefore: date courante (current) est null pour le champ {}", fieldName);
            } else if (otherFields == null) { // ✅ guard #2
                LOGGER.warn("minBusinessDaysBefore: otherFields est null pour le champ {}", fieldName);
            }
        	
            if (minDaysRule != null && minDaysRule.has("referenceField")) {
                String refField = minDaysRule.get("referenceField").asText();
                String refValue = otherFields.get(refField);

                if (refValue != null) {
                    LocalDate referenceDate = parseDate(refValue, refField, businessErrors, lowErrors, level, ninBeneficiaire,beneficiaire);
                    if (referenceDate != null) {
                    	//System.err.println("refe date not null");
                    	int minDays = minDaysRule.has("minDays") ? minDaysRule.get("minDays").asInt() : 0;
                    	
//System.err.println("min days: "+minDays);
                        // Parse weekend
                        Set<DayOfWeek> weekendDays = new HashSet<>(Arrays.asList(DayOfWeek.FRIDAY, DayOfWeek.SATURDAY));
                        if (ruleJson.has("weekend") && ruleJson.get("weekend").isArray()) {
                            weekendDays.clear();
                            for (JsonNode w : ruleJson.get("weekend")) {
                                try {
                                    weekendDays.add(DayOfWeek.valueOf(w.asText().toUpperCase()));
                                } catch (IllegalArgumentException e) {
                                    //System.err.println("Invalid weekend day in ruleJson: " + w.asText());
                                	LOGGER.info("Invalid weekend day in ruleJson: " + w.asText());
                                }
                            }
                        }

                        // Parse holidays
						/*
						 * Set<LocalDate> holidays = new HashSet<>(); if (ruleJson.has("holidays") &&
						 * ruleJson.get("holidays").isArray()) { for (JsonNode h :
						 * ruleJson.get("holidays")) { try { holidays.add(LocalDate.parse(h.asText()));
						 * } catch (DateTimeParseException e) {
						 * //System.err.println("Invalid holiday date in ruleJson: " + h.asText());
						 * LOGGER.info("Invalid holiday date in ruleJson: " + h.asText()); } } }
						 */
                        Set<LocalDate> holidays = parseHolidays(ruleJson, current);  // added 23/6/25 for data like: yyyy-07-05
                     //   System.out.println("holi: " + holidays);

                        boolean includeBaseDate = minDaysRule.has("includeBaseDate") && minDaysRule.get("includeBaseDate").asBoolean();
                    	LocalDate date = includeBaseDate ? current : current.plusDays(1);
                        boolean isValid = isMinBusinessDaysBefore(date, referenceDate, minDays, weekendDays, holidays);
                        if (!isValid) {
                            addError(level,
                                String.format("La date %s (%s) doit précéder la date %s (%s) d’au moins %d jours ouvrés",fieldName, fieldValue, refField, refValue, minDays),
                                businessErrors, lowErrors, ninBeneficiaire);
                            LOGGER.info(String.format("La date %s (%s) doit précéder la date %s (%s) d’au moins %d jours ouvrés",fieldName, fieldValue, refField, refValue, minDays)+", NIN: "+ninBeneficiaire);
                            if ("H".equalsIgnoreCase(level)) {
                                beneficiaire.setFieldColor(fieldName, "red");
                                addStatus(beneficiaire, "METIER");
                                beneficiaire.setStatusBenefDesc(appendToStatusDesc(beneficiaire.getStatusBenefDesc(), "minBusinessDaysBefore"));
                                beneficiaire.setColorBenef(resolveColor(beneficiaire.getStatusBenef()));
                            } else if ("L".equalsIgnoreCase(level)) {
                                beneficiaire.setFieldColor(fieldName, "orange");
                            }
                        }
                    }
                }
            }
        }  
        
     // notPast → date must be today or future
        if (ruleJson.has("notPast") && ruleJson.get("notPast").asBoolean()) {
            if (fieldValue != null) {
                LocalDate parseField = parseDate(fieldValue, fieldName, businessErrors, lowErrors, level, ninBeneficiaire, beneficiaire);
                if (parseField != null) {
                    LocalDate today = LocalDate.now();
                    if (parseField.isBefore(today)) {
                        addError(level, fieldName + " (" + fieldValue + ") ne doit pas être dans le passé.",  businessErrors, lowErrors, ninBeneficiaire);
                        LOGGER.info(level, fieldName + " (" + fieldValue + ") ne doit pas être dans le passé. NIN: " + ninBeneficiaire);
                        if ("H".equalsIgnoreCase(level)) {
                            beneficiaire.setFieldColor(fieldName, "red");
                            addStatus(beneficiaire, "METIER");
                            beneficiaire.setStatusBenefDesc(appendToStatusDesc(beneficiaire.getStatusBenefDesc(), "notPast"));
                            beneficiaire.setColorBenef(resolveColor(beneficiaire.getStatusBenef()));
                        } else if ("L".equalsIgnoreCase(level)) {
                            beneficiaire.setFieldColor(fieldName, "orange");
                        }
                    }
                }
            }
        }

        // notToday → date must not be today
        if (ruleJson.has("notToday") && ruleJson.get("notToday").asBoolean()) {
            if (fieldValue != null) {
                LocalDate parseField = parseDate(fieldValue, fieldName, businessErrors, lowErrors, level, ninBeneficiaire, beneficiaire);
                if (parseField != null) {
                    LocalDate today = LocalDate.now();
                    if (parseField.isEqual(today)) {
                        addError(level, fieldName + " (" + fieldValue + ") ne doit pas être la date d'aujourd'hui.",
                                businessErrors, lowErrors, ninBeneficiaire);
                        LOGGER.info(level, fieldName + " (" + fieldValue + ") ne doit pas être aujourd'hui. NIN: " + ninBeneficiaire);
                        if ("H".equalsIgnoreCase(level)) {
                            beneficiaire.setFieldColor(fieldName, "red");
                            addStatus(beneficiaire, "METIER");
                            beneficiaire.setStatusBenefDesc(appendToStatusDesc(beneficiaire.getStatusBenefDesc(), "notToday"));
                            beneficiaire.setColorBenef(resolveColor(beneficiaire.getStatusBenef()));
                        } else if ("L".equalsIgnoreCase(level)) {
                            beneficiaire.setFieldColor(fieldName, "orange");
                        }
                    }
                }
            }
        }

     // --- "notWeekend" rule ---
		/*
		 * { "notWeekend": true, "weekend": ["FRIDAY", "SATURDAY"] }
		 */

        if (ruleJson.has("notWeekend") && ruleJson.get("notWeekend").asBoolean()) {
            if (current != null) {
                // Default weekend: Friday & Saturday
                Set<DayOfWeek> weekendDays = new HashSet<>(Arrays.asList(DayOfWeek.FRIDAY, DayOfWeek.SATURDAY));

                if (ruleJson.has("weekend") && ruleJson.get("weekend").isArray()) {
                    weekendDays.clear();
                    for (JsonNode w : ruleJson.get("weekend")) {
                        try {
                            weekendDays.add(DayOfWeek.valueOf(w.asText().toUpperCase()));
                        } catch (IllegalArgumentException e) {
                            LOGGER.warn("Invalid weekend day in ruleJson: " + w.asText());
                        }
                    }
                }

                if (weekendDays.contains(current.getDayOfWeek())) {
                    addError(level,
                        String.format("%s (%s) ne doit pas tomber un jour de weekend", fieldName, fieldValue),
                        businessErrors, lowErrors, ninBeneficiaire);
                    LOGGER.info(String.format("%s (%s) ne doit pas être un jour de weekend", fieldName, fieldValue) + ", NIN: " + ninBeneficiaire);
                    if ("H".equalsIgnoreCase(level)) {
                        beneficiaire.setFieldColor(fieldName, "red");
                        addStatus(beneficiaire, "METIER");
                        beneficiaire.setStatusBenefDesc(appendToStatusDesc(beneficiaire.getStatusBenefDesc(), "notWeekend"));
                        beneficiaire.setColorBenef(resolveColor(beneficiaire.getStatusBenef()));
                    } else if ("L".equalsIgnoreCase(level)) {
                        beneficiaire.setFieldColor(fieldName, "orange");
                    }
                }
            }
        }

     // --- "minDaysFromNow" rule ---
		/*
		 * { "minDaysFromNow": 2 }
		 */
        if (ruleJson.has("minDaysFromNow")) {
            int minDays = ruleJson.get("minDaysFromNow").asInt();
            if (current != null) {
                LocalDate today = LocalDate.now();
                long actualDays = ChronoUnit.DAYS.between(today, current);

                if (actualDays < minDays) {
                    addError(level,
                        String.format("%s (%s) doit être au moins dans %d jours à partir d'aujourd'hui", fieldName, fieldValue, minDays),
                        businessErrors, lowErrors, ninBeneficiaire);
                    LOGGER.info(String.format("%s (%s) doit être au moins dans %d jours à partir d'aujourd'hui", fieldName, fieldValue, minDays) + ", NIN: " + ninBeneficiaire);
                    if ("H".equalsIgnoreCase(level)) {
                        beneficiaire.setFieldColor(fieldName, "red");
                        addStatus(beneficiaire, "METIER");
                        beneficiaire.setStatusBenefDesc(appendToStatusDesc(beneficiaire.getStatusBenefDesc(), "minDaysFromNow"));
                        beneficiaire.setColorBenef(resolveColor(beneficiaire.getStatusBenef()));
                    } else if ("L".equalsIgnoreCase(level)) {
                        beneficiaire.setFieldColor(fieldName, "orange");
                    }
                }
            }
        }
        
        // ---  notBeforeNow
		/*
		 * { "notBeforeNow": true }
		 */

        if (ruleJson.has("notBeforeNow") && ruleJson.get("notBeforeNow").asBoolean()) {
            if (current != null && current.isBefore(LocalDate.now())) {
                addError(level,
                    String.format("%s (%s) ne doit pas être antérieur à aujourd'hui", fieldName, fieldValue),
                    businessErrors, lowErrors, ninBeneficiaire);
                LOGGER.info(String.format("%s (%s) est avant aujourd'hui", fieldName, fieldValue) + ", NIN: " + ninBeneficiaire);
                if ("H".equalsIgnoreCase(level)) {
                    beneficiaire.setFieldColor(fieldName, "red");
                    addStatus(beneficiaire, "METIER");
                    beneficiaire.setStatusBenefDesc(appendToStatusDesc(beneficiaire.getStatusBenefDesc(), "notBeforeNow"));
                    beneficiaire.setColorBenef(resolveColor(beneficiaire.getStatusBenef()));
                } else if ("L".equalsIgnoreCase(level)) {
                    beneficiaire.setFieldColor(fieldName, "orange");
                }
            }
        }
       // ---  maxDaysFromNow
		/*
		 * { "maxDaysFromNow": 30 }
		 */
        if (ruleJson.has("maxDaysFromNow")) {
            int maxDays = ruleJson.get("maxDaysFromNow").asInt();
            if (current != null) {
                LocalDate today = LocalDate.now();
                long daysBetween = ChronoUnit.DAYS.between(today, current);
                if (daysBetween > maxDays) {
                    addError(level,
                        String.format("%s (%s) ne doit pas être plus de %d jours après aujourd’hui", fieldName, fieldValue, maxDays),
                        businessErrors, lowErrors, ninBeneficiaire);
                    LOGGER.info(String.format("%s (%s) dépasse le maximum de %d jours après aujourd'hui", fieldName, fieldValue, maxDays) + ", NIN: " + ninBeneficiaire);
                    if ("H".equalsIgnoreCase(level)) {
                        beneficiaire.setFieldColor(fieldName, "red");
                        addStatus(beneficiaire, "METIER");
                        beneficiaire.setStatusBenefDesc(appendToStatusDesc(beneficiaire.getStatusBenefDesc(), "maxDaysFromNow"));
                        beneficiaire.setColorBenef(resolveColor(beneficiaire.getStatusBenef()));
                    } else if ("L".equalsIgnoreCase(level)) {
                        beneficiaire.setFieldColor(fieldName, "orange");
                    }
                }
            }
        }
      // ---- notHoliday 
		/*
		 * { "notHoliday": true, "holidays": ["2025-07-05", "2025-11-01"] }
		 */

        if (ruleJson.has("notHoliday") && ruleJson.get("notHoliday").asBoolean()) {
            Set<LocalDate> holidays = new HashSet<>();
            if (ruleJson.has("holidays") && ruleJson.get("holidays").isArray()) {
                for (JsonNode h : ruleJson.get("holidays")) {
                    try {
                        holidays.add(LocalDate.parse(h.asText()));
                    } catch (DateTimeParseException e) {
                        LOGGER.warn("Invalid holiday date in ruleJson: " + h.asText());
                    }
                }
            }

            if (current != null && holidays.contains(current)) {
                addError(level,
                    String.format("%s (%s) ne doit pas être un jour férié", fieldName, fieldValue),
                    businessErrors, lowErrors, ninBeneficiaire);
                LOGGER.info(String.format("%s (%s) est un jour férié", fieldName, fieldValue) + ", NIN: " + ninBeneficiaire);
                if ("H".equalsIgnoreCase(level)) {
                    beneficiaire.setFieldColor(fieldName, "red");
                    addStatus(beneficiaire, "METIER");
                    beneficiaire.setStatusBenefDesc(appendToStatusDesc(beneficiaire.getStatusBenefDesc(), "notHoliday"));
                    beneficiaire.setColorBenef(resolveColor(beneficiaire.getStatusBenef()));
                } else if ("L".equalsIgnoreCase(level)) {
                    beneficiaire.setFieldColor(fieldName, "orange");
                }
            }
        }
        
        // ---  max Business Days After
		/*
		 * { "weekend": ["FRIDAY", "SATURDAY"], "holidays": ["2025-07-05",
		 * "2026-05-01"], "maxBusinessDaysAfter": { "referenceField":
		 * "DateOctroiChange", "days": 5 } }
		 */
        if (ruleJson.has("maxBusinessDaysAfter")) {
            JsonNode maxDaysRule = ruleJson.get("maxBusinessDaysAfter");
            if (maxDaysRule != null && maxDaysRule.has("referenceField")) {
                String refField = maxDaysRule.get("referenceField").asText();
                String refValue = otherFields.get(refField);
                
                boolean includeStart = maxDaysRule.has("includeStart") && maxDaysRule.get("includeStart").asBoolean();
                boolean includeEnd = maxDaysRule.has("includeEnd") && maxDaysRule.get("includeEnd").asBoolean();

                if (refValue != null && current != null) {
                    LocalDate referenceDate = parseDate(refValue, refField, businessErrors, lowErrors, level, ninBeneficiaire, beneficiaire);
                    if (referenceDate != null) {
                        int maxDays = maxDaysRule.has("days") ? maxDaysRule.get("days").asInt() : 0;

                        // Weekends
                        Set<DayOfWeek> weekendDays = new HashSet<>(Arrays.asList(DayOfWeek.FRIDAY, DayOfWeek.SATURDAY));
                        if (ruleJson.has("weekend") && ruleJson.get("weekend").isArray()) {
                            weekendDays.clear();
                            for (JsonNode w : ruleJson.get("weekend")) {
                                try {
                                    weekendDays.add(DayOfWeek.valueOf(w.asText().toUpperCase()));
                                } catch (IllegalArgumentException e) {
                                    LOGGER.warn("Invalid weekend day in ruleJson: " + w.asText());
                                }
                            }
                        }

                        // Holidays
						/*
						 * Set<LocalDate> holidays = new HashSet<>(); if (ruleJson.has("holidays") &&
						 * ruleJson.get("holidays").isArray()) { for (JsonNode h :
						 * ruleJson.get("holidays")) { try { holidays.add(LocalDate.parse(h.asText()));
						 * } catch (DateTimeParseException e) {
						 * LOGGER.warn("Invalid holiday date in ruleJson: " + h.asText()); } } }
						 */
                        Set<LocalDate> holidays = parseHolidays(ruleJson, current);
LocalDate date= includeStart ? current:current.plusDays(1);
                        boolean isValid = isMaxBusinessDaysAfter(date, referenceDate, maxDays, weekendDays, holidays);
                        if (!isValid) {
                            addError(level,
                                String.format("La date %s (%s) ne doit pas dépasser %d jours ouvrés après %s (%s)", fieldName, fieldValue, maxDays, refField, refValue),
                                businessErrors, lowErrors, ninBeneficiaire);
                            LOGGER.info(String.format("maxBusinessDaysAfter failed: %s > %d jours ouvrés", fieldName, maxDays) + ", NIN: " + ninBeneficiaire);
                            if ("H".equalsIgnoreCase(level)) {
                                beneficiaire.setFieldColor(fieldName, "red");
                                addStatus(beneficiaire, "METIER");
                                beneficiaire.setStatusBenefDesc(appendToStatusDesc(beneficiaire.getStatusBenefDesc(), "maxBusinessDaysAfter"));
                                beneficiaire.setColorBenef(resolveColor(beneficiaire.getStatusBenef()));
                            } else if ("L".equalsIgnoreCase(level)) {
                                beneficiaire.setFieldColor(fieldName, "orange");
                            }
                        }
                    }
                }
            }
        }

        // ---  max Days After
		/*
		 * { "maxDaysAfter": { "field": "DateOctroiChange", "days": 7 } }
		 */

        if (ruleJson.has("maxDaysAfter")) {
            JsonNode maxDaysAfter = ruleJson.get("maxDaysAfter");
            String afterField = maxDaysAfter.get("referenceField").asText();
            int maxDays = maxDaysAfter.get("days").asInt();
            String afterValue = otherFields.get(afterField);
            boolean includeStart = maxDaysAfter.has("includeStart") && maxDaysAfter.get("includeStart").asBoolean();
            boolean includeEnd = maxDaysAfter.has("includeEnd") && maxDaysAfter.get("includeEnd").asBoolean();

            if (afterValue != null && current != null) {
                LocalDate comparison = parseDate(afterValue, afterField, businessErrors, lowErrors, level, ninBeneficiaire, beneficiaire);
                if (comparison != null ) { // removed 25/7/25 && ChronoUnit.DAYS.between(comparison, current) > maxDays) {
                    
                	long daysBetween = ChronoUnit.DAYS.between(comparison, current);

                    if (includeStart) daysBetween += 1;
                    if (includeEnd) daysBetween += 1;
                    if (daysBetween > maxDays) {
                    	addError(level,
                                String.format("%s (%s) ne doit pas dépasser %d jours après %s (%s)", fieldName, fieldValue, maxDays, afterField, afterValue),
                                businessErrors, lowErrors, ninBeneficiaire);
                            LOGGER.info(String.format("%s (%s) dépasse maxDaysAfter: %d jours après %s (%s)", fieldName, fieldValue, maxDays, afterField, afterValue) + ", NIN: " + ninBeneficiaire);
                            if ("H".equalsIgnoreCase(level)) {
                                beneficiaire.setFieldColor(fieldName, "red");
                                addStatus(beneficiaire, "METIER");
                                beneficiaire.setStatusBenefDesc(appendToStatusDesc(beneficiaire.getStatusBenefDesc(), "maxDaysAfter"));
                                beneficiaire.setColorBenef(resolveColor(beneficiaire.getStatusBenef()));
                            } else if ("L".equalsIgnoreCase(level)) {
                                beneficiaire.setFieldColor(fieldName, "orange");
                            }
                    	
                    }
                    
                	
                }
            }
        }
        // --- min Business Days After
		/*
		 * { "weekend": ["FRIDAY", "SATURDAY"], "holidays": ["2025-07-05",
		 * "2026-05-01"], "minBusinessDaysAfter": { "referenceField":
		 * "DateOctroiChange", "minDays": 3 } }
		 */

        if (ruleJson.has("minBusinessDaysAfter")) {
            JsonNode minDaysRule = ruleJson.get("minBusinessDaysAfter");
            if (minDaysRule != null && minDaysRule.has("referenceField")) {
                String refField = minDaysRule.get("referenceField").asText();
                String refValue = otherFields.get(refField);

                if (refValue != null && current != null) {
                    LocalDate referenceDate = parseDate(refValue, refField, businessErrors, lowErrors, level, ninBeneficiaire, beneficiaire);
                    if (referenceDate != null) {
                        int minDays = minDaysRule.has("minDays") ? minDaysRule.get("minDays").asInt() : 0;

                        // Weekends
                        Set<DayOfWeek> weekendDays = new HashSet<>(Arrays.asList(DayOfWeek.FRIDAY, DayOfWeek.SATURDAY));
                        if (ruleJson.has("weekend") && ruleJson.get("weekend").isArray()) {
                            weekendDays.clear();
                            for (JsonNode w : ruleJson.get("weekend")) {
                                try {
                                    weekendDays.add(DayOfWeek.valueOf(w.asText().toUpperCase()));
                                } catch (IllegalArgumentException e) {
                                    LOGGER.warn("Invalid weekend day in ruleJson: " + w.asText());
                                }
                            }
                        }

                        // Holidays
						/*
						 * Set<LocalDate> holidays = new HashSet<>(); if (ruleJson.has("holidays") &&
						 * ruleJson.get("holidays").isArray()) { for (JsonNode h :
						 * ruleJson.get("holidays")) { try { holidays.add(LocalDate.parse(h.asText()));
						 * } catch (DateTimeParseException e) {
						 * LOGGER.warn("Invalid holiday date in ruleJson: " + h.asText()); } } }
						 */
                        Set<LocalDate> holidays = parseHolidays(ruleJson, current);
                        boolean includeBaseDate = minDaysRule.has("includeBaseDate") && minDaysRule.get("includeBaseDate").asBoolean();
                        current = includeBaseDate ? current : current.plusDays(1);
//System.err.println("min business current: "+current);
                        boolean isValid = isMinBusinessDaysAfter(current, referenceDate, minDays, weekendDays, holidays);
                        if (!isValid) {
                            addError(level,
                                String.format("La date %s (%s) doit être au moins %d jours ouvrés après %s (%s)", fieldName, fieldValue, minDays, refField, refValue),
                                businessErrors, lowErrors, ninBeneficiaire);
                            LOGGER.info(String.format("minBusinessDaysAfter failed: %s < %d jours ouvrés après %s", fieldName, minDays, refField) + ", NIN: " + ninBeneficiaire);
                            if ("H".equalsIgnoreCase(level)) {
                                beneficiaire.setFieldColor(fieldName, "red");
                                addStatus(beneficiaire, "METIER");
                                beneficiaire.setStatusBenefDesc(appendToStatusDesc(beneficiaire.getStatusBenefDesc(), "minBusinessDaysAfter"));
                                beneficiaire.setColorBenef(resolveColor(beneficiaire.getStatusBenef()));
                            } else if ("L".equalsIgnoreCase(level)) {
                                beneficiaire.setFieldColor(fieldName, "orange");
                            }
                        }
                    }
                }
            }
        }


     // --- minDaysBefore ---
		/*
		 * { "minDaysBefore": { "referenceField": "DateAllez", "days": 2 } }
		 */

        if (ruleJson.has("minDaysBefore")) {
            JsonNode minBeforeRule = ruleJson.get("minDaysBefore");
            if (minBeforeRule.has("referenceField") && minBeforeRule.has("days")) {
                String refField = minBeforeRule.get("referenceField").asText();
                int minDays = minBeforeRule.get("days").asInt();
                String refValue = otherFields.get(refField);

                if (refValue != null && current != null) {
                    LocalDate referenceDate = parseDate(refValue, refField, businessErrors, lowErrors, level, ninBeneficiaire, beneficiaire);
                    if (referenceDate != null) {
                        long diff = ChronoUnit.DAYS.between(current, referenceDate);
                        if (diff < minDays) {
                            addError(level,
                                String.format("La date %s (%s) doit être au moins %d jours avant la date %s (%s)",
                                              fieldName, fieldValue, minDays, refField, refValue),
                                businessErrors, lowErrors, ninBeneficiaire);
                            LOGGER.info(String.format("minDaysBefore violation: %s -> %s < %d jours", fieldName, refField, minDays));
                            if ("H".equalsIgnoreCase(level)) {
                                beneficiaire.setFieldColor(fieldName, "red");
                                addStatus(beneficiaire, "METIER");
                                beneficiaire.setStatusBenefDesc(appendToStatusDesc(beneficiaire.getStatusBenefDesc(), "minDaysBefore"));
                                beneficiaire.setColorBenef(resolveColor(beneficiaire.getStatusBenef()));
                            } else if ("L".equalsIgnoreCase(level)) {
                                beneficiaire.setFieldColor(fieldName, "orange");
                            }
                        }
                    }
                }
            }
        }

        // --- maxDaysBefore ---
		/*
		 * { "maxDaysBefore": { "referenceField": "DateOctroiChange", "days": 36500 } }
		 */
        if (ruleJson.has("maxDaysBefore")) {
            JsonNode maxBeforeRule = ruleJson.get("maxDaysBefore");
            if (maxBeforeRule.has("referenceField") && maxBeforeRule.has("days")) {
                String refField = maxBeforeRule.get("referenceField").asText();
                int maxDays = maxBeforeRule.get("days").asInt();
                String refValue = otherFields.get(refField);

                if (refValue != null && current != null) {
                    LocalDate referenceDate = parseDate(refValue, refField, businessErrors, lowErrors, level, ninBeneficiaire, beneficiaire);
                    if (referenceDate != null) {
                        long diff = ChronoUnit.DAYS.between(current, referenceDate);
                        if (diff > maxDays) {
                            addError(level,
                                String.format("La date %s (%s) ne doit pas être plus de %d jours avant la date %s (%s)",
                                              fieldName, fieldValue, maxDays, refField, refValue),
                                businessErrors, lowErrors, ninBeneficiaire);
                            LOGGER.info(String.format("maxDaysBefore violation: %s -> %s > %d jours", fieldName, refField, maxDays));
                            if ("H".equalsIgnoreCase(level)) {
                                beneficiaire.setFieldColor(fieldName, "red");
                                addStatus(beneficiaire, "METIER");
                                beneficiaire.setStatusBenefDesc(appendToStatusDesc(beneficiaire.getStatusBenefDesc(), "maxDaysBefore"));
                                beneficiaire.setColorBenef(resolveColor(beneficiaire.getStatusBenef()));
                            } else if ("L".equalsIgnoreCase(level)) {
                                beneficiaire.setFieldColor(fieldName, "orange");
                            }
                        }
                    }
                }
            }
        }



    }
    
    private boolean isMinBusinessDaysAfter(LocalDate baseDate, LocalDate refDate, int minBusinessDays,  Set<DayOfWeek> weekendDays, Set<LocalDate> holidays) {
	int businessDays = 0;
	LocalDate date = refDate;// removed 27/7/25 .plusDays(1); // commence après la date de référence
	
		while (date.isBefore(baseDate) || date.isEqual(baseDate)) {
			 DayOfWeek dow = date.getDayOfWeek();
				if (!weekendDays.contains(dow) && !holidays.contains(date)) {
				businessDays++;
				}
			  date = date.plusDays(1);
		}
		
		LOGGER.info("Is min business after: " + (businessDays >= minBusinessDays) + " | businessDays=" + businessDays);
		return businessDays >= minBusinessDays;
	}

    private boolean isMinBusinessDaysBefore(LocalDate baseDate, LocalDate refDate, int minBusinessDays,  Set<DayOfWeek> weekendDays, Set<LocalDate> holidays) {
				int businessDays = 0;
				 LocalDate date = baseDate;
				// removed 25/7/25  LocalDate date = baseDate.plusDays(1); // skip base date
				//System.err.println("is business date: "+date); System.err.println("refDate: "+refDate);
				while (date.isBefore(refDate)) {
					DayOfWeek dow = date.getDayOfWeek();
					if (!weekendDays.contains(dow) && !holidays.contains(date)) {
					businessDays++;
					}
				 date = date.plusDays(1);
				}
				//System.err.println("is business min: "+(businessDays >= minBusinessDays));
			//  removed 22/05/25LOGGER.info("Is business min, Business Day: "+businessDays +", and Min Rule: "+minBusinessDays);
				LOGGER.info("Is business min: "+(businessDays >= minBusinessDays));
				return businessDays >= minBusinessDays;
		}
    private boolean isMaxBusinessDaysAfter(LocalDate baseDate, LocalDate refDate, int maxBusinessDays,  Set<DayOfWeek> weekendDays, Set<LocalDate> holidays) {
		int businessDays = 0;
		LocalDate date = refDate;
		
		while (date.isBefore(baseDate)) {
		 DayOfWeek dow = date.getDayOfWeek();
			if (!weekendDays.contains(dow) && !holidays.contains(date)) {
			 businessDays++;
			}
		 date = date.plusDays(1);
		}
		
		LOGGER.info("Is max business: " + (businessDays <= maxBusinessDays) + " | businessDays=" + businessDays);
		return businessDays <= maxBusinessDays;
	}

    private Set<LocalDate> parseHolidays(JsonNode ruleJson, LocalDate baseDate) {
        Set<LocalDate> holidays = new HashSet<>();
        if (ruleJson.has("holidays") && ruleJson.get("holidays").isArray()) {
            for (JsonNode h : ruleJson.get("holidays")) {
                String dateStr = h.asText().trim();
                //System.err.println("parseHolidays dateSTR: "+dateStr);
                try {
                    if (dateStr.startsWith("yyyy-")) {
                        // Ex: "yyyy-07-05" → adapte à l’année de baseDate
                    	//System.err.println("yes yyyy- ");
                        String[] parts = dateStr.split("-");
                        if (parts.length == 3) {
                            int year = baseDate != null ? baseDate.getYear() : LocalDate.now().getYear();
                            int month = Integer.parseInt(parts[1]);
                            int day = Integer.parseInt(parts[2]);
                            //System.err.println("yes length 3, year part: "+year+", month: "+month+", day: "+day);
                            holidays.add(LocalDate.of(year, month, day));
                            holidays.add(LocalDate.of(year + 1, month, day));
                        } else {
                            LOGGER.info("Invalid fixed-date holiday format: " + dateStr);
                        }
                    } else {
                        // Format complet classique (ex: "2025-09-15")
                   //System.err.println("format complet classique: "+dateStr);
                        holidays.add(LocalDate.parse(dateStr));
                    }
                } catch (Exception e) {
                    LOGGER.info("Invalid holiday date in ruleJson: " + dateStr);
                }
            }
        }
        return holidays;
    }

      
    
    private void validateConditionalMontant_new(String fieldValue, JsonNode ruleJson, Map<String, String> otherFields, String level, List<String> businessErrors, List<String> lowErrors, String ninBeneficiaire,Beneficiaire beneficiaire
    		,String fieldName,List<String> liCodeMon, BigDecimal coursVenteEURDB) {
        // Validate Montant fieldValue
    	String monnaie = otherFields.get("Monnaie");
        //System.err.println("monnaie: "+monnaie);
        //System.err.println("validate field: "+fieldName+" , with value: "+fieldValue+" , and monnaie: "+monnaie);
    //  removed 22/05/25LOGGER.info("validate field: "+fieldName+" , with value: "+fieldValue+" , and monnaie: "+monnaie);        
        
    	if (ruleJson.has("validateMandatory") && ruleJson.get("validateMandatory").asBoolean()) {	
	    	if (fieldValue == null || fieldValue.trim().isEmpty()) {
	            //System.err.println("Warning: Montant is missing or empty for NIN: " + ninBeneficiaire);
	    		LOGGER.info("X Critical : Montant is missing or empty for NIN: " + ninBeneficiaire);
	            addError(level, ruleJson.get("validateMandatoryMessage").asText(), businessErrors, lowErrors, ninBeneficiaire);
	            if ("H".equalsIgnoreCase(level)) {
                    beneficiaire.setFieldColor(fieldName, "red");
                    addStatus(beneficiaire, "METIER");
                    beneficiaire.setStatusBenefDesc(appendToStatusDesc(beneficiaire.getStatusBenefDesc(), "montant_vide"));
                    beneficiaire.setColorBenef(resolveColor(beneficiaire.getStatusBenef()));
                } else if ("L".equalsIgnoreCase(level)) {
                    beneficiaire.setFieldColor(fieldName, "orange");
                }
	            return;
	        }
    	}
       
        
       // boolean adjustDecimals = ruleJson.has("AdjustDecimals") && ruleJson.get("AdjustDecimals").asBoolean();
        
        // Ensure Montant is a valid multiple of 50 and has no decimal part
		/*
		 * System.err.println("validate montant: "+isValidMontant(montantMonnaie)); if
		 * (!isValidMontant(montantMonnaie)) { addError(level, String.
		 * format("Montant %s doit être un multiple de 50 et ne doit pas contenir de décimales."
		 * , montantMonnaie), businessErrors, lowErrors, ninBeneficiaire); }
		 */
        
     // **Step 1: Check for "conditional"**
        if (ruleJson.has("conditional") ) {
        	//System.err.println("rule have condiftional");
        	JsonNode conditional = ruleJson.get("conditional");
            // removed 18/7/25 String monnaie = otherFields.get("Monnaie");
            if(!liCodeMon.contains(monnaie)) {
            	LOGGER.info("X Critical : Monnaie {} is missing or empty for NIN {} " ,monnaie, ninBeneficiaire);
            	beneficiaire.setMonnaie("EUR");
            	addError(level, "La Monnaie - "+monnaie+" - n'est pas valide", businessErrors, lowErrors, ninBeneficiaire);
            	if ("H".equalsIgnoreCase(level)) {
                    beneficiaire.setFieldColor("Monnaie", "red");
                    addStatus(beneficiaire, "METIER");
                    beneficiaire.setStatusBenefDesc(appendToStatusDesc(beneficiaire.getStatusBenefDesc(), "monnaie_Inva"));
                    beneficiaire.setColorBenef(resolveColor(beneficiaire.getStatusBenef()));
                } else if ("L".equalsIgnoreCase(level)) {
                    beneficiaire.setFieldColor("Monnaie", "orange");
                }
            }
            int age = Integer.parseInt(otherFields.get("age"));

            if (conditional != null && conditional.has("monnaie")) {
            	//System.err.println("condiotional has monnaie");
            	String expectedMonnaie = conditional.get("monnaie").asText();
                // If "monnaie" is EUR, apply EUR-specific validation
                if (expectedMonnaie !=null && expectedMonnaie.equals(monnaie)) {
                	//System.err.println("expected "+expectedMonnaie+", equal monnaie: "+monnaie); 
                	// Convert Montant safely
                    BigDecimal montantMonnaie;
                    try {
                        montantMonnaie = new BigDecimal(fieldValue);
                    } catch (NumberFormatException e) {
                       LOGGER.info("X Critical : Montant contains invalid characters: " + fieldValue + " (NIN: " + ninBeneficiaire + ")");// System.err.println("Error: Montant contains invalid characters: " + fieldValue + " (NIN: " + ninBeneficiaire + ")");
                        addError(level, "Montant doit être un nombre valide.", businessErrors, lowErrors, ninBeneficiaire);
                        if ("H".equalsIgnoreCase(level)) {
                            beneficiaire.setFieldColor(fieldName, "red");
                            addStatus(beneficiaire, "METIER");
                            beneficiaire.setStatusBenefDesc(appendToStatusDesc(beneficiaire.getStatusBenefDesc(), "montant_Inva"));
                            beneficiaire.setColorBenef(resolveColor(beneficiaire.getStatusBenef()));
                        } else if ("L".equalsIgnoreCase(level)) {
                            beneficiaire.setFieldColor(fieldName, "orange");
                        }
                        return;
                    }
                    
                 // --- MULTIPLE OF 50 ---
                    if (ruleJson.has("validateMultipleOf50")) {
                        JsonNode multipleOf50Node = ruleJson.get("validateMultipleOf50");
                        boolean enabled = multipleOf50Node.has("enabled") && multipleOf50Node.get("enabled").asBoolean();
                        String checkLevel = multipleOf50Node.has("level") ? multipleOf50Node.get("level").asText() : level; // fallback to main level

                        if (enabled && !isMultipleOf50(montantMonnaie)) {
                            LOGGER.info(String.format(checkLevel + ", Montant %s doit être un multiple de 50.", fieldValue) + ", NIN: " + ninBeneficiaire);
                            addError(checkLevel, String.format("Montant %s doit être un multiple de 50.", fieldValue),
                                     businessErrors, lowErrors, ninBeneficiaire);

                            if ("H".equalsIgnoreCase(checkLevel)) {
                                beneficiaire.setFieldColor(fieldName, "red");
                                addStatus(beneficiaire, "METIER");
                                beneficiaire.setStatusBenefDesc(appendToStatusDesc(beneficiaire.getStatusBenefDesc(), "montant_Mul50"));
                                beneficiaire.setColorBenef(resolveColor(beneficiaire.getStatusBenef()));
                            } else if ("L".equalsIgnoreCase(checkLevel)) {
                                beneficiaire.setFieldColor(fieldName, "orange");
                            }
                        }
                    }

                    // --- NO DECIMAL ---
                    if (ruleJson.has("validateNoDecimal")) {
                        JsonNode noDecimalNode = ruleJson.get("validateNoDecimal");
                        boolean enabled = noDecimalNode.has("enabled") && noDecimalNode.get("enabled").asBoolean();
                        String checkLevel = noDecimalNode.has("level") ? noDecimalNode.get("level").asText() : level;

                        if (enabled && hasDecimalPart(montantMonnaie)) {
                            LOGGER.info(String.format(checkLevel + ", Montant %s ne doit pas contenir de décimales, sauf si celles-ci sont égales à 00.", fieldValue) + ", NIN: " + ninBeneficiaire);
                            addError(checkLevel, String.format("Montant %s ne doit pas contenir de décimales, sauf si celles-ci sont égales à 00.", fieldValue),
                                     businessErrors, lowErrors, ninBeneficiaire);

                            if ("H".equalsIgnoreCase(checkLevel)) {
                                beneficiaire.setFieldColor(fieldName, "red");
                                addStatus(beneficiaire, "METIER");
                                beneficiaire.setStatusBenefDesc(appendToStatusDesc(beneficiaire.getStatusBenefDesc(), "montant_NoDeci"));
                                beneficiaire.setColorBenef(resolveColor(beneficiaire.getStatusBenef()));
                            } else if ("L".equalsIgnoreCase(checkLevel)) {
                                beneficiaire.setFieldColor(fieldName, "orange");
                            }
                        }
                    }

                	
                	validateMontantEURLimit(montantMonnaie, age, ruleJson, level, businessErrors, lowErrors, ninBeneficiaire,beneficiaire);
                    return;
                }
            }
          
          
            
        }

        if (ruleJson.has("calculateIf")) {
            //System.err.println("claculateif");
        	JsonNode conditionalNot = ruleJson.get("calculateIf");
           // String monnaie = otherFields.get("Monnaie");
            int age = Integer.parseInt(otherFields.get("age"));

            // Handle Montant validation based on "monnaie" (EUR or not EUR)
            
   //         if ("EUR".equals(monnaie)) {  removed  6/4/25
                // Apply EUR limit logic
    //            validateMontantEURLimit(montantMonnaie, age, ruleJson, level, businessErrors, lowErrors, ninBeneficiaire);
       //     } else 
            	
            	if (conditionalNot.has("monnaieNot") && !(monnaie.equals(conditionalNot.get("monnaieNot").asText()))) {   //   removed  6/4/25 "EUR".equals(conditional.get("monnaieNot").asText())) {
                // Non-EUR logic: Convert Montant and validate
            		//System.err.println("monnaie not equal -- monnaie: "+monnaie+" monnaie not: "+conditionalNot.get("monnaieNot").asText());
            	//  removed 22/05/25 LOGGER.info("Non-EUR logic: Convert Montant and validate, monnaie not equal -- monnaie: "+monnaie+" monnaie not Json: "+conditionalNot.get("monnaieNot").asText());
                BigDecimal coursMonnaie = null;
                try {
                    coursMonnaie = new BigDecimal(otherFields.get("Cours"));
                   // System.err.println("validate valeur cours is two decimal Cours: "+isValidTwoDecimal(coursMonnaie));
                    // Ensure ContreValeur has exactly two decimal places
                    if (!isValidTwoDecimal(coursMonnaie)) {
                        LOGGER.info("Cours has not exactly two decimal places, {}: ",coursMonnaie);
                    	addError(level, String.format("Cours %s doit avoir exactement deux décimales.", coursMonnaie), businessErrors, lowErrors, ninBeneficiaire);
                    	if ("H".equalsIgnoreCase(level)) {
                            beneficiaire.setFieldColor(fieldName, "red");
                            addStatus(beneficiaire, "METIER");
                            beneficiaire.setStatusBenefDesc(appendToStatusDesc(beneficiaire.getStatusBenefDesc(), "cours_2Deci"));
                            beneficiaire.setColorBenef(resolveColor(beneficiaire.getStatusBenef()));
                        } else if ("L".equalsIgnoreCase(level)) {
                            beneficiaire.setFieldColor(fieldName, "orange");
                        }
                    }
                } catch (NumberFormatException e) {
                    //System.err.println("Error: Cours contains invalid characters for NIN: " + ninBeneficiaire);
                	LOGGER.info("Cours contains invalid characters, {} for NIN {} ",coursMonnaie, ninBeneficiaire);
                    addError(level, "Le Cours est obligatoire et doit être un nombre valide.", businessErrors, lowErrors, ninBeneficiaire);
                    if ("H".equalsIgnoreCase(level)) {
                        beneficiaire.setFieldColor(fieldName, "red");
                        addStatus(beneficiaire, "METIER");
                        beneficiaire.setStatusBenefDesc(appendToStatusDesc(beneficiaire.getStatusBenefDesc(), "cours_Inva"));
                        beneficiaire.setColorBenef(resolveColor(beneficiaire.getStatusBenef()));
                    } else if ("L".equalsIgnoreCase(level)) {
                        beneficiaire.setFieldColor(fieldName, "orange");
                    }
                    return;
                }

                //BigDecimal coursVenteEUR = conditional.has("predefinedEURCours") ? new BigDecimal(conditional.get("predefinedEURCours").asText()): fetchCoursVenteEUR(conditional, level, businessErrors, lowErrors, ninBeneficiaire);

                BigDecimal coursVenteEUR = null;
                boolean fetchEURCours = conditionalNot.has("fetchEURCours") && conditionalNot.get("fetchEURCours").asBoolean();
                if (fetchEURCours) {
                    // Must fetch from DB
                	//System.err.println("using fetched Cours Vente EUR from DB");
                    coursVenteEUR = coursVenteEURDB;  // Or call getCoursVenteEURFromDB(conditional) if needed
                //  removed 22/05/25 LOGGER.info("Used coursVenteEUR fetched from DB: {}", coursVenteEUR);

                }else {
                	//System.err.println("using predefinedEURCours from rule");
                //  removed 22/05/25 LOGGER.info("Using predefinedEURCours from RULE");
                	if (conditionalNot.has("predefinedEURCours")) {
                        String predefinedEURCours = conditionalNot.get("predefinedEURCours").asText();
                        if (predefinedEURCours == null || predefinedEURCours.trim().isEmpty()) {
                            //System.err.println("Error: predefinedEURCours is missing or empty for NIN: " + ninBeneficiaire);
                        	LOGGER.info("Error: predefinedEURCours is missing or empty, le montant ne pourra pas être validé for NIN: " + ninBeneficiaire);
                             // removed 17/7/25 addError("L", "predefinedEURCours est manquant ou vide : le montant ne pourra pas être validé.", businessErrors, lowErrors, ninBeneficiaire);
                            return;
                        }
                        
                        try {
                            coursVenteEUR = new BigDecimal(predefinedEURCours);
                            //System.err.println("validate cours vente EUR is two decimal Cours: "+isValidTwoDecimal(coursVenteEUR));
                        //  removed 22/05/25 LOGGER.info("validate cours vente EUR is two decimal Cours: "+isValidTwoDecimal(coursVenteEUR));
                            // Ensure ContreValeur has exactly two decimal places
                            if (!isValidTwoDecimal(coursVenteEUR)) {
                                // removed 17/7/25 addError(level, String.format("Cours Vente EUR %s doit avoir exactement deux décimales.", coursVenteEUR), businessErrors, lowErrors, ninBeneficiaire);
                                LOGGER.info(String.format("Cours Vente EUR %s doit avoir exactement deux décimales.", coursVenteEUR));
                            }
                        } catch (NumberFormatException e) {
                            //System.err.println("Error: predefinedEURCours contains invalid characters: " + predefinedEURCours + " for NIN: " + ninBeneficiaire);
                        	LOGGER.info("Error: predefinedEURCours contains invalid characters: " + predefinedEURCours + " for NIN: " + ninBeneficiaire);
                            // removed 17/7/25 addError(level, "Le cours EUR prédéfini doit être un nombre valide.", businessErrors, lowErrors, ninBeneficiaire);
                            return;
                        }
                    }
                }
                 // removed 17/7/25  else {
                    // removed 17/7/25 coursVenteEUR = fetchCoursVenteEUR(conditional, level, businessErrors, lowErrors, ninBeneficiaire);
                    // coursVenteEUR=coursVenteEURDB;
                //  }
                
                // Convert Montant safely
                BigDecimal montantMonnaie=null;
                try {
                    montantMonnaie = new BigDecimal(fieldValue);
                } catch (NumberFormatException e) {
                    //System.err.println("Error: Montant contains invalid characters: " + fieldValue + " (NIN: " + ninBeneficiaire + ")");
                	LOGGER.info("Error: Montant contains invalid characters: " + fieldValue + " (NIN: " + ninBeneficiaire + ")");
                    addError(level, "Montant doit être un nombre valide.", businessErrors, lowErrors, ninBeneficiaire);
                    if ("H".equalsIgnoreCase(level)) {
                        beneficiaire.setFieldColor(fieldName, "red");
                        addStatus(beneficiaire, "METIER");
                        beneficiaire.setStatusBenefDesc(appendToStatusDesc(beneficiaire.getStatusBenefDesc(), "montant_Inva"));
                        beneficiaire.setColorBenef(resolveColor(beneficiaire.getStatusBenef()));
                    } else if ("L".equalsIgnoreCase(level)) {
                        beneficiaire.setFieldColor(fieldName, "orange");
                    }
                    return;
                }
                
                // --- MULTIPLE OF 50 ---
                if (ruleJson.has("validateMultipleOf50")) {
                    JsonNode multipleOf50Node = ruleJson.get("validateMultipleOf50");
                    boolean enabled = multipleOf50Node.has("enabled") && multipleOf50Node.get("enabled").asBoolean();
                    String checkLevel = multipleOf50Node.has("level") ? multipleOf50Node.get("level").asText() : level; // fallback to main level

                    if (enabled && !isMultipleOf50(montantMonnaie)) {
                        LOGGER.info(String.format(checkLevel + ", Montant %s doit être un multiple de 50.", fieldValue) + ", NIN: " + ninBeneficiaire);
                        addError(checkLevel, String.format("Montant %s doit être un multiple de 50.", fieldValue),
                                 businessErrors, lowErrors, ninBeneficiaire);

                        if ("H".equalsIgnoreCase(checkLevel)) {
                            beneficiaire.setFieldColor(fieldName, "red");
                            addStatus(beneficiaire, "METIER");
                            beneficiaire.setStatusBenefDesc(appendToStatusDesc(beneficiaire.getStatusBenefDesc(), "montant_Mul50"));
                            beneficiaire.setColorBenef(resolveColor(beneficiaire.getStatusBenef()));
                        } else if ("L".equalsIgnoreCase(checkLevel)) {
                            beneficiaire.setFieldColor(fieldName, "orange");
                        }
                    }
                }

                // --- NO DECIMAL ---
                if (ruleJson.has("validateNoDecimal")) {
                    JsonNode noDecimalNode = ruleJson.get("validateNoDecimal");
                    boolean enabled = noDecimalNode.has("enabled") && noDecimalNode.get("enabled").asBoolean();
                    String checkLevel = noDecimalNode.has("level") ? noDecimalNode.get("level").asText() : level;

                    if (enabled && hasDecimalPart(montantMonnaie)) {
                        LOGGER.info(String.format(checkLevel + ", Montant %s ne doit pas contenir de décimales, sauf si celles-ci sont égales à 00.", fieldValue) + ", NIN: " + ninBeneficiaire);
                        addError(checkLevel, String.format("Montant %s ne doit pas contenir de décimales, sauf si celles-ci sont égales à 00.", fieldValue),
                                 businessErrors, lowErrors, ninBeneficiaire);

                        if ("H".equalsIgnoreCase(checkLevel)) {
                            beneficiaire.setFieldColor(fieldName, "red");
                            addStatus(beneficiaire, "METIER");
                            beneficiaire.setStatusBenefDesc(appendToStatusDesc(beneficiaire.getStatusBenefDesc(), "montant_NoDeci"));
                            beneficiaire.setColorBenef(resolveColor(beneficiaire.getStatusBenef()));
                        } else if ("L".equalsIgnoreCase(checkLevel)) {
                            beneficiaire.setFieldColor(fieldName, "orange");
                        }
                    }
                }

                // Calculate MontantEUR and apply limit
                if (coursVenteEUR == null || BigDecimal.ZERO.compareTo(coursVenteEUR) == 0) {
                    LOGGER.info("coursVenteEUR=0, fallback to default cours=1 for NIN={}", ninBeneficiaire);
                    coursVenteEUR = BigDecimal.ONE; // fallback
                }
                //montantEUR = montantMonnaie.multiply(coursMonnaie) .divide(coursVenteEUR, 2, RoundingMode.HALF_UP);

                BigDecimal montantEUR = montantMonnaie.multiply(coursMonnaie).divide(coursVenteEUR, 2, RoundingMode.HALF_UP);
                validateMontantEURLimit(montantEUR, age, ruleJson, level, businessErrors, lowErrors, ninBeneficiaire,beneficiaire);
            }
        }
        
       
    }


    private void validateContreValeur(String fieldValue, JsonNode ruleJson, Map<String, String> otherFields, String level, List<String> businessErrors, List<String> lowErrors, String ninBeneficiaire,Beneficiaire beneficiaire,String fieldName) {
        // Validate ContreValeur fieldValue
    //  removed 22/05/25 LOGGER.info("Validate Contre Valeur");
    	if (ruleJson.has("validateMandatory") && ruleJson.get("validateMandatory").asBoolean()) {
	    	if (fieldValue == null || fieldValue.trim().isEmpty()) {
	            //System.err.println("Warning: ContreValeur is missing or empty for NIN: " + ninBeneficiaire);
	            addError(level, ruleJson.get("validateMandatoryMessage").asText(), businessErrors, lowErrors, ninBeneficiaire);
	            LOGGER.info("Warning: ContreValeur is missing or empty for NIN: " + ninBeneficiaire);
	            if ("H".equalsIgnoreCase(level)) {
                    beneficiaire.setFieldColor(fieldName, "red");
                    addStatus(beneficiaire, "METIER");
                    beneficiaire.setStatusBenefDesc(appendToStatusDesc(beneficiaire.getStatusBenefDesc(), "contre_vide"));
                    beneficiaire.setColorBenef(resolveColor(beneficiaire.getStatusBenef()));
                } else if ("L".equalsIgnoreCase(level)) {
                    beneficiaire.setFieldColor(fieldName, "orange");
                }
	            return;
	        }
    	}

        // Convert ContreValeur safely
        BigDecimal contreValeur;
        try {
            contreValeur = new BigDecimal(fieldValue);
        } catch (NumberFormatException e) {
           // System.err.println("Error: ContreValeur contains invalid characters: " + fieldValue + " (NIN: " + ninBeneficiaire + ")");
            addError(level, "ContreValeur doit être un nombre valide.", businessErrors, lowErrors, ninBeneficiaire);
            LOGGER.info("Error: ContreValeur contains invalid characters: " + fieldValue + " (NIN: " + ninBeneficiaire + ")");
            if ("H".equalsIgnoreCase(level)) {
                beneficiaire.setFieldColor(fieldName, "red");
                addStatus(beneficiaire, "METIER");
                beneficiaire.setStatusBenefDesc(appendToStatusDesc(beneficiaire.getStatusBenefDesc(), "contre_Invalid"));
                beneficiaire.setColorBenef(resolveColor(beneficiaire.getStatusBenef()));
            } else if ("L".equalsIgnoreCase(level)) {
                beneficiaire.setFieldColor(fieldName, "orange");
            }
            return;
        }
        
        //System.err.println("is two decimal contre valeur: "+isValidTwoDecimal(contreValeur));
        // Ensure ContreValeur has exactly two decimal places
        if (!isValidTwoDecimal(contreValeur)) {
            addError(level, String.format("ContreValeur %s doit avoir exactement deux décimales.", contreValeur), businessErrors, lowErrors, ninBeneficiaire);
            LOGGER.info(String.format("ContreValeur %s doit avoir exactement deux décimales.", contreValeur));
            if ("H".equalsIgnoreCase(level)) {
                beneficiaire.setFieldColor(fieldName, "red");
                addStatus(beneficiaire, "METIER");
                beneficiaire.setStatusBenefDesc(appendToStatusDesc(beneficiaire.getStatusBenefDesc(), "contre_2Deci"));
                beneficiaire.setColorBenef(resolveColor(beneficiaire.getStatusBenef()));
            } else if ("L".equalsIgnoreCase(level)) {
                beneficiaire.setFieldColor(fieldName, "orange");
            }
        }

        // Handle ContreValeur validation
        if (ruleJson.has("validateIf")) {
            JsonNode validateIf = ruleJson.get("validateIf");
            String monnaie = otherFields.get("Monnaie");
//System.err.println("contre valeur validate if monnaie EUR");
            if ("EUR".equals(monnaie)) {
                // ContreValeur for EUR
            //  removed 22/05/25 LOGGER.info("Contre Valeur, Monnaie is EUR");
                BigDecimal montant = null;
                try {
                    montant = new BigDecimal(otherFields.get("Montant"));
                 
                } catch (NumberFormatException e) {
                    //System.err.println("Error: Montant contains invalid characters for NIN: " + ninBeneficiaire);
                    addError(level, "Montant doit être un nombre valide.", businessErrors, lowErrors, ninBeneficiaire);
                    LOGGER.info( "Montant doit être un nombre valide: "+montant+" , NIN: "+ninBeneficiaire);
                    if ("H".equalsIgnoreCase(level)) {
                        beneficiaire.setFieldColor(fieldName, "red");
                        addStatus(beneficiaire, "METIER");
                        beneficiaire.setStatusBenefDesc(appendToStatusDesc(beneficiaire.getStatusBenefDesc(), "contre_montant_Inva"));
                        beneficiaire.setColorBenef(resolveColor(beneficiaire.getStatusBenef()));
                    } else if ("L".equalsIgnoreCase(level)) {
                        beneficiaire.setFieldColor(fieldName, "orange");
                    }
                    return;
                }

                BigDecimal cours;
                try {
                    cours = new BigDecimal(otherFields.get("Cours"));
                    //System.err.println("validate contre valeur cours is two decimal Cours: "+isValidTwoDecimal(cours));
                    // Ensure ContreValeur has exactly two decimal places
                    if (!isValidTwoDecimal(cours)) {
                        addError(level, String.format("Cours %s doit avoir exactement deux décimales.", cours), businessErrors, lowErrors, ninBeneficiaire);
                        LOGGER.info(String.format("Cours %s doit avoir exactement deux décimales.", cours)+" , NIN: "+ninBeneficiaire);
                        if ("H".equalsIgnoreCase(level)) {
                            beneficiaire.setFieldColor(fieldName, "red");
                            addStatus(beneficiaire, "METIER");
                            beneficiaire.setStatusBenefDesc(appendToStatusDesc(beneficiaire.getStatusBenefDesc(), "contre_cours_2Deci"));
                            beneficiaire.setColorBenef(resolveColor(beneficiaire.getStatusBenef()));
                        } else if ("L".equalsIgnoreCase(level)) {
                            beneficiaire.setFieldColor(fieldName, "orange");
                        }
                    }
                } catch (NumberFormatException e) {
                    //System.err.println("Error: Cours contains invalid characters for NIN: " + ninBeneficiaire);
                	LOGGER.info("Error: Cours contains invalid characters for NIN: " + ninBeneficiaire);
                    addError(level, "Le Cours est obligatoire et doit être un nombre valide.", businessErrors, lowErrors, ninBeneficiaire);
                    if ("H".equalsIgnoreCase(level)) {
                        beneficiaire.setFieldColor(fieldName, "red");
                        addStatus(beneficiaire, "METIER");
                        beneficiaire.setStatusBenefDesc(appendToStatusDesc(beneficiaire.getStatusBenefDesc(), "contre_cour_Inva"));
                        beneficiaire.setColorBenef(resolveColor(beneficiaire.getStatusBenef()));
                    } else if ("L".equalsIgnoreCase(level)) {
                        beneficiaire.setFieldColor(fieldName, "orange");
                    }
                    return;
                }

                BigDecimal expectedContreValeur = montant.multiply(cours).setScale(2, RoundingMode.HALF_UP);//montant.multiply(cours);

                if (contreValeur.compareTo(expectedContreValeur) != 0) {
                    addError(level, String.format("ContreValeur incorrecte: attendu %s mais trouvé %s", expectedContreValeur, fieldValue), businessErrors, lowErrors, ninBeneficiaire);
                    LOGGER.info(String.format("ContreValeur incorrecte: attendu %s mais trouvé %s", expectedContreValeur, fieldValue)+", NIN: "+ninBeneficiaire);
                    if ("H".equalsIgnoreCase(level)) {
                        beneficiaire.setFieldColor(fieldName, "red");
                        addStatus(beneficiaire, "METIER");
                        beneficiaire.setStatusBenefDesc(appendToStatusDesc(beneficiaire.getStatusBenefDesc(), "Contre_expected"));
                        beneficiaire.setColorBenef(resolveColor(beneficiaire.getStatusBenef()));
                    } else if ("L".equalsIgnoreCase(level)) {
                        beneficiaire.setFieldColor(fieldName, "orange");
                    }
                }
            } else if (validateIf.has("monnaieNot") && "EUR".equals(validateIf.get("monnaieNot").asText())) {
                // Non-EUR logic for ContreValeur
            	//System.err.println("contre valeur validate if monnaie NOT EUR");
            //  removed 22/05/25 LOGGER.info("Non EUR Logic ContreValeur");
                BigDecimal montant = null;
                try {
                    montant = new BigDecimal(otherFields.get("Montant"));
                } catch (NumberFormatException e) {
                    //System.err.println("Error: Montant contains invalid characters for NIN: " + ninBeneficiaire);
                	LOGGER.info( "Montant doit être un nombre valide: "+montant+" , NIN: "+ninBeneficiaire);
                    addError(level, "Montant doit être un nombre valide.", businessErrors, lowErrors, ninBeneficiaire);
                    if ("H".equalsIgnoreCase(level)) {
                        beneficiaire.setFieldColor(fieldName, "red");
                        addStatus(beneficiaire, "METIER");
                        beneficiaire.setStatusBenefDesc(appendToStatusDesc(beneficiaire.getStatusBenefDesc(), "montant_Inva"));
                        beneficiaire.setColorBenef(resolveColor(beneficiaire.getStatusBenef()));
                    } else if ("L".equalsIgnoreCase(level)) {
                        beneficiaire.setFieldColor(fieldName, "orange");
                    }
                    return;
                }

                BigDecimal cours = null;
                try {
                    cours = new BigDecimal(otherFields.get("Cours"));
                    //System.err.println("validate contre valeur not EUR cours is two decimal Cours: "+isValidTwoDecimal(cours));
                    // Ensure ContreValeur has exactly two decimal places
                    if (!isValidTwoDecimal(contreValeur)) {
                        addError(level, String.format("Cours %s doit avoir exactement deux décimales.", contreValeur), businessErrors, lowErrors, ninBeneficiaire);
                        LOGGER.info(String.format("Cours %s doit avoir exactement deux décimales.", contreValeur)+", NIN: "+ninBeneficiaire);
                        if ("H".equalsIgnoreCase(level)) {
                            beneficiaire.setFieldColor(fieldName, "red");
                            addStatus(beneficiaire, "METIER");
                            beneficiaire.setStatusBenefDesc(appendToStatusDesc(beneficiaire.getStatusBenefDesc(), "cours_2Deci"));
                            beneficiaire.setColorBenef(resolveColor(beneficiaire.getStatusBenef()));
                        } else if ("L".equalsIgnoreCase(level)) {
                            beneficiaire.setFieldColor(fieldName, "orange");
                        }
                    }
                } catch (NumberFormatException e) {
                    //System.err.println("Error: Cours contains invalid characters for NIN: " + ninBeneficiaire);
                    addError(level, "Le Cours est obligatoire et doit être un nombre valide.", businessErrors, lowErrors, ninBeneficiaire);
                    LOGGER.info("Le Cours est obligatoire et doit être un nombre valide: "+cours);
                    if ("H".equalsIgnoreCase(level)) {
                        beneficiaire.setFieldColor(fieldName, "red");
                        addStatus(beneficiaire, "METIER");
                        beneficiaire.setStatusBenefDesc(appendToStatusDesc(beneficiaire.getStatusBenefDesc(), "cours_Inva"));
                        beneficiaire.setColorBenef(resolveColor(beneficiaire.getStatusBenef()));
                    } else if ("L".equalsIgnoreCase(level)) {
                        beneficiaire.setFieldColor(fieldName, "orange");
                    }
                    return;
                }

                BigDecimal expectedContreValeur = montant.multiply(cours).setScale(2, RoundingMode.HALF_UP); // removed  29/4/25 montant.multiply(cours);

                if (contreValeur.compareTo(expectedContreValeur) != 0) {
                    addError(level, String.format("ContreValeur incorrecte: attendu %s mais trouvé %s", expectedContreValeur, fieldValue), businessErrors, lowErrors, ninBeneficiaire);
                    LOGGER.info(String.format("ContreValeur incorrecte: attendu %s mais trouvé %s", expectedContreValeur, fieldValue)+", NIN: "+ninBeneficiaire);
                    if ("H".equalsIgnoreCase(level)) {
                        beneficiaire.setFieldColor(fieldName, "red");
                        addStatus(beneficiaire, "METIER");
                        beneficiaire.setStatusBenefDesc(appendToStatusDesc(beneficiaire.getStatusBenefDesc(), "Contre_expected"));
                        beneficiaire.setColorBenef(resolveColor(beneficiaire.getStatusBenef()));
                    } else if ("L".equalsIgnoreCase(level)) {
                        beneficiaire.setFieldColor(fieldName, "orange");
                    }
                    
                }
            }
        }
    }


    private boolean isMultipleOf50(BigDecimal value) {
        // Check if the value is a multiple of 50
        return value.remainder(new BigDecimal(50)).compareTo(BigDecimal.ZERO) == 0;
    }

    private boolean hasDecimalPart(BigDecimal value) {
        // Check if the value has any decimal part
        return value.scale() > 0 && value.stripTrailingZeros().scale() > 0;  // removed 8/4/25  to accept .00 , value.scale() > 0;
    }
    
 // Function to check if Montant is a valid multiple of 50 and has no decimal part
    private boolean isValidMontant(BigDecimal montant) {
        return montant.scale() == 0 && montant.remainder(new BigDecimal("50")).compareTo(BigDecimal.ZERO) == 0;
    }

    // Function to check if a BigDecimal has exactly two decimal places
    private boolean isValidTwoDecimal(BigDecimal value) {
    	// Normalize the value to two decimal places (if necessary)
        BigDecimal normalizedValue = value.setScale(2, RoundingMode.HALF_UP);

        // Check if the normalized value has exactly two decimal places
        return normalizedValue.scale() == 2;
    }
    
 // Function to adjust BigDecimal to end with .00 or .50 (if necessary)
    private BigDecimal adjustToValidFormat(BigDecimal value) {
        // Round the value to the nearest .00 or .50
        BigDecimal roundedValue = value.setScale(2, RoundingMode.HALF_UP);
        BigDecimal remainder = roundedValue.remainder(new BigDecimal("0.50"));

        // If remainder is closer to 0.50, adjust to the next .50
        if (remainder.compareTo(new BigDecimal("0.25")) >= 0) {
            return roundedValue.subtract(remainder).add(new BigDecimal("0.50"));
        } else {
            // Otherwise, round down to .00
            return roundedValue.subtract(remainder);
        }
        
    }
	/*
	 * private void validateMontantEURLimit_new(BigDecimal montant, int age, JsonNode
	 * ruleJson, String level, List<String> businessErrors, List<String> lowErrors,
	 * String ninBeneficiaire) { if (ruleJson.has("conditional")) { JsonNode
	 * conditional = ruleJson.get("conditional"); int minorAgeLimit =
	 * conditional.has("ageLimit") ? conditional.get("ageLimit").asInt() : 18;
	 * 
	 * // Fetch limits dynamically BigDecimal limitUnderMinor =
	 * conditional.get("limits").get("<" + minorAgeLimit).decimalValue(); BigDecimal
	 * limitAboveMinor = conditional.get("limits").get(">=" +
	 * minorAgeLimit).decimalValue(); BigDecimal maxAllowed = age < minorAgeLimit ?
	 * limitUnderMinor : limitAboveMinor;
	 * 
	 * if (montant.compareTo(maxAllowed) > 0) { addError(level, String.
	 * format("Montant (%s EUR) dépasse la limite autorisée (%s EUR) pour un bénéficiaire de %d ans"
	 * , montant, maxAllowed, age), businessErrors, lowErrors, ninBeneficiaire); } }
	 */
    
    

    private void validateConditionalMontant_before_Monnei_Not_EUR_6_3_25(String fieldName, String fieldValue, JsonNode ruleJson, Map<String, String> otherFields, String level,List<String> businessErrors, List<String> lowErrors, String ninBeneficiaire) {
        if (ruleJson.has("conditional")) {
            JsonNode conditional = ruleJson.get("conditional");
            String monnaie = otherFields.get("Monnaie");
            int age = Integer.parseInt(otherFields.get("age"));
            System.err.println("validate condition montan age: "+age);
            if ("EUR".equals(monnaie) && conditional.has("age")) {
                Integer maxMontant = conditional.get("age").get(age < 18 ? "<18" : ">=18").asInt();
                System.err.println("validate condition montan: "+maxMontant);
                if (new BigDecimal(fieldValue).compareTo(BigDecimal.valueOf(maxMontant)) > 0) {
                    addError(level, "Montant ne doit pas dépasser " + maxMontant + " EUR", businessErrors, lowErrors,ninBeneficiaire);
                }
            }
        }
    }
    
    
    
    private void validateConditionalMontant(String fieldName, String fieldValue, JsonNode ruleJson, Map<String, String> otherFields, String level, List<String> businessErrors, List<String> lowErrors, String ninBeneficiaire,Beneficiaire beneficiaire) {
		
    	if (!ruleJson.has("calculateIf")) {
		return; // No calculation rule exists
		}
		
		JsonNode conditional = ruleJson.get("calculateIf");
		String monnaie = otherFields.get("Monnaie");
		int age = Integer.parseInt(otherFields.get("age"));
		
		// Validate Montant fieldValue
	    if (fieldValue == null || fieldValue.trim().isEmpty()) {
	        System.err.println("Warning: Montant is missing or empty for " + fieldName + " (NIN: " + ninBeneficiaire + ")");
	        addError(level, fieldName + " est obligatoire et doit être un nombre valide.", businessErrors, lowErrors, ninBeneficiaire);
	        return;
	    }
	    
	 // Convert MontantMonnaie safely
	    BigDecimal montantMonnaie;
	    try {
	        montantMonnaie = new BigDecimal(fieldValue);
	    } catch (NumberFormatException e) {
	        System.err.println("Error: Montant contains invalid characters: " + fieldValue + " (NIN: " + ninBeneficiaire + ")");
	        addError(level, fieldName + " doit être un nombre valide.", businessErrors, lowErrors, ninBeneficiaire);
	        return;
	    }
		// removed 26/3/25*************  BigDecimal montantMonnaie = new BigDecimal(fieldValue);
	    
	    // Convert Cours safely
	    BigDecimal coursMonnaie;
	    try {
	        coursMonnaie = new BigDecimal(otherFields.get("Cours"));
	    } catch (Exception e) {
	        System.err.println("Error: Cours is missing or invalid for " + fieldName + " (NIN: " + ninBeneficiaire + ")");
	        addError(level, "Le Cours est obligatoire et doit être un nombre valide.", businessErrors, lowErrors, ninBeneficiaire);
	        return;
	    }
		// removed  26/03/25 *********** BigDecimal coursMonnaie = new BigDecimal(otherFields.get("Cours"));
		System.err.println("validate montant contre valeur: "+otherFields.get("ContreValeur"));
		// Convert ContreValeur safely
	    BigDecimal contreValeur;
	    try {
	        contreValeur = new BigDecimal(otherFields.get("ContreValeur"));
	    } catch (Exception e) {
	        System.err.println("Error: ContreValeur is missing or invalid for " + fieldName + " (NIN: " + ninBeneficiaire + ")");
	        addError(level, "La ContreValeur est obligatoire et doit être un nombre valide.", businessErrors, lowErrors, ninBeneficiaire);
	        return;
	    }
		//  removed  26/3/25  ********* BigDecimal contreValeur = new BigDecimal(otherFields.get("ContreValeur"));
		
		System.err.println("Validating conditional Montant for Monnaie: " + monnaie + ", Age: " + age);
		
		//  Fetch CoursVenteEUR (either from DB or predefined rule)
		BigDecimal coursVenteEUR = fetchCoursVenteEUR(conditional, level, businessErrors, lowErrors,ninBeneficiaire);
		
		//  CASE 1: Monnaie is EUR ➝ Apply Direct EUR Limits
		if ("EUR".equals(monnaie)) {
		  validateMontantEURLimit(montantMonnaie, age, ruleJson, level, businessErrors, lowErrors, ninBeneficiaire,beneficiaire);
		return;
		}
		
		//  CASE 2: Monnaie is NOT EUR ➝ Convert to EUR & Validate
		if (conditional.has("monnaieNot") && "EUR".equals(conditional.get("monnaieNot").asText())) {
			//  Convert MontantMonnaie to MontantEUR
			BigDecimal montantEUR = montantMonnaie.multiply(coursMonnaie).divide(coursVenteEUR, 2, RoundingMode.HALF_UP);
			System.err.println("Converted Montant in EUR: " + montantEUR);
			
			//  Apply EUR Montant limit on converted amount
			validateMontantEURLimit(montantEUR, age, ruleJson, level, businessErrors, lowErrors, ninBeneficiaire,beneficiaire);
			
			//  Validate ContreValeur (ContreValeur = MontantMonnaie * CoursMonnaie)
			BigDecimal expectedContreValeur = montantMonnaie.multiply(coursMonnaie);
		if (contreValeur.compareTo(expectedContreValeur) != 0) {
			addError(level, String.format("ContreValeur incorrecte: attendu %s mais trouvé %s", expectedContreValeur, contreValeur), businessErrors, lowErrors, ninBeneficiaire);
			}
		}
		
    }

	private void validateMontantEURLimit(BigDecimal montant, int age, JsonNode ruleJson, String level, 
	         List<String> businessErrors, List<String> lowErrors, String ninBeneficiaire,Beneficiaire beneficiaire) {
	
	//  removed 22/05/25 LOGGER.info("validate Monatnt EURO limite"); //System.err.println("validate Monatnt euro limite");	
		/*added 15/7/25 */
		if (age < 0) {
	        LOGGER.info("Cannot validate Montant limit for unknown or invalid age: " + age + " — skipping.");
	        addError(level,
	                 "Impossible de valider le Montant car l'âge est inconnu ou invalide.",
	                 businessErrors, lowErrors, ninBeneficiaire);
	        return;
	    }
		
		/*  */
		
		if (ruleJson != null && ruleJson.has("conditional")) {
			//System.err.println("validate Monatnt euro limite rule not");	
			JsonNode conditional = ruleJson.get("conditional");
			if (conditional.has("monnaie") && "EUR".equals(conditional.get("monnaie").asText())) {
				
				/*added 15/7/25 */
				if (conditional.has("ageLimits")) {
	                JsonNode ageLimits = conditional.get("ageLimits");
	                BigDecimal maxAllowed = null;

	                for (JsonNode band : ageLimits) {
	                    int min = band.has("min") ? band.get("min").asInt() : Integer.MIN_VALUE;
	                    boolean hasMax = band.has("maxExclusive");
	                    int maxExclusive = hasMax ? band.get("maxExclusive").asInt() : Integer.MAX_VALUE;
	                //  removed 22/05/25 LOGGER.info("Age is {}: ",age);
	                //  removed 22/05/25 LOGGER.info("Min is {}: ",min); 
	                //  removed 22/05/25 LOGGER.info("Max Exclusif is {}: ",maxExclusive);
	                    if (age >= min && age < maxExclusive) {
	                        maxAllowed = band.get("maxAmount").decimalValue();
	                        break;
	                    }
	                }
	            //  removed 22/05/25 LOGGER.info("Max Allowed is {}: ",maxAllowed);
	                if (maxAllowed != null) {
	                    if (maxAllowed.compareTo(BigDecimal.ZERO) == 0) {
	                        // Special rule: age band says Montant must be 0
	                        if (montant.compareTo(BigDecimal.ZERO) != 0) {
	                            addError(level, String.format("Montant (%s EUR) doit être 0 pour un bénéficiaire de %d ans", montant, age), businessErrors, lowErrors, ninBeneficiaire);
	                            LOGGER.info(String.format("Montant (%s EUR) doit être 0 pour un bénéficiaire de %d ans", montant, age) + ", NIN: " + ninBeneficiaire);

	                            if ("H".equalsIgnoreCase(level)) {
	                                beneficiaire.setFieldColor("Montant", "red");
	                                addStatus(beneficiaire, "METIER");
	                                beneficiaire.setStatusBenefDesc(appendToStatusDesc(beneficiaire.getStatusBenefDesc(), "montant_limit_zero"));
	                                beneficiaire.setColorBenef(resolveColor(beneficiaire.getStatusBenef()));
	                            } else if ("L".equalsIgnoreCase(level)) {
	                                beneficiaire.setFieldColor("Montant", "orange");
	                            }
	                        }
	                    } else if (montant.compareTo(maxAllowed) > 0) {
	                        // General max check for other bands
	                        addError(level, String.format("Montant (%s EUR) dépasse la limite autorisée (%s EUR) pour un bénéficiaire de %d ans", montant, maxAllowed, age), businessErrors, lowErrors, ninBeneficiaire);
	                        LOGGER.info(String.format("Montant (%s EUR) dépasse la limite autorisée (%s EUR) pour un bénéficiaire de %d ans", montant, maxAllowed, age) + ", NIN: " + ninBeneficiaire);

	                        if ("H".equalsIgnoreCase(level)) {
	                            beneficiaire.setFieldColor("Montant", "red");
	                            addStatus(beneficiaire, "METIER");
	                            beneficiaire.setStatusBenefDesc(appendToStatusDesc(beneficiaire.getStatusBenefDesc(), "montant_limit"));
	                            beneficiaire.setColorBenef(resolveColor(beneficiaire.getStatusBenef()));
	                        } else if ("L".equalsIgnoreCase(level)) {
	                            beneficiaire.setFieldColor("Montant", "orange");
	                        }
	                    }
	                }
	            }
				
				/* aded 15/7/25 */
				
				//System.err.println("validate Monatnt euro conditional");
				//  Fetch dynamic minor age limit (default: 18)
				//int minorAgeLimit = conditional.has("ageLimit") ? conditional.get("ageLimit").asInt() : 19;				
				//  Fetch limits dynamically
				//BigDecimal limitUnderMinor = conditional.get("limits").get("<" + minorAgeLimit).decimalValue();
				//BigDecimal limitAboveMinor = conditional.get("limits").get(">=" + minorAgeLimit).decimalValue();				
				//BigDecimal maxAllowed = age < minorAgeLimit ? limitUnderMinor : limitAboveMinor;
				//System.err.println("validate Monatnt max allowed: "+maxAllowed);
				//  Validate Montant
				/*
				 * if (montant.compareTo(maxAllowed) > 0) {
				 * //System.err.println("validate Monatnt compare to max allowed: ");
				 * addError(level, String.
				 * format("Montant (%s EUR) dépasse la limite autorisée (%s EUR) pour un bénéficiaire de %d ans"
				 * , montant, maxAllowed, age), businessErrors, lowErrors, ninBeneficiaire);
				 * LOGGER.info(String.
				 * format("Montant (%s EUR) dépasse la limite autorisée (%s EUR) pour un bénéficiaire de %d ans"
				 * , montant, maxAllowed, age)+", NIN: "+ninBeneficiaire);
				 * 
				 * if ("H".equalsIgnoreCase(level)) { beneficiaire.setFieldColor("Montant",
				 * "red"); addStatus(beneficiaire, "METIER");
				 * beneficiaire.setStatusBenefDesc(appendToStatusDesc(beneficiaire.
				 * getStatusBenefDesc(), "montant_limit"));
				 * beneficiaire.setColorBenef(resolveColor(beneficiaire.getStatusBenef())); }
				 * else if ("L".equalsIgnoreCase(level)) { beneficiaire.setFieldColor("Montant",
				 * "orange"); } }
				 */
			}
		}
	}

	//  Fetch CoursVenteEUR (Either from DB or Predefined Value)
	private BigDecimal fetchCoursVenteEUR(JsonNode conditional, String level, List<String> businessErrors, List<String> lowErrors,String ninBeneficiaire) {
	//  removed 22/05/25 LOGGER.info("fetch Cours Vente EUR");  System.err.println("fetch cour vente euro ");
		if (conditional.has("fetchEURCours") && !conditional.get("fetchEURCours").asBoolean()) {
	        //  If predefinedEURCours exists in rules, use it
	        if (conditional.has("predefinedEURCours")) {
	        	LOGGER.info("Fetch cours vente euro has predefined value: "+conditional.get("predefinedEURCours").asText()); //System.err.println("fetch cour vente euro haz predefine");
	        	return new BigDecimal(conditional.get("predefinedEURCours").asText());
	        } else {
	            // ❌ Log an error instead of throwing an exception
	        	LOGGER.info("Fetch cours vente euro has not, returne 0 ");  //System.err.println("fetch cour vente euro haz not return 0");
	        	//  removed 17/7/25 addError(level, "CoursVenteEUR requis mais non défini dans les règles !", businessErrors, lowErrors, ninBeneficiaire);
	            return BigDecimal.ZERO; // Return a fallback value to avoid breaking calculations
	        }
	    }
	    return  BigDecimal.ZERO; // getCoursVenteEURFromDB(); // Fetch from database
	}

    
  

		
	
    
    public void validateTuteurRequirement(String fieldName, String fieldValue, JsonNode ruleJson, Map<String, String> otherFields, String level, 
            List<String> businessErrors, List<String> lowErrors,String ninBeneficiaire) {
    	 //System.err.println("validation service age validate tuteur Requai service: : "+otherFields.get("age"));
    	int age = Integer.parseInt(otherFields.get("age"));
    //  removed 22/05/25 System.err.println("age validate tuteur validation service: : "+age);
        
     // If age is -1, add an error and return early
        if (age == -1) {
            addError(level, "L'âge n'a pas pu être déterminé.", businessErrors, lowErrors, ninBeneficiaire);
            return;
        }
    	
    	if (ruleJson.has("mandatoryIf")) {
					JsonNode mandatoryIf = ruleJson.get("mandatoryIf");
				//	int age = Integer.parseInt(otherFields.get("age"));
				
					if (mandatoryIf.get("age").asText().equals("<18") && age < 18 && (fieldValue == null || fieldValue.isEmpty())) {
					//  removed 22/05/25 System.err.println("tuteur service require"); 
						addError(level, "Le Tuteur est obligatoire pour les bénéficiaires mineurs.", businessErrors, lowErrors,ninBeneficiaire);
					  }
		}
				
				//  Validate Required Fields in Tuteur (e.g., NinTuteur, NomTuteur, PrenomTuteur)
		if (age < 18 && ruleJson.has("requiredFields")) {
				JsonNode requiredFields = ruleJson.get("requiredFields");
				
				for (JsonNode field : requiredFields) {
					String requiredField = field.asText();
					String fieldValueToCheck = otherFields.get(requiredField);
				//  removed 22/05/25 System.err.println("validation service tuteur requirement required field: "+requiredField);
				//  removed 22/05/25 System.err.println("validation service tuteur requirement required value: "+fieldValueToCheck);
						if (fieldValueToCheck == null || fieldValueToCheck.trim().isEmpty()) {
						addError(level, "Le champ " + requiredField + " est obligatoire pour le Tuteur car le bénéficiaire est un mineur.", businessErrors, lowErrors,ninBeneficiaire);
						}
				}
		}
}


    private void validateNumeric(String fieldName, String fieldValue, JsonNode ruleJson, 
                                 String level, List<String> businessErrors, List<String> lowErrors, String ninBeneficiaire,Beneficiaire beneficiaire) {
        if (ruleJson.has("min") || ruleJson.has("max")) {
            try {
                BigDecimal value = new BigDecimal(fieldValue);
                if (ruleJson.has("min") && value.compareTo(BigDecimal.valueOf(ruleJson.get("min").asInt())) < 0) {
                    addError(level, fieldName + " doit être supérieur ou égal à " + ruleJson.get("min").asInt(), businessErrors, lowErrors,ninBeneficiaire);
                    LOGGER.info(fieldName + " doit être supérieur ou égal à " + ruleJson.get("min").asInt()+", NIN: "+ninBeneficiaire);
                    if ("H".equalsIgnoreCase(level)) {
                        beneficiaire.setFieldColor(fieldName, "red");
                    } else if ("L".equalsIgnoreCase(level)) {
                        beneficiaire.setFieldColor(fieldName, "orange");
                    }
                }
            } catch (NumberFormatException e) {
                addError(level, fieldName + " n'est pas un nombre valide.", businessErrors, lowErrors, ninBeneficiaire);
                LOGGER.info(fieldName + " n'est pas un nombre valide: "+fieldValue+", NIN: "+ninBeneficiaire);
                if ("H".equalsIgnoreCase(level)) {
                    beneficiaire.setFieldColor(fieldName, "red");
                } else if ("L".equalsIgnoreCase(level)) {
                    beneficiaire.setFieldColor(fieldName, "orange");
                }
            }
        }
    }
    
    public void validateTuteurFields(Map<String, String> tuteurFields, Map<String, String> otherFields, 
            List<String> businessErrors, List<String> lowErrors) {
            String ninBeneficiaire = otherFields.get("NINBeneficiaire"); // Get Beneficiary NIN

	for (Map.Entry<String, String> entry : tuteurFields.entrySet()) {
		//validateField(entry.getKey(), entry.getValue(), otherFields, businessErrors, lowErrors, ninBeneficiaire);
		}
	}


    private JsonNode parseJson(String jsonString) {
        try {
            return new ObjectMapper().readTree(jsonString);
        } catch (Exception e) {
            LOGGER.info("Exception parseJson: "+e.getMessage());
        	return null;
        }
    }

    private LocalDate parseDate(String dateStr, String fieldName, List<String> businessErrors, List<String> lowErrors, String level,String ninBeneficiaire,Beneficiaire beneficiaire) {
        if (dateStr == null || dateStr.trim().isEmpty()) {
            addError(level, String.format("%s est requis mais absent ou vide.", fieldName), businessErrors, lowErrors,ninBeneficiaire);
            LOGGER.info(String.format("%s est requis mais absent ou vide.", fieldName)+", NIN: "+ninBeneficiaire);
            if ("H".equalsIgnoreCase(level)) {
                beneficiaire.setFieldColor(fieldName, "red");
                addStatus(beneficiaire, "METIER");
                beneficiaire.setStatusBenefDesc(appendToStatusDesc(beneficiaire.getStatusBenefDesc(), "Date_vide"));
                beneficiaire.setColorBenef(resolveColor(beneficiaire.getStatusBenef()));
            } else if ("L".equalsIgnoreCase(level)) {
                beneficiaire.setFieldColor(fieldName, "orange");
            }
            return null;
        }

        try {
            DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
            return LocalDate.parse(dateStr.trim(), dateFormatter);
        } catch (Exception e) {
            addError(level, String.format("%s (%s) a un format invalide. Format attendu: dd/MM/yyyy", fieldName, dateStr), businessErrors, lowErrors,ninBeneficiaire);
            LOGGER.info(String.format("%s (%s) a un format invalide. Format attendu: dd/MM/yyyy", fieldName, dateStr)+", NIN: "+ninBeneficiaire);
            if ("H".equalsIgnoreCase(level)) {
                beneficiaire.setFieldColor(fieldName, "red");
                addStatus(beneficiaire, "METIER");
                beneficiaire.setStatusBenefDesc(appendToStatusDesc(beneficiaire.getStatusBenefDesc(), "Date_format"));
                beneficiaire.setColorBenef(resolveColor(beneficiaire.getStatusBenef()));
            } else if ("L".equalsIgnoreCase(level)) {
                beneficiaire.setFieldColor(fieldName, "orange");
            }
            return null;
        }
    }


    private void addError(String level, String message, List<String> businessErrors, List<String> lowErrors,String ninBeneficiaire) {
    	//System.err.println("inside add error message: "+message);
    	String fullMessage = String.format("Bénéficiaire NIN %s - %s", ninBeneficiaire, message);
    	//System.err.println("inside add error full message: "+fullMessage);
    	if ("H".equals(level)) {
    		businessErrors.add("X CRITICAL ERROR: " + fullMessage);
            // businessErrors.add(fullMessage);  //message);
        } else {
        	lowErrors.add("! WARNING: " + fullMessage);
              //lowErrors.add(fullMessage);
        }
    }
    
    public static void addStatus(Beneficiaire b, String newStatus) {
	    String current = b.getStatusBenef();
	    Set<String> set = new LinkedHashSet<>();
	    if (current != null && !current.trim().isEmpty()) {
	        set.addAll(Arrays.asList(current.split(",\\s*")));
	    }
	    set.add(newStatus);
	    b.setStatusBenef(String.join(", ", set));
	}
	
	public static String resolveColor(String statusBenef) {
	    if (statusBenef == null) return "green";
	    if (statusBenef.contains("METIER")) return "red"; // ← highest priority
	    if (statusBenef.contains("XML") && statusBenef.contains("DBPARTIAL")) return "red";
	    if (statusBenef.contains("XML") && statusBenef.contains("DBMATCH")) return "red";

	    if (statusBenef.contains("XML")) return "red";
	    if (statusBenef.contains("DBPARTIAL")) return "orange";
	    if (statusBenef.contains("DBMATCH")) return "red";

	    return "green"; // OK or unknown
	}
	
	// Helper method to append text safely
			private String appendToStatusDesc(String existingDesc, String newMessage) {
			    if (existingDesc == null || existingDesc.isEmpty()) {
			        return newMessage;
			    }
			    
			    // Avoid adding duplicate messages
			    if (existingDesc.contains(newMessage)) {
			        return existingDesc; // Return as-is if the message already exists
			    }
			    StringBuilder sb = new StringBuilder(existingDesc);
	 		    sb.append(" | ").append(newMessage);

	 		    if (sb.length() > STATUS_DESC_MAX_LENGTH) {
	 		        return sb.substring(0, STATUS_DESC_MAX_LENGTH - 3) + "...";
	 		    }

	 		    return sb.toString();
			    
			    // Append newMessage if it fits within 3000 chars
				/*
				 * String updatedDesc = existingDesc + " | " + newMessage;
				 * 
				 * // Ensure we do not exceed the max length if (updatedDesc.length() >
				 * STATUS_DESC_MAX_LENGTH) { return updatedDesc.substring(0,
				 * STATUS_DESC_MAX_LENGTH - 3) + "..."; // Truncate safely }
				 * 
				 * return updatedDesc;
				 */
			}
}

