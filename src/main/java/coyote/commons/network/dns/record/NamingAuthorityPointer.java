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
 * Class that encapsulates a NamingAuthorityPointer resource record (as defined
 * in IETF RFC2168, RFC2915).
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

public class NamingAuthorityPointer extends DNSRR
{
  private String xxx;
  private int yyy;




  /**
   * Decode the Resource Record and extract the ...
   *
   * @param dnsIn Stream containing the response to the DNS query
   * @param rdLen Length of the resource record
   * @throws IOException
   */
  protected void decode( DNSInputStream dnsIn, int rdLen ) throws IOException
  {
    xxx = dnsIn.readDomainName();
    yyy = dnsIn.readShort();
  }




  /**
   * Return the ... within the resource record.
   *
   * @return The ... as an integer.
   */
  public int getYyy()
  {
    return yyy;
  }




  /**
   * Return the ... within the resource record.
   *
   * @return The ... as a string.
   */
  public String getXxx()
  {
    return xxx;
  }




  /**
   * Format the contents of the DNS NamingAuthorityPointer resource record as a
   * string.
   *
   * @return A text string, xxx lines long, with the contents of the DNS
   *         NamingAuthorityPointer resource record. For example:
   *
   * <PRE>
   *
   * Name : sh.prime.com Type : xxx (xx) Class : IN (1) TTL : 99 seconds
   *         (0d, 0h, 1m, 39s) Length : 4 bytes <b>... </b>
   *
   * </PRE>
   *
   * <p>
   *         <i>The <b>bold </b> text shows what is added by this method to the
   *         string returned by DNSRR's toString method. </i>
   */
  public String toString()
  {
    return super.toString();
  }
}