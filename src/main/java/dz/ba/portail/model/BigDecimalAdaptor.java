package dz.ba.portail.model;

import java.math.BigDecimal;

import javax.xml.bind.annotation.adapters.XmlAdapter;

public class BigDecimalAdaptor extends XmlAdapter<String, BigDecimal>{

	@Override
	public BigDecimal unmarshal(String v) throws Exception {
		// TODO Auto-generated method stub
		// removed 12/06/26  System.err.println("ds unmarchal: "+v);
		if(v.contains(",")) {
			//System.err.println("v: "+v);
			v=v.replace(",", ".");
		}
		// removed 12/06/26 System.err.println("new v: "+v);
		return new BigDecimal(v.trim());
	}

	@Override
	public String marshal(BigDecimal v) throws Exception {
		// TODO Auto-generated method stub
		if (v!= null)
        {
            return v.toString();
        }
        return null;
	}

}
