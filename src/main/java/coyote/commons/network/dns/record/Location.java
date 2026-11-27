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
 * Class that encapsulates a Location resource record (as defined in IETF
 * RFCxxxx).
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

public class Location extends DNSRR
{
  private int version; // 8-bit quantity in RR
  private int size; // 8-bit quantity in RR
  private int horizPre; // 8-bit quantity in RR
  private int vertPre; // 8-bit quantity in RR
  private long latitude;
  private long longitude;
  private long altitude;




  /**
   * Decode the Resource Record and extract it's component parts.
   * 
   * @param dnsIn Stream containing the response to the DNS query
   * @param rdLen Length of the resource record
   * @throws IOException
   */
  protected void decode( DNSInputStream dnsIn, int rdLen ) throws IOException
  {
    version = dnsIn.readByte();
    size = dnsIn.readByte();
    horizPre = dnsIn.readByte();
    vertPre = dnsIn.readByte();
    latitude = dnsIn.readInt();
    longitude = dnsIn.readInt();
    altitude = dnsIn.readInt();
  }




  // Basic accessor functions to get at the raw values in the resource record.

  /**
   * Return the version within the resource record.
   * 
   * @return The version as an integer.
   */
  public int getVersion()
  {
    return version;
  }




  /**
   * Return the size within the resource record.
   * 
   * @return The version as an integer.
   */
  public int getSize()
  {
    return size;
  }




  /**
   * Return the horizontal precision within the resource record.
   * 
   * @return The horizontal precision as an integer.
   */
  public int getHorizPre()
  {
    return horizPre;
  }




  /**
   * Return the vertical precision within the resource record.
   * 
   * @return The vertical precision as an integer.
   */
  public int getVertPre()
  {
    return vertPre;
  }




  /**
   * Return the latitude within the resource record.
   * 
   * @return The latitude as a long.
   */
  public long getLatitude()
  {
    return latitude;
  }




  /**
   * Return the longitude within the resource record.
   * 
   * @return The longitude as a long.
   */
  public long getLongitude()
  {
    return longitude;
  }




  /**
   * Return the altitude within the resource record.
   * 
   * @return The altitude as a long.
   */
  public long getAltitude()
  {
    return altitude;
  }




  // Derived functions based on the semantics of the RR contents.

  /**
   * Return whether the RR should be considered as being valid or not.
   * 
   * @return true if the RR should be considered as being valid.
   */
  public boolean isValid()
  {
    return ( version == 0 );
  }




  /**
   * Return the diameter of the sphere enclosing the described entity.
   * 
   * @return diameter of sphere enclosing the location, in scientific notation
   *         (e.g. 2e9) measured in cm.
   */
  public String sphereDiameter()
  {
    int base = size & 0xf0;
    int exponent = size & 0x0f;

    return base + "e" + exponent + " cm";
  }




  /**
   * Return the maximum size of the error in the horizontal direction.
   * 
   * @return plus or minus value for the maximum error in the horizontal
   *         direction, in scientific notation (e.g. 1e2) measured in cm.
   */
  public String horizontalError()
  {
    float base = ( horizPre & 0xf0 ) / 2;
    int exponent = horizPre & 0x0f;

    return base + "e" + exponent + " cm";
  }




  /**
   * Return the maximum size of the error in the vertical direction.
   * 
   * @return plus or minus value for the maximum error in the vertical
   *         direction, in scientific notation (e.g. 1e2) measured in cm.
   */
  public String verticalError()
  {
    float base = ( vertPre & 0xf0 ) / 2;
    int exponent = vertPre & 0x0f;

    return base + "e" + exponent + " cm";
  }




  /**
   * Return the position within a longitude or latitude field, relative to the
   * equator and the Greenwich Meridian.
   * 
   * @param position
   * @return The position as a string.
   */
  private String formatPosition( long position )
  {
    long arcSecondsThou = position;

    long arcSeconds = arcSecondsThou % 1000;
    arcSecondsThou -= arcSeconds * 1000;

    long arcMinutes = arcSeconds % 60;
    arcSeconds -= arcMinutes * 60;

    long arcDegrees = arcMinutes % 60;
    arcMinutes -= arcDegrees * 60;

    return arcDegrees + " degrees, " + arcMinutes + " minutes, " + arcSeconds + "." + arcSecondsThou + " seconds ";
  }




  /**
   * Return the latitude within the resource record.
   * 
   * @return The latitude as a string; including degrees, minutes, seconds and
   *         North/South indicator.
   */
  public String formatLatitude()
  {
    boolean isNorth = ( ( latitude & 0x8000000L ) != 0 );
    return formatPosition( latitude & 0x7fffffffL ) + ( isNorth ? "N" : "S" );
  }




  /**
   * Return the longitude within the resource record.
   * 
   * @return The longitude as a string; including degrees, minutes, seconds and
   *         East/West indicator.
   */
  public String formatLongitude()
  {
    boolean isEast = ( ( longitude & 0x8000000L ) != 0 );
    return formatPosition( longitude & 0x7fffffffL ) + ( isEast ? "E" : "W" );
  }




  /**
   * Return the approximate altitude relative to sea-level, in metres.
   * 
   * @return The altitude as a string; measured in metres, with +/- indicator.
   */
  public String formatAltitude()
  {
    // 'altitude' is measured in centimetres and is
    // ... relative to a point 100,000m below WGS84
    // ... (where WGS84 is approximately equal to sea level)
    long altAboveSeaLevelCm = altitude - ( 100 * 1000 * 100 );
    float altAboveSeaLevelM = altAboveSeaLevelCm / 100;

    return altAboveSeaLevelM + " metres";
  }




  /**
   * Format the contents of the DNS Location resource record as a string.
   * 
   * @return A text string, twelve lines long, with the contents of the DNS
   *         Location resource record. For example:
   * 
   * <PRE>
   * 
   * Name : rwy04L.logan-airport.boston Type : LOC (29) Class : IN (1)
   *         TTL : 99 seconds (0d, 0h, 1m, 39s) Length : 4 bytes <b>Version : 0
   *         (valid) Size : 1e6 cm Horizontal Precision : 1e7 cm Vertical
   *         Precision : 1e1 cm Latitude : 42 degrees 21 minutes 28.764 seconds
   *         N Longitude : 71 degrees 00 minutes 51.617 seconds W Altitude :
   *         -44m </b>
   * 
   * </PRE>
   * 
   * <p>
   *         <i>The <b>bold </b> text shows what is added by this method to the
   *         string returned by DNSRR's toString method. </i>
   */
  public String toString()
  {
    return super.toString() + "  Version              : " + version + " (" + ( isValid() ? "valid" : "invalid" ) + ")\n" + "  Size                 : " + sphereDiameter() + "\n" + "  Horizontal Precision : " + horizontalError() + "\n" + "  Vertical Precision   : " + verticalError() + "\n" + "  Latitude             : " + formatLatitude() + "\n" + "  Longitude            : " + formatLongitude() + "\n" + "  Altitude             : " + formatAltitude();
  }
}