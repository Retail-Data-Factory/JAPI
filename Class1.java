package project1;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.Statement;
import java.lang.Exception;
import java.lang.Runtime;
import oracle.jdbc.OraclePreparedStatement;
import oracle.jdbc.OracleConnection;


import oracle.jdbc.pool.OracleDataSource;
import com.ibm.as400.access.*;

import java.util.Calendar;
import java.util.Date;

public class Class1 {
    
    
    public Class1() {
        super();
    }
    
    public static void main(String[] args)
    {
        
    //Connection parameters
        //jdbc:oracle:thin:[user/password]@[host][:port]:SID
        String              tgt_full_url="";
        String              as_full_url="jdbc:as400://RUS31101;user=EXPLOIT;password=SUPRUS";
//RODWHPRD:1521/RODWHPRD";
        String              param_full_url="jdbc:oracle:thin:papi/papi@(DESCRIPTION=(ADDRESS=(PROTOCOL=TCP)(HOST=odmro0147db02-vip)(PORT=1521))(CONNECT_DATA=(SERVER=dedicated)(SERVICE_NAME=RODWHPRD)))";
        long                RID_argument=0;
        String              TPF_argument="";
        long                TPF_ID=0;
        
          
    //Parameters
        //CAST (LARTAR as CHAR(35) CCSID 1025) - almost russian except 'E' letter. Fck. Seems a bug in XLAT table
        //HEX(LARTAR) - works perfectly 
        //SELECT NARTAR,CONVERT(utl_raw.cast_to_varchar2(LARTAR),'CL8MSWIN1251','CL8EBCDIC1025') FROM WWHHIMP.B33STFC_FTARTP00_TST where nartar=105
        String  param_insert_stm="INSERT INTO PAPI.PAPI_PARAM (ID, RID, TABLE_ID, TABLE_CODE, PAR_CODE, PAR_VALUE) " + 
        "VALUES ( papi.IDENTITY.nextval, ?, ?, ?, ?, ?)";
        
        String  param_select_stm="SELECT PAR_CODE,PAR_VALUE,TABLE_ID FROM PAPI.PAPI_PARAM WHERE RID=? AND TABLE_CODE=? AND PAR_CODE not like '%_LOC' and PAR_CODE like 'IN_%'";
        String  param_select_loc_stm="SELECT PAR_CODE,UTL_RAW.CAST_TO_VARCHAR2(PAR_VALUE) FROM PAPI.PAPI_PARAM WHERE RID=? AND TABLE_CODE=? AND PAR_CODE like '%_LOC' and PAR_CODE like 'IN_%'";
        String  as_select = 
            "SELECT   CSUPAR,  SSUPAR,  DSUPAR,  CIDIAR,  NARTAR,  TREFAR,  HEX(LARTAR) as LARTAR,  HEX(LAREAR) AS LAREAR,  HEX(MDIRAR) AS MDIRAR,  HEX(LREDAR) AS LREDAR,  CEANAR,  DEANAR,  TEANAR,  NFOUAR,  CSECAR,  CRAYAR,  CFAMAR, " +
            "CSFAAR,  CLPRAR,  CSLPAR,  CCATAR,  CMETAR,  CMARAR,  CIFLAR,  STATAR,  DEGRAR,  TYALAR,  STALAR,  SEALAR,  TYETAR,  NBETAR,  HEX(LETIAR) AS LETIAR,  DQTSAR,  CPREAR,  DSTXAR, " +
            "UDSXAR,  DLPEAR,  ARSKAR,  TYPRAR,  TYLOAR,  CAPRAR,  VRFLAR,  ORFLAR,  CALDAR,  CAL1AR,  CAL2AR,  CTFLAR,  TMINAR,  TMAXAR,  CSTAAR,  CGARAR,  DRGAAR,  CMKPAR, " +
            "ABCFAR,  RABFAR,  ABCRAR,  RABRAR,  ARSYAR,  AGCEAR,  MAJEAR,  MAJCAR,  MAJAAR,  NMCDAR,  NMC1AR,  CTRHAR,  UTCRAR,  SCREAR,  DCREAR,  SMAJAR,  DMAJAR,  UTMJAR, " +
            "HMAJAR";
        String  as_from="from B33STFC.FTARTP00";
        String  as_where="WHERE NARTAR BETWEEN 1 and 20000";
        String  as_groupby="";                        
        String  as_postfix="";
        String  as_select_stm=
            "select CSUPEC,SSUPEC,DSUPEC,CIDIEC,NCDEEC,CDOREC,TYAPEC,NFOUEC,NFOLEC,FIFOEC,FIPVEC,CSECEC,CRAYEC,SLVSEC,DLVSEC,HLVSEC,HMINEC,HMAXEC,SLIMEC,DLIMEC,SENLEC,DENLEC,HENLEC,QULVEC,CBQTEC,MTRAEC,NTRAEC,CREGEC,CCRGEC,PCESEC,DLESEC,TYCDEC,ORCDEC,CTHEEC,TYTREC,ITEXEC,NTEXEC,SDVAEC,DDVAEC,TYNAEC,EPCEEC,EBCDEC,CACHEC,ETACEC,REECEC,NACREC,GRELEC,GRAGEC,TYSTEC,PDBREC,PDNTEC,TCENEC,TCOLEC,TPALEC,TALCEC,THTMEC,TFRAEC,THTCEC,TTVAEC,TTXPEC,TTCCEC,TTCVEC,RDCAEC,RDREEC,CMBVEC,MGBPEC,CMCVEC,MGCPEC,UCREEC,SCREEC,DCREEC,SMAJEC,DMAJEC,HMAJEC,UTMJEC,SEMIEC,DEMIEC,HEMIEC, 111 RID " +
            "from B31SDFH.FHECDP00 " +
            "where smajec = 1 " +
            "and dmajec between 110301 and 110301";
            //FETCH FIRST 1 ROW ONLY
            //as_select + " "+ as_from+" "+as_where+" "+as_groupby+" " +as_postfix;
        String  tgt_insert="insert";
        String  tgt_into="into wwhhimp.b33stfc_ftartp00_tst";
        String  tgt_columns= "(" +
            "CSUPAR,  SSUPAR,  DSUPAR,  CIDIAR,  NARTAR,  TREFAR,  LARTAR,  LAREAR,  MDIRAR,  LREDAR,  CEANAR,  DEANAR,  TEANAR,  NFOUAR,  CSECAR,  CRAYAR,  CFAMAR, " +
            "CSFAAR,  CLPRAR,  CSLPAR,  CCATAR,  CMETAR,  CMARAR,  CIFLAR,  STATAR,  DEGRAR,  TYALAR,  STALAR,  SEALAR,  TYETAR,  NBETAR,  LETIAR,  DQTSAR,  CPREAR,  DSTXAR, " +
            "UDSXAR,  DLPEAR,  ARSKAR,  TYPRAR,  TYLOAR,  CAPRAR,  VRFLAR,  ORFLAR,  CALDAR,  CAL1AR,  CAL2AR,  CTFLAR,  TMINAR,  TMAXAR,  CSTAAR,  CGARAR,  DRGAAR,  CMKPAR, " +
            "ABCFAR,  RABFAR,  ABCRAR,  RABRAR,  ARSYAR,  AGCEAR,  MAJEAR,  MAJCAR,  MAJAAR,  NMCDAR,  NMC1AR,  CTRHAR,  UTCRAR,  SCREAR,  DCREAR,  SMAJAR,  DMAJAR,  UTMJAR, " +
            "HMAJAR" +")";
        String  tgt_values="values (" +
            "?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, " + 
            "?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, " +
            "?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, " +
            "?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, " +
            "? " +
            ")";
        String  tgt_insert_stm= 
        "INSERT INTO WWHHIMP.B31SDFH_FHECDP00_TMP ( CSUPEC, SSUPEC, DSUPEC, CIDIEC, NCDEEC, CDOREC, TYAPEC, NFOUEC, NFOLEC, FIFOEC, FIPVEC, CSECEC, CRAYEC, SLVSEC, DLVSEC, HLVSEC, HMINEC, HMAXEC, SLIMEC, DLIMEC, SENLEC, DENLEC, HENLEC, QULVEC, CBQTEC, MTRAEC, NTRAEC, CREGEC, CCRGEC, PCESEC, DLESEC, TYCDEC, ORCDEC, CTHEEC, TYTREC, ITEXEC, NTEXEC, SDVAEC, DDVAEC, TYNAEC, EPCEEC, EBCDEC, CACHEC, ETACEC, REECEC, NACREC, GRELEC, GRAGEC, TYSTEC, PDBREC, PDNTEC, TCENEC, TCOLEC, TPALEC, TALCEC, THTMEC, TFRAEC, THTCEC, TTVAEC, TTXPEC, TTCCEC, TTCVEC, RDCAEC, RDREEC, CMBVEC, MGBPEC, CMCVEC, MGCPEC, UCREEC, SCREEC, DCREEC, SMAJEC, DMAJEC, HMAJEC, UTMJEC, SEMIEC, DEMIEC, HEMIEC, RID) " +
        "VALUES ( ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) ";
            //tgt_insert + " " + tgt_into + " " + tgt_columns + " "+tgt_values;

      //JAPI2 CAT
      String  as_prepare_stm="";
      
      int     batch_size_rows=1000;
      long 	  batch_size_bytes=0;
        
      Connection          tgt_conn = null;
      Connection          as_conn = null;
      Connection          param_conn=null;
      Statement           tgt_stmt = null;
      Statement           as_stmt = null;
      PreparedStatement   param_in_pstmt = null;
      PreparedStatement   param_out_pstmt = null;
      PreparedStatement   tgt_pstmt = null;
      ResultSet           as_rset = null;
      ResultSetMetaData   as_rset_mtdt=null;
      ResultSet           param_in_rset = null;
      int                 i = 0;
      int                 k=0;
      int                 num_columns=0;
      int                 in_param_count =0;
      int                 return_code  = 0;

//Variables for statictics collection      
      long time_start_op=0;
      long time_end_op=0;
      long time_as_rset=0;
      long time_tgt_conn=0;
      long time_batch_etl_time=0;
      long time_batch_commit_time=0;
      long free_memory=0;
      long total_memory=0;
      long time_global_start_op=0;
      long time_global_end_op=0;
      long records_processed=0;
 
        //SQL types constants
        final int SQLTYPE_CHAR = 1; 
        final int SQLTYPE_NUMERIC = 2; 
        final int SQLTYPE_DECIMAL = 3; 
        final int SQLTYPE_INTEGER = 4; 
        final int SQLTYPE_VARCHAR = 12;
        final int SQLTYPE_DATE = 91;
        final int SQLTYPE_DATETIME = 93;
        final int SQLTYPE_FLOAT = 8;
        final int SQLTYPE_SMALLINT = 5;
        final int SQLTYPE_BIGINT = -5;
        final int SQLTYPE_TINYINT = -6;
        final int SQLTYPE_NVARCHAR = -9;
        final int SQLTYPE_RAW = -3;

        
        final String IN_SELECT_LOC = "IN_SELECT_LOC";
        final String IN_SELECT_SQL = "IN_SELECT_SQL";
        final String IN_INSERT_LOC = "IN_INSERT_LOC";
        final String IN_INSERT_SQL = "IN_INSERT_SQL";

	//JAPI2 
	final String IN_PREPARE_SQL = "IN_PREPARE_SQL";

        final String OUT_PROCESSED_LINES = "OUT_PROCESSED_LINES";
        final String OUT_PROCESSING_TIME = "OUT_PROCESSING_TIME";
      
        
        try  {
          //JAPI2   
          System.out.println(Calendar.getInstance().getTime().toString() + "v 2.1 Started. This version includes fetch size optimization for large RTT, IN_PREPARE_SQL execution and OUTPUT parameters SKIP commit to database");
//          System.out.println(Calendar.getInstance().getTime().toString() + "v 2.0 Started. This version includes fetch size optimization for large RTT");
            
          time_global_start_op = System.currentTimeMillis();
          free_memory=java.lang.Runtime.getRuntime().freeMemory();
          total_memory=java.lang.Runtime.getRuntime().totalMemory();
          System.out.println(Calendar.getInstance().getTime().toString() + " Startup memory available: Free(" + free_memory + "); Total(" +total_memory + ")");
            
          if(args.length != 3)
            throw new Exception("JAPI EXCEPTION: Not enough arguments. Usage: class1.class <RID> <TPF_CODE> <batch size>");
          else 
            System.out.println(Calendar.getInstance().getTime() + " Number of input argumetns found are: " + args.length);
          for(int param = 0;param < args.length;param++) {
              switch(param) {
                  case 0:
                      RID_argument=Long.valueOf(args[param]);
                      System.out.println("Argument " + param + " is: " + args[param] + " stored as RID");
                      break;
                  case 1:
                      TPF_argument=args[param];
                      System.out.println("Argument " + param + " is: " + args[param] + " stored as TPF");
                      break;
                  case 2:
                      batch_size_rows=Integer.valueOf(args[param]);
                      System.out.println("Argument " + param + " is: " + args[param] + " stored as batch size");
                      break;
                  default:
                      throw new Exception("Argument " + param + " with value " +  args[param] + " is not expected ");
              }
          }
          
          //Check if AS400 JDBC driver is here
          Class.forName("com.ibm.as400.access.AS400JDBCDriver");
          DriverManager.registerDriver (new oracle.jdbc.OracleDriver());

          System.out.println("Parameters URL: " + param_full_url);
      
          time_start_op = System.currentTimeMillis();
          // Create a OracleDataSource instance and set properties 
          //DriverManager.registerDriver (new oracle.jdbc.OracleDriver());
          param_conn = DriverManager.getConnection(param_full_url);
          param_in_pstmt=param_conn.prepareStatement(param_select_loc_stm);
          param_in_pstmt.setLong(1,RID_argument);
          param_in_pstmt.setString(2,TPF_argument);
          param_in_rset= param_in_pstmt.executeQuery();
          System.out.println(Calendar.getInstance().getTime() + " Parsing location INPUT parameters...");
 
         while (param_in_rset.next()){
              
              if(param_in_rset.getString(1).equals(IN_SELECT_LOC)){
                  as_full_url=param_in_rset.getString(2);
                  System.out.println("Parameter " + param_in_rset.getString(1) + " is: " + param_in_rset.getString(2) + " stored as AS_FULL_URL");
              }
              else
              if(param_in_rset.getString(1).equals(IN_INSERT_LOC)){
                  tgt_full_url=param_in_rset.getString(2);
                  System.out.println("Parameter " + param_in_rset.getString(1) + " is: " + param_in_rset.getString(2) + " stored as TGT_FULL_URL");
              }

              //else  throw new Exception ("Unknown parameter: "+ param_in_rset.getString(1)+ " with value: " + param_in_rset.getString(2));
              //in_param_count++;
              //System.out.println(in_param_count + " parameter " + param_in_rset.getString(1) + " " + param_in_rset.getString(2) );
          }
          param_in_pstmt.close();
          
		//System.exit(-1);
  
          param_in_pstmt=param_conn.prepareStatement(param_select_stm);
          param_in_pstmt.setLong(1,RID_argument);
          param_in_pstmt.setString(2,TPF_argument);
          param_in_rset= param_in_pstmt.executeQuery();
          System.out.println(Calendar.getInstance().getTime() + " Parsing remaining INPUT parameters:");
          while (param_in_rset.next()){
              
              if(param_in_rset.getString(1).equals(IN_SELECT_SQL)){
                  as_select_stm=param_in_rset.getString(2); 
                  TPF_ID=param_in_rset.getLong(3);
                  System.out.println("Parameter " + param_in_rset.getString(1) + " is: " + param_in_rset.getString(2) + " stored as AS_SELECT_STM");
              }
              else
              if(param_in_rset.getString(1).equals(IN_INSERT_SQL)){
                  tgt_insert_stm=param_in_rset.getString(2);
                  TPF_ID=param_in_rset.getLong(3);
                  System.out.println("Parameter " + param_in_rset.getString(1) + " is: " + param_in_rset.getString(2) + " stored as TGT_INSERT_STM");
              }

	      //JAPI2	
	      else
              if(param_in_rset.getString(1).equals(IN_PREPARE_SQL)){
                  as_prepare_stm=param_in_rset.getString(2);
                  TPF_ID=param_in_rset.getLong(3);
                  System.out.println("Parameter " + param_in_rset.getString(1) + " is: " + param_in_rset.getString(2) + " stored as AS_PREPARE_STM");
              } 		


              //else         throw new Exception ("Unknown parameter: "+ param_in_rset.getString(1)+ " with value: " + param_in_rset.getString(2));
              //in_param_count++;
              //System.out.println(in_param_count + " parameter " + param_in_rset.getString(1) + " " + param_in_rset.getString(2) );
              
          }
          param_in_pstmt.close();
          
          
          
        //time_end_op = System.currentTimeMillis();
        //time_tgt_conn=time_end_op-time_start_op;

        //time_start_op = System.currentTimeMillis();
        // Create a OracleDataSource instance and set properties 
        tgt_conn = DriverManager.getConnection(tgt_full_url);
        //time_end_op = System.currentTimeMillis();
        //time_tgt_conn=time_end_op-time_start_op;
        //System.out.println("Connection to target time (ms): " + time_tgt_conn);
 
        //time_start_op = System.currentTimeMillis();
        //Create an AS/400 connection
        //as_conn=DriverManager.getConnection(as_url,as_user,as_pass);
        as_conn=DriverManager.getConnection(as_full_url);
        as_stmt=as_conn.createStatement();

	//JAPI2 Process IN_PREPARE_SQL
        if(as_prepare_stm != "")
	{
		System.out.println("Processing all statements in IN_PREPARE_SQL " + as_prepare_stm);
		String[] cmdList = as_prepare_stm.split(";");
                for( int cmd_index = 0; cmd_index < cmdList.length; cmd_index++) {
			System.out.println("Processing: " + cmdList[cmd_index] );
                	as_stmt.executeUpdate(cmdList[cmd_index]);  
		}
        } 		

        // V2 we setup a fetch size for large RTT
        // Put fetch size = batch size, so we will insert whole select batch
        as_stmt.setFetchSize(batch_size_rows);
        //System.out.println(as_select + " "+ as_from+" "+as_where+" "+as_groupby+" " +as_postfix);
        //Get source data set
        as_rset = as_stmt.executeQuery(as_select_stm);

        //Get metadata and number of columns for source data set
        as_rset_mtdt=as_rset.getMetaData();
        num_columns=as_rset_mtdt.getColumnCount();
        //time_end_op = System.currentTimeMillis();
        //time_as_rset =time_end_op-time_start_op;
        //System.out.println("Connection to AS/400 time (ms): " + time_tgt_conn);
                
        free_memory=java.lang.Runtime.getRuntime().freeMemory();
        total_memory=java.lang.Runtime.getRuntime().totalMemory();
        System.out.println(Calendar.getInstance().getTime().toString() + " Memory available after connections: Free(" + free_memory + "); Total(" +total_memory + ")");
          
        //Reading parameters
        tgt_pstmt = tgt_conn.prepareStatement(tgt_insert_stm);
        time_start_op = System.currentTimeMillis();
         
        System.out.println("Working in cycle ...");    
            
        while (as_rset.next() ){
  
           // System.out.println("in cycle");
            //System.out.println(tgt_insert + " " + tgt_into + " " + tgt_columns + " "+tgt_values);

        	          
        	//For each column in selected rows
            for(k=1;k<=num_columns;k++){
                // Add parameter for prepared statement
                switch (as_rset_mtdt.getColumnType(k))
                {
                    case SQLTYPE_CHAR:
                    case SQLTYPE_VARCHAR:
                        if(as_rset.getString(k) == null){
                          tgt_pstmt.setString(k, "");
                        } else {
                          tgt_pstmt.setString(k, as_rset.getString(k));
                          batch_size_bytes += as_rset.getString(k).length();                        
                        };
                        break;
                    case SQLTYPE_NUMERIC: 
                    case SQLTYPE_DECIMAL:
                        tgt_pstmt.setBigDecimal(k,as_rset.getBigDecimal(k));
                        batch_size_bytes += 16;
                        break;
                    case SQLTYPE_INTEGER:
                    case SQLTYPE_BIGINT:
                        tgt_pstmt.setInt(k, as_rset.getInt(k));
                        batch_size_bytes += 8;
                        break;
                    case SQLTYPE_DATE:
                        tgt_pstmt.setDate(k, as_rset.getDate(k));
                        batch_size_bytes += 3;
                        break;
                    case SQLTYPE_DATETIME:
                        tgt_pstmt.setTimestamp(k, as_rset.getTimestamp(k));
                        batch_size_bytes += 8;
                        break;
                    case SQLTYPE_FLOAT:
                        tgt_pstmt.setFloat(k, as_rset.getFloat(k));
                        batch_size_bytes += 8;
                        break;
                    case SQLTYPE_SMALLINT:
                    case SQLTYPE_TINYINT:
                        tgt_pstmt.setInt(k, as_rset.getShort(k));
                        batch_size_bytes += 8;
                        break;
                    case SQLTYPE_NVARCHAR:
                        if(as_rset.getNString(k) == null){
                          tgt_pstmt.setNString(k, "");
                        } else {
                          tgt_pstmt.setNString(k, as_rset.getNString(k));
                          batch_size_bytes += as_rset.getNString(k).length();                        
                        };
                        break;
                    case SQLTYPE_RAW:
                        if(as_rset.getBytes(k) == null){
                          tgt_pstmt.setBytes(k, new byte[0]);
                        } else {
                          tgt_pstmt.setBytes(k, as_rset.getBytes(k));
                          batch_size_bytes += as_rset.getBytes(k).length;                       
                        };
                        break;
                    default:
                        throw new Exception("JAPI EXCEPTION: Invalid type name: " + as_rset_mtdt.getColumnTypeName(k) + "("+as_rset_mtdt.getColumnType(k)+")");
                }
                //System.out.println(as_rset_mtdt.getColumnName(k) + " " + as_rset_mtdt.getColumnTypeName(k) + "("+as_rset_mtdt.getColumnType(k)+")" );
            }
            tgt_pstmt.addBatch();
            i++;
 
            if(i>=batch_size_rows){
                //free_memory=java.lang.Runtime.getRuntime().freeMemory();
                //System.out.println("Memory available after last batch of " + i + " records :"  + free_memory);
 
                //Finish measurement of time for current cycle of parameters preparation
                //time_end_op = System.currentTimeMillis();
                //time_batch_etl_time = time_end_op - time_start_op;
                //System.out.println("Last batch of "+ i +" records extract transform time (ms): " + time_batch_etl_time);
                
                //Execute prepared batch and measure time needed for that
                //time_start_op = System.currentTimeMillis();
                tgt_pstmt.executeBatch();
                tgt_conn.commit();
                tgt_pstmt.clearBatch();
                tgt_pstmt.clearParameters();
                //tgt_pstmt.close();
                //tgt_pstmt=null;
                //java.lang.Runtime.getRuntime().runFinalization();
                //free_memory=java.lang.Runtime.getRuntime().freeMemory();
                time_end_op = System.currentTimeMillis();
                time_batch_commit_time = time_end_op - time_start_op;
                //System.out.println("Memory available after serialization: " + free_memory);
                System.out.println(Calendar.getInstance().getTime().toString() + " Batch of "+ i +" rows totally sized of (bytes) " + batch_size_bytes + "  committed in (ms): " + time_batch_commit_time);
                records_processed+=i;
                i=0;
                batch_size_bytes=0;                
                
                //Start measuring time for one more cycle of parameters preparation
                time_start_op = System.currentTimeMillis();
            }
        }
        
        if(i>=0){
            //time_end_op = System.currentTimeMillis();
            //time_batch_etl_time = time_end_op - time_start_op;
            //System.out.println("Last batch of "+ i +" records extract transform time (ms): " + time_batch_etl_time);
            
            //time_start_op = System.currentTimeMillis();
            tgt_pstmt.executeBatch();
            tgt_conn.commit();
            tgt_pstmt.clearBatch();
            tgt_pstmt.clearParameters();
            //time_end_op = System.currentTimeMillis();
            //time_batch_commit_time = time_end_op - time_start_op;
            //System.out.println("Last batch of "+ i +" records commit time (ms): " + time_batch_commit_time);
            records_processed+=i;
            i=0;
        }

      time_global_end_op = System.currentTimeMillis();
      free_memory=java.lang.Runtime.getRuntime().freeMemory();
      total_memory=java.lang.Runtime.getRuntime().totalMemory();
      System.out.println(Calendar.getInstance().getTime().toString() + " Memory available after execution: Free(" + free_memory + "); Total(" +total_memory + ")");
      System.out.println(Calendar.getInstance().getTime() + " Execution statistic: Time(" + (int)((time_global_end_op-time_global_start_op)/1000/3600)+"h" +
                                                            + (int)((time_global_end_op-time_global_start_op)/1000/60)+"m"+
                                                            + (int)((time_global_end_op-time_global_start_op)/1000)+"s) Records(" +records_processed+")");     
      /*
      param_out_pstmt=param_conn.prepareStatement(param_insert_stm);
      param_out_pstmt.setLong(1,RID_argument);
      param_out_pstmt.setLong(2,TPF_ID);
      param_out_pstmt.setString(3,TPF_argument);
      param_out_pstmt.setString(4,OUT_PROCESSED_LINES);
      param_out_pstmt.setLong(5,records_processed);
      param_out_pstmt.execute();
      param_out_pstmt=param_conn.prepareStatement(param_insert_stm);
      param_out_pstmt.setLong(1,RID_argument);
      param_out_pstmt.setLong(2,TPF_ID);
      param_out_pstmt.setString(3,TPF_argument);
      param_out_pstmt.setString(4,OUT_PROCESSING_TIME);
      param_out_pstmt.setLong(5,(time_global_end_op-time_global_start_op)/1000);
      param_out_pstmt.execute();
      */
      System.out.println(Calendar.getInstance().getTime() + " OUTPUT parameters SKIP commit to database");
    

        
                //System.out.println(as_rset.getString(1) + ""+ as_rset.getString(2));
      }
      catch (Exception e)
      {
        
        e.printStackTrace();
        System.out.println(Calendar.getInstance().getTime().toString() + " Exception: " + e.getMessage());
        System.out.println(Calendar.getInstance().getTime().toString() + e.toString());        
        
        return_code = 1;
      }
      finally
      {
        
        if (tgt_pstmt != null)
        {
          try { tgt_pstmt.close(); } catch (Exception e) {}
        }
        if (tgt_conn != null)
        {
          try { tgt_conn.close(); } catch (Exception e) {}
        }
        if (as_conn != null)
          {
            try {as_conn.close(); } catch (Exception e) {}
          }
      }
        
        System.out.println(Calendar.getInstance().getTime().toString() + " Return code: " + return_code);        
        System.exit(return_code);
    }
}
