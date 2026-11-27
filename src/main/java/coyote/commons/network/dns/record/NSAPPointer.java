/*
 * $Id:$
 *
 * Copyright (C) 2004 Stephan D. Cote' - All rights reserved.
 */
package coyote.commons.network.dns.record;

import java.io.IOException;

import coyote.commons.network.dns.DNSInputStream;
import coyote.commons.network.dns.DNSRR;

/**
 * Class that encapsulates an NSAP Pointer resource record (defined in RFC1348).
 * NOTE: This RR was effectively made obsolete by RFCs 1637 and 1706, which
 * defined an extension to the use of PTR RRs for NSAP-to-name mappings. It is
 * defined only for completeness and is unlikely to be found 'in the wild'.
 * <P>
 * This class should <b>not </b> be instantiated directly. Rather, whilst
 * processing a stream of resource records from a DNS server, you should:
 * <UL>
 * <LI>Determine the type of the resource record (e.g. 'rrType')
 * <LI>Obtain a class object corresponding to the type of record
 * <LI>Instantiate a DNSRR record of the particular sub-class.
 * <LI>Call the init() method of the new class, which in turn establishes the
 * common fields and calls the decode() method of the appropriate sub-class to
 * read the type-specific fields.
 * </UL>
 * <P>
 * For instance:
 * 
 * <PRE>
 * 
 * Class theClass = Class.forName( myPackage + "record." + DNS.typeName( rrType
 * )); DNSRR rr = (DNSRR)theClass.newInstance(); rr.init( rrName, rrType,
 * rrClass, rrTTL, rrDataLen, rrDNSIn );
 * 
 * </PRE>
 * 
 * @version $Revision: $
 */

public class NSAPPointer extends DNSRR
{
  private String owner;




  /**
   * Decode the Resource Record and extract the data and convert it to a string.
   * 
   * @param dnsIn Stream containing the response to the DNS query
   * @param rdLen Length of the resource record
   * @throws IOException
   */
  protected void decode( DNSInputStream dnsIn, int rdLen ) throws IOException
  {
    owner = dnsIn.readDomainName();
  }




  /**
   * Return the owner within the resource record.
   * 
   * @return The owner as a string.
   */
  public String getOwner()
  {
    return owner;
  }




  /**
   * Format the contents of the DNS NSAP-PTR resource record as a string.
   * 
   * @return A text string, six lines long, with the contents of the DNS
   *         NSAP-PTR resource record. For example:
   * 
   * <PRE>
   * 
   * Name : 444433332222111199990123000000ff Type : NSAPPointer (23)
   *         Class : IN (1) TTL : 99 seconds (0d, 0h, 1m, 39s) Length : 12 bytes
   *         <b>Owner : foo.bar.com </b>
   * 
   * </PRE>
   * 
   * <p>
   *         <i>The <b>bold </b> text shows what is added by this method to the
   *         string returned by DNSRR's toString method. </i>
   */
  public String toString()
  {
    return super.toString() + "  Owner  : " + getOwner();
  }
}