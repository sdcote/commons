package coyote.commons.network.dns.record;

import java.io.IOException;

import coyote.commons.network.dns.DNSInputStream;
import coyote.commons.network.dns.DNSRR;

/**
 * Class that encapsulates a DNS HostInfo resource record. It is based on code
 * from:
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
public class HostInfo extends DNSRR
{

  /** Internal representation of the CPU type within resource record. */
  private String CPU;

  /** Internal representation of the Operating System within resource record. */
  private String OS;




  /**
   * Decode the Resource Record and extract the CPU type and Operating System.
   * 
   * @param dnsIn Stream containing the response to the DNS query
   * @param rdLen Length of the resource record
   * @throws IOException
   */
  protected void decode( DNSInputStream dnsIn, int rdLen ) throws IOException
  {
    CPU = dnsIn.readString();
    OS = dnsIn.readString();
  }




  /**
   * Return the CPU type within the resource record.
   * 
   * @return The CPU name / description as a string.
   */
  public String getCPU()
  {
    return CPU;
  }




  /**
   * Return the Operating System within the resource record.
   * 
   * @return The Operating System name / description as a string.
   */
  public String getOS()
  {
    return OS;
  }




  /**
   * Format the contents of the DNS HostInfo resource record as a string.
   * 
   * @return A text string, seven lines long, with the contents of the DNS
   *         HostInfo resource record. For example:
   * 
   * <PRE>
   * 
   * Name : www.microsoft.akadns.net Type : HostInfo (13) Class : IN (1)
   *         TTL : 99 seconds (0d, 0h, 1m, 39s) Length : 4 bytes <b>CPU : Intel
   *         Pentium-III OS : Microsoft Windows NT 4.0 </b>
   * 
   * </PRE>
   * 
   * <p>
   *         <i>The <b>bold </b> text shows what is added by this method to the
   *         string returned by DNSRR's toString method. </i>
   */
  public String toString()
  {
    return super.toString() + "  CPU    : " + CPU + "\n" + "  OS     : " + OS;
  }
}