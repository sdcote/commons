package coyote.commons.network.dns;

import coyote.commons.ExceptionUtil;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InterruptedIOException;
import java.io.PrintStream;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.HashMap;
import java.util.Iterator;



/**
 * Class DNSMessage
 *
 * <p>Ported from old C code and the design sure shows it.
 *
 * @todo Re-factor!
 * @todo Get rid of return codes
 */
public class DNSMessage {

  /**
   * A simple query for the IP address corresponding to ccub.wlv.ac.uk. ("A"
   * record, IPv4 32-bit Address
   */
  public static int ADDRESS = 1;

  /**
   * A given host can have several DNS names. One of these is the canonical or
   * reference name. This query reveals that www.wlv.ac.uk is really
   * ccuf.wlv.ac.uk. ("NS" record)
   */
  static int NAME_SERVER = 2;

  /** CNAME 5 Canonical Name */
  static int CNAME = 5;

  /**
   * A PTR query. This shows "inverse" or "reverse" resolution. Notice the very
   * clumsy way the query has to be entered, this is partly because IP addresses
   * have the most sigificant part first whereas DNS addresses have the most
   * significant part last. There are plenty of pieces of software that do
   * reverse resolution without this clumsy interface.
   */
  public static int POINTER = 12;

  /**
   * An HINFO query. This is only useful if the DNS domain administrator has
   * bothered to create the relevant records and keep them up to date.
   */
  public static int HINFO = 13;

  /**
   * A mail exchanger query, this time for the domain wlv.ac.uk which reveals
   * that mail sent to user@wlv.ac.uk is actually sent to 134.220.1.12 which is
   * really ccug.wlv.ac.uk. ("MX" Mail Exchange Record)
   */
  public static int MAIL_EXCHANGER = 15;

  /** TXT 16 Text String */
  public static int TEXT = 16;

  /** AAAA 28 IPv6 Address (128 bits) */
  public static int AAAA = 28;

  /** AXFR 252 Request for Zone Transfer */
  public static int AXFR = 252;

  /** ANY 255 Request for All Records */
  public static int ANY = 255;

  /** The default length (1k) of our data field. Used to create UDP packets. */
  private static final int DEFAULT_MSG_LENGTH = 1024;

  /**
   * The default header we send out. This array is used to prime all outbound
   * headers
   */
  private static byte header[] = { 0, 2, 1, 0, 0, 1, 0, 0, 0, 0, 0, 0 };

  /** The length of a DNS header */
  private static final int DNS_HEADER_LENGTH = 12;

  /** Field OP_ST_QUERY */
  static int OP_ST_QUERY;

  /** Field OP_IN_QUERY */
  static int OP_IN_QUERY = 1;

  /** Field OP_SER_STATUS */
  static int OP_SER_STATUS = 2;

  /** Field id */
  int id;

  /** Query/Response flag. A value of 0 = a query, 1 = a response. */
  private boolean responseFlag = false;

  /** Authoritive Answer flag */
  private boolean aaFlag = false;

  /** Field f_TC */
  int f_TC;

  /** Field f_RD */
  int f_RD;

  /** Field f_RA */
  int f_RA;

  /** Field f_opcode */
  int f_opcode;

  /** Field returnCode */
  int returnCode;

  /** Field q_num */
  int q_num;

  /** Field numberOfAnswers */
  int numberOfAnswers;

  /** Field numberOfAuthorityRecords */
  int numberOfAuthorityRecords;

  /** Field numberOfAdditionalRecords */
  int numberOfAdditionalRecords;

  /** Field RR_dnames[] */
  String RR_dnames[];

  /** Field RR_rdata[] */
  String RR_rdata[];

  /** Field RR_type[] */
  int RR_type[];

  /** Field RR_dlength[] */
  int RR_dlength[];

  /** Field RR_mxpref[] */
  int RR_mxpref[];

  /** the current parsing position */
  int pos;

  /** The total number of answers in this message */
  int totalAnswers;

  /** Field dgs */
  DatagramSocket dgs;

  /** Field query_id */
  int query_id;

  /** Field queryMessage[] */
  byte queryMessage[];

  /** Field queryMessage_len */
  int queryMessage_len;

