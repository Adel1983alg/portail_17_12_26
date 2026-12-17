package dz.ba.portail.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ValidationRule {

    private Integer length;  // Expected length of the field
    private String regex;    // Regex pattern for validation
    private Integer min;     // Optional: Minimum value (for numeric fields)
    private Integer max;     // Optional: Maximum value (for numeric fields)
    private String format;   // Optional: Date format (e.g., "dd/MM/yyyy")

    // Getters & Setters
    public Integer getLength() { return length; }
    public void setLength(Integer length) { this.length = length; }

    public String getRegex() { return regex; }
    public void setRegex(String regex) { this.regex = regex; }

    public Integer getMin() { return min; }
    public void setMin(Integer min) { this.min = min; }

    public Integer getMax() { return max; }
    public void setMax(Integer max) { this.max = max; }

    public String getFormat() { return format; }
    public void setFormat(String format) { this.format = format; }

    @Override
    public String toString() {
        return "ValidationRule{" +
                "length=" + length +
                ", regex='" + regex + '\'' +
                ", min=" + min +
                ", max=" + max +
                ", format='" + format + '\'' +
                '}';
    }
}

