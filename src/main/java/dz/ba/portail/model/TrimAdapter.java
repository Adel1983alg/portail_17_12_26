package dz.ba.portail.model;

import javax.xml.bind.annotation.adapters.XmlAdapter;

public class TrimAdapter extends XmlAdapter<String, String> {
    @Override
    public String unmarshal(String v) {
        return v != null ? v.trim() : null;
    }

    @Override
    public String marshal(String v) {
        return v; // No need to modify when marshalling
    }
}
