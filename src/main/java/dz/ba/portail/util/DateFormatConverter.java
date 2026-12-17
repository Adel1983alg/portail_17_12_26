package dz.ba.portail.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Year;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoField;
import java.time.temporal.TemporalAccessor;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DateFormatConverter {
	private static final Logger LOGGER = LoggerFactory.getLogger(DateFormatConverter.class);
	 private static final DateTimeFormatter OUTPUT_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
	 private static final Map<String, DateTimeFormatter> DYNAMIC_FORMATTER_CACHE = new ConcurrentHashMap<>();
	    
	    static {
	        // Initialize and cache dynamic formatters
	        DYNAMIC_FORMATTER_CACHE.put("dd/MM/yy", buildDynamicYYFormatter("dd/MM/yy"));
	        DYNAMIC_FORMATTER_CACHE.put("yy-MM-dd", buildDynamicYYFormatter("yy-MM-dd"));
	        DYNAMIC_FORMATTER_CACHE.put("yyMMdd", buildDynamicYYFormatter("yyMMdd"));
	        DYNAMIC_FORMATTER_CACHE.put("yy-MM-dd HH:mm:ss", buildDynamicYYFormatter("yy-MM-dd HH:mm:ss"));
	        DYNAMIC_FORMATTER_CACHE.put("yy/MM/dd HH:mm:ss", buildDynamicYYFormatter("yy/MM/dd HH:mm:ss"));
	        DYNAMIC_FORMATTER_CACHE.put("dd-MM-yy HH:mm:ss", buildDynamicYYFormatter("dd-MM-yy HH:mm:ss"));
	        DYNAMIC_FORMATTER_CACHE.put("MM-dd-yy", buildDynamicYYFormatter("MM-dd-yy"));
	        DYNAMIC_FORMATTER_CACHE.put("dd.MM.yy", buildDynamicYYFormatter("dd.MM.yy"));
	        DYNAMIC_FORMATTER_CACHE.put("yy.MM.dd", buildDynamicYYFormatter("yy.MM.dd"));
	        DYNAMIC_FORMATTER_CACHE.put("ddMMyy", buildDynamicYYFormatter("ddMMyy"));
	        DYNAMIC_FORMATTER_CACHE.put("yyMMddHHmmss", buildDynamicYYFormatter("yyMMddHHmmss"));
	    }

    private static final List<DateTimeFormatter> FORMATTERS = Arrays.asList(
    		DateTimeFormatter.ofPattern("dd/MM/yyyy"), // 11/03/2025
    		DateTimeFormatter.ofPattern("dd/MM/yy"), // 11/03/25
    	    DateTimeFormatter.ofPattern("yyyy-MM-dd"), // 2025-03-11
    	    DateTimeFormatter.ofPattern("yy-MM-dd"), // 25-03-11
    	    DateTimeFormatter.ofPattern("MM-dd-yyyy"), // 03-11-2025
    	    DateTimeFormatter.ofPattern("MM-dd-yy"), // 03-11-2025
    	    DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"), // 11/03/2025 14:30:00
    	    DateTimeFormatter.ofPattern("yyyyMMdd"), // 20250311
    	    DateTimeFormatter.ofPattern("yyMMdd"), // 250311 (SWIFT format)
    	    DateTimeFormatter.ofPattern("ddMMyyyy"), // 11032025
    	    DateTimeFormatter.ofPattern("ddMMyy"), // 110325
    	    DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss'Z'"), // 2025-03-11T14:30:00Z
    	    DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'"), // 2025-03-11T14:30:00.123Z
    	    
    	    DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss"), // 2025/03/11 14:30:00
    	    DateTimeFormatter.ofPattern("yy/MM/dd HH:mm:ss"), // 2025/03/11 14:30:00
    	    DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"), // 11-03-2025 14:30:00
    	    DateTimeFormatter.ofPattern("dd-MM-yy HH:mm:ss"), // 11-03-2025 14:30:00
    	    DateTimeFormatter.ofPattern("MM/dd/yyyy"), // 03/11/2025 (US format)
    	    DateTimeFormatter.ofPattern("MM/dd/yy"), // 03/11/25 (US format)
    	    DateTimeFormatter.ofPattern("dd.MM.yyyy"), // 11.03.2025 (European format)
    	    DateTimeFormatter.ofPattern("dd.MM.yy"), // 11.03.25 (European format)
    	    DateTimeFormatter.ofPattern("yyyy.MM.dd"), // 2025.03.11 (Asian format)
    	    DateTimeFormatter.ofPattern("yy.MM.dd"), // 2025.03.11 (Asian format)
    	    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"), // 2025-03-11 14:30:00 (SQL format)
    	    DateTimeFormatter.ofPattern("yy-MM-dd HH:mm:ss"), // 2025-03-11 14:30:00 (SQL format)
    	    DateTimeFormatter.ofPattern("yyyyMMddHHmmss"), // 20250311143000 (Compact timestamp)
    	    DateTimeFormatter.ofPattern("yyMMddHHmmss") // 20250311143000 (Compact timestamp)
    );
    
    
    
    
    private static final List<DateTimeFormatter> SLASH_FORMATTERS = Arrays.asList(
    	    DateTimeFormatter.ofPattern("dd/MM/yyyy"),
    	    createDynamicYYFormatter("dd/MM/yy"),// DateTimeFormatter.ofPattern("dd/MM/yy"),
    	    DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"),
    	    DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss"),
    	    createDynamicYYFormatter("yy/MM/dd HH:mm:ss"),//DateTimeFormatter.ofPattern("yy/MM/dd HH:mm:ss"),
    	    DateTimeFormatter.ofPattern("MM/dd/yyyy"),
    	    createDynamicYYFormatter("MM/dd/yy")//DateTimeFormatter.ofPattern("MM/dd/yy")
    	);
    private static final List<DateTimeFormatter> ISO_FORMATTERS = Arrays.asList(
    	    DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss'Z'"),
    	    DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'"),
    	    DateTimeFormatter.ofPattern("yyyy-MM-dd"),
    	    createDynamicYYFormatter("yy-MM-dd"),//DateTimeFormatter.ofPattern("yy-MM-dd"),
    	    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"),
    	    createDynamicYYFormatter("yy-MM-dd HH:mm:ss") //DateTimeFormatter.ofPattern("yy-MM-dd HH:mm:ss")
    	);
    
    private static final List<DateTimeFormatter> DASH_FORMATTERS = Arrays.asList(
    	    DateTimeFormatter.ofPattern("MM-dd-yyyy"),
    	    createDynamicYYFormatter("MM-dd-yy"), //DateTimeFormatter.ofPattern("MM-dd-yy"),
    	    DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"),
    	    createDynamicYYFormatter("dd-MM-yy HH:mm:ss")//DateTimeFormatter.ofPattern("dd-MM-yy HH:mm:ss")
    	);
    private static final List<DateTimeFormatter> DOT_FORMATTERS = Arrays.asList(
    	    DateTimeFormatter.ofPattern("dd.MM.yyyy"),
    	    createDynamicYYFormatter("dd.MM.yy"),//DateTimeFormatter.ofPattern("dd.MM.yy"),
    	    DateTimeFormatter.ofPattern("yyyy.MM.dd"),
    	    createDynamicYYFormatter("yy.MM.dd")//DateTimeFormatter.ofPattern("yy.MM.dd")
    	);
    private static final List<DateTimeFormatter> COMPACT_DIGIT_FORMATTERS = Arrays.asList(
    	    DateTimeFormatter.ofPattern("yyyyMMdd"),
    	    createDynamicYYFormatter("yyMMdd"), // DateTimeFormatter.ofPattern("yyMMdd"),
    	    DateTimeFormatter.ofPattern("ddMMyyyy"),
    	    createDynamicYYFormatter("ddMMyy"),// DateTimeFormatter.ofPattern("ddMMyy"),
    	    DateTimeFormatter.ofPattern("yyyyMMddHHmmss"),
    	    createDynamicYYFormatter("yyMMddHHmmss")// DateTimeFormatter.ofPattern("yyMMddHHmmss")
    	);


   
    private static final Map<String, List<DateTimeFormatter>> formatterCache = new ConcurrentHashMap<>();
   


    private static List<DateTimeFormatter> getFormattersFor(String dateStr) {
        return formatterCache.computeIfAbsent(dateStr, k -> guessFormatters(k));
    }

    private static DateTimeFormatter createDynamicYYFormatter(String pattern) {
        return DYNAMIC_FORMATTER_CACHE.get(pattern);
    }
    //private static final int PIVOT_YEAR = 25;
    
    public static String convertToStandardFormat(String dateStr) {
        if (dateStr == null || dateStr.trim().isEmpty()) {
            LOGGER.info("Received null or empty date string");
            return null;
        }

        String cleanedDateStr = dateStr.trim().replaceAll("\\s+", " ");
        // removed 8/9/25 LOGGER.info("Attempting to convert date: {}", cleanedDateStr);
        int currentYear = Year.now().getValue();
        int pivotYear = currentYear % 100;
        int baseYear = currentYear - 20; // e.g., 2025 → baseYear = 1995
        // removed 8/9/25 LOGGER.info("Attempting to convert Date with pivot year {}: {} and Base Year of {}", pivotYear, cleanedDateStr,baseYear);


        // 🛠️ Dynamically guess appropriate formatters
        List<DateTimeFormatter> guessedFormatters =guessFormattersFor(cleanedDateStr, baseYear) ;//guessFormatters(cleanedDateStr);// getFormattersFor(dateStr); //guessFormatters(cleanedDateStr);
        //System.err.println("guessed list: "+guessedFormatters.size());
        Optional<LocalDate> parsedDate = guessedFormatters.stream()
            .map(formatter -> parseDate(cleanedDateStr, formatter))
            .filter(Objects::nonNull)
            .findFirst();

        if (parsedDate.isPresent()) {
            String formattedDate = parsedDate.get().format(OUTPUT_FORMAT);
            // removed 8/9/25 LOGGER.info("Successfully converted date: {} → {}", cleanedDateStr, formattedDate);
            return formattedDate;
        } else {
            LOGGER.info("Failed to parse date: {}", cleanedDateStr);
            return null;
        }
    }


    private static LocalDate parseDate(String dateStr, DateTimeFormatter formatter) {
        try {
        	// removed 8/9/25 LOGGER.debug("Trying to parse '{}' with format: {}", dateStr, formatter);
        	return LocalDate.parse(dateStr.trim(), formatter);
        } catch (DateTimeParseException e1) {
        	LOGGER.info("Failed to parse date '{}' with format '{}'", dateStr, formatter.toString());
        	//LOGGER.info("First parse ", e1);
        	 try {
                 // If it fails, try parsing as LocalDateTime and extract LocalDate
                 LocalDateTime dateTime = LocalDateTime.parse(dateStr.trim(), formatter);
                 return dateTime.toLocalDate(); // Keep only the date, ignore time
             } catch (DateTimeParseException e2) {
                 LOGGER.info("Parsing failed for format {}: {}", formatter.toString(), dateStr);
                 //LOGGER.info("Second parse for Date Time Parser ", e1);
                 return null; // Ignore invalid formats
             }
        }
    }
    
    public static String convertBirthDateWithPivot(String dateStr) {
        if (dateStr == null || dateStr.trim().isEmpty()) {
            LOGGER.info("Received null or empty birthdate string");
            return null;
        }

        String cleanedDateStr = dateStr.trim().replaceAll("\\s+", " ");
        // 👇 Compute pivot dynamically each time
        int currentYear = Year.now().getValue();
        int pivotYear = currentYear % 100;
        int baseYear = currentYear - 99; // e.g., 2025 → baseYear = 1926
        // removed 8/9/25 LOGGER.info("Attempting to convert birthdate with pivot year {}: {} and Base Year of {}", pivotYear, cleanedDateStr,baseYear);


        List<DateTimeFormatter> probableFormatters = guessFormattersFor(cleanedDateStr, baseYear); //guessFormatters(cleanedDateStr);//getFormattersFor(dateStr); //guessFormatters(cleanedDateStr);
//System.err.println("birth list: "+probableFormatters.size());
        Optional<LocalDate> parsedDate = probableFormatters.stream()
            .map(formatter -> parseDate(cleanedDateStr, formatter)) // parseBirthDateWithPivot(cleanedDateStr, formatter, pivotYear))
            .filter(Objects::nonNull)
            .findFirst();

        if (parsedDate.isPresent()) {
            String formattedDate = parsedDate.get().format(OUTPUT_FORMAT);
            // removed 8/9/25 LOGGER.info("Successfully converted birthdate: {} → {}", cleanedDateStr, formattedDate);
            return formattedDate;
        } else {
            LOGGER.info("Failed to parse birthdate with pivot: {}", cleanedDateStr);
            return null;
        }
    }

    private static LocalDate parseBirthDateWithPivot(String dateStr, DateTimeFormatter formatter, int pivotYear) {
        try {
            // Handle 2-digit year formats explicitly
            String pattern = formatter.toString();
            //System.err.println("pivot pattern: "+pattern);
            //boolean isTwoDigitYear = pattern.contains("yy") && !pattern.contains("yyyy");
         // Attempt to parse using the formatter
            TemporalAccessor parsed = formatter.parse(dateStr);
            //System.err.println("is supported: "+parsed.isSupported(ChronoField.YEAR_OF_ERA));
            //System.err.println("parse get: "+parsed.get(ChronoField.YEAR_OF_ERA));
            // Check if the year is a reduced year (2 digits)
            boolean isTwoDigitYear = parsed.isSupported(ChronoField.YEAR_OF_ERA) && parsed.get(ChronoField.YEAR_OF_ERA) < 100;
            
            //System.err.println("isTwoDigitYear: " + isTwoDigitYear);
//System.err.println("pivot is two : "+isTwoDigitYear);
            if (isTwoDigitYear) {
                //System.err.println("yes");
            	//TemporalAccessor parsed = formatter.parse(dateStr);
            	//System.err.println("parsed: "+parsed);
                int year = parsed.get(ChronoField.YEAR_OF_ERA); // will return 0–99
                //System.err.println("parsed year: "+year);
                int currentYear = Year.now().getValue();
                
                int century = (year <= pivotYear) ? 2000 : 1900;
                //System.err.println("century: "+century+" pivot: "+pivotYear);
                int resolvedYear = century + year;

                // Validate leap year edge case
                int month = parsed.get(ChronoField.MONTH_OF_YEAR);
                //System.err.println("month: "+month);
                int day = parsed.get(ChronoField.DAY_OF_MONTH);
                //System.err.println("day: "+day);
                return LocalDate.of(resolvedYear, month, day); // throws if invalid (e.g., 29/02/1900)
            }

            // Try normal parsing for non-pivot formats
            return LocalDate.parse(dateStr, formatter);
        } catch (Exception e) {
            LOGGER.info("Parsing with pivot failed for '{}': {}", dateStr, e.getMessage());
            return null;
        }
    }
    
    
    private static List<DateTimeFormatter> guessFormattersFor(String dateStr, int baseYear) {
        if (dateStr == null) {
            return Collections.emptyList();
        }
        if (dateStr.contains("T")) {
            return getIsoFormatters(baseYear);
        }
        if (dateStr.contains("/")) {
            return getSlashFormatters(baseYear);
        }
        if (dateStr.contains("-") && !dateStr.contains("T")) {
            return getDashFormatters(baseYear);
        }
        if (dateStr.contains(".")) {
            return getDotFormatters(baseYear);
        }
        if (dateStr.matches("\\d+")) { // Only digits
            return getCompactDigitFormatters(baseYear);
        }
        return FORMATTERS; // fallback
    }
    
    private static List<DateTimeFormatter> guessFormatters(String dateStr) {
        if (dateStr == null) {
            return Collections.emptyList();
        }
        if (dateStr.contains("T")) {
            return ISO_FORMATTERS;
        }
        if (dateStr.contains("/")) {
            return SLASH_FORMATTERS;
        }
        if (dateStr.contains("-")) {
            return DASH_FORMATTERS;
        }
        if (dateStr.contains(".")) {
            return DOT_FORMATTERS;
        }
        if (dateStr.matches("\\d+")) { // Only digits
            return COMPACT_DIGIT_FORMATTERS;
        }
        return FORMATTERS; // fallback
    }
    private static DateTimeFormatter createDynamicYYFormatter_old(String pattern) {
        int currentYear = Year.now().getValue(); // e.g., 2025
        int pivot = currentYear - 100; // Adjust the pivot as needed
        
        DateTimeFormatterBuilder builder = new DateTimeFormatterBuilder();
        
        // Handle the pattern by checking for "yy" and applying dynamic year formatting
        if (pattern.equals("yyMMdd")) {
            builder.appendValueReduced(ChronoField.YEAR, 2, 2, pivot); // Apply dynamic year logic
            builder.appendPattern("MMdd");  // Static month and day parts
        } else if (pattern.equals("ddMMyy")) {
            builder.appendPattern("ddMM");  // Static day and month parts
            builder.appendValueReduced(ChronoField.YEAR, 2, 2, pivot); // Apply dynamic year logic
        } else if (pattern.equals("yyMMddHHmmss")) {
            builder.appendValueReduced(ChronoField.YEAR, 2, 2, pivot); // Apply dynamic year logic
            builder.appendPattern("MMddHHmmss");  // Static month, day, hour, minute, second parts
        } else {
            // Handle other patterns here if necessary
            String[] parts = pattern.split("[-/\\. ]"); // Split based on common separators (hyphen, slash, dot, space)
        
            for (String part : parts) {
                if (part.equals("yy")) {
                    builder.appendValueReduced(ChronoField.YEAR, 2, 2, pivot); // Apply dynamic year logic
                } else {
                    builder.appendPattern(part); // Append other parts as static
                }
            }
        }

        return builder.toFormatter();
    }

    private static DateTimeFormatter buildDynamicYYFormatter(String pattern) {
        int currentYear = Year.now().getValue();
        int pivot = currentYear - 99;

        DateTimeFormatterBuilder builder = new DateTimeFormatterBuilder();
        int i = 0;
        while (i < pattern.length()) {
            char c = pattern.charAt(i);

            if (c == 'y') {
                if (i + 1 < pattern.length() && pattern.charAt(i + 1) == 'y') {
                    // Append dynamic pivot for "yy"
                    builder.appendValueReduced(ChronoField.YEAR, 2, 2, pivot);
                    i += 2;
                } else {
                    // Unexpected single y
                    builder.appendPattern("y");
                    i++;
                }
            } else if (Character.isLetter(c)) {
                // For d, M, H, m, s etc — append normally
                int j = i;
                while (j < pattern.length() && pattern.charAt(j) == c) {
                    j++;
                }
                String subPattern = pattern.substring(i, j);
                builder.appendPattern(subPattern);
                i = j;
            } else {
                // For literals like '/', '-', ':', ' '
                builder.appendLiteral(c);
                i++;
            }
        }

        return builder.toFormatter();
    }


    
    
    private static List<DateTimeFormatter> getSlashFormatters(int baseYear) {
        return Arrays.asList(
            // dd/MM/yyyy
            DateTimeFormatter.ofPattern("dd/MM/yyyy"),
            // dd/MM/yy (with reduced year)
            buildReducedFormatter("dd/MM/", "", baseYear),
            // dd/MM/yyyy HH:mm:ss
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"),
            // yyyy/MM/dd HH:mm:ss
            DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss"),
            // yy/MM/dd HH:mm:ss (with reduced year)
            buildReducedFormatter("", "/MM/dd HH:mm:ss", baseYear),
            //new DateTimeFormatterBuilder()
              //  .appendPattern("yy/MM/dd HH:mm:ss")
               // .parseDefaulting(ChronoField.YEAR, baseYear)
               // .toFormatter(),
            // MM/dd/yyyy
            DateTimeFormatter.ofPattern("MM/dd/yyyy"),            
            // MM/dd/yy (with reduced year)
            buildReducedFormatter("MM/dd/", "", baseYear)  
            //new DateTimeFormatterBuilder()
              //  .appendPattern("MM/dd/")
               // .appendValueReduced(ChronoField.YEAR, 2, 2, baseYear)
               // .toFormatter()
        );
    }

    private static List<DateTimeFormatter> getIsoFormatters(int baseYear) {
        return Arrays.asList(
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss'Z'"),
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'"),
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"),
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS")

            
		/*
		 * new DateTimeFormatterBuilder() .appendPattern("yy-MM-dd HH:mm:ss")
		 * .parseDefaulting(ChronoField.YEAR, baseYear) .toFormatter()
		 */
        );
    }

    private static List<DateTimeFormatter> getDashFormatters(int baseYear) {
        return Arrays.asList(
            DateTimeFormatter.ofPattern("MM-dd-yyyy"),
            //yy-MM-dd
            buildReducedFormatter("", "-MM-dd", baseYear),
            // MM-dd-yy (with reduced year)
            buildReducedFormatter("MM-dd-", "", baseYear),
				/*
				 * new DateTimeFormatterBuilder() .appendPattern("MM-dd-")
				 * .appendValueReduced(ChronoField.YEAR, 2, 2, baseYear) .toFormatter(),
				 */
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"),
            // dd-MM-yy HH:mm:ss (with reduced year)
            buildReducedFormatter("dd-MM", " HH:mm:ss", baseYear),
            /*new DateTimeFormatterBuilder()
                .appendPattern("dd-MM-")
                .appendValueReduced(ChronoField.YEAR, 2, 2, baseYear)
                .appendPattern(" HH:mm:ss")
                .toFormatter()*/
            
            DateTimeFormatter.ofPattern("yyyy-MM-dd"),           
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"),
            // yy-MM-dd HH:mm:ss (with reduced year)
            buildReducedFormatter("", "-MM-dd HH:mm:ss", baseYear)
        );
    }

    private static List<DateTimeFormatter> getDotFormatters(int baseYear) {
        return Arrays.asList(
            DateTimeFormatter.ofPattern("dd.MM.yyyy"),
            DateTimeFormatter.ofPattern("yyyy.MM.dd"),
            // dd.MM.yy (with reduced year)
            buildReducedFormatter("dd.MM.", "", baseYear), 
            
            // yy.MM.dd (with reduced year)
            buildReducedFormatter("", ".MM.dd", baseYear) 
        );
    }

    private static List<DateTimeFormatter> getCompactDigitFormatters(int baseYear) {
        return Arrays.asList(
            DateTimeFormatter.ofPattern("yyyyMMdd"),
            // yyMMdd (with reduced year)
            buildReducedFormatter("", "MMdd", baseYear),
            DateTimeFormatter.ofPattern("ddMMyyyy"),
            // ddMMyy (with reduced year)
            buildReducedFormatter("ddMM", "", baseYear), 
            DateTimeFormatter.ofPattern("yyyyMMddHHmmss"),
            // yyMMddHHmmss (with reduced year)
            buildReducedFormatter("", "MMddHHmmss", baseYear)
        );
    }
    
    
    private static DateTimeFormatter buildReducedFormatter(String patternPrefix, String patternSuffix, int baseYear) {
        return new DateTimeFormatterBuilder()
            .appendPattern(patternPrefix)                       // ex: "dd/MM/"
            .appendValueReduced(ChronoField.YEAR, 2, 2, baseYear) // handle pivot logic for yy
            .appendPattern(patternSuffix)                       // ex: "" or " HH:mm:ss"
            .toFormatter();
    }

    
    private static List<DateTimeFormatter> getSlashFormatters_1(int baseYear) {
        return Arrays.asList(
            DateTimeFormatter.ofPattern("dd/MM/yyyy"),
            DateTimeFormatter.ofPattern("MM/dd/yyyy"),
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"),
            DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss"),
            buildReducedFormatter("dd/MM/", "", baseYear),                 // dd/MM/yy
            buildReducedFormatter("MM/dd/", "", baseYear),                 // MM/dd/yy
            buildReducedFormatter("", "/MM/dd HH:mm:ss", baseYear)         // yy/MM/dd HH:mm:ss
        );
    }

	/*
	 * private static List<DateTimeFormatter> guessFormatters(String dateStr) { if
	 * (dateStr.contains("T")) { // Date-Time format with 'T' inside (ISO
	 * LocalDateTime) return Arrays.asList(DateTimeFormatter.ISO_LOCAL_DATE_TIME,
	 * DateTimeFormatter.ISO_DATE_TIME); } else if (dateStr.contains("/")) { if
	 * (dateStr.length() <= 8) { // Example: 11/03/25 return Arrays.asList(
	 * DateTimeFormatter.ofPattern("dd/MM/yy"),
	 * DateTimeFormatter.ofPattern("d/M/yy") ); } else { // Example: 11/03/2025
	 * return Arrays.asList( DateTimeFormatter.ofPattern("dd/MM/yyyy"),
	 * DateTimeFormatter.ofPattern("d/M/yyyy") ); } } else if
	 * (dateStr.contains("-")) { return
	 * Arrays.asList(DateTimeFormatter.ISO_LOCAL_DATE); } else { // Unknown,
	 * fallback to all return FORMATTERS; } }
	 */



}

