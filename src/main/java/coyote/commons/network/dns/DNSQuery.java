package coyote.commons.network.dns;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.Socket;
import java.util.Enumeration;
import java.util.StringTokenizer;
import java.util.Vector;


/**
 * Class that encapsulates the structure of DNS queries and responses and
 * provides functions to encode, decode and display their contents.
 */

public class DNSQuery {

  /** Global ID to ensure uniqueness of DNS query ID. */
  private static int globalID;

  /** Identifier assigned by query for request. */
  private int queryID;

  /** Query / response flags indicating status. */
  private int queryFlags;

  /** Number of questions in query/response. */
  private int questionCount;

  /** Number of answers in query/response. */
  private int answerCount;

  /** Number of authority records in query/response. */
  private int authorityCount;

  /** Number of additional records in query/response. */
  private int additionalCount;

  /** Domain or host name that query is related to. */
  private String queryHost;

  /** Type of resource record requested. */
  private int queryType;

  /** Class of network that query is related to. */
  private int queryClass;

  /** Whether recursion should be requested. */
  private boolean useRecursion;

  /** The set of answers returned by the query. */
  private Vector answers = new Vector();

  /** The set of authoritative name servers returned by the query. */
  private Vector authorities = new Vector();

  /** The set of additional resource records returned by the query. */
  private Vector additional = new Vector();




  /**
   * Initializes the DNS query object based on passed parameters.
   * 
   * @param host The domain or host name that information is required for.
   * @param type The type of information that is required.
   * @param clas The class of network that the domain or host is on .
   * @param pleaseRecurse Whether the name server should be asked to perform a
   *          recursive query.
   */
  public DNSQuery( String host, int type, int clas, boolean pleaseRecurse ) {
    StringTokenizer labels = new StringTokenizer( host, "." );

    while( labels.hasMoreTokens() ) {
      if( labels.nextToken().length() > 63 ) {
        throw new IllegalArgumentException( "Invalid hostname: " + host );
      }
    }

    queryHost = host;
    queryType = type;
    queryClass = clas;
    useRecursion = pleaseRecurse;

    synchronized( getClass() ) {
      queryID = ( ++globalID ) % 65536;
    }
  }




  /**
   * Initializes the DNS query object based on passed parameters and the default
   * for recursion.
   * 
   * @param host The domain or host name that information is required for.
   * @param type The type of information that is required.
   * @param clas The class of network that the domain or host is on.
   */
  public DNSQuery( String host, int type, int clas ) {
    this( host, type, clas, DNS.DEFAULT_RECURSION );
  }




  /**
   * Initializes the DNS query object based on passed parameters and the
   * defaults for address class and recursion.
   * 
   * @param host The domain or host name that information is required for
   * @param type The type of information that is required
   */
  public DNSQuery( String host, int type ) {
    this( host, type, DNS.CLASS_ANY, DNS.DEFAULT_RECURSION );
  }




  /**
   * Initializes the DNS query object based on passed parameter and the defaults
   * for resource type, address class and recursion.
   * 
   * @param host The domain or host name that information is required for
   */
  public DNSQuery( String host ) {
    this( host, DNS.TYPE_ANY, DNS.CLASS_ANY, DNS.DEFAULT_RECURSION );
  }




  /**
   * Return the globally-unique ID assigned by the client to the query.
   * 
   * @return The query ID as a number.
   */
  public int getQueryID() {
    return queryID;
  }




  /**
   * Return the DNS query/response header flag.
   * 
   * @return The set of flags, as an integer.
   * @see #isAuthoritative()
   * @see #isRecurseAvail()
   * @see #isRecurseRequest()
   * @see #isResponse()
   * @see #isTruncated()
   * @see #getCode()
   */
  public int getFlags() {
    return queryFlags;
  }




  /**
   * Does this object relate to a response to a DNS query?
   * 
   * @return true if the object is a response, false if a query.
   * @see coyote.commons.network.dns#SHIFT_QUERY
   */
  public boolean isResponse() {
    return ( ( queryFlags >> DNS.SHIFT_QUERY ) & 1 ) != 0;
  }




  /**
   * Return the opcode that was set for the query.
   * 
   * @return the query opcode.
   * @see coyote.commons.network.dns#SHIFT_OPCODE
   */
  public int getOpcode() {
    return ( queryFlags >> DNS.SHIFT_OPCODE ) & 15;
  }




