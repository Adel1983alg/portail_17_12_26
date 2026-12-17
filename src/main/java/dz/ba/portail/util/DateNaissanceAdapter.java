package dz.ba.portail.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.List;

import javax.xml.bind.annotation.adapters.XmlAdapter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DateNaissanceAdapter extends XmlAdapter<String, LocalDate> {
    private static final Logger LOGGER = LoggerFactory.getLogger(DateNaissanceAdapter.class);
    private static final DateTimeFormatter OUTPUT_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @Override
    public LocalDate unmarshal(String date) throws Exception {
        if (date == null || date.trim().isEmpty()) {
            LOGGER.warn("Received null or empty birthdate");
            return null;
        }

        //  removed 9/9/2025 LOGGER.info("Unmarshalling birthdate: {}", date);
        String converted = DateFormatConverter.convertBirthDateWithPivot(date);
        return (converted != null) ? LocalDate.parse(converted, OUTPUT_FORMAT) : null;
    }

    @Override
    public String marshal(LocalDate date) throws Exception {
        if (date == null) return null;
        return date.format(OUTPUT_FORMAT);
    }
}
