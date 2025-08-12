package com.example.generateticket;

import com.amazonaws.regions.Regions;

public class Main {
    public static void main(String[] args) {
        if (args.length < 2) {
            System.err.println("Usage: java -jar GenerateTicket.jar <region> <key-alias>");
            System.err.println("Example: java -jar GenerateTicket.jar us-west-1 fetch-api");
            System.exit(1);
        }
        String regionName = args[0];
        String keyAlias = args[1];
        Regions region = Regions.fromName(regionName);

        KMSAsyncHelperStub kms = new KMSAsyncHelperStub(region, keyAlias);
        String ticket = kms.getAPITicket();
        System.out.println("Generated ticket: " + ticket);
        kms.validateAPITicket(ticket);
        System.out.println("Ticket validated successfully.");
    }
}
