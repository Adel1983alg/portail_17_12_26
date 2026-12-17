package dz.ba.portail;

import javax.servlet.ServletContext;

//import org.ocpsoft.logging.Logger.Level;
//import org.ocpsoft.rewrite.annotation.RewriteConfiguration;
import org.ocpsoft.rewrite.config.Configuration;
import org.ocpsoft.rewrite.config.ConfigurationBuilder;
import org.ocpsoft.rewrite.config.Direction;
//import org.ocpsoft.rewrite.config.Log;
//import org.ocpsoft.rewrite.servlet.config.Forward;
import org.ocpsoft.rewrite.servlet.config.HttpConfigurationProvider;
import org.ocpsoft.rewrite.servlet.config.Lifecycle;
import org.ocpsoft.rewrite.servlet.config.Path;
//import org.ocpsoft.rewrite.servlet.config.Redirect;
//import org.ocpsoft.rewrite.servlet.config.Response;
//import org.ocpsoft.rewrite.servlet.config.Substitute;
import org.ocpsoft.rewrite.servlet.config.rule.Join;
import org.springframework.stereotype.Component;

//@RewriteConfiguration
@Component
public class RewriteProvider extends HttpConfigurationProvider{

	@Override
	public Configuration getConfiguration(ServletContext context) {
		// TODO Auto-generated method stub
		//System.err.println("ds ocp");
		
		return ConfigurationBuilder.begin().
				addRule().when(Direction.isInbound().and(Path.matches("/actuator/{path}")))
			    .perform(Lifecycle.handled())
			    .where("path").matches(".*").
				addRule(Join.path("/").to("/login.xhtml").withInboundCorrection()).
				addRule(Join.path("/UploadFiles.ba").to("/user/fileUploadTabView.xhtml").withInboundCorrection()).
				addRule(Join.path("/Welcome.ba").to("/index.xhtml").withInboundCorrection()).
				addRule(Join.path("/Corrections.ba/{selectedDate}").to("/user/editComplement.xhtml")
						.withInboundCorrection()).
				where("selectedDate").matches(".*").
				addRule(Join.path("/Corrections.ba").to("/user/editComplement.xhtml")
						.withInboundCorrection()).
				
				addRule(Join.path("/FilesUploaded.ba/{orgD}/{orgO}/{dat}").to("/user/calendrier.xhtml")
						.withInboundCorrection()).
				
				
				addRule(Join.path("/HandlePassword.ba").to("/user/changeUserPassword.xhtml").withInboundCorrection()).
				addRule(Join.path("/Agenda.ba").to("/user/agenda4all.xhtml").withInboundCorrection()).
				addRule(Join.path("/Chronologie.ba").to("/user/timeLine.xhtml").withInboundCorrection()).
				addRule(Join.path("/Transaction.ba").to("/user/transactionBanque.xhtml").withInboundCorrection()).
				addRule(Join.path("/Comments.ba").to("/user/avis.xhtml").withInboundCorrection()).
				addRule(Join.path("/Downloads.ba").to("/user/downloadFiles.xhtml").withInboundCorrection()).
				addRule(Join.path("/ResetPassword.ba").to("/user/users_bank.xhtml").withInboundCorrection()).
				addRule(Join.path("/BankUser.ba").to("/bank/bankManager.xhtml").withInboundCorrection()).
				addRule(Join.path("/500.ba").to("/500.xhtml").withInboundCorrection()).
				addRule(Join.path("/expired.ba").to("/expired.xhtml").withInboundCorrection()).
				addRule(Join.path("/403.ba").to("/403.xhtml").withInboundCorrection());
				
				//addRule().
				//when(Direction.isInbound().and(Path.matches("/index"))).
				//when(Direction.isOutbound().and(Path.matches("editComplement.xhtml"))).
				//perform(Substitute.with("Correction.ba"));
		        //perform(Forward.to("/Corrections.ba"));
		
				//perform(Forward.to("/index/index.xhtml"));
				/*addRule().
				when(Response.isCommitted().and(Direction.isInbound())).
				perform(Lifecycle.abort());*/
				//perform(Redirect.temporary(context.getContextPath() + "/"));
	}

	@Override
	public int priority() {
		// TODO Auto-generated method stub
		return 10;
	}

}
