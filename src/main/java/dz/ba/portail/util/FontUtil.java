package dz.ba.portail.util;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

import javax.servlet.ServletContext;

import com.lowagie.text.Font;
import com.lowagie.text.pdf.BaseFont;

public class FontUtil {

    public static Font getSafeFont(ServletContext servletContext, float size, int style) {
        try {
            String fontPath = "/resources/font/NotoSans-Regular.ttf";
            InputStream fontStream = servletContext.getResourceAsStream(fontPath);
            System.err.println("fontStream: "+fontStream);
            if (fontStream != null) {
                System.err.println("font stream not null");
            	byte[] fontBytes = toByteArray(fontStream);
            	if (fontBytes.length == 0) {
                    System.err.println("Font file is empty.");
                    throw new IOException("Font file is empty");
                }
            	System.err.println("Font byte size: " + fontBytes.length);
                BaseFont baseFont = BaseFont.createFont("NotoSans", BaseFont.IDENTITY_H, BaseFont.EMBEDDED, true, fontBytes, null);
               // System.out.println("BaseFont family name: " + baseFont.getFamilyFontName()[0][3]); // Usually returns "Arial"
               // System.out.println("PostScript name: " + baseFont.getPostscriptFontName());

                return new Font(baseFont, size, style);
            }else {
            	System.err.println("font stream null");
            }
        } catch (Exception e) {
        	System.err.println("⚠️ Failed to load custom font, fallback to Helvetica.");
            e.printStackTrace();
            return new Font(Font.HELVETICA, size, style);
        }
        // Fallback font
        return new Font(Font.HELVETICA, size, style);
    }

    private static byte[] toByteArray(InputStream in) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        int nRead;
        byte[] data = new byte[4096];
        while ((nRead = in.read(data, 0, data.length)) != -1) {
            buffer.write(data, 0, nRead);
        }
        buffer.flush();
        return buffer.toByteArray();
    }
}


