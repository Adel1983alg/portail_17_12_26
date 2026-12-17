package dz.ba.portail.util;

import org.xml.sax.Attributes;
import org.xml.sax.ErrorHandler;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;
import org.xml.sax.helpers.DefaultHandler;

import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;
import javax.xml.validation.Schema;
import javax.xml.validation.ValidatorHandler;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class EnhancedXMLValidator1 {

    static class ValidationError {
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

    public List<ValidationError> validateXML(InputStream xmlInputStream, Schema schema) {
        List<ValidationError> errorMessages = new ArrayList<>();

        try {
            SAXParserFactory factory = SAXParserFactory.newInstance();
            factory.setNamespaceAware(true);

            SAXParser saxParser = factory.newSAXParser();
            ValidatorHandler validatorHandler = schema.newValidatorHandler();
            EnhancedHandler handler = new EnhancedHandler(validatorHandler, errorMessages);

            saxParser.parse(xmlInputStream, handler);
        } catch (Exception e) {
            e.printStackTrace();
        }

        return errorMessages;
    }

    static class EnhancedHandler extends DefaultHandler {
        private final ValidatorHandler validatorHandler;
        private final List<ValidationError> errorMessages;
        private final StringBuilder context = new StringBuilder();

        public EnhancedHandler(ValidatorHandler validatorHandler, List<ValidationError> errorMessages) {
            this.validatorHandler = validatorHandler;
            this.errorMessages = errorMessages;
            validatorHandler.setErrorHandler(new ErrorHandler() {
                @Override
                public void warning(SAXParseException exception) throws SAXException {
                    collectError("WARNING", exception);
                }

                @Override
                public void error(SAXParseException exception) throws SAXException {
                    collectError("ERROR", exception);
                }

                @Override
                public void fatalError(SAXParseException exception) throws SAXException {
                    collectError("FATAL", exception);
                }
            });
        }

        @Override
        public void startElement(String uri, String localName, String qName, Attributes attributes) throws SAXException {
           // context.append("/").append(qName);
           // validatorHandler.startElement(uri, localName, qName, attributes);
            
            // Build the context string with attribute values if available
            StringBuilder elementContext = new StringBuilder(qName);
            
            // Include attribute values for better identification
            for (int i = 0; i < attributes.getLength(); i++) {
                String attrName = attributes.getQName(i);
                String attrValue = attributes.getValue(i);
                elementContext.append("[").append(attrName).append("=").append(attrValue).append("]");
            }
            
            // Append to the overall context
            context.append("/").append(elementContext);
            
            // Pass to the validator
            validatorHandler.startElement(uri, localName, qName, attributes);
        }

        @Override
        public void endElement(String uri, String localName, String qName) throws SAXException {
            validatorHandler.endElement(uri, localName, qName);
            context.setLength(context.lastIndexOf("/"));
        }

        @Override
        public void characters(char[] ch, int start, int length) throws SAXException {
            validatorHandler.characters(ch, start, length);
        }

        private void collectError(String severity, SAXParseException exception) {
            String currentContext = context.length() > 0 ? context.toString() : "ROOT";
            ValidationError error = new ValidationError(
                    severity,
                    exception.getMessage(),
                    exception.getLineNumber(),
                    exception.getColumnNumber(),
                    currentContext
            );
            errorMessages.add(error);
        }
    }
}
