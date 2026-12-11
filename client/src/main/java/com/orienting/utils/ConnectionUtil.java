package com.orienting.utils;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URI;
import java.text.MessageFormat;
import java.util.Scanner;

public class ConnectionUtil {

    public static String getHostAndPort() {
        Scanner scanner = new Scanner(System.in);
        int portAsInt;
        String port = Messages.EMPTY_STRING;
        String host = Messages.EMPTY_STRING;
        do {
            try {
                System.out.println(Messages.WRITE_HOST);
                host = scanner.nextLine();
                System.out.println(Messages.WRITE_PORT);
                port = scanner.nextLine();
            } catch (NumberFormatException e) {
                System.out.println(Messages.PORT_CHOICE);
            }
            portAsInt = validateId(port);
        } while (portAsInt < 1 || portAsInt > 65635 || !checkConnection(MessageFormat.format(Messages.CHECK_CONNECTION_ENDPOINT, host, port)));
        return MessageFormat.format(Messages.HOST_AND_PORT, host, port);
    }

    private static Integer validateId(String id) {
        if (id.matches(Messages.DIGIT_MATCH)) {
            return Integer.parseInt(id);
        } else {
            return -1;
        }
    }

    private static boolean checkConnection(String url) {
        try {
            HttpURLConnection connection = (HttpURLConnection) URI.create(url).toURL().openConnection();
            int responseCode = connection.getResponseCode();
            if (responseCode >= 200 && responseCode < 300) {
                System.out.println(MessageFormat.format(Messages.SUCCESSFUL_CONNECTION, url, responseCode));
                return true;
            } else {
                System.out.println(MessageFormat.format(Messages.UNSUCCESSFUL_CONNECTION, url, responseCode));
                return false;
            }
        } catch (IOException e) {
            System.out.println(MessageFormat.format(Messages.IO_EXCEPTION_CONNECTION, url, e.getMessage()));
            return false;
        }
    }
}