  /**
   * Is this an authoritative response to the query?
   * 
   * @return true if the response was authoritative, false if not.
   * @see coyote.commons.network.dns#SHIFT_AUTHORITATIVE
   */
  public boolean isAuthoritative() {
    return ( ( queryFlags >> DNS.SHIFT_AUTHORITATIVE ) & 1 ) != 0;
  }




  /**
   * Was this response truncated during transmission?
   * 
   * @return true if the response was truncated, false if not.
   * @see coyote.commons.network.dns#SHIFT_TRUNCATED
   */
  public boolean isTruncated() {
    return ( ( queryFlags >> DNS.SHIFT_TRUNCATED ) & 1 ) != 0;
  }




  /**
   * Was recursion requested from the DNS server?
   * 
   * @return true if recursion was requested, false if not.
   * @see coyote.commons.network.dns#SHIFT_RECURSE_PLEASE
   */
  public boolean isRecurseRequest() {
    return ( ( queryFlags >> DNS.SHIFT_RECURSE_PLEASE ) & 1 ) != 0;
  }




  /**
   * Was the DNS server capable of providing recursion?
   * 
   * @return true if the DNS server supports recursion, false if not.
   * @see coyote.commons.network.dns#SHIFT_RECURSE_AVAILABLE
   */
  public boolean isRecurseAvail() {
    return ( ( queryFlags >> DNS.SHIFT_RECURSE_AVAILABLE ) & 1 ) != 0;
  }




  /**
   * Return the status code returned in the response, indicating success/failure
   * of the query.
   * 
   * @return the response status code.
   * @see coyote.commons.network.dns#SHIFT_RESPONSE_CODE
   */
  public int getCode() {
    return ( queryFlags >> DNS.SHIFT_RESPONSE_CODE ) & 15;
  }




  /**
   * Format the contents of the flag bits into a one-line human-readable string.
   * 
   * @return a text string explaining the flag bits, e.g. "NOT AUTHORITATIVE,
   *         TRUNCATED, RECURSION REQUESTED, RECURSION AVAILABLE".
   * @see #isAuthoritative()
   * @see #isTruncated()
   * @see #isRecurseRequest()
   * @see #isRecurseAvail()
   */
  public String formatFlagContents() {
    return ( !isAuthoritative() ? "NOT " : "" ) + "AUTHORITATIVE, " + ( !isTruncated() ? "NOT " : "" ) + "TRUNCATED, RECURSION " + ( !isRecurseRequest() ? "NOT " : "" ) + "REQUESTED, RECURSION " + ( !isRecurseAvail() ? "NOT " : "" ) + "AVAILABLE";
  }




  /**
   * Return the number of questions asked in this DNS query.
   * 
   * @return the number of questions in the query.
   */
  public int getQuestionCount() {
    return questionCount;
  }




  /**
   * Return the number of answer resource records contained in this DNS
   * response.
   * 
   * @return the number of answers in the response.
   */
  public int getAnswerCount() {
    return answerCount;
  }




  /**
   * Return the number of authority resource records contained in this DNS
   * response.
   * 
   * @return the number of authorities in the response.
   */
  public int getAuthorityCount() {
    return authorityCount;
  }




  /**
   * Return the number of additional resource records contained in this DNS
   * response.
   * 
   * @return the number of additional records in the response.
   */
  public int getAdditionalCount() {
    return additionalCount;
  }




  /**
     * Provides access to the answer resource records returned in the DNS
     * response.
     * 
     * @return an enumeration of the answers returned in the response.
     */
  public Enumeration getAnswers() {
    return answers.elements();
  }




  /**
   * Provides access to the authority resource records returned by the DNS
   * response.
   * 
   * @return an enumeration of the authorities returned in the response.
   */
  public Enumeration getAuthorities() {
    return authorities.elements();
  }




  /**
   * Provides access to the additional resource records returned by the DNS
   * response.
   * 
   * @return an enumeration of the additional records returned in the response.
   */
  public Enumeration getAdditional() {
    return additional.elements();
  }




  /**
   * Returns the 'question' that was asked in the query (address, name, domain).
   * 
   * @return the subject of the query.
   */
  public String getQueryHost() {
    return queryHost;
  }




  /**
   * Returns the type of resource record requested in the query?.
   * 
   * @return the type of record requested in the query.
   * @see coyote.commons.network.dns#typeName(int)
   * @see coyote.commons.network.dns#typeShortName(int)
   */
  public int getQueryType() {
    return queryType;
  }




  /**
   * Returns the class of address requested in the query.
   * 
   * @return the address class requested in the query.
   * @see coyote.commons.network.dns#className(int)
   */
  public int getQueryClass() {
    return queryClass;
  }




