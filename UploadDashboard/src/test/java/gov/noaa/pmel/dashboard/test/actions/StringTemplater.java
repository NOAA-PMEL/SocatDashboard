package gov.noaa.pmel.dashboard.test.actions;

import java.util.Map;

import org.apache.log4j.LogManager;
import org.apache.log4j.Logger;

public class StringTemplater {

	private static Logger logger = LogManager.getLogger(StringTemplater.class);
	
	private String template;
	
	public StringTemplater(String template) {
		this.template = template;
	}
	public static StringTemplater NewTemplater(String template) {
		return new StringTemplater(template);
	}
	private static String templateKeyString(String forKeyName) {
		return "{{" + forKeyName + "}}";
	}
	private static String regexReplaceKeyString(String forKeyName) {
		return "\\{\\{" + forKeyName + "\\}\\}";
	}
		
	public String getContent(Map<String, String>params) 
		throws Exception
	{
		for ( String key : params.keySet() ) {
			try {
				if ( template.indexOf(templateKeyString(key)) >= 0 ) {
					template = template.replaceAll(regexReplaceKeyString(key), params.get(key));
				} else {
					logger.info( "Template does not contain template key: " + key);
				}
			} catch (Exception ex) {
				logger.warn(key + " : " + ex,ex);
				throw ex;
			}
		}
		return template;
	}
	
	public static void main(String[] args) {
		// TODO Auto-generated method stub

	}

}
