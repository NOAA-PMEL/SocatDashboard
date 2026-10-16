package scratch;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;

import gov.noaa.pmel.tws.util.FileUtils;

import org.xhtmlrenderer.pdf.ITextRenderer;

import java.io.*;

public class SoupToNuts {

	public static String htmlToXtml(String html) {
		Document doc = Jsoup.parse(html);
		doc.outputSettings().syntax(Document.OutputSettings.Syntax.xml);
		return doc.html();
	}
	
	private static void xhtmlToPdf(String xhtml, String outFileName) throws IOException {
	    File output = new File(outFileName);
	    ITextRenderer iTextRenderer = new ITextRenderer();
	    iTextRenderer.setDocumentFromString(xhtml);
	    iTextRenderer.layout();
	    OutputStream os = new FileOutputStream(output);
	    iTextRenderer.createPDF(os);
	    os.close();
	}
	
	static void usage(Integer exit) {
		System.out.println("Usage: soupy <html_file>");
		if ( exit != null ) {
			System.exit(exit.intValue());
		}
	}
	public static void main(String[] args) {
		try {
			File inputHtmlFile = new File(args[0]);
			String html = FileUtils.readFully(inputHtmlFile);
			String xHtml = htmlToXtml(html);
			String outputFileName = inputHtmlFile.getPath() + ".pdf";
			xhtmlToPdf(xHtml, outputFileName);
		} catch (Exception e) {
			e.printStackTrace();
			// TODO: handle exception
		}

	}

}
