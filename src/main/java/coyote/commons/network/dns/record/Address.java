package coyote.commons.network.dns.record;

import java.io.IOException;
import java.net.InetAddress;
import java.net.UnknownHostException;

import coyote.commons.network.dns.DNSInputStream;
import coyote.commons.network.dns.DNSRR;

/**
 * Class that encapsulates a DNS Address resource record.
 * <p>
 * It is based on code from:
 * 
 * <PRE>
 * 
 * Java Network Programming, Second Edition Merlin Hughes, Michael Shoffner,
 * Derek Hamner Manning Publications Company; ISBN 188477749X
 * 
 * </PRE>
 * 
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
 */
public class Address extends DNSRR
{

  /** Internal representation of IP address within resource record. */
  private int[] ipAddress = new int[4];




  /**
   * Decode the Resource Record and extract the IP Address.
   * 
   * @param dnsIn Stream containing the response to the DNS query.
   * @param rdLen Length of the resource record.
   * @throws IOException
   */
  protected void decode( DNSInputStream dnsIn, int rdLen ) throws IOException
  {
    for( int i = 0; i < 4; i++ )
    {
      ipAddress[i] = dnsIn.readByte();
    }
  }




  /**
   * Return the IP address within the resource record, as a byte array.
   * 
   * @return Packed byte array representing IPv4 address.
   */
  public byte[] getAddress()
  {
    byte[] ip = new byte[4];
    for( int j = 0; j < 4; j++ )
    {
      ip[j] = (byte)ipAddress[j];
    }

    return ip;
  }




  /**
   * Return the IP address in the resource record, as an InetAddress.
   * 
   * @return InetAddress object encapsulating an IPv4 address.
   * @throws UnknownHostException if there is any problem converting the
   *           address.
   */
  public InetAddress getInetAddress() throws UnknownHostException
  {
    return InetAddress.getByName( toByteString() );
  }




  /**
   * Return the IP address within the resource record, in dotted decimal format.
   * 
   * @return Dotted-decimal IPv4 address string.
   */
  private String toByteString()
  {
    return ipAddress[0] + "." + ipAddress[1] + "." + ipAddress[2] + "." + ipAddress[3];
  }




  /**
   * Format the contents of the DNS Address resource record as a string.
   * 
   * @return A text string, six lines long, with the contents of the DNS Address
   *         resource record. For example:
   * 
   * <PRE>
   * 
   * Name : www.microsoft.akadns.net Type : Address (1) Class : IN (1)
   *         TTL : 99 seconds (0d, 0h, 1m, 39s) Length : 4 bytes <b>Data :
   *         207.46.197.102 </b>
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