  /**
   * Indicates whether recursion was requested in the query.
   * 
   * @return true if recursion was requested, false if not.
   */
  public boolean getRecursionRequired() {
    return useRecursion;
  }




  /**
   * Take the query definition and return it as an array suitable for
   * transmission to the DNS server.
   * 
   * @return a byte array consisting of the query formed by the constructor.
   */
  public byte[] extractQuery() {
    ByteArrayOutputStream byteArrayOut = new ByteArrayOutputStream();
    DataOutputStream dataOut = new DataOutputStream( byteArrayOut );
    try {
      dataOut.writeShort( queryID );

      int recurse_please = ( useRecursion ? 1 : 0 );
      dataOut.writeShort( ( 0 << DNS.SHIFT_QUERY ) | ( DNS.OPCODE_QUERY << DNS.SHIFT_OPCODE ) | ( recurse_please << DNS.SHIFT_RECURSE_PLEASE ) );
      dataOut.writeShort( 1 ); // # of queries
      dataOut.writeShort( 0 ); // # of answers
      dataOut.writeShort( 0 ); // # of authorities
      dataOut.writeShort( 0 ); // # of additional

      StringTokenizer labels = new StringTokenizer( queryHost, "." );
      while( labels.hasMoreTokens() ) {
        String label = labels.nextToken();
        dataOut.writeByte( label.length() );
        dataOut.writeBytes( label );
      }

      dataOut.writeByte( 0 );

      dataOut.writeShort( queryType );
      dataOut.writeShort( queryClass );
    }
    catch( IOException ignored ) {}

    return byteArrayOut.toByteArray();
  }




  /**
   * Decode a response from a DNS server and populate the fields of this class
   * with the contents of the header and the set of resource records returned.
   * 
   * @param data The contents of the response.
   * @param length The length of the response.
   * @throws IOException
   */
  public void receiveResponse( byte[] data, int length ) throws IOException {
    DNSInputStream dnsIn = new DNSInputStream( data, 0, length );
    int id = dnsIn.readShort();
    if( id != queryID ) {
      throw new IOException( "ID does not match request" );
    }

    queryFlags = dnsIn.readShort();

    int numQueries = ( questionCount = dnsIn.readShort() );
    int numAnswers = ( answerCount = dnsIn.readShort() );
    int numAuthorities = ( authorityCount = dnsIn.readShort() );
    int numAdditional = ( additionalCount = dnsIn.readShort() );

    // Discard questions
    while( numQueries-- > 0 ) {
      String queryName = dnsIn.readDomainName();
      int queryType = dnsIn.readShort();
      int queryClass = dnsIn.readShort();
    }

    try {
      while( numAnswers-- > 0 ) {
        answers.addElement( dnsIn.readRR() );
      }

      while( numAuthorities-- > 0 ) {
        authorities.addElement( dnsIn.readRR() );
      }

      while( numAdditional-- > 0 ) {
        additional.addElement( dnsIn.readRR() );
      }
    }
    catch( EOFException ex ) {
      if( !isTruncated() ) {
        throw ex;
      }
    }
  }




  /**
   * Format the DNS query into a one-line human-readable string.
   * 
   * @return a single line string containing the question, e.g. "QUERY:
   *         www.microsoft.com, TYPE: Address (1), CLASS: IN (1), ID: 23"
   * @see coyote.commons.network.dns#typeName(int)
   * @see coyote.commons.network.dns#className(int)
   */
  public String formatQuestion() {
    return "QUERY: " + queryHost + ", CLASS: " + DNS.className( queryClass ) + " (" + queryClass + ")" + ", TYPE: " + DNS.typeShortName( queryType ) + " (" + queryType + ") " + queryID;
  }