  /** Field query_type */
  int query_type;

  /** Field debug */
  boolean debug;




  /**
   * Constructs a new instance of DNSMessage class.
   */
  public DNSMessage() {
    this( false );
  }




  /**
   * Constructs a new instance of DNSMessage class with a specified SO_TIMEOUT
   * on client socket.
   *
   * @param timeout Number of milliseconds to wait for a response in the
   *        receive() method call.
   */
  public DNSMessage( int timeout ) {
    this( false, timeout );
  }




  /**
   * Constructs a new instance of DNSMessage class.
   *
   * @param debug
   */
  public DNSMessage( boolean debug ) {
    f_RD = 1;
    f_opcode = OP_ST_QUERY;
    queryMessage = new byte[DEFAULT_MSG_LENGTH];

    try {
      dgs = new DatagramSocket();

      dgs.setSoTimeout( 1000 );
      dgs.setReuseAddress( true );
    }
    catch( Exception _ex ) {}

    query_id = 4096 + (int)( 28671D * Math.random() );
    this.debug = debug;
  }




  /**
   * Constructs a new instance of DNSMessage class with a specified SO_TIMEOUT
   * on client socket.
   *
   * @param debug
   * @param timeout
   */
  public DNSMessage( boolean debug, int timeout ) {
    f_RD = 1;
    f_opcode = OP_ST_QUERY;
    queryMessage = new byte[DEFAULT_MSG_LENGTH];

    try {
      dgs = new DatagramSocket();

      dgs.setSoTimeout( timeout );
      dgs.setReuseAddress( true );
    }
    catch( Exception _ex ) {}

    query_id = 4096 + (int)( 28671D * Math.random() );
    this.debug = debug;
  }




  /**
   * Prepares a datagram for query.
   *
   * @param domain
   * @param type The type of query we are to perform
   *
   * @return the length of the resulting query message
   */
  public int setMessage( String domain, int type ) {
    query_id = ( query_id != 32767 ) ? query_id + 1 : 4096;

    String target;

    if( ( type == POINTER ) && ( domain.indexOf( "in-addr.arpa" ) == -1 ) ) {
      StringBuffer stringbuffer = new StringBuffer();
      boolean flag = false;
      int l;

      for( int i1 = domain.length() - 1; i1 > 0; i1 = l - 1 ) {
        l = domain.lastIndexOf( ".", i1 );

        stringbuffer.append( domain.substring( l + 1, i1 + 1 ) + "." );
      }

      target = new String( stringbuffer.toString() + "in-addr.arpa" );
    } else {
      target = new String( domain );
    }

    // prime the header with the default values
    for( int k = 0; k < DNS_HEADER_LENGTH; k++ ) {
      queryMessage[k] = header[k];
    }

    byte data[] = new byte[2];
    toByte( Integer.toHexString( query_id ), data, 0 );

    queryMessage[0] = data[0];
    queryMessage[1] = data[1];

    int j = toDNSdomain( queryMessage, DNS_HEADER_LENGTH, target.length(), target.getBytes() ) + DNS_HEADER_LENGTH;
    queryMessage[j] = 0;
    queryMessage[j + 1] = (byte)type;
    queryMessage[j + 2] = 0;
    queryMessage[j + 3] = 1;
    queryMessage_len = j + 4;

    return queryMessage_len;
  }




  /**
   *
   * @param data
   * @param i
   * @param j
   * @param abyte1
   *
   * @return
   */
  private int toDNSdomain( byte data[], int i, int j, byte abyte1[] ) {
    int k = j - 1;
    int l;

    for( l = j - 1; l > -1; l-- ) {
      if( abyte1[l] != 46 ) {
        data[i + l + 1] = abyte1[l];
      }

      if( ( abyte1[l] == 46 ) && ( l != j - 1 ) ) {
        data[i + l + 1] = (byte)( k - l );
        k = l - 1;
      }
    }

    data[i] = (byte)( k - l );
    data[i + j + 1] = 0;

    return j + 2;
  }




