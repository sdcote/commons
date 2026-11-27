package coyote.commons.network.dns.record;

import java.io.IOException;

import coyote.commons.network.dns.DNSInputStream;
import coyote.commons.network.dns.DNSRR;

/**
 * Class that encapsulates an Andrews File System DB resource record (as defined
 * in IETF RFC1183).
 * <P>
 * This class should <b>not </b> be instantiated directly. Rather, whilst
 * processing a stream of resource records from a coyote.commons.network.dns server,
 * you should:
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

public class AndrewsFSDatabase extends DNSRR
{
  private int subtype;
  private String hostname;




  /**
   * Decode the Resource Record and extract the subtype and hostname.
   * 
   * @param dnsIn Stream containing the response to the DNS query
   * @param rdLen Length of the resource record
   * @throws IOException
   */
  protected void decode( DNSInputStream dnsIn, int rdLen ) throws IOException
  {
    subtype = dnsIn.readShort();
    hostname = dnsIn.readDomainName();
  }




  /**
   * Return the subtype within the resource record.
   * 
   * @return The subtype as an integer.
   */
  public int getSubtype()
  {
    return subtype;
  }




  /**
   * Return the hostname within the resource record.
   * 
   * @return The hostname as a string.
   */
  public String getHostname()
  {
    return hostname;
  }




  /**
   * Format the contents of the DNS AFSDB resource record as a string.
   * 
   * @return A text string, seven lines long, with the contents of the DNS AFSDB
   *         resource record. For example:
   * 
   * <PRE>
   * 
   * Name : toaster.com Type : AndrewsFSDatabase (18) Class : IN (1) TTL :
   *         99 seconds (0d, 0h, 1m, 39s) Length : 6 bytes <b>Subtype : 1
   *         Hostname : bigbird.toaster.com </b>
   * 
   * </PRE>
   * 
   * <p>
   *         <i>The <b>bold </b> text shows what is added by this method to the
   *         string returned by DNSRR's toString method. </i>
   */
  public String toString()
  {
    return super.toString() + "  Subtype   : " + getSubtype() + "\n" + "  Hostname  : " + getHostname();
  }
}