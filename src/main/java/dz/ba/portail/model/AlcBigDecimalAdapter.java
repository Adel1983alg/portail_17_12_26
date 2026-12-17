package dz.ba.portail.model;

import javax.xml.bind.annotation.adapters.XmlAdapter;
import java.math.BigDecimal;
//import java.text.DecimalFormat;
//import java.text.DecimalFormatSymbols;
//import java.util.Locale;

public class AlcBigDecimalAdapter extends XmlAdapter<String, BigDecimal> {

    @Override
    public BigDecimal unmarshal(String value) throws Exception {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }

        // Replace comma with dot if necessary
        value = value.replace(",", ".");

        return new BigDecimal(value);
    }

    @Override
    public String marshal(BigDecimal value) throws Exception {
        return (value != null) ? value.toPlainString() : null;
    }
}