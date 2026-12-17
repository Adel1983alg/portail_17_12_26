package dz.ba.portail.captchaweb;

import org.springframework.stereotype.Component;
import javax.annotation.PostConstruct;
import javax.servlet.ServletContext;
import javax.servlet.http.HttpSession;
import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.Random;
import org.springframework.beans.factory.annotation.Autowired;

@Component
public class JigsawCaptchaGenerator {

    // ⚠️ CANVAS_W et CANVAS_H DOIVENT être identiques à .jp__board { width; height; } en CSS
    private static final int CANVAS_W  = 380;
    private static final int CANVAS_H  = 140;
    private static final int MARGIN_X  = 12;
    private static final int MARGIN_Y  = 8;
    public  static final int TOLERANCE = 6;

    @Autowired
    private ServletContext servletContext;

    private BufferedImage outlineLogo;
    private int pieceW, pieceH;

    @PostConstruct
    private void loadAssets() throws Exception {
        try (InputStream is =
                 servletContext.getResourceAsStream("/resources/images/IMG/t00.png")) {
            outlineLogo = ImageIO.read(is);
        }
        pieceW = outlineLogo.getWidth();
        pieceH = outlineLogo.getHeight();

        // Garde-fou: échoue au démarrage plutôt que de produire un board cassé en prod
        if (pieceH + 2 * MARGIN_Y >= CANVAS_H) {
            throw new IllegalStateException(
                "CANVAS_H (" + CANVAS_H + ") trop petit pour pieceH (" + pieceH +
                ") + marges verticales (" + (2 * MARGIN_Y) + "). " +
                "Augmente CANVAS_H dans ce fichier ET dans .jp__board en CSS.");
        }
        if (pieceW + 2 * MARGIN_X >= CANVAS_W) {
            throw new IllegalStateException(
                "CANVAS_W trop petit pour pieceW + marges horizontales.");
        }
    }

    public BufferedImage generateBackground(HttpSession session) {
        BufferedImage canvas = new BufferedImage(CANVAS_W, CANVAS_H, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = canvas.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Random rnd = new Random();
        int maxX = CANVAS_W - pieceW - MARGIN_X;
        int secretX = MARGIN_X + rnd.nextInt(Math.max(1, maxX - MARGIN_X));

        int maxY = CANVAS_H - pieceH - MARGIN_Y;
        int secretY = MARGIN_Y + rnd.nextInt(Math.max(1, maxY - MARGIN_Y));

        Graphics2D gt = (Graphics2D) g.create();
        gt.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.92f));
        gt.drawImage(outlineLogo, secretX, secretY, null);
        gt.dispose();

        g.dispose();

        session.setAttribute("CAPTCHA_X", secretX);
        session.setAttribute("CAPTCHA_Y", secretY);
        session.removeAttribute("captcha");
        return canvas;
    }
}