  /**
   *
   * @param data
   * @param offset
   * @param j
   * @param k
   * @param l
   *
   * @return
   */
  private String outDNSdomain( byte data[], int offset, int j, int k, int l ) {
    int i1 = offset;
    StringBuffer stringbuffer = new StringBuffer();
    int k1 = 0;
    pos = 0;

    try {
      while( ( i1 < j ) && ( data[i1] != 0 ) && ( ( k1 < l ) || ( l < 0 ) || ( pos > 0 ) ) ) {
        if( fromByte( data[i1], 0, 2 ) == 3 ) {
          if( pos == 0 ) {
            pos = i1 + 1;
          }

          i1 = fromByte( data[i1], 2, 6, true ) + Byte2Int( data[i1 + 1] );

          k1++;
        }

        int j1;

        for( j1 = i1 + 1; j1 < i1 + Byte2Int( data[i1] ) + 1; j1++ ) {
          stringbuffer.append( (char)data[j1] );
        }

        // This is kludgey. FIX!
        if( ( k == 13 ) && ( i1 == offset ) ) {
          stringbuffer.append( "; OS = " );
        } else {
          if( ( k != 16 ) && ( k != 13 ) ) {
            stringbuffer.append( "." );
          }
        }

        if( ( pos == 0 ) && ( l >= 0 ) ) {
          k1 = ( k1 + j1 ) - i1;
        }

        i1 = j1;
      }
    }
    catch( Exception exception ) {
      System.out.println( "Error DNSMessage.outDnsdomain: " + exception.getMessage() );
      System.out.println( ExceptionUtil.stackTrace( exception ) );
    }

    if( i1 >= data.length ) {
      System.out.println( "Error DNSMessage.outDnsdomain: Returning null strbuf.length = " + stringbuffer.length() + " " + stringbuffer.toString() );

      return null;
    }

    if( ( k1 >= l ) && ( pos == 0 ) && ( l >= 0 ) ) {
      pos = i1 - 1;
    } else {
      if( pos == 0 ) {
        pos = i1;
      }
    }

    return stringbuffer.toString();
  }




  /**
   * Prints a contents of a DNS reply datagram
   *
   * @param target
   *
   * @return
   */
  public int dump( Object target ) {
    try {
      append( target, "HEADER: \n" );
      append( target, "  opcode = " );

      if( f_opcode == 0 ) {
        append( target, "QUERY" );
      } else {
        if( f_opcode == 2 ) {
          append( target, "SERVER STATUS REQUEST" );
        } else {
          if( f_opcode == 1 ) {
            append( target, "INVERSE QUERY" );
          }
        }
      }

      append( target, ", id = " + id );
      append( target, ", rcode = " );

      if( returnCode == 0 ) {
        append( target, "NOERROR\n" );
      } else {
        if( returnCode == 3 ) {
          append( target, "NAME_ERROR\n" );
        } else {
          if( returnCode == 2 ) {
            append( target, "SERVFAIL\n" );
          } else {
            append( target, returnCode + "\n" );
          }
        }
      }

      append( target, "  header flags: " );

      if( responseFlag ) {
        append( target, "response" );
      } else {
        append( target, "query" );
      }

      if( f_TC == 1 ) {
        append( target, ", truncated" );
      }

      if( aaFlag ) {
        append( target, ", authoritative answer" );
      } else {
        append( target, ", non-authoritative answer" );
      }

      if( f_RD == 1 ) {
        append( target, ", want recursion" );
      }

      if( f_RA == 1 ) {
        append( target, ", recursion available\n" );
      } else {
        append( target, ", recursion is not available\n" );
      }

      append( target, "  questions = 1, answers = " + numberOfAnswers + ", authority records = " + numberOfAuthorityRecords + ", additional = " + numberOfAdditionalRecords + "\n" );

      for( int i = 0; i < totalAnswers; i++ ) {
        if( ( i == 0 ) && ( numberOfAnswers > 0 ) ) {
          append( target, "ANSWERS: \n" );
        } else {
          if( ( i == numberOfAnswers ) && ( numberOfAuthorityRecords > 0 ) ) {
            append( target, "AUTHORITY RECORDS: \n" );
          } else {
            if( ( i == numberOfAuthorityRecords + numberOfAnswers ) && ( numberOfAdditionalRecords > 0 ) ) {
              append( target, "ADDITIONAL RECORDS: \n" );
            }
          }
        }

        if( RR_dnames[i].length() > 0 ) {
          append( target, " -> " + RR_dnames[i] + "\n" );
        } else {
          append( target, " -> (root)\n" );
        }

        // Return type
        if( RR_type[i] == 1 ) {
          append( target, "    internet address = " );
        } else {
          if( RR_type[i] == 5 ) {
            append( target, "    canonical name = " );
          } else {
            if( RR_type[i] == 12 ) {
              append( target, "    name = " );
            } else {
              if( RR_type[i] == 2 ) {
                append( target, "    nameserver = " );
              } else {
                if( RR_type[i] == 6 ) {
                  append( target, "    origin = " );
                } else {
                  if( RR_type[i] == 13 ) {
                    append( target, "    host information  CPU = " );
                  } else {
                    if( RR_type[i] == 15 ) {
                      append( target, "   preference = " + RR_mxpref[i] + ", mail exchanger = " );
                    } else {
                      if( RR_type[i] == 16 ) {
                        append( target, "   text = " );
                      } else {
                        append( target, "    type (" + RR_type[i] + ") = " );
                      }
                    }
                  }
                }
              }
            }
          }
        }

        // Actual value returned
        append( target, RR_rdata[i] + "\n" );
      }

      append( target, "\n" );
    }
    catch( IOException _ex ) {
      return -1;
    }

    return 0;
  }




