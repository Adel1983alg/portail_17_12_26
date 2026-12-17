package dz.ba.portail.model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.List;

import javax.xml.bind.annotation.adapters.XmlAdapter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import dz.ba.portail.util.DateFormatConverter;

public class LocalDateAdapter extends XmlAdapter<String, LocalDate> {
	private static final Logger LOGGER = LoggerFactory.getLogger(LocalDateAdapter.class);
	
	private static final DateTimeFormatter OUTPUT_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
	
        @Override
        public LocalDate unmarshal(String date) throws Exception {
            if (date == null || date.trim().isEmpty()) {
            	LOGGER.info("Received null or empty date during unmarshalling");
            	return null;
            }
            
           // System.err.println("unmarchali: "+date);
            // removed 8/9/25 LOGGER.info("Unmarshalling date: {}", date);
            
            String convertedDate = DateFormatConverter.convertToStandardFormat(date);
            //System.err.println("unmarch: "+convertedDate);
            //return (convertedDate != null) ? LocalDate.parse(convertedDate, OUTPUT_FORMAT) : null;  removed 11/03/25
            
            if (convertedDate != null) {
            	
                //LOGGER.info("Converted date for unmarshalling: {} → {}", date, convertedDate);
                return LocalDate.parse(convertedDate, OUTPUT_FORMAT);
            } else {
                LOGGER.info("Unmarshalling failed: Could not convert date {}", date);
                return null;
            }
        }

        @Override
        public String marshal(LocalDate date) throws Exception {
            //return (date == null) ? null : date.format(OUTPUT_FORMAT);
        	if (date == null) {
                LOGGER.info("Received null LocalDate during marshalling");
                return null;
            }

            String formattedDate = date.format(OUTPUT_FORMAT);
            //LOGGER.info("Marshalled LocalDate: {} → {}", date, formattedDate);
            return formattedDate;
        }
    }
