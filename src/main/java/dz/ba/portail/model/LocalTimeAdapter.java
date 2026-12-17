package dz.ba.portail.model;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

import javax.xml.bind.annotation.adapters.XmlAdapter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LocalTimeAdapter extends XmlAdapter<String, LocalTime> {
	private static final Logger LOGGER = LoggerFactory.getLogger(LocalDateAdapter.class);
	private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm:ss");
    
    @Override
    public LocalTime unmarshal(String v) throws Exception {
        return v != null && !v.isEmpty() ? LocalTime.parse(v, formatter) : null;
    }
    
    @Override
    public String marshal(LocalTime v) throws Exception {
        return v != null ? v.format(formatter) : null;
    }

}