  /**
   *
   * @param target The target of the string
   * @param s
   *
   * @throws IOException
   */
  private void append( Object target, String s ) throws IOException {
    if( target instanceof java.awt.TextArea ) {
      ( (java.awt.TextArea)target ).append( s );

      return;
    } else if( target instanceof FileOutputStream ) {
      ( (FileOutputStream)target ).write( s.getBytes() );

      return;
    } else if( target instanceof PrintStream ) {
      ( (PrintStream)target ).print( s );
    } else if( target instanceof StringBuffer ) {
      ( (StringBuffer)target ).append( s );
    } else if( target instanceof String ) {
      ( (String)target ).concat( s );
    }
  }




  /**
   * Send the message to the given DNS host
   *
   * @param hostname The name of the host to which we send this DNS message
   *
   * @return 0 of all is well, -1 if the hostname could not be resolved, -2 if
   *         there was a socket IO error
   */
  public int sendMessage( String hostname ) {
    try {
      DatagramPacket datagrampacket = new DatagramPacket( queryMessage, queryMessage_len, InetAddress.getByName( hostname ), 53 );
      dgs.send( datagrampacket );
    }
    catch( UnknownHostException _ex ) {
      return -1;
    }
    catch( IOException _ex ) {
      return -2;
    }

    return 0;
  }




