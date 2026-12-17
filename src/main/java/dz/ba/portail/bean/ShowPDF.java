package dz.ba.portail.bean;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;


import javax.enterprise.context.RequestScoped;
import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;

import javax.servlet.http.HttpServlet;

import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;


import org.primefaces.model.StreamedContent;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.xhtmlrenderer.pdf.ITextRenderer;

import com.lowagie.text.DocumentException;







@Controller
@RequestScoped
//@ApplicationScoped
//@WebServlet("/showPDF")
public class ShowPDF {

	/**
	 * 
	 */
	private static final long serialVersionUID = 2898367994459871774L;
	private StreamedContent media;
	ByteArrayOutputStream b;
	
		
		/*
		 * byte[] content = (byte[]) request.getSession().getAttribute("reportBytes");
		 * response.setContentType("application/pdf");
		 * response.setContentLength(content.length);
		 * response.getOutputStream().write(content);
		 */
    
	
	
	@GetMapping("/showPDF")
    public void getPDF(HttpServletResponse response, HttpSession session) throws Exception {
		System.err.println("in show");
		
		
		FacesContext context = FacesContext.getCurrentInstance();
		if(session==null) {
			System.err.println("session nill");
		}else {
			System.err.println("session");
			
			try {
				// b= (ByteArrayOutputStream) session.getAttribute("media");
					//b =  (ByteArrayOutputStream) context.getExternalContext().getSessionMap().get("media");
					//System.err.println("b: "+b.size());
					InputStream inMedia=new ByteArrayInputStream(b.toByteArray());
					 //OutputStream outputStream = response.getOutputStream();
					StringBuilder b1= (StringBuilder) session.getAttribute("med");	
					System.err.println("in b1: "+b1.toString());
					ITextRenderer renderer = new ITextRenderer();
		            renderer.setDocumentFromString(b1.toString());
		            renderer.layout();
		            //HttpServletResponse response1 = (HttpServletResponse) FacesContext.getCurrentInstance().getExternalContext().getResponse();	
					//response.setContentType("application/pdf");
			        //response.setContentLength(inMedia.available());
				
		          response.reset();
			        response.setContentType("application/pdf");
			        //response.setHeader("Content-Disposition", "attachment; filename=adel.pdf");
			        
		            response.setContentLength(b1.length());
					OutputStream os = response.getOutputStream();
					
					renderer.createPDF(os);
					//os.close();
			        //response.getOutputStream().write(os.toByteArray());
					os.flush();  
					os.close();
					
					
				     
		        
		        
		    } catch (Exception ex) {
		       System.err.println("errr");
		       ex.printStackTrace();
		       // Logger.getLogger(PdfBean.class.getName()).log(Level.SEVERE, null, ex);
		    }
			//FacesContext.getCurrentInstance().responseComplete();

			
			
				  
		}
        
		  //ImageIO.write(captcha.getImage(),"png", outputStream); 
		 
		  //outputStream.close();
    }
	
	
//@GetMapping("/pdf")	
	 public void createpdf() {

	        FacesContext facesContext = FacesContext.getCurrentInstance();
	        ExternalContext excontext = facesContext.getExternalContext();
	        HttpSession session = (HttpSession) excontext.getSession(true);

	        
	   StringBuilder med=     (StringBuilder) FacesContext.getCurrentInstance().getExternalContext().getSessionMap().get("med");//RequestParameterMap().get("med");
	        //String url = "http://localhost:8080/digitalisation_lstp/chef/rapport.xhtml;jsessionid=" + session.getId();
System.err.println("med: "+med.toString());
	        try {
	            ITextRenderer renderer = new ITextRenderer();
	            //InputStream is = new URL(url).openStream();
	            //renderer.setDocument(new URL(url).toString());
	            renderer.setDocumentFromString(med.toString());
	            renderer.layout();
	            HttpServletResponse response = (HttpServletResponse) excontext.getResponse();
	            response.reset();
	            response.setContentType("application/pdf");
	            response.setHeader("content-Disposition", "inline: filename\"print-file.pdf\"");
	            OutputStream outputstream = response.getOutputStream();
	            renderer.createPDF(outputstream);
	        } catch (Exception e) {
	        System.err.println("exc");
	        e.printStackTrace();
	        
	        }       

	    }

	

	public StreamedContent getMedia() {
		
		
		return media;
	}

	public void setMedia(StreamedContent media) {
		this.media = media;
	}
}
