package scratch;

import java.io.*;

import com.itextpdf.html2pdf.ConverterProperties;
import com.itextpdf.html2pdf.HtmlConverter;

public class I2Pdf {
	
	public static void main(String[] args) throws IOException {
		try {
	        // IO
	        File htmlSource = new File("xhtml");
	        File pdfDest = new File("socat_preview.pdf");
	         // pdfHTML specific code
	        ConverterProperties converterProperties = new ConverterProperties();
	        HtmlConverter.convertToPdf(new FileInputStream(htmlSource), 
			       new FileOutputStream(pdfDest), converterProperties);
		} catch (Exception e) {
			e.printStackTrace();
		}
    }
}