  /**
   * Parse the message into its parts
   *
   * @param data The data to parse
   * @param i
   *
   * @return
   */
  private int getMessage( byte data[], int i ) {
    // Get the query/response identifier from the first two bytes
    id = Bytes2Int( data[0], data[1] );

    // The second byte is a field of flags

    // single bit indicating a query(0) or a response(1)
    if( fromByte( data[2], 0, 1 ) == 1 ) {
      responseFlag = true;
    } else {
      responseFlag = false;
    }

    // 4-bits whose value means
    // 0 = Standard Query
    // 1 = Inverse Query
    // 2 = Server status request
    f_opcode = fromByte( data[2], 1, 4 );

    // If set, this means that the server is authoritative for the domain in
    // question.
    if( fromByte( data[2], 5, 1 ) == 1 ) {
      aaFlag = true;
    } else {
      aaFlag = false;
    }

    // If set this means that the reply size exceeded 512 bytes and only the
    // first 512 bytes were actually returned. This will only be used if the
    // response is being returend via UDP.
    f_TC = fromByte( data[2], 6, 1 );

    // If this bit is not set then recursion is denied. This means that if the
    // responding server cannot resolve the query itself rather than passing it
    // on to "higher authority" and returning the result it eventually
    // receives, it will simply return a list of other servers to try.
    f_RD = fromByte( data[2], 7, 1 );

    // The third byte is also a field of flags

    // If this bit is set by a responding server then that server is indicating
    // that it can handle queries recusively.
    f_RA = fromByte( data[3], 0, 1 );

    // we skip the 3 bits that must always be zero

    // This indicates the status
    // 0 = No error
    // 1 = Malformed Query
    // 2 = Server Failed
    // 3 = Name Does not Exist
    // 4 = Query type unsupported by server
    // 5 = Server refused to answer
    returnCode = fromByte( data[3], 4, 4 );

    // the 5th & 6th bytes represent the number of questions as an integer
    q_num = Bytes2Int( data[4], data[5] );

    // the 7th & 8th bytes represent the number of answer resource records (RRs)
    numberOfAnswers = Bytes2Int( data[6], data[7] );

    // the 9th & 10th bytes represents the number of authority RRs
    numberOfAuthorityRecords = Bytes2Int( data[8], data[9] );

    // the 11th & 12th bytes represents the number of additional RRs
    numberOfAdditionalRecords = Bytes2Int( data[10], data[11] );

    // calculate the total number of answers in this packet
    totalAnswers = numberOfAnswers + numberOfAuthorityRecords + numberOfAdditionalRecords;

    // After the 12 byte header the DNS query message consists of a block of
    // questions which in turn consist of query name, query type and query
    // class. Typically the query name is the name of site, each component of
    // the name is sent a sequence of characters preceded by a byte holding the
    // binary count of the number of characters in the component. The name is
    // terminated by a zero byte.

    if( totalAnswers > 0 ) {
      // Setup arrays to hold all our resource record data
      RR_dnames = new String[totalAnswers];
      RR_type = new int[totalAnswers];
      RR_rdata = new String[totalAnswers];
      RR_dlength = new int[totalAnswers];
      RR_mxpref = new int[totalAnswers];

      String queryName = outDNSdomain( data, DNS_HEADER_LENGTH, i, 0, -1 );
      // System.out.println("getMessage: '"+queryName+"'");

      pos = pos + 4;

      for( int indx = 0; indx < totalAnswers; indx++ ) {
        // bits 0-31 = domain name
        if( ( RR_dnames[indx] = outDNSdomain( data, pos + 1, i, 0, -1 ) ) == null ) {
          break;
        }

        if( debug ) {
          System.out.println( "Position just after dom. name: " + pos );
        }

        // next two bytes make up the type
        RR_type[indx] = Bytes2Int( data[pos + 1], data[pos + 2] );

        // next two bytes make up the class

        // next 4 bytes make up the time to live. The time to live is the time
        // for which the information can be cached by the client, typically two
        // days, expressed in seconds.

        // next two bytes make up the resource data length
        RR_dlength[indx] = Bytes2Int( data[pos + 9], data[pos + 10] );

        // if this is a type 1
        if( RR_type[indx] == 1 ) {
          RR_rdata[indx] = new String( Byte2Int( data[pos + 11] ) + "." + Byte2Int( data[pos + 12] ) + "." + Byte2Int( data[pos + 13] ) + "." + Byte2Int( data[pos + 14] ) );
          pos = pos + 14;
        } else {
          if( RR_type[indx] == 15 ) {
            RR_mxpref[indx] = Bytes2Int( data[pos + 11], data[pos + 12] );
            pos = pos + 2;
            RR_rdata[indx] = outDNSdomain( data, pos + 11, i, RR_type[indx], RR_dlength[indx] );
          } else {
            RR_rdata[indx] = outDNSdomain( data, pos + 11, i, RR_type[indx], RR_dlength[indx] );
          }
        }

        if( RR_rdata[indx] == null ) {
          pos = pos + 10 + RR_dlength[indx];
        }

        if( debug ) {
          System.out.println( "After retrieving RR - pos: " + pos + " type: " + RR_type[indx] + " length: " + RR_dlength[indx] );
        }
      }
    }

    return 0;
  }




