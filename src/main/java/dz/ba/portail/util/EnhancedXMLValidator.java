package dz.ba.portail.util;

import org.xml.sax.Attributes;
import org.xml.sax.ErrorHandler;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;
import org.xml.sax.helpers.DefaultHandler;

import javax.xml.XMLConstants;
import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.ValidatorHandler;

import java.io.File;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class EnhancedXMLValidator {

  //  private final Schema schema;
    private final List<ValidationError> errorMessages = new ArrayList<>();
    private final StringBuilder context = new StringBuilder(); // For tracking context

    // Constructor to accept an XSD path
    public EnhancedXMLValidator(File xsdPath) throws SAXException {
        //SchemaFactory factory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
        System.out.println("Schema loaded 1: " + xsdPath.getAbsolutePath());
        //this.schema = factory.newSchema(xsdPath);
    }

   

	// Validate method
    public void validate(InputStream xmlInputStream , File xsdPath) throws Exception {
        //errorMessages.clear(); // Clear any previous errors
        System.out.println("Starting validation...");
        //System.out.println("Schema loaded: " + schema.getAbsolutePath());
System.err.println("validate error 1: " +errorMessages.size());
        SAXParserFactory saxfactory = SAXParserFactory.newInstance();
        saxfactory.setNamespaceAware(true);
        saxfactory.setValidating(false); // Ensure validation is enabled

        SAXParser saxParser = saxfactory.newSAXParser();
        
        SchemaFactory factory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
        System.out.println("Schema loaded 1: " + xsdPath.getAbsolutePath());
      
        Schema schema1 = factory.newSchema(xsdPath);
        System.err.println("Schema loaded successfully: " + schema1.getClass().getName()); // Crucial check
        ValidatorHandler validatorHandler = schema1.newValidatorHandler(); //schema.newValidatorHandler();
        System.err.println("validate error 2: " +errorMessages.size());
       
     // Set error handler for ValidatorHandler
        validatorHandler.setErrorHandler(new org.xml.sax.helpers.DefaultHandler() {
            @Override
            public void error(org.xml.sax.SAXParseException e) throws SAXException {
            	System.err.println("EROR");
            	collectError("ERROR", e);
            }

            @Override
            public void fatalError(org.xml.sax.SAXParseException e) throws SAXException {
            	System.err.println("FATAL");
            	collectError("FATAL", e);
            }

            @Override
            public void warning(org.xml.sax.SAXParseException e) throws SAXException {
            	System.err.println("warning");
            	collectError("WARNING", e);
            }

			/*
			 * private void collectError(String severity, SAXException exception) {
			 * errorMessages.add(new ValidationError(severity, exception.getMessage(), -1,
			 * -1, "Unknown Context")); System.err.println(severity + ": " +
			 * exception.getMessage()); }
			 */
            
            private void collectError(String severity, SAXParseException exception) {
                System.err.println("collect error");
            	String currentContext = context.length() > 0 ? context.toString() : "ROOT";
                ValidationError error = new ValidationError(severity, exception.getMessage(), exception.getLineNumber(), exception.getColumnNumber(), currentContext);
                errorMessages.add(error);
            }
        });
        
     // Create and link EnhancedHandler to ValidatorHandler
        EnhancedHandler handler = new EnhancedHandler(validatorHandler, context);
        
        validatorHandler.setContentHandler(handler);
        
        System.err.println("validate before saxParser");
        System.err.println("validate error 3: " +errorMessages.size());
        saxParser.parse(xmlInputStream, handler);
        System.err.println("validate error 4: " +errorMessages.size());
    }
    
	/*
	 * private void collectError(String severity, SAXParseException exception) {
	 * String currentContext = context.length() > 0 ? context.toString() : "ROOT";
	 * System.err.println("collector: "+currentContext+
	 * " messag: "+exception.getMessage()); ValidationError error = new
	 * ValidationError( severity, exception.getMessage(), exception.getLineNumber(),
	 * exception.getColumnNumber(), currentContext ); errorMessages.add(error); }
	 */

    // Retrieve error messages
    public List<ValidationError> getErrorMessages() {
        return errorMessages;
    }

    // Nested ValidationError class
    public static class ValidationError {
        private final String severity;
        private final String message;
        private final int line;
        private final int column;
        private final String context;

        public ValidationError(String severity, String message, int line, int column, String context) {
            this.severity = severity;
            this.message = message;
            this.line = line;
            this.column = column;
            this.context = context;
        }

        @Override
        public String toString() {
            return String.format("%s at line %d, column %d in context '%s': %s",
                    severity, line, column, context, message);
        }
    }

    // EnhancedHandler class
    private static class EnhancedHandler extends DefaultHandler {
        private final ValidatorHandler validatorHandler;
       // private final List<ValidationError> errorMessages;
        private final StringBuilder context; //= new StringBuilder();

        public EnhancedHandler(ValidatorHandler validatorHandler, StringBuilder context) {
            this.validatorHandler = validatorHandler;
            this.context=context;
            //this.errorMessages = errorMessages;
            System.err.println("enhanced handler: ");
        
        }

        @Override
        public void startElement(String uri, String localName, String qName, Attributes attributes) throws SAXException {
            // Build the context string with attribute values if available
            StringBuilder elementContext = new StringBuilder(qName);
            System.err.println("start elem qName: "+qName);
            for (int i = 0; i < attributes.getLength(); i++) {
                elementContext.append("[").append(attributes.getQName(i)).append("=").append(attributes.getValue(i)).append("]");
            }
            context.append("/").append(elementContext);
            validatorHandler.startElement(uri, localName, qName, attributes);
        }

        @Override
        public void endElement(String uri, String localName, String qName) throws SAXException {
            validatorHandler.endElement(uri, localName, qName);
            System.err.println("end element");
            context.setLength(context.lastIndexOf("/"));
        }

        @Override
        public void characters(char[] ch, int start, int length) throws SAXException {
            validatorHandler.characters(ch, start, length);
        }

       
    }
}
