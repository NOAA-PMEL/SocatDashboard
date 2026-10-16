package gov.noaa.pmel.dashboard.test.server;

import gov.noaa.pmel.dashboard.server.DashboardConfigStore;
import gov.noaa.pmel.dashboard.server.OapMailSender;

public class SendEmailTest {

	public static void main(String[] args) {
        try {
            DashboardConfigStore.get(false);
			new OapMailSender().sendMessage("linus.kamb@gmail.com", "SOCAT Alert", "This is a Test of the SOCAT Emergency Messaging.");
		} catch (Exception e) {
			e.printStackTrace();
			// TODO: handle exception
		}

	}

}
