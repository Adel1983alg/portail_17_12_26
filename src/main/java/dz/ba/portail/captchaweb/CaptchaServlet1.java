package dz.ba.portail.captchaweb;

import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.OutputStream;
import java.util.Random;

import javax.imageio.ImageIO;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebInitParam;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * Servlet implementation class CaptchaServlet
 */
@WebServlet(
		name = "CaptchaServlet11", 
		urlPatterns = { "/captchaServlet11" }, 
		loadOnStartup = 3,
		initParams = { 
				@WebInitParam(name = "height", value = "30", description = "passing height"), 
				@WebInitParam(name = "width", value = "120", description = "passing width")
		})
public class CaptchaServlet1 extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private int height = 0;
    private int width = 0;
    public static final String CAPTCHA_KEY = "captcha_key_name"; 
    /**
     * @see HttpServlet#HttpServlet()
     */
    public CaptchaServlet1() {
        super();
        // TODO Auto-generated constructor stub
    }

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// TODO Auto-generated method stub
		response.getWriter().append("Served at: ").append(request.getContextPath());
		response.setContentType("image/jpeg");
		  System.out.println("ds servlet");
		  
		  int width = 100; int height = 40; 
		  response.setHeader("Cache-Control","no-cache, no-store, must-revalidate"); // HTTP 1.1.
		  response.setHeader("Pragma", "no-cache"); // HTTP 1.0.
		  response.setDateHeader("Expires", 0); // Proxies.
		  
		  BufferedImage image = new BufferedImage(width, height,
		  BufferedImage.TYPE_INT_RGB); 
		  Graphics2D graphics2D = image.createGraphics();
		  // Hashtable<TextAttribute, Object> map = new Hashtable<TextAttribute, Object>(); 
		  Random r = new Random(); 
		  String token = Long.toString(Math.abs(r.nextLong()), 36); 
		  String ch = token.substring(0, 6);
		  Color c = new Color(0.6662f, 0.4569f, 0.3232f); 
		  GradientPaint gp = new  GradientPaint(30, 30, c, 15, 25, Color.white, true); graphics2D.setPaint(gp);
		  Font font = new Font("Verdana", Font.CENTER_BASELINE, 26);
		  graphics2D.setFont(font); 
		  graphics2D.drawString(ch, 2, 20);
		  graphics2D.dispose(); 
		  HttpSession session = request.getSession(true);
		  session.setAttribute(CAPTCHA_KEY, ch);
		  
		  OutputStream outputStream = response.getOutputStream(); 
		  ImageIO.write(image,"jpeg", outputStream); 
		  outputStream.close();
		 
    }
	

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// TODO Auto-generated method stub
		/*
		 * System.err.println("ds servlet");
		 * 
		 * int width = 100; int height = 40; response.setHeader("Cache-Control",
		 * "no-cache, no-store, must-revalidate"); // HTTP 1.1.
		 * response.setHeader("Pragma", "no-cache"); // HTTP 1.0.
		 * response.setDateHeader("Expires", 0); // Proxies.
		 * 
		 * BufferedImage image = new BufferedImage(width, height,
		 * BufferedImage.TYPE_INT_RGB); Graphics2D graphics2D = image.createGraphics();
		 * // Hashtable<TextAttribute, Object> map = new Hashtable<TextAttribute,
		 * Object>(); Random r = new Random(); String token =
		 * Long.toString(Math.abs(r.nextLong()), 36); String ch = token.substring(0, 6);
		 * Color c = new Color(0.6662f, 0.4569f, 0.3232f); GradientPaint gp = new
		 * GradientPaint(30, 30, c, 15, 25, Color.white, true); graphics2D.setPaint(gp);
		 * Font font = new Font("Verdana", Font.CENTER_BASELINE, 26);
		 * graphics2D.setFont(font); graphics2D.drawString(ch, 2, 20);
		 * graphics2D.dispose(); HttpSession session = request.getSession(true);
		 * session.setAttribute(CAPTCHA_KEY, ch);
		 * 
		 * OutputStream outputStream = response.getOutputStream(); ImageIO.write(image,
		 * "jpeg", outputStream); outputStream.close();
		 */
		doGet(request, response);
	}

	public int getHeight() {
		return height;
	}

	public void setHeight(int height) {
		this.height = height;
	}

	public int getWidth() {
		return width;
	}

	public void setWidth(int width) {
		this.width = width;
	}

	public static String getCaptchaKey() {
		return CAPTCHA_KEY;
	}

}
