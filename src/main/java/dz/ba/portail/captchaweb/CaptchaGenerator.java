package dz.ba.portail.captchaweb;

import nl.captcha.Captcha;
import nl.captcha.backgrounds.BackgroundProducer;
import nl.captcha.backgrounds.TransparentBackgroundProducer;
import nl.captcha.gimpy.DropShadowGimpyRenderer;
import nl.captcha.gimpy.GimpyRenderer;
import nl.captcha.gimpy.RippleGimpyRenderer;
//import nl.captcha.gimpy.RippleGimpyRenderer;
import nl.captcha.noise.CurvedLineNoiseProducer;
import nl.captcha.noise.NoiseProducer;
import nl.captcha.text.producer.DefaultTextProducer;
import nl.captcha.text.producer.TextProducer;
import nl.captcha.text.renderer.DefaultWordRenderer;
import nl.captcha.text.renderer.WordRenderer;

//import javax.inject.Named;

import org.springframework.beans.factory.InitializingBean;

import java.awt.Color;
import java.awt.Font;
//import java.awt.color.*;
import java.util.ArrayList;
import java.util.List;


public class CaptchaGenerator implements InitializingBean {

	private BackgroundProducer backgroundProducer;
	private TextProducer textProducer;
	private WordRenderer wordRenderer;
	private NoiseProducer noiseProducer;
	private GimpyRenderer gimpyRenderer;
	boolean isBorder;

	public Captcha createCaptcha(int width, int height) {
		Captcha.Builder builder = new Captcha.Builder(width, height)
				.addBackground(backgroundProducer)
				.addText(textProducer, wordRenderer)
				.addNoise(noiseProducer)
				.gimp(gimpyRenderer);
		
		if (isBorder) {
			builder.addBorder();
		}
		
		return builder.build();
	}

	public void setBackgroundProducer(BackgroundProducer backgroundProducer) {
		this.backgroundProducer = backgroundProducer;
	}

	public void setTextProducer(TextProducer textProducer) {
		this.textProducer = textProducer;
	}

	public void setWordRenderer(WordRenderer wordRenderer) {
		//List <String>s=new ArrayList<String>();
		List<Color> colors = new ArrayList<Color>();
		 colors.add(Color.GREEN);
		 colors.add(Color.BLUE);
		
		 List<Font> fonts = new ArrayList<Font>();
		 fonts.add(new Font("Geneva", 2, 32));
		 fonts.add(new Font("arial", 3, 32));
		 wordRenderer=new DefaultWordRenderer(colors, fonts);
		this.wordRenderer = wordRenderer;
	}

	public void setNoiseProducer(NoiseProducer noiseProducer) {
		this.noiseProducer = noiseProducer;
	}

	public void setGimpyRenderer(GimpyRenderer gimpyRenderer) {
		this.gimpyRenderer = gimpyRenderer;
	}
	
	public void setBorder(boolean isBorder) {
		this.isBorder = isBorder;
	}

	@Override
	public void afterPropertiesSet() throws Exception {
		if (this.backgroundProducer == null) {
			this.backgroundProducer = new TransparentBackgroundProducer();
		}

		if (this.textProducer == null) {
			this.textProducer = new DefaultTextProducer();
		}

		if (this.wordRenderer == null) {
			//System.err.println("yes worwonder");
			List<Color> colors = new ArrayList<Color>();
			Color color= new Color(255,0,0);
			Color color1= new Color(60,141,188);
			Color color2= new Color(0,166,90);
			Color color3= new Color(239,228,176);
			colors.add(color);
			colors.add(color1);
			colors.add(color2);
			colors.add(color3);
			 //colors.add(Color.BLUE);
			
			 List<Font> fonts = new ArrayList<Font>();
			 fonts.add(new Font("Geneva", 2, 50));
			 fonts.add(new Font("arial", 3, 50));
			 //wordRenderer=new DefaultWordRenderer(colors, fonts);
			//this.wordRenderer = new DefaultWordRenderer(colors, fonts);
			this.wordRenderer = createDefaultWordRenderer();
		}

		if (this.noiseProducer == null) {
			this.noiseProducer = new CurvedLineNoiseProducer();
		}

		if (this.gimpyRenderer == null) {
			//this.gimpyRenderer = new DropShadowGimpyRenderer(); //RippleGimpyRenderer();
			//  this.gimpyRenderer = new DropShadowGimpyRenderer(); // NPE en headless
		    this.gimpyRenderer = new RippleGimpyRenderer(); //  fonctionne en headless
		}
	}
	
	private WordRenderer createDefaultWordRenderer() {

	    List<Color> colors = new ArrayList<Color>();
	    Color color= new Color(18,54,99); // bleu élégant to blue bank BA
		Color color1= new Color(0,166,90); // vert
		Color color2= new Color(225,205,94); // gris foncé modifier pour gold
		Color color3= new Color(188,158,110); // brun serif style modifier pour warm rgb(188 158 110) 
		colors.add(color);
		colors.add(color1);
		colors.add(color2);
		colors.add(color3);
	    		

	    List<Font> fonts = new ArrayList<>();

	    fonts.add(new Font(Font.SERIF, Font.BOLD, 48));

	    // fallback Windows possible
	    fonts.add(new Font("Georgia", Font.BOLD, 48));
//System.err.println("before return default");
	    return new DefaultWordRenderer(colors, fonts);
	}
}
