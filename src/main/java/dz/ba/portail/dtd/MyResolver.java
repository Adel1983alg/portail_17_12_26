package dz.ba.portail.dtd;

import java.io.IOException;
import java.io.InputStream;

import org.springframework.core.io.ClassPathResource;
import org.xml.sax.EntityResolver;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

public class MyResolver implements EntityResolver {

    public InputSource resolveEntity(String publicId, String systemId) throws SAXException, IOException {
       //systemId="test.dtd";
    	if (systemId.contains("test.dtd")) {
           //InputStream myDtdRes = getClass().getResourceAsStream("/test.dtd");
           InputStream myDtdRes = new ClassPathResource("test.dtd").getInputStream();
           return new InputSource(myDtdRes);
       } else {
           return null;
       }
    }
}
