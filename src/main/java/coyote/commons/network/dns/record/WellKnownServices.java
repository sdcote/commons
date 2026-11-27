/*
 * $Id:$
 *
 * Copyright (C) 2004 Stephan D. Cote' - All rights reserved.
 */
package coyote.commons.network.dns.record;

import java.io.IOException;
import java.net.InetAddress;
import java.net.UnknownHostException;

import coyote.commons.network.dns.DNSInputStream;
import coyote.commons.network.dns.DNSRR;

/**
 * Class that encapsulates a DNS WellKnownServices resource record. It is based
 * on code from:
 * 
 * <PRE>
 * 
 * Java Network Programming, Second Edition Merlin Hughes, Michael Shoffner,
 * Derek Hamner Manning Publications Company; ISBN 188477749X
 * 
 * </PRE>
 * 
 * <P>
 * Minor modifications have been made and are marked in the source with '[SMP]'
 * and an explanation.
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
 * @see <a href="http://nitric.com/jnp/">Java Network Programming </a>
 */
public class WellKnownServices extends DNSRR
{

  /** Internal representation of the IP address within resource record. */
  private int[] ipAddress = new int[4];

  /** Internal representation of the protocol within resource record. */
  private int protocol;

  /** Internal representation of the service mapping within resource record. */

  private byte[] data;




  /**
   * Decode the Resource Record and extract the IP address, protocol and
   * mapping.
   * 
   * @param dnsIn Stream containing the response to the DNS query
   * @param rdLen Length of the resource record
   * @throws IOException
   */
  protected void decode( DNSInputStream dnsIn, int rdLen ) throws IOException
  {
    for( int j = 0; j < 4; ++j )
    {
      ipAddress[j] = dnsIn.readByte();
    }

    protocol = dnsIn.readByte();
    data = new byte[dnsIn.available()];

    dnsIn.read( data );
  }




  /**
   * Return the IP address within the resource record, as a byte array.
   * 
   * @return The IP address as a byte array.
   */
  public byte[] getAddress()
  {
    byte[] ip = new byte[4];
    for( int j = 0; j < 4; ++j )
    {
      ip[j] = (byte)ipAddress[j];
    }

    return ip;
  }




  /**
   * Return the IP address within the resource record, as an InetAddress.
   * 
   * @return The IP address as an InetAddress.
   * @throws UnknownHostException
   */
  public InetAddress getInetAddress() throws UnknownHostException
  {
    return InetAddress.getByName( toByteString() );
  }




  /**
   * Return the protocol within the resource record.
   * 
   * @return The protocol as a number.
   */
  public int getProtocol()
  {
    return protocol;
  }




  /**
   * Return the service mapping within the resource record.
   * 
   * @return The service mapping as a bit map in a byte array.
   */
  public byte[] getData()
  {
    byte[] copy = new byte[data.length];
    System.arraycopy( data, 0, copy, 0, data.length );

    return copy;
  }




  /**
   * Return the IP address within the resource record, in dotted-decimal
   * notation.
   * 
   * @return The IP address in dotted-decimal notation.
   */
  private String toByteString()
  {
    return ipAddress[0] + "." + ipAddress[1] + "." + ipAddress[2] + "." + ipAddress[3];
  }




  /**
   * Format the contents of the DNS WellKnownServices resource record as a
   * string.
   * 
   * @return A text string, eight lines long, with the contents of the DNS
   *         WellKnownServices resource record. For example:
   * 
   * <PRE>
   * 
   * Name : www.microsoft.akadns.net Type : WellKnownServices (11) Class :
   *         IN (1) TTL : 99 seconds (0d, 0h, 1m, 39s) Length : 4 bytes
   *         <B>Address : ??? Protocol : ??? Services : ??? </b>
   * 
   * </PRE>
   * 
   * <p>
   *         <i>The <b>bold </b> text shows what is added by this method to the
   *         string returned by DNSRR's toString method. </i>
   */
  public String toString()
  {
    StringBuffer services = new StringBuffer();
    for( int i = data.length - 1; i >= 0; --i )
    {
      for( int j = 7; j >= 0; --j )
      {
        services.append( ( data[i] >>> j ) & 1 );
      }
    }

    return super.toString() + "  Address  : " + toByteString() + "\n" + "  Protocol : " + protocol + "\n" + "  Services : %" + services;
  }
}