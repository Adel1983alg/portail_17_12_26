package dz.ba.portail.util;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

public class CharsetDetectorUtils {

    /**
     * Détecte l'encodage réel du flux en lisant le BOM (Byte Order Mark).
     * Si aucun BOM n'est trouvé, renvoie "UTF-8 (no BOM or fallback)".
     * 
     * @param inputStream Le flux du fichier (il doit supporter mark/reset).
     * @return L'encodage détecté : "UTF-8", "UTF-16BE", "UTF-16LE", ou "UTF-8 (no BOM or fallback)".
     * @throws IOException en cas de lecture impossible.
     */
    public static String detectCharset(InputStream inputStream) throws IOException {
        inputStream.mark(4); // Marque la position de départ
        byte[] bom = new byte[4];
        int n = inputStream.read(bom, 0, bom.length);
        //System.err.println("Charset n: "+n);
        inputStream.reset(); // Remet le flux au début

        if (n >= 2) {
            // UTF-16 BE BOM : FE FF
        	// System.err.println("n>=2");
            if ((bom[0] & 0xFF) == 0xFE && (bom[1] & 0xFF) == 0xFF) {
            	// System.err.println("UTF-16BE");
            	return "UTF-16BE";
            }
            // UTF-16 LE BOM : FF FE
            if ((bom[0] & 0xFF) == 0xFF && (bom[1] & 0xFF) == 0xFE) {
            	// System.err.println("UTF-16LE");
            	return "UTF-16LE";
            }
        }
        if (n >= 3) {
            // UTF-8 BOM : EF BB BF
        	// System.err.println("n>=3");
            if ((bom[0] & 0xFF) == 0xEF && (bom[1] & 0xFF) == 0xBB && (bom[2] & 0xFF) == 0xBF) {
            	// System.err.println("UTF-8");
            	return "UTF-8";
            }
        }

        // Sinon, pas de BOM détecté → fallback : probablement UTF-8
        return "UTF-8";
    }
    
    public static String detectXmlDeclaredEncoding(InputStream inputStream, String realCharSet) throws IOException {
        
    	// inputStream.reset();  removed  5/6/25 
    	inputStream.mark(4096); // Marque la position de début, buffer 4 Ko
    	
        BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, Charset.forName(realCharSet)));// StandardCharsets.UTF_8));

        String firstLine;
        while ((firstLine = reader.readLine()) != null) {
            firstLine = firstLine.trim();
            //  Supprime le BOM éventuel (caractère Unicode U+FEFF) en début de ligne
            if (!firstLine.isEmpty() && firstLine.charAt(0) == '\uFEFF') {
            //System.err.println("oui ffff");
            	firstLine = firstLine.substring(1);
            }
           // System.err.println("LINE: [" + firstLine + "]");

            if (firstLine.startsWith("<?xml")) {
                // Utiliser une regex pour extraire l'attribut encoding (entre ' ou ")
            	//System.err.println("start with xml");
                java.util.regex.Pattern pattern = java.util.regex.Pattern.compile("encoding=[\"']([^\"']+)[\"']");
                java.util.regex.Matcher matcher = pattern.matcher(firstLine);
                if (matcher.find()) {
                    //System.err.println("match find");
                    //System.err.println(matcher.group(1));
                	return matcher.group(1);
                }
                break; // pas besoin de continuer après la déclaration XML
            }
        }
        
     //  Remets le flux à la position marquée pour d’autres lectures (si besoin plus tard)
        inputStream.reset();
        return null; // Pas d'encodage déclaré trouvé
            
            /*if (firstLine.startsWith("<?xml")) {
                int encodingIndex = firstLine.indexOf("encoding=");
                if (encodingIndex != -1) {
                    int startQuote = firstLine.indexOf('"', encodingIndex);
                    int endQuote = firstLine.indexOf('"', startQuote + 1);
                    if (startQuote != -1 && endQuote != -1) {
                        return firstLine.substring(startQuote + 1, endQuote);
                    }
                    startQuote = firstLine.indexOf('\'', encodingIndex);
                    endQuote = firstLine.indexOf('\'', startQuote + 1);
                    if (startQuote != -1 && endQuote != -1) {
                        return firstLine.substring(startQuote + 1, endQuote);
                    }
                }
                break; // pas besoin de continuer après la déclaration XML
            }
        }
        return null; // Pas d'encodage déclaré trouvé
*/    
            
        
        }
}

