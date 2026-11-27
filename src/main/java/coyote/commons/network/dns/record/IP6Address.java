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
 * Class that encapsulates a IP6 Address resource record (as defined in IETF
 * RFC1886).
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

public class IP6Address extends DNSRR
{

  /** Internal representation of IPv6 address within resource record. */
  private int[] ipV6Address = new int[16];




  /**
   * Decode the Resource Record and extract the IPv6 address.
   * 
   * @param dnsIn Stream containing the response to the DNS query
   * @param rdLen Length of the resource record
   * @throws IOException
   */
  protected void decode( DNSInputStream dnsIn, int rdLen ) throws IOException
  {
    for( int i = 0; i < 16; i++ )
    {
      ipV6Address[i] = dnsIn.readByte();
    }
  }




  /**
   * Return the IPv6 address within the resource record, in colon-separated hex
   * format.
   * 
   * @return Colonned-hex IPv6 address string.
   */
  private String toByteString()
  {
    String retnValue = "";

    for( int i = 0; i < 16; i += 2 )
    {
      String octet1 = Integer.toHexString( ipV6Address[i] );
      if( octet1.length() == 1 )
      {
        octet1 = "0" + octet1;
      }

      String octet2 = Integer.toHexString( ipV6Address[i + 1] );
      if( octet2.length() == 1 )
      {
        octet2 = "0" + octet2;
      }

      String thisToken = octet1 + octet2;

      if( retnValue.equals( "" ) )
      {
        retnValue = thisToken;
      }
      else
      {
        retnValue = retnValue + ":" + thisToken;
      }
    }

    return retnValue;
  }




  /**
   * Format the contents of the DNS IP6 Address resource record as a string.
   * 
   * @return A text string, six lines long, with the contents of the DNS IP6
   *         Address resource record. For example:
   * 
   * <PRE>
   * 
   * Name : sh.prime.com Type : AAAA (28) Class : IN (1) TTL : 99
   *         seconds (0d, 0h, 1m, 39s) Length : 4 bytes <b>Data :
   *         FEDC:BA98:7654:3210:FEDC:BA98:7654:3210 </b>
   * 
   * </PRE>
   * 
   * <p>
   *         <i>The <b>bold </b> text shows what is added by this method to the
   *         string returned by DNSRR's toString method. </i>
   */
  public String toString()
  {
    return super.toString() + "  Data   : " + toByteString();
  }
}