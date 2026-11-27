/*
 * Copyright (c) 2014 Stephan D. Cote' - All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the MIT License which accompanies this distribution, and is
 * available at http://creativecommons.org/licenses/MIT/
 */
package coyote.commons;

import coyote.commons.network.dns.DNSMessage;

import java.net.InetAddress;


/**
 * Utility methods for performing Domain Name System (DNS) operations.
 *
 * <p>This class provides direct DNS query facilities, allowing callers to
 * bypass standard operating system resolver configurations and query specific
 * authoritative or recursive nameservers directly. This is particularly useful
 * in environments where local resolver configurations are misconfigured,
 * restricted, or when auditing and discovering network infrastructure across
 * segmented corporate networks.</p>
 */
public class DnsUtil {

    /**
     * Private constructor to prevent instantiation of this static utility class.
     */
    private DnsUtil() {
    }




    /**
     * Perform a DNS reverse lookup (PTR query) on the given address using a
     * specified nameserver to retrieve its fully qualified domain name (FQDN).
     *
     * <p>Often, a host does not have its resolver configured properly or needs
     * to query specific nameservers for security, administrative, or diagnostic
     * purposes. This method bypasses the default operating system resolver and
     * transmits a pointer record query directly to the designated nameserver,
     * resolving the provided {@link InetAddress} to its canonical FQDN.</p>
     *
     * <p>The query transmits a UDP packet to the nameserver with a default
     * timeout of 5000 milliseconds (5 seconds). If the nameserver is unreachable,
     * the query times out, the response contains a name error (NXDomain / RCODE 3),
     * or no answer records are returned, this method returns {@code null}.</p>
     *
     * @param dns  the IP address or hostname of the nameserver to query; if {@code null},
     *             no query is performed and {@code null} is returned.
     * @param addr the {@link InetAddress} whose hostname is to be resolved.
     *
     * @return the fully qualified domain name (FQDN) returned by the nameserver,
     *         or {@code null} if {@code dns} is {@code null}, the query fails,
     *         times out, returns an error code, or contains no answers.
     */
    public static String nslookup(String dns, InetAddress addr) {
        String retval = null;

        if (dns != null) {
            // Creating an instance of DNSMessage class
            DNSMessage dnsMessage = new DNSMessage(5000);

            // Pointer queries return IPAddress to hostnames
            dnsMessage.setMessage(addr.getHostAddress(), DNSMessage.POINTER);

            // send a query to nameserver
            int returnCode = dnsMessage.sendMessage(dns);

            // if all is okay
            if (returnCode == 0) {
                // wait while response did not arrive
                while ((returnCode = dnsMessage.receiveMessage()) == -1) ;

                // if all is okay
                if (returnCode == 0) {
                    // if rcode field in response corresponds is not NAME_ERROR and
                    // we have at least one answer
                    if ((dnsMessage.getReturnCode() != 3) && (dnsMessage.getNumberOfAnswers() > 0)) {
                        retval = dnsMessage.getAnswer(0);
                    }

                } // if receive ok

            } // if sent ok

        } // dns !null

        return retval;
    }


}