  /**
   * Format the response to a DNS query into multi-line human-readable string.
   * 
   * @return a multi-line string with the contents of the DNS response in it,
   *         e.g.
   * 
   * <PRE>
   * 
   * RESPONSE HEADER: OPCODE : 1 ERRCODE : 0 FLAGS : NOT AUTHORITATIVE,
   *         TRUNCATED, RECURSION REQUESTED, RECURSION AVAILABLE # Questions : 1 #
   *         Answers : 1 # Authority Records : 1 # Additional Records : 0
   *         RESOURCE RECORDS:
   * 
   * </PRE>
   * 
   * ... followed by a listing of all the resource records returned.
   * @see #getOpcode()
   * @see #getCode()
   * @see #formatFlagContents()
   * @see #getQuestionCount()
   * @see #getAnswerCount()
   * @see #getAuthorityCount()
   * @see #getAdditionalCount()
   */
  public Vector formatResponse() {
    // Container to hold the text lines representing the query response.
    Vector thisResponse = new Vector();

    int code = getCode();
    int opcode = getOpcode();

    // Output the contents of the response header.
    thisResponse.add( "RESPONSE HEADER:" );
    thisResponse.add( "  OPCODE               : " + DNS.opcodeName( opcode ) + " (" + opcode + ")" );
    thisResponse.add( "  ERRCODE              : " + DNS.codeName( code ) + " (" + code + ")" );
    thisResponse.add( "  FLAGS                : " + formatFlagContents() );
    thisResponse.add( "  # Questions          : " + questionCount );
    thisResponse.add( "  # Answers            : " + answerCount );
    thisResponse.add( "  # Authority Records  : " + authorityCount );
    thisResponse.add( "  # Additional Records : " + additionalCount );
    thisResponse.add( "\nRESOURCE RECORDS:" );

    // Output the answer(s) to the query.
    Enumeration answers = getAnswers();
    if( answers.hasMoreElements() ) {
      thisResponse.add( ( isAuthoritative() ? "  A" : "  Non-a" ) + "uthoritative answer" + ( ( authorityCount == 1 ) ? ":" : "s:" ) );
    }

    while( answers.hasMoreElements() ) {
      thisResponse.add( answers.nextElement() + "\n" );
    }

    // Output the authoritative name servers that could be consulted.
    Enumeration authorities = getAuthorities();
    if( authorities.hasMoreElements() ) {
      thisResponse.add( "  Authoritative answers can be found from:" );
    }

    while( authorities.hasMoreElements() ) {
      thisResponse.add( authorities.nextElement() + "\n" );
    }

    // Output the additional information provided by the name server.
    Enumeration additional = getAdditional();
    if( additional.hasMoreElements() ) {
      thisResponse.add( "  Additional information:" );
    }

    while( additional.hasMoreElements() ) {
      thisResponse.add( additional.nextElement() + "\n" );
    }

    // Return the collection of response lines to the calling routine.
    return thisResponse;
  }




  /**
   * Send a DNS query using TCP. The query should already have been instantiated
   * with a question and a socket opened to the DNS server.
   * 
   * @param socket The network connection to the DNS server.
   * @throws IOException
   */
  public void sendTCP( Socket socket ) throws IOException {
    BufferedOutputStream bufferedOut = new BufferedOutputStream( socket.getOutputStream() );
    DataOutputStream dataOut = new DataOutputStream( bufferedOut );

    byte[] data = extractQuery();

    dataOut.writeShort( data.length );
    dataOut.write( data );
    dataOut.flush();
  }




  /**
   * Send a DNS query using UDP. The query should already have been instantiated
   * with a question and a socket opened to the DNS server.
   * 
   * @param socket The network connection to the DNS server.
   * @param nameServer The address of the DNS server.
   * @param port The port number that the DNS server is listening on.
   * @throws IOException
   */
  public void sendUDP( DatagramSocket socket, InetAddress nameServer, int port ) throws IOException {
    byte[] data = extractQuery();
    DatagramPacket packet = new DatagramPacket( data, data.length, nameServer, port );

    socket.send( packet );
  }




  /**
   * Receive a DNS response via TCP and decode it's contents.
   * <p>
   * A query/response should already have been instantiated and a socket opened
   * to the DNS server.
   * 
   * 
   * @param socket The network connection to the DNS server.
   * @throws IOException
   */
  public void getTCP( Socket socket ) throws IOException {
    InputStream bufferedIn = new BufferedInputStream( socket.getInputStream() );
    DataInputStream dataIn = new DataInputStream( bufferedIn );

    int responseLength = dataIn.readUnsignedShort();
    byte[] data = new byte[responseLength];
    dataIn.readFully( data );
    receiveResponse( data, responseLength );
  }




  /**
   * Receive a DNS response via UDP and decode it's contents.
   * <p>
   * A query/response object should already have been instantiated and a socket
   * opened to the DNS server.
   * 
   * 
   * @param socket The network connection to the DNS server.
   * @throws IOException
   */
  public void getUDP( DatagramSocket socket ) throws IOException {
    byte[] buffer = new byte[512];
    DatagramPacket packet = new DatagramPacket( buffer, buffer.length );
    socket.receive( packet );
    receiveResponse( packet.getData(), packet.getLength() );
  }

}