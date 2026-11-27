package coyote.commons.network.dns.record;

import java.io.IOException;

import coyote.commons.network.dns.DNSInputStream;
import coyote.commons.network.dns.DNSRR;

/**
 * Class that encapsulates a GeographicalPosition resource record (as defined in
 * IETF RFC1712).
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

public class GeographicalPosition extends DNSRR
{
  private String longitude;
  private String latitude;
  private String altitude;




  /**
   * Decode the Resource Record and extract the longitude, latitude and
   * altitude.
   * 
   * @param dnsIn Stream containing the response to the DNS query
   * @param rdLen Length of the resource record
   * @throws IOException
   */
  protected void decode( DNSInputStream dnsIn, int rdLen ) throws IOException
  {
    longitude = dnsIn.readString();
    latitude = dnsIn.readString();
    altitude = dnsIn.readString();
  }




  /**
   * Return the longitude within the resource record.
   * 
   * @return The longitude as a string.
   */
  public String getLongitude()
  {
    return longitude;
  }




  /**
   * Return the latitude within the resource record.
   * 
   * @return The latitude as a string.
   */
  public String getLatitude()
  {
    return latitude;
  }




  /**
   * Return the altitude within the resource record.
   * 
   * @return The altitude as a string.
   */
  public String getAltitude()
  {
    return altitude;
  }




  /**
   * Format the contents of the DNS GeographicalPosition resource record as a
   * string.
   * 
   * @return A text string, eight lines long, with the contents of the DNS
   *         GeographicalPosition resource record. For example:
   * 
   * <PRE>
   * 
   * Name : marsh.cs.curtin.edu.au Type : GPOS (27) Class : IN (1) TTL :
   *         99 seconds (0d, 0h, 1m, 39s) Length : 23 bytes <b>Longitude :
   *         -32.6882 degrees, relative to equator Latitude : 116.8652 degrees,
   *         relative to meridian Altitude : 10.0 metres, relative to sea level
   *         </b>
   * 
   * </PRE>
   * 
   * <p>
   *         <i>The <b>bold </b> text shows what is added by this method to the
   *         string returned by DNSRR's toString method. </i>
   */
  public String toString()
  {
    return super.toString() + "  Longitude : " + getLongitude() + " degrees, relative to equator\n" + "  Latitude  : " + getLatitude() + " degrees, relative to meridian\n" + "  Altitude  : " + getAltitude() + " metres, relative to sea level";
  }
}