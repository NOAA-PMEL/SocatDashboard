package gov.noaa.pmel.dashboard.test.actions;

import java.io.IOException;

import gov.noaa.pmel.dashboard.handlers.ArchiveFilesBundler;
import gov.noaa.pmel.dashboard.server.DashboardConfigStore;
import gov.noaa.pmel.dashboard.test.server.SendEmailTest;

public class TestSendEmail {

	public static void main(String[] args) {
//        try {
//			ArchiveFilesBundler afb = DashboardConfigStore.get(false).getArchiveFilesBundler();
//            afb.sendEmail();
//		} catch (IOException e) {
//			e.printStackTrace();
//		}
        SendEmailTest.main(new String[0]);

	}

}
