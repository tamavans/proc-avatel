package es.gossan.proc.avatel;

import java.sql.*;
import java.util.Date;
import java.util.TreeSet;

public class OmvHistorico {





    public static void main(String args[]) throws Exception {

        OmvHistorico oFtpCdrs = new OmvHistorico();
        try {
            oFtpCdrs.main2(args);
        } catch (ArrayIndexOutOfBoundsException a) {

        }
    }

    public void main2(String[] args) {
        // String sUser = args[0];
        // String sPasswd = args[1];
        // String sDataBase = args[2];

        try {

            Connection  connO;

            DriverManager.registerDriver(new oracle.jdbc.driver.OracleDriver());

            // System.setProperty("oracle.net.tns_admin", "/home/gossan/resources/config");

            // connO = DriverManager.getConnection("jdbc:oracle:thin:omv_app/OMV_APP@OMV");
            connO = DriverManager.getConnection("jdbc:oracle:thin:omv_own/OMV_OWN@OMV?TNS_ADMIN=/home/gossan/resources/config");
            connO.setAutoCommit(true);



            PreparedStatement pstmtInsRallamada = connO.prepareStatement(
                    "INSERT INTO RA_LLAMADA21 select * from ra_llamada where rowid=?");

            PreparedStatement pstGetLlamadas = connO.prepareStatement(" select rowid from ra_llamada partition ("+args[0]+")");

            PreparedStatement pstDel = connO.prepareStatement("delete ra_llamada where rowid=?");


            ResultSet rs = pstGetLlamadas.executeQuery();

            while (rs.next()) {
                try {
                    String sRowid = rs.getString(1);
                    pstmtInsRallamada.setString(1, sRowid);
                    int i = pstmtInsRallamada.executeUpdate();

                    if (i == 1) {
                        pstDel.setString(1, sRowid);
                        pstDel.executeUpdate();
                        //System.out.println("fin");
                    }
                } catch (SQLException oa)
                {
                    oa.printStackTrace();
                }
            }
            rs.close();

            // connP.rollback();
        } catch (SQLException  sq) {
            sq.printStackTrace();
        }

    }


}