  /**
   *
   * @return 0=Normal return, -1=timed-out, -2=IOError
   */
  public int receiveMessage() {
    DatagramPacket datagrampacket = new DatagramPacket( queryMessage, DEFAULT_MSG_LENGTH );
    int i;

    try {
      dgs.receive( datagrampacket ); // TODO This sometimes blocks and locks everything!!

      i = Bytes2Int( datagrampacket.getData()[0], datagrampacket.getData()[1] );

      if( i == query_id ) {
        if( debug ) {
          printString( tohexString( datagrampacket.getData(), datagrampacket.getLength(), 0 ), 1, 4 );
        }

        getMessage( datagrampacket.getData(), datagrampacket.getLength() );

        i = 0;
      }
    }
    catch( InterruptedIOException _ex ) {
      if( debug ) {
        System.out.println( "DNS packet timeout\r\n" + ExceptionUtil.stackTrace( _ex ) );
      }

      return -1;
    }
    catch( IOException _ex ) {
      if( debug ) {
        System.out.println( "DNS packet IO error: " + _ex.getMessage() );
      }

      return -2;
    }

    if( debug ) {
      System.out.println( "received DNS packets, return code = " + i );
    }

    return i;
  }




  /**
   * @return
   */
  public int getReturnCode() {
    return returnCode;
  }




  /**
   *
   * @param i
   *
   * @return
   */
  public String getAnswer( int i ) {
    if( ( i >= 0 ) && ( i < totalAnswers ) ) {
      return RR_rdata[i];
    } else {
      return null;
    }
  }




  /**
   * @param i
   *
   * @return
   */
  public String getDomainName( int i ) {
    if( ( i >= 0 ) && ( i < totalAnswers ) ) {
      return RR_dnames[i];
    } else {
      return null;
    }
  }




  /**
   * @param i
   *
   * @return
   */
  public int getMXPreference( int i ) {
    if( ( i < totalAnswers ) && ( RR_type[i] == MAIL_EXCHANGER ) ) {
      return RR_mxpref[i];
    } else {
      return -1;
    }
  }




  /**
   * @param i
   *
   * @return
   */
  public int getType( int i ) {
    if( ( i >= 0 ) && ( i < totalAnswers ) ) {
      return RR_type[i];
    } else {
      return -1;
    }
  }




  /**
   * @return
   */
  public int getTotalAnswers() {
    return totalAnswers;
  }




  /**
   * @return
   */
  public int getNumberOfAnswers() {
    return numberOfAnswers;
  }




  /**
   * @return
   */
  public int getNumberOfAuthorityRecords() {
    return numberOfAuthorityRecords;
  }




  /**
   * @return
   */
  public int getNumberOfAdditionalRec() {
    return numberOfAdditionalRecords;
  }




  /**
   * @param byte0
   * @param i
   * @param j
   * @param flag
   *
   * @return
   */
  private int fromByte( byte byte0, int i, int j, boolean flag ) {
    int k = Byte2Int( byte0 );
    int l = flag ? 256 : 1;
    String s = Integer.toBinaryString( k );

    for( int i1 = 7; s.length() < 8; i1-- ) {
      s = '0' + s;
    }

    s = s.substring( i, i + j );
    k = 0;

    for( int j1 = s.length() - 1; j1 >= 0; j1-- ) {
      if( s.charAt( j1 ) == '1' ) {
        k += l;
      }

      l *= 2;
    }

    return k;
  }




  /**
   * @param byte0
   * @param i
   * @param j
   *
   * @return
   */
  private int fromByte( byte byte0, int i, int j ) {
    return fromByte( byte0, i, j, false );
  }




  /**
   * @param byte0
   * @param byte1
   *
   * @return
   */
  private int Bytes2Int( byte byte0, byte byte1 ) {
    int i = 0;

    if( ( byte0 == 0 ) && ( byte1 == 0 ) ) {
      return 0;
    }

    if( byte1 != 0 ) {
      i = Byte2Int( byte1 );
    }

    if( byte0 == 0 ) {
      return i;
    } else {
      return fromByte( byte0, 0, 8, true ) + i;
    }
  }




  /**
   * Convert a signed byte into an unsigned integer
   *
   * @param b The byte to convert
   *
   * @return an unsigned integer
   */
  private int Byte2Int( byte b ) {
    if( b < 0 ) {
      return b + 256;
    } else {
      return b;
    }
  }




  /**
   * @param c
   *
   * @return
   */
  private byte hextoByte( char c ) {
    if( ( c <= '9' ) && ( c >= '0' ) ) {
      return (byte)( c - 48 );
    }

    if( ( c >= 'a' ) || ( c <= 'f' ) ) {
      return (byte)( ( c - 97 ) + 10 );
    }

    if( ( c >= 'A' ) || ( c <= 'F' ) ) {
      return (byte)( ( c - 65 ) + 10 );
    } else {
      return 0;
    }
  }




  /**
   * @param i
   *
   * @return
   */
  private char halfBytetoHex( int i ) {
    if( i <= 9 ) {
      return (char)( 48 + i );
    }

    if( i <= 15 ) {
      return (char)( ( 65 + i ) - 10 );
    } else {
      return '-';
    }
  }




  /**
   * @param s
   * @param data
   * @param i
   *
   * @return
   */
  private byte[] toByte( String s, byte data[], int i ) {
    for( int j = 0; j < ( s.length() + 1 ) / 2; j++ ) {
      data[j + i] = (byte)( 16 * hextoByte( s.charAt( 2 * j ) ) );

      if( j != s.length() - 1 ) {
        data[j + i] = (byte)( data[j + i] + hextoByte( s.charAt( 2 * j + 1 ) ) );
      }
    }

    return data;
  }




  /**
   * @param data
   * @param i
   * @param j
   *
   * @return
   */
  private String tohexString( byte data[], int i, int j ) {
    StringBuffer stringbuffer = new StringBuffer( i * 2 );

    for( int l = 0; l < i; l++ ) {
      int k;

      if( data[l + j] < 0 ) {
        k = data[l + j] + 256;
      } else {
        k = data[l + j];
      }

      stringbuffer.insert( 2 * l, halfBytetoHex( k / 16 ) );
      stringbuffer.insert( 2 * l + 1, halfBytetoHex( k - 16 * ( k / 16 ) ) );
    }

    return stringbuffer.toString();
  }




  /**
   * @param data
   * @param i
   *
   * @return
   */
  private String tohexString( byte data[], int i ) {
    return tohexString( data, i, 0 );
  }




  /**
   * @param data
   *
   * @return
   */
  private String tohexString( byte data[] ) {
    return tohexString( data, data.length, 0 );
  }




  /**
   * @param s
   * @param i
   * @param j
   */
  private void printString( String s, int i, int j ) {
    for( int k = 0; k < s.length() - j * 2; k += j * 2 ) {
      System.out.print( k / 2 + ": " );

      for( int l = 0; l < j * 2; l += 2 ) {
        if( k + l + 2 < s.length() ) {
          System.out.print( s.substring( k + l, k + l + 2 ) + " " );
        }

        System.out.println( "" );
      }
    }
  }




  /**
   * Returns, in order of preference, the list of Mail Exchanger hosts.
   *
   * <p>This needs to be optimized as its early in the morning and my caffine
   * level is running low.
   *
   * @return
   */
  public String[] getMXHosts() {
    if( numberOfAnswers > 0 ) {
      HashMap answerMap = new HashMap();

      // get the answers of type MX from response
      for( int i = 0; i < numberOfAnswers; i++ ) {
        if( RR_type[i] == MAIL_EXCHANGER ) {
          // Place the String representation of the host with the preference
          answerMap.put( RR_rdata[i], new Integer( RR_mxpref[i] ) );
        }
      }

      String[] retval = new String[answerMap.size()];

      for( Iterator it = answerMap.keySet().iterator(); it.hasNext(); ) {
        String host = (String)it.next();
        int pref = ( (Integer)answerMap.get( host ) ).intValue();

        // go through all the return values
        for( int i = 0; i < retval.length; i++ ) {
          if( retval[i] != null ) {
            // if this host has preference (smaller value)...
            if( ( (Integer)answerMap.get( retval[i] ) ).intValue() > pref ) {
              // ...move the rest to the right...
              for( int j = retval.length - 2; j >= i; j-- ) {
                retval[j + 1] = retval[j];
              }

              // ...and place the host here
              retval[i] = host;

              break; // we are done looking fo a place to put this host
            }

            // go the the next value in the retval array
          } else {
            // If we reached the end of the values, place the host there
            retval[i] = host;

            break; // we are done looking fo a place to put this host
          }

        }

      }

      return retval;
    }

    return new String[0];
  }